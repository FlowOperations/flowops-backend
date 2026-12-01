package br.com.flowopsbackend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record EmpresaRequest(
        @NotBlank @Schema(description = "Razão social da empresa.", example = "Aurora Tecnologia Ltda.") String razaoSocial,
        @NotBlank @Schema(description = "Nome exibido no sistema.", example = "Aurora Tecnologia") String nomeFantasia,
        @NotBlank @Pattern(regexp = "\\d{14}") @Schema(description = "CNPJ com 14 dígitos.", example = "55852299000102") String cnpj,
        @NotNull @Schema(description = "Situação da empresa.", example = "true") Boolean flgAtivo
) {
}
