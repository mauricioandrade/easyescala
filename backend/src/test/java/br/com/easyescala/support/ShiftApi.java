package br.com.easyescala.support;

import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MvcResult;

public final class ShiftApi {

    public static final String BASE_PATH = "/api/v1/shifts";
    public static final String MORNING = """
            {"code":"M","name":"Manhã","start":"05:00","end":"13:00","sundayStart":"06:00","sundayEnd":"13:00",
             "breakMinutes":60,"breakSlots":["09:00","09:15"]}
            """;

    private ShiftApi() {
    }

    public static MvcResult create(ApiClient client, String json) throws Exception {
        return client.post(BASE_PATH, json);
    }

    public static MvcResult update(ApiClient client, String id, String json, String etag) throws Exception {
        var headers = new HttpHeaders();
        if (etag != null) {
            headers.setIfMatch(etag);
        }
        return client.put(BASE_PATH + "/" + id, json, headers);
    }
}
