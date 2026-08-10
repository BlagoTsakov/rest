package com.example.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static com.example.rest.util.Constants.API_BASE;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ApiContractTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void unknownEndpointInPublicAreaReturns404WithProblemBody() throws Exception {
        MvcResult result = mockMvc.perform(get(API_BASE + "/auth/nope"))
                .andExpect(status().isNotFound())
                .andReturn();

        assertTrue(result.getResponse().getContentAsString().contains("\"status\":404444"));
    }

    @Test
    void unknownEndpointOutsidePublicAreaReturns401NotRevealingItsAbsence() throws Exception {
        mockMvc.perform(get(API_BASE + "/nope"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongHttpMethodReturns405() throws Exception {
        mockMvc.perform(get(API_BASE + "/auth/register"))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void missingContentTypeReturns415() throws Exception {
        mockMvc.perform(post(API_BASE + "/auth/register")
                        .content("{\"username\":\"ct_user\",\"password\":\"pass123\"}"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        MvcResult result = mockMvc.perform(post(API_BASE + "/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"broken\""))
                .andExpect(status().isBadRequest())
                .andReturn();

        assertTrue(result.getResponse().getContentAsString().contains("Malformed"));
    }

    @Test
    void emptyBodyReturns400() throws Exception {
        mockMvc.perform(post(API_BASE + "/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void errorResponsesUseProblemJsonContentType() throws Exception {
        MvcResult result = mockMvc.perform(post(API_BASE + "/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"ghost_ct\",\"password\":\"pass123\"}"))
                .andExpect(status().isUnauthorized())
                .andReturn();

        String contentType = result.getResponse().getContentType();
        assertNotNull(contentType);
        assertTrue(contentType.contains("application/problem+json"),
                "expected problem+json but was: " + contentType);
    }

    @Test
    void securityRejectionAlsoUsesProblemJsonWithDetail() throws Exception {
        MvcResult result = mockMvc.perform(get(API_BASE + "/users/me"))
                .andExpect(status().isUnauthorized())
                .andReturn();

        String contentType = result.getResponse().getContentType();
        String body = result.getResponse().getContentAsString();
        assertNotNull(contentType);
        assertTrue(contentType.contains("application/problem+json"));
        assertTrue(body.contains("\"detail\""));
    }

    @Test
    void successResponseUsesJsonContentType() throws Exception {
        MvcResult result = mockMvc.perform(post(API_BASE + "/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"json_ct_user\",\"password\":\"pass123\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        String contentType = result.getResponse().getContentType();
        assertNotNull(contentType);
        assertTrue(contentType.contains("application/json"));
    }

    @Test
    void tokenResponseNeverEchoesPassword() throws Exception {
        MvcResult result = mockMvc.perform(post(API_BASE + "/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"noecho_user\",\"password\":\"pass123\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        assertFalse(body.contains("pass123"));
        assertFalse(body.contains("password"));
    }

    @Test
    void authorizationHeaderWithoutBearerPrefixIsRejected() throws Exception {
        mockMvc.perform(get(API_BASE + "/users/me")
                        .header("Authorization", "Basic dXNlcjpwYXNz"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void bearerWithNonJwtGarbageIsRejected() throws Exception {
        mockMvc.perform(get(API_BASE + "/users/me")
                        .header("Authorization", "Bearer not-a-jwt-at-all"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validationErrorListsEachInvalidField() throws Exception {
        MvcResult result = mockMvc.perform(post(API_BASE + "/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"has spaces!\",\"password\":\"ok-pass-1\"}"))
                .andExpect(status().isBadRequest())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        assertTrue(body.contains("\"errors\""));
        assertTrue(body.contains("\"username\""));
        assertFalse(body.contains("\"password\":"));
    }

    @Test
    void unknownJsonFieldsAreIgnored() throws Exception {
        mockMvc.perform(post(API_BASE + "/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"extra_user\",\"password\":\"pass123\",\"admin\":true}"))
                .andExpect(status().isCreated());
    }
}
