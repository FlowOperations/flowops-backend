package br.com.flowopsbackend.dto.request;

import br.com.flowopsbackend.model.enums.TipoAcessoUsuario;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;

import java.time.LocalDate;
import java.util.Set;

public record CadastroUsuarioAdminRequest(
        @NotBlank(message = "Informe o nome completo.") @Schema(description = "Nome completo da pessoa.", example = "Lucas Almeida") String nomeCompleto,
        @NotBlank(message = "Informe o CPF.")
        @Pattern(regexp = "\\d{11}", message = "O CPF deve conter exatamente 11 dígitos.")
        @CPF(message = "Informe um CPF válido.")
        @Schema(description = "CPF válido, com 11 dígitos.", example = "16899535009") String cpf,
        @NotBlank(message = "Informe o e-mail.")
        @Email(message = "Informe um e-mail válido.")
        @Schema(description = "E-mail de contato.", example = "lucas@demo.flowops.local") String email,
        @NotBlank(message = "Informe a senha inicial.")
        @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres.")
        @Schema(description = "Senha inicial de 8 a 72 caracteres.", example = "DemoFlowOps123!", format = "password", accessMode = Schema.AccessMode.WRITE_ONLY) String senha,
        @NotNull(message = "Informe a data de nascimento.")
        @Past(message = "A data de nascimento deve estar no passado.")
        @Schema(description = "Data de nascimento no passado.", example = "1995-01-15") LocalDate dataNascimento,
        @NotNull(message = "Selecione o tipo de acesso.") @Schema(description = "Perfis usuais: COORDENADOR, GESTOR_PROJETOS e COLABORADOR. ADMIN_FLOWOPS é reservado à compatibilidade administrativa.", example = "COORDENADOR") TipoAcessoUsuario tipoAcesso,
        @Schema(description = "Empresa do vínculo inicial.", example = "1") Long empresaId,
        @Schema(description = "Cargo na empresa.", example = "Coordenador de qualidade") String cargo,
        @Schema(description = "Projetos permitidos ao usuário.", example = "[1]") Set<Long> projetoIds
) {
    public CadastroUsuarioAdminRequest {
        projetoIds = projetoIds == null ? Set.of() : Set.copyOf(projetoIds);
    }
}
