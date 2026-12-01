package br.com.flowopsbackend.dto.request;

import br.com.flowopsbackend.model.enums.PrioridadeTarefa;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.FutureOrPresent;

import java.time.LocalDateTime;

public record TarefaRequest(
        @NotNull @Schema(description = "Projeto da atividade.", example = "1") Long projetoId,
        @NotBlank @Size(max = 255) @Schema(description = "Título da atividade.", example = "Validar formulário de contato") String titulo,
        @NotBlank @Size(max = 3000) @Schema(description = "Critérios da entrega.", example = "Conferir campos obrigatórios e mensagem de confirmação.") String descricao,
        @NotNull @Schema(description = "Prioridade da atividade.", example = "ALTA") PrioridadeTarefa prioridade,
        @NotNull @FutureOrPresent(message = "O prazo deve ser uma data e hora futura.") @Schema(description = "Data e hora futuras em formato ISO, sem fuso.", example = "2027-06-30T18:00:00") LocalDateTime prazo,
        @Schema(description = "Usuário responsável. Opcional na criação.", example = "4") Long responsavelId
) {
}
