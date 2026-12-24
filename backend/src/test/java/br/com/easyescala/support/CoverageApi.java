package br.com.easyescala.support;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpHeaders;

public final class CoverageApi {

    private CoverageApi() {
    }

    public static String of(String shiftId, int onHolidays) {
        return "{\"shiftId\":\"%s\",\"weekday\":1,\"saturday\":1,\"sunday\":1,\"holiday\":%d}"
                .formatted(shiftId, onHolidays);
    }

    public static void save(ApiClient client, UUID departmentId, String... requirements) throws Exception {
        var path = "/api/v1/coverage-requirements?departmentId=" + departmentId;
        var headers = new HttpHeaders();
        headers.setIfMatch(EmploymentApi.etag(client.get(path)));
        client.put(path, List.of(requirements).toString(), headers);
    }
}
