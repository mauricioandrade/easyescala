package br.com.easyescala;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTest {

    @Test
    void shouldRespectModuleBoundaries() {
        var modules = ApplicationModules.of(EasyEscalaApplication.class);

        modules.verify();
    }
}
