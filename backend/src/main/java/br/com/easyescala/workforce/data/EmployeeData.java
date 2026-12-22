package br.com.easyescala.workforce.data;

public record EmployeeData(String name, String cpf, String email, String jobTitle, int weeklyContractMinutes,
        boolean unhealthy, boolean hypersufficient) {
}
