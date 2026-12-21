package br.com.easyescala.shared.error;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

class GlobalExceptionHandlerTest {

    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new SampleController())
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @Test
    void shouldReturnProblemWithFieldsWhenBodyIsInvalid() throws Exception {
        mockMvc.perform(post("/sample").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\"}"))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://easyescala.com.br/problems/validation-error"))
                .andExpect(jsonPath("$.errors[0].field").value("name"));
    }

    @Test
    void shouldReturnStatusAndTypeWhenBusinessRuleFails() throws Exception {
        mockMvc.perform(get("/sample/conflict"))

                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("https://easyescala.com.br/problems/cnpj-already-registered"))
                .andExpect(jsonPath("$.detail").value("Este CNPJ já está cadastrado."));
    }

    @Test
    void shouldReturnNotFoundWhenResourceIsMissing() throws Exception {
        mockMvc.perform(get("/sample/missing"))

                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("https://easyescala.com.br/problems/not-found"));
    }

    @Test
    void shouldHideDetailsWhenErrorIsUnexpected() throws Exception {
        mockMvc.perform(get("/sample/boom"))

                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.type").value("https://easyescala.com.br/problems/internal-error"))
                .andExpect(jsonPath("$.detail").value("Ocorreu um erro inesperado. Tente novamente em instantes."));
    }

    @RestController
    static class SampleController {

        record SampleRequest(@NotBlank String name) {
        }

        @PostMapping("/sample")
        void create(@Valid @RequestBody SampleRequest request) {
        }

        @GetMapping("/sample/conflict")
        void conflict() {
            throw new BusinessException(HttpStatus.CONFLICT, "cnpj-already-registered", "Este CNPJ já está cadastrado.");
        }

        @GetMapping("/sample/missing")
        void missing() {
            throw new NotFoundException();
        }

        @GetMapping("/sample/boom")
        void boom() {
            throw new IllegalStateException("secret internal detail");
        }
    }
}
