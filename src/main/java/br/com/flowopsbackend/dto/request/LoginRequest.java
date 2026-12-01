package br.com.flowopsbackend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LoginRequest(
        @NotBlank @Pattern(regexp = "\\d{11}") @Schema(description = "CPF com 11 dígitos, sem pontuação.", example = "11144477735") String cpf,
        @NotBlank @Schema(description = "Senha cadastrada. Exemplo fictício para desenvolvimento.", example = "DemoFlowOps123!", format = "password", accessMode = Schema.AccessMode.WRITE_ONLY) String senha
) {
}
