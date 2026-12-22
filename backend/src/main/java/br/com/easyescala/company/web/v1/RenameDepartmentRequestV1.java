package br.com.easyescala.company.web.v1;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record RenameDepartmentRequestV1(@NotBlank @Size(max = 120) String name) {
}
