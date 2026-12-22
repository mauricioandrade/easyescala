package br.com.easyescala.support;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import jakarta.servlet.http.Cookie;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

public class ApiClient {

    private static final String SESSION_COOKIE = "SESSION";

    private final MockMvc mockMvc;
    private final String remoteAddress;
    private Cookie sessionCookie;

    ApiClient(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
        var random = ThreadLocalRandom.current();
        this.remoteAddress = "10." + random.nextInt(256) + "." + random.nextInt(256) + "." + random.nextInt(1, 255);
    }

    public MvcResult get(String path) throws Exception {
        return perform(MockMvcRequestBuilders.get(path), true);
    }

    public MvcResult post(String path, String json) throws Exception {
        return perform(MockMvcRequestBuilders.post(path).contentType(MediaType.APPLICATION_JSON).content(json), true);
    }

    public MvcResult post(String path, String json, HttpHeaders headers) throws Exception {
        return perform(MockMvcRequestBuilders.post(path).contentType(MediaType.APPLICATION_JSON).headers(headers)
                .content(json), true);
    }

    public MvcResult postWithoutCsrf(String path, String json) throws Exception {
        return perform(MockMvcRequestBuilders.post(path).contentType(MediaType.APPLICATION_JSON).content(json), false);
    }

    public MvcResult patch(String path, String json) throws Exception {
        return perform(MockMvcRequestBuilders.patch(path).contentType(MediaType.APPLICATION_JSON).content(json), true);
    }

    public MvcResult patch(String path, String json, HttpHeaders headers) throws Exception {
        return perform(MockMvcRequestBuilders.patch(path).contentType(MediaType.APPLICATION_JSON).headers(headers)
                .content(json), true);
    }

    public MvcResult delete(String path) throws Exception {
        return perform(MockMvcRequestBuilders.delete(path), true);
    }

    public MvcResult delete(String path, HttpHeaders headers) throws Exception {
        return perform(MockMvcRequestBuilders.delete(path).headers(headers), true);
    }

    public MvcResult put(String path, String json) throws Exception {
        return perform(MockMvcRequestBuilders.put(path).contentType(MediaType.APPLICATION_JSON).content(json), true);
    }

    public MvcResult put(String path, String json, HttpHeaders headers) throws Exception {
        return perform(MockMvcRequestBuilders.put(path).contentType(MediaType.APPLICATION_JSON).headers(headers)
                .content(json), true);
    }

    public MvcResult login(String email, String password) throws Exception {
        return post("/api/v1/auth/login", "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password));
    }

    public String sessionCookieValue() {
        return sessionCookie == null ? null : sessionCookie.getValue();
    }

    private MvcResult perform(MockHttpServletRequestBuilder builder, boolean withCsrf) throws Exception {
        builder.with(this::fromRemoteAddress);
        if (withCsrf) {
            builder.with(csrf());
        }
        if (sessionCookie != null) {
            builder.cookie(sessionCookie);
        }
        var result = mockMvc.perform(builder).andReturn();
        var returned = result.getResponse().getCookie(SESSION_COOKIE);
        if (returned != null) {
            sessionCookie = returned.getMaxAge() == 0 ? null : returned;
        }
        return result;
    }

    private MockHttpServletRequest fromRemoteAddress(MockHttpServletRequest request) {
        request.setRemoteAddr(remoteAddress);
        return request;
    }
}
