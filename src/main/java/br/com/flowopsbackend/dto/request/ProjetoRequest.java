package br.com.flowopsbackend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ProjetoRequest(
        @NotNull @Schema(description = "Empresa responsável pelo projeto.", example = "1") Long empresaId,
        @NotNull @Schema(description = "Usuário responsável pela gestão.", example = "2") Long gestorResponsavelId,
        @NotBlank @Size(max = 255) @Schema(description = "Nome do projeto.", example = "Portal do Cliente") String nome,
        @NotBlank @Size(max = 2000) @Schema(description = "Objetivo e escopo do projeto.", example = "Organizar entregas e acompanhar a evolução do portal.") String descricao,
        @NotNull @Schema(description = "Início previsto em formato ISO.", example = "2027-01-01") LocalDate dataInicioPrevista,
        @NotNull @Schema(description = "Conclusão prevista em formato ISO.", example = "2027-06-30") LocalDate dataFimPrevista
) {
}
