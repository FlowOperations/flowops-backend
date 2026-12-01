package br.com.flowopsbackend.controller;

import br.com.flowopsbackend.dto.request.CorrecaoRequest;
import br.com.flowopsbackend.dto.response.AuditoriaResponse;
import br.com.flowopsbackend.dto.response.TarefaResponse;
import br.com.flowopsbackend.service.AuditoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "07 · Auditorias", description = "Revisão das entregas, aprovação, correção e histórico.")
@RestController
@RequestMapping("/api/auditorias")
@RequiredArgsConstructor
public class AuditoriaController {

    private final AuditoriaService service;

    @Operation(summary = "Listar entregas para minha revisão",
            description = "Lista tarefas aguardando auditoria que o usuário pode revisar. Exclui as próprias tarefas.")
    @GetMapping("/pendentes")
    public List<TarefaResponse> listarPendentes() {
        return service.listarPendentes();
    }

    @Operation(summary = "Consultar histórico de auditoria",
            description = "Lista as revisões registradas para uma tarefa acessível ao usuário.")
    @GetMapping("/tarefas/{tarefaId}")
    public List<AuditoriaResponse> listarHistorico(@PathVariable Long tarefaId) {
        return service.listarHistorico(tarefaId);
    }

    @Operation(summary = "Aprovar entrega",
            description = "Registra a aprovação e conclui a tarefa. Requer gestão do projeto e um auditor diferente do responsável.")
    @PostMapping("/tarefas/{tarefaId}/aprovar")
    public AuditoriaResponse aprovar(@PathVariable Long tarefaId) {
        return service.aprovar(tarefaId);
    }

    @Operation(summary = "Solicitar correção da entrega",
            description = "Exige um motivo e devolve a atividade para EM_CORRECAO. Requer gestão do projeto e um auditor diferente do responsável.")
    @PostMapping("/tarefas/{tarefaId}/correcao")
    public AuditoriaResponse solicitarCorrecao(@PathVariable Long tarefaId,
                                                @Valid @RequestBody CorrecaoRequest request) {
        return service.solicitarCorrecao(tarefaId, request);
    }
}
