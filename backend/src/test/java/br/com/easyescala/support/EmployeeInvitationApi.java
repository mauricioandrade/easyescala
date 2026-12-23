package br.com.easyescala.support;

import java.util.UUID;
import org.springframework.test.web.servlet.MvcResult;

public final class EmployeeInvitationApi {

    private static final String INVITATION_PATH = "/api/v1/employees/%s/invitation";
    private static final String SEND_INVITATION = ",\"sendInvitation\":true}";

    private EmployeeInvitationApi() {
    }

    public static MvcResult invite(ApiClient client, UUID employeeId) throws Exception {
        return client.post(INVITATION_PATH.formatted(employeeId), "{}");
    }

    public static MvcResult revoke(ApiClient client, UUID employeeId) throws Exception {
        return client.delete(INVITATION_PATH.formatted(employeeId));
    }

    public static UUID createInviting(ApiClient client, EmployeeApi.NewEmployeeJson employee) throws Exception {
        var json = employee.toJson().strip();
        var inviting = json.substring(0, json.length() - 1) + SEND_INVITATION;
        return UUID.fromString(Json.read(client.post("/api/v1/employees", inviting), "$.id"));
    }

    public static MvcResult accept(ApiClient client, String token) throws Exception {
        return client.post("/api/v1/public/invitations/" + token + "/accept", ManagerInvitations.ACCEPT_WITH_PASSWORD);
    }

    public static String appAccess(ApiClient client, UUID employeeId) throws Exception {
        return Json.read(client.get("/api/v1/employees/" + employeeId), "$.appAccess");
    }
}
