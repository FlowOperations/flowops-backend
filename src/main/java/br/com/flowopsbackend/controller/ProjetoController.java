package br.com.flowopsbackend.controller;

import br.com.flowopsbackend.dto.request.ProjetoMembroRequest;
import br.com.flowopsbackend.dto.request.ProjetoRequest;
import br.com.flowopsbackend.dto.request.ProjetoStatusRequest;
import br.com.flowopsbackend.dto.response.ProjetoMembroResponse;
import br.com.flowopsbackend.dto.response.ProjetoResponse;
import br.com.flowopsbackend.service.ProjetoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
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

@Tag(name = "05 · Projetos", description = "Projetos, responsáveis, membros e progresso das entregas.")
@RestController
@RequestMapping("/api/projetos")
@RequiredArgsConstructor
public class ProjetoController {

    private final ProjetoService service;

    @Operation(summary = "Criar projeto",
            description = "Define empresa, gestor responsável, descrição e datas previstas. Requer gestão da empresa.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjetoResponse criar(@Valid @RequestBody ProjetoRequest request) {
        return service.criar(request);
    }

    @Operation(summary = "Listar projetos da empresa",
            description = "Informe empresaId. Retorna somente projetos aos quais o usuário tem acesso.")
    @GetMapping
    public List<ProjetoResponse> listar(@RequestParam Long empresaId) {
        return service.listar(empresaId);
    }

    @Operation(summary = "Consultar projeto e progresso",
            description = "Consulta dados do projeto e percentual de tarefas aprovadas.")
    @GetMapping("/{id}")
    public ProjetoResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @Operation(summary = "Atualizar projeto",
            description = "Atualiza gestor, nome, descrição e datas. Requer gestão do projeto.")
    @PutMapping("/{id}")
    public ProjetoResponse atualizar(@PathVariable Long id, @Valid @RequestBody ProjetoRequest request) {
        return service.atualizar(id, request);
    }

    @Operation(summary = "Alterar status do projeto",
            description = "Atualiza a etapa do projeto conforme as regras de transição. Requer gestão do projeto.")
    @PatchMapping("/{id}/status")
    public ProjetoResponse alterarStatus(@PathVariable Long id, @Valid @RequestBody ProjetoStatusRequest request) {
        return service.alterarStatus(id, request);
    }

    @Operation(summary = "Listar membros do projeto",
            description = "Consulta os usuários com acesso ao projeto.")
    @GetMapping("/{id}/membros")
    public List<ProjetoMembroResponse> listarMembros(@PathVariable Long id) {
        return service.listarMembros(id);
    }

    @Operation(summary = "Conceder acesso ao projeto",
            description = "Adiciona um usuário com vínculo ativo na empresa. Requer gestão do projeto.")
    @PostMapping("/{id}/membros")
    @ResponseStatus(HttpStatus.CREATED)
    public ProjetoMembroResponse adicionarMembro(@PathVariable Long id,
                                                  @Valid @RequestBody ProjetoMembroRequest request) {
        return service.adicionarMembro(id, request);
    }

    @Operation(summary = "Remover acesso de um membro",
            description = "Desativa a participação no projeto, preservando o histórico. Requer gestão do projeto.")
    @DeleteMapping("/{id}/membros/{usuarioId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerMembro(@PathVariable Long id, @PathVariable Long usuarioId) {
        service.removerMembro(id, usuarioId);
    }
}
