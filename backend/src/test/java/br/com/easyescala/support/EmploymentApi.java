package br.com.easyescala.support;

import java.time.LocalDate;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MvcResult;

public final class EmploymentApi {

    private static final String BASE_PATH = "/api/v1/employees/";

    private EmploymentApi() {
    }

    public static MvcResult dismiss(ApiClient client, UUID id, LocalDate date, String etag) throws Exception {
        return client.post(BASE_PATH + id + "/dismissal", "{\"dismissalDate\":\"%s\"}".formatted(date), ifMatch(etag));
    }

    public static MvcResult cancelDismissal(ApiClient client, UUID id, String etag) throws Exception {
        return client.delete(BASE_PATH + id + "/dismissal", ifMatch(etag));
    }

    public static MvcResult readmit(ApiClient client, UUID id, LocalDate admission, UUID departmentId, String etag)
            throws Exception {
        var json = "{\"admissionDate\":\"%s\",\"departmentId\":\"%s\"}".formatted(admission, departmentId);
        return client.post(BASE_PATH + id + "/readmission", json, ifMatch(etag));
    }

    public static String etag(MvcResult result) {
        return result.getResponse().getHeader("ETag");
    }

    private static HttpHeaders ifMatch(String etag) {
        var headers = new HttpHeaders();
        if (etag != null) {
            headers.setIfMatch(etag);
        }
        return headers;
    }
}
