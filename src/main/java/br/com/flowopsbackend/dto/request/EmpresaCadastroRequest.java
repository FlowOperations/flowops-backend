package br.com.flowopsbackend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record EmpresaCadastroRequest(
        @NotBlank(message = "Informe a razão social.") @Schema(description = "Razão social da empresa.", example = "Aurora Tecnologia Ltda.") String razaoSocial,
        @NotBlank(message = "Informe o nome fantasia.") @Schema(description = "Nome exibido no sistema.", example = "Aurora Tecnologia") String nomeFantasia,
        @NotBlank(message = "Informe o CNPJ.")
        @Pattern(regexp = "\\d{14}", message = "O CNPJ deve conter exatamente 14 dígitos.")
        @Schema(description = "CNPJ com 14 dígitos, sem pontuação.", example = "55852299000102") String cnpj,
        @NotNull(message = "Informe se a empresa está ativa.") @Schema(description = "Situação inicial da empresa.", example = "true") Boolean flgAtivo,
        @NotNull(message = "Selecione o gestor inicial.") @Schema(description = "Usuário que receberá o vínculo inicial de gestor.", example = "1") Long gestorInicialId,
        @NotBlank(message = "Informe o cargo do gestor.") @Schema(description = "Cargo do gestor inicial.", example = "Gestor de projetos") String cargoGestor
) {
}
