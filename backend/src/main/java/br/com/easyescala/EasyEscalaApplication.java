package br.com.easyescala;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EasyEscalaApplication {

    public static void main(String[] args) {
        SpringApplication.run(EasyEscalaApplication.class, args);
    }
}
