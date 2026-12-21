package br.com.easyescala.shared.time;

import br.com.easyescala.shared.config.AppProperties;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ClockConfig {

    @Bean
    Clock clock(AppProperties properties) {
        return Clock.system(properties.zone());
    }
}
