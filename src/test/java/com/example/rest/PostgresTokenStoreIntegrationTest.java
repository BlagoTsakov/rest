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

@SpringBootTest(properties = "app.refresh-token-store=postgres")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PostgresTokenStoreIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private String extract(String json, String field) {
        Matcher matcher = Pattern.compile("\"" + field + "\":\"([^\"]+)\"").matcher(json);
        assertTrue(matcher.find(), field + " not found in: " + json);
        return matcher.group(1);
    }

    @Test
    void fullTokenLifecycleWorksOnPostgres() throws Exception {
        String registered = mockMvc.perform(post(API_BASE + "/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"postgres_user\",\"password\":\"pass123\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String oldRefresh = extract(registered, "refreshToken");

        String refreshed = mockMvc.perform(post(API_BASE + "/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + oldRefresh + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String newRefresh = extract(refreshed, "refreshToken");
        assertNotEquals(oldRefresh, newRefresh);

        mockMvc.perform(get(API_BASE + "/users/me")
                        .header("Authorization", "Bearer " + extract(refreshed, "accessToken")))
                .andExpect(status().isOk());

        mockMvc.perform(post(API_BASE + "/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + oldRefresh + "\"}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post(API_BASE + "/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + newRefresh + "\"}"))
                .andExpect(status().isUnauthorized());
    }
}
