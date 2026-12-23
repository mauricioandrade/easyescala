package br.com.easyescala.company.web.v1;

import br.com.easyescala.company.data.EstablishmentData;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

record EstablishmentRequestV1(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Pattern(regexp = "^\\s*[A-Za-z]{2}\\s*$", message = "Informe a UF com 2 letras.") String state,
        @NotBlank @Size(max = 120) String city) {

    EstablishmentData toData() {
        return new EstablishmentData(name, state, city);
    }
}
