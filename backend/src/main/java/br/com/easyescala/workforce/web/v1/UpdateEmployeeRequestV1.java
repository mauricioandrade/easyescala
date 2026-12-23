package br.com.easyescala.workforce.web.v1;

import br.com.easyescala.shared.cpf.CpfValidator;
import br.com.easyescala.shared.cpf.ValidCpf;
import br.com.easyescala.workforce.data.EmployeeData;
import br.com.easyescala.workforce.service.EmployeeChange;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateEmployeeRequestV1(@NotBlank @Size(max = 150) String name, @NotBlank @ValidCpf String cpf,
        @Email @Size(max = 254) String email, @NotBlank @Size(max = 100) String jobTitle,
        @NotNull LocalDate admissionDate,
        @NotNull @DecimalMin(value = "0", inclusive = false) @DecimalMax("168") BigDecimal weeklyContractHours,
        boolean unhealthy, boolean hypersufficient) {

    EmployeeChange toChange(long expectedVersion) {
        var data = new EmployeeData(name, CpfValidator.normalize(cpf), ContractHours.blankToNull(email), jobTitle,
                ContractHours.toMinutes(weeklyContractHours), unhealthy, hypersufficient);
        return new EmployeeChange(data, admissionDate, expectedVersion);
    }
}
