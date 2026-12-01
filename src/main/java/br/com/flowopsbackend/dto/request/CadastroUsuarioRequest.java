package br.com.flowopsbackend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;

import java.time.LocalDate;

public record CadastroUsuarioRequest(
        @NotBlank @Schema(description = "Nome completo da pessoa.", example = "Ana Souza") String nomeCompleto,
        @NotBlank @Pattern(regexp = "\\d{11}", message = "O CPF deve conter 11 dígitos.")
        @CPF(message = "Informe um CPF válido.") @Schema(description = "CPF válido, com 11 dígitos.", example = "12345678909") String cpf,
        @NotBlank @Email @Schema(description = "E-mail de contato.", example = "ana@demo.flowops.local") String email,
        @NotBlank @Size(min = 8, max = 72) @Schema(description = "Senha de 8 a 72 caracteres.", example = "DemoFlowOps123!", format = "password", accessMode = Schema.AccessMode.WRITE_ONLY) String senha,
        @NotNull @Past @Schema(description = "Data de nascimento no formato ISO.", example = "1995-01-15") LocalDate dataNascimento
) {
}
