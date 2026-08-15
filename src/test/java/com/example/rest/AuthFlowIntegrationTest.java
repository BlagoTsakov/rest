package com.example.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.example.rest.util.Constants.API_BASE;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AuthFlowIntegrationTest {

    private static final String PASSWORD = "pass123";

    @Autowired
    private MockMvc mockMvc;

    private String credentials(String username) {
        return "{\"username\":\"" + username + "\",\"password\":\"" + PASSWORD + "\"}";
    }

    private String refreshBody(String refreshToken) {
        return "{\"refreshToken\":\"" + refreshToken + "\"}";
    }

    private String extract(String json, String field) {
        Matcher matcher = Pattern.compile("\"" + field + "\":\"([^\"]+)\"").matcher(json);
        assertTrue(matcher.find(), field + " not found in: " + json);
        return matcher.group(1);
    }

    private String register(String username) throws Exception {
        return mockMvc.perform(post(API_BASE + "/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials(username)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
    }

    private String login(String username) throws Exception {
        return mockMvc.perform(post(API_BASE + "/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials(username)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    @Test
    void registerReturnsBothTokens() throws Exception {
        String body = register("reg_user");

        assertTrue(extract(body, "accessToken").split("\\.").length == 3);
        assertTrue(extract(body, "refreshToken").length() >= 32);
    }

    @Test
    void duplicateRegistrationReturns409() throws Exception {
        register("dup_user");

        String body = mockMvc.perform(post(API_BASE + "/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials("dup_user")))
                .andExpect(status().isConflict())
                .andReturn().getResponse().getContentAsString();

        assertTrue(body.contains("already exists"));
    }

    @Test
    void invalidBodyReturns400WithFieldErrors() throws Exception {
        String body = mockMvc.perform(post(API_BASE + "/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"ab\",\"password\":\"abc\"}"))
                .andExpect(status().isBadRequest())
                .andReturn().getResponse().getContentAsString();

        assertTrue(body.contains("errors"));
        assertTrue(body.contains("username"));
        assertTrue(body.contains("password"));
    }

    @Test
    void loginWithWrongPasswordReturns401() throws Exception {
        register("wrongpw_user");

        mockMvc.perform(post(API_BASE + "/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"wrongpw_user\",\"password\":\"not-it-1\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void repeatedFailedLoginsGetRateLimitedWith429() throws Exception {
        register("bruteforce_user");

        for (int attempt = 0; attempt < 5; attempt++) {
            mockMvc.perform(post(API_BASE + "/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"bruteforce_user\",\"password\":\"wrong-" + attempt + "\"}"))
                    .andExpect(status().isUnauthorized());
        }

        mockMvc.perform(post(API_BASE + "/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials("bruteforce_user")))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void loginWithUnknownUserReturns401() throws Exception {
        mockMvc.perform(post(API_BASE + "/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials("ghost_user")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void meWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get(API_BASE + "/users/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void meWithValidTokenReturnsUsername() throws Exception {
        String access = extract(register("me_user"), "accessToken");

        String body = mockMvc.perform(get(API_BASE + "/users/me")
                        .header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(body.contains("\"username\":\"me_user\""));
    }

    @Test
    void tamperedTokenReturns401() throws Exception {
        String access = extract(register("tamper_user"), "accessToken");

        mockMvc.perform(get(API_BASE + "/users/me")
                        .header("Authorization", "Bearer " + access + "xxx"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshRotatesTokenAndNewAccessTokenWorks() throws Exception {
        String registered = register("rotate_user");
        String oldRefresh = extract(registered, "refreshToken");

        String refreshed = mockMvc.perform(post(API_BASE + "/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshBody(oldRefresh)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertNotEquals(oldRefresh, extract(refreshed, "refreshToken"));

        mockMvc.perform(get(API_BASE + "/users/me")
                        .header("Authorization", "Bearer " + extract(refreshed, "accessToken")))
                .andExpect(status().isOk());
    }

    @Test
    void refreshTokenReuseKillsWholeFamily() throws Exception {
        String oldRefresh = extract(register("reuse_user"), "refreshToken");

        String refreshed = mockMvc.perform(post(API_BASE + "/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshBody(oldRefresh)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String newRefresh = extract(refreshed, "refreshToken");

        mockMvc.perform(post(API_BASE + "/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshBody(oldRefresh)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post(API_BASE + "/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshBody(newRefresh)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logoutRevokesSessionAndIsIdempotent() throws Exception {
        String refresh = extract(register("logout_user"), "refreshToken");

        mockMvc.perform(post(API_BASE + "/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshBody(refresh)))
                .andExpect(status().isNoContent());

        mockMvc.perform(post(API_BASE + "/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshBody(refresh)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post(API_BASE + "/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshBody(refresh)))
                .andExpect(status().isNoContent());
    }

    @Test
    void logoutAllRequiresAuthentication() throws Exception {
        mockMvc.perform(post(API_BASE + "/auth/logout-all"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logoutAllKillsEverySession() throws Exception {
        String sessionOne = register("all_user");
        String sessionTwo = login("all_user");

        mockMvc.perform(post(API_BASE + "/auth/logout-all")
                        .header("Authorization", "Bearer " + extract(sessionOne, "accessToken")))
                .andExpect(status().isNoContent());

        mockMvc.perform(post(API_BASE + "/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshBody(extract(sessionOne, "refreshToken"))))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post(API_BASE + "/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshBody(extract(sessionTwo, "refreshToken"))))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get(API_BASE + "/users/me")
                        .header("Authorization", "Bearer " + extract(sessionTwo, "accessToken")))
                .andExpect(status().isOk());
    }
}
