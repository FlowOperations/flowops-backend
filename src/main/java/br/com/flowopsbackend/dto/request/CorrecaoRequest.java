package br.com.flowopsbackend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CorrecaoRequest(@NotBlank @Size(max = 2000) @Schema(description = "Explique o ajuste necessário para uma nova revisão.", example = "Validar os campos obrigatórios e ajustar a mensagem de confirmação.") String motivo) {
}
