package br.com.easyescala.workforce.web.v1;

import br.com.easyescala.workforce.data.Employee;

final class AppAccess {

    private static final String NONE = "NONE";
    private static final String ACTIVE = "ACTIVE";

    private AppAccess() {
    }

    static String of(Employee employee) {
        return employee.getUserId() == null ? NONE : ACTIVE;
    }
}
