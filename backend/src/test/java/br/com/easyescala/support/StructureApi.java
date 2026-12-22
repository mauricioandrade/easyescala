package br.com.easyescala.support;

import java.util.List;
import java.util.UUID;
import org.springframework.test.web.servlet.MvcResult;

public final class StructureApi {

    private StructureApi() {
    }

    public static MvcResult createEstablishment(ApiClient client, String name) throws Exception {
        return client.post("/api/v1/establishments",
                "{\"name\":\"%s\",\"state\":\"pe\",\"city\":\"Recife\"}".formatted(name));
    }

    public static UUID establishmentId(ApiClient client, String name) throws Exception {
        return UUID.fromString(Json.read(createEstablishment(client, name), "$.id"));
    }

    public static MvcResult createDepartment(ApiClient client, UUID establishmentId, String name) throws Exception {
        return client.post("/api/v1/departments",
                "{\"establishmentId\":\"%s\",\"name\":\"%s\"}".formatted(establishmentId, name));
    }

    public static UUID departmentId(ApiClient client, UUID establishmentId, String name) throws Exception {
        return UUID.fromString(Json.read(createDepartment(client, establishmentId, name), "$.id"));
    }

    public static UUID defaultEstablishmentId(ApiClient client) throws Exception {
        List<String> ids = Json.read(client.get("/api/v1/establishments"), "$.content[?(@.name == 'Principal')].id");
        return UUID.fromString(ids.getFirst());
    }

    public static UUID defaultDepartmentId(ApiClient client) throws Exception {
        List<String> ids = Json.read(client.get("/api/v1/departments"), "$[?(@.name == 'Geral')].id");
        return UUID.fromString(ids.getFirst());
    }
}
