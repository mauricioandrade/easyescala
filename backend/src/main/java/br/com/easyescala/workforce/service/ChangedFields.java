package br.com.easyescala.workforce.service;

import br.com.easyescala.workforce.data.EmployeeData;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

final class ChangedFields {

    private ChangedFields() {
    }

    static List<String> between(EmployeeData before, EmployeeData after) {
        var fields = new ArrayList<String>();
        addIf(fields, "name", !before.name().equals(after.name().strip()));
        addIf(fields, "cpf", !before.cpf().equals(after.cpf()));
        addIf(fields, "email", !Objects.equals(before.email(), after.email()));
        addIf(fields, "jobTitle", !before.jobTitle().equals(after.jobTitle().strip()));
        addIf(fields, "weeklyContractHours", before.weeklyContractMinutes() != after.weeklyContractMinutes());
        addIf(fields, "unhealthy", before.unhealthy() != after.unhealthy());
        addIf(fields, "hypersufficient", before.hypersufficient() != after.hypersufficient());
        return fields;
    }

    private static void addIf(List<String> fields, String field, boolean changed) {
        if (changed) {
            fields.add(field);
        }
    }
}
