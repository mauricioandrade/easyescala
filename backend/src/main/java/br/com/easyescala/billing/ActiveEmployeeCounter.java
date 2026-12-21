package br.com.easyescala.billing;

import java.util.UUID;

public interface ActiveEmployeeCounter {

    long countActive(UUID companyId);
}
