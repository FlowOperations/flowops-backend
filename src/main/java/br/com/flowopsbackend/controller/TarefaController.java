package br.com.flowopsbackend.controller;

import br.com.flowopsbackend.dto.request.AtribuirResponsavelRequest;
import br.com.flowopsbackend.dto.request.TarefaRequest;
import br.com.flowopsbackend.dto.response.TarefaResponse;
import br.com.flowopsbackend.service.TarefaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "06 · Tarefas", description = "Atividades do quadro: planejamento, execução e envio para revisão.")
@RestController
@RequestMapping("/api/tarefas")
@RequiredArgsConstructor
public class TarefaController {

    private final TarefaService service;

    @Operation(summary = "Criar tarefa",
            description = "Define projeto, prioridade, prazo e responsável opcional. Requer gestão do projeto.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TarefaResponse criar(@Valid @RequestBody TarefaRequest request) {
        return service.criar(request);
    }

    @Operation(summary = "Listar tarefas do projeto",
            description = "Informe projetoId. Retorna as atividades para composição do quadro Kanban.")
    @GetMapping
    public List<TarefaResponse> listar(@RequestParam Long projetoId) {
        return service.listar(projetoId);
    }

    @Operation(summary = "Consultar uma tarefa",
            description = "Retorna os detalhes da atividade, responsável e status atual.")
    @GetMapping("/{id}")
    public TarefaResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @Operation(summary = "Atualizar tarefa",
            description = "Atualiza título, descrição, prioridade e prazo. Requer gestão do projeto.")
    @PutMapping("/{id}")
    public TarefaResponse atualizar(@PathVariable Long id, @Valid @RequestBody TarefaRequest request) {
        return service.atualizar(id, request);
    }

    @Operation(summary = "Atribuir responsável",
            description = "Atribui a atividade a um usuário autorizado no projeto. Requer gestão do projeto.")
    @PatchMapping("/{id}/responsavel")
    public TarefaResponse atribuir(@PathVariable Long id, @Valid @RequestBody AtribuirResponsavelRequest request) {
        return service.atribuir(id, request);
    }

    @Operation(summary = "Iniciar ou retomar tarefa",
            description = "Move uma tarefa pendente ou em correção para EM_ANDAMENTO. A ação pertence ao responsável pela tarefa.")
    @PatchMapping("/{id}/iniciar")
    public TarefaResponse iniciar(@PathVariable Long id) {
        return service.iniciar(id);
    }

    @Operation(summary = "Enviar tarefa para auditoria",
            description = "Move a tarefa de EM_ANDAMENTO para AGUARDANDO_AUDITORIA. A ação pertence ao responsável pela tarefa.")
    @PatchMapping("/{id}/enviar-auditoria")
    public TarefaResponse enviarParaAuditoria(@PathVariable Long id) {
        return service.enviarParaAuditoria(id);
    }
}
