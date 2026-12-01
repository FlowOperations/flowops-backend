package br.com.flowopsbackend.controller;

import br.com.flowopsbackend.dto.request.AnalisarVinculoRequest;
import br.com.flowopsbackend.dto.request.AtualizarVinculoRequest;
import br.com.flowopsbackend.dto.request.SolicitarVinculoRequest;
import br.com.flowopsbackend.dto.response.VinculoEmpresaResponse;
import br.com.flowopsbackend.service.VinculoEmpresaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "04 · Vínculos e acessos", description = "Solicitações de vínculo, aprovação e papéis na empresa.")
@RestController
@RequestMapping("/api/vinculos")
@RequiredArgsConstructor
public class VinculoEmpresaController {

    private final VinculoEmpresaService service;

    @Operation(summary = "Solicitar vínculo com empresa",
            description = "Registra uma solicitação de acesso para o usuário autenticado.")
    @PostMapping("/solicitacoes")
    @ResponseStatus(HttpStatus.CREATED)
    public VinculoEmpresaResponse solicitar(@Valid @RequestBody SolicitarVinculoRequest request) {
        return service.solicitar(request);
    }

    @Operation(summary = "Listar meus vínculos",
            description = "Consulta os vínculos empresariais do usuário autenticado.")
    @GetMapping("/meus")
    public List<VinculoEmpresaResponse> listarMeus() {
        return service.listarMeus();
    }

    @Operation(summary = "Listar minhas solicitações",
            description = "Consulta as solicitações de vínculo enviadas pelo usuário autenticado.")
    @GetMapping("/solicitacoes/minhas")
    public List<VinculoEmpresaResponse> listarMinhasSolicitacoes() {
        return service.listarMinhasSolicitacoes();
    }

    @Operation(summary = "Listar solicitações pendentes",
            description = "Lista solicitações de acesso à empresa. Requer gestor da empresa ou administrador FlowOps.")
    @GetMapping("/empresas/{empresaId}/pendentes")
    public List<VinculoEmpresaResponse> listarPendentes(@PathVariable Long empresaId) {
        return service.listarPendentes(empresaId);
    }

    @Operation(summary = "Listar colaboradores da empresa",
            description = "Consulta os vínculos ativos da empresa. Requer gestão da empresa.")
    @GetMapping("/empresas/{empresaId}/colaboradores")
    public List<VinculoEmpresaResponse> listarColaboradores(@PathVariable Long empresaId) {
        return service.listarColaboradores(empresaId);
    }

    @Operation(summary = "Aprovar ou rejeitar vínculo",
            description = "Registra a decisão e, na aprovação, o cargo e papel empresarial do usuário. Requer gestor da empresa ou administrador FlowOps.")
    @PatchMapping("/{id}/analise")
    public VinculoEmpresaResponse analisar(@PathVariable Long id, @Valid @RequestBody AnalisarVinculoRequest request) {
        return service.analisar(id, request);
    }

    @Operation(summary = "Atualizar cargo, papel e acesso",
            description = "Atualiza o vínculo existente e sua situação de acesso. Requer gestor da empresa ou administrador FlowOps.")
    @PatchMapping("/{id}")
    public VinculoEmpresaResponse atualizar(@PathVariable Long id, @Valid @RequestBody AtualizarVinculoRequest request) {
        return service.atualizar(id, request);
    }
}
