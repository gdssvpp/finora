package com.finora.identity.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

public final class IdentityAuthTestSupport {

    private IdentityAuthTestSupport() {}

    public static WebSession registerAndLoginWeb(MockMvc mockMvc, String email, String password) throws Exception {
        register(mockMvc, email, password);
        return loginWeb(mockMvc, email, password);
    }

    public static MobileSession registerAndLoginMobile(MockMvc mockMvc, String email, String password) throws Exception {
        register(mockMvc, email, password);
        return loginMobile(mockMvc, email, password);
    }

    public static WebSession loginWeb(MockMvc mockMvc, String email, String password) throws Exception {
        MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(email, password)))
                .andExpect(status().isOk())
                .andReturn();
        String accessToken = JsonPath.read(login.getResponse().getContentAsString(), "$.accessToken");
        Cookie refresh = login.getResponse().getCookie("finora_refresh");
        Cookie csrf = login.getResponse().getCookie("finora_csrf");
        return new WebSession(accessToken, refresh, csrf);
    }

    public static MobileSession loginMobile(MockMvc mockMvc, String email, String password) throws Exception {
        MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
                        .header("X-Finora-Client", "mobile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(email, password)))
                .andExpect(status().isOk())
                .andReturn();
        String body = login.getResponse().getContentAsString();
        return new MobileSession(
                JsonPath.read(body, "$.accessToken"), JsonPath.read(body, "$.refreshToken"));
    }

    public static void register(MockMvc mockMvc, String email, String password) throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {"name":"User","email":"%s","password":"%s"}
                                """
                                        .formatted(email, password)))
                .andExpect(status().isCreated());
    }

    private static String loginBody(String email, String password) {
        return """
                {"email":"%s","password":"%s"}
                """
                .formatted(email, password);
    }

    public record WebSession(String accessToken, Cookie refreshCookie, Cookie csrfCookie) {}

    public record MobileSession(String accessToken, String refreshToken) {}
}