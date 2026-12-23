package br.com.easyescala.company;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.IntegrationTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class CompanyDirectoryIT extends IntegrationTest {

    @Autowired
    private CompanyDirectory companyDirectory;

    @Test
    void shouldReturnEmptyNameWhenCompanyDoesNotExist() {
        var directory = TenantContext.runAsSystem(() -> companyDirectory.findName(UUID.randomUUID()));

        assertThat(directory).isEmpty();
    }
}
