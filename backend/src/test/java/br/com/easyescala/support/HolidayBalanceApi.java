package br.com.easyescala.support;

import java.util.UUID;
import org.springframework.test.web.servlet.MvcResult;

public final class HolidayBalanceApi {

    private HolidayBalanceApi() {
    }

    public static MvcResult get(ApiClient client, UUID employeeId) throws Exception {
        return client.get(path(employeeId));
    }

    public static MvcResult open(ApiClient client, UUID employeeId, int owedDays, int workedInYear) throws Exception {
        return client.put(path(employeeId) + "/opening", """
                {"asOf":"2027-01-01","owedDays":%d,"holidaysWorkedInYear":%d,"note":"planilha antiga"}
                """.formatted(owedDays, workedInYear));
    }

    private static String path(UUID employeeId) {
        return "/api/v1/employees/" + employeeId + "/holiday-balance";
    }
}
