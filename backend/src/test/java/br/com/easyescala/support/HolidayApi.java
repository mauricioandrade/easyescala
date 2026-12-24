package br.com.easyescala.support;

import java.util.UUID;
import org.springframework.test.web.servlet.MvcResult;

public final class HolidayApi {

    private HolidayApi() {
    }

    public static MvcResult create(ApiClient client, UUID establishmentId, String date) throws Exception {
        return client.post("/api/v1/holidays", """
                {"establishmentId":"%s","date":"%s","name":"São João","scope":"MUNICIPAL"}
                """.formatted(establishmentId, date));
    }

    public static MvcResult list(ApiClient client, UUID establishmentId, int year) throws Exception {
        return client.get("/api/v1/holidays?establishmentId=%s&year=%d".formatted(establishmentId, year));
    }
}
