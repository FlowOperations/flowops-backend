package br.com.flowopsbackend.controller;

import br.com.flowopsbackend.dto.request.EmpresaCadastroRequest;
import br.com.flowopsbackend.dto.request.EmpresaRequest;
import br.com.flowopsbackend.dto.response.EmpresaResponse;
import br.com.flowopsbackend.service.EmpresaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "03 · Empresas", description = "Empresas, dados cadastrais e gestor inicial.")
@RestController
@RequestMapping("/api/empresas")
@RequiredArgsConstructor
public class EmpresaController {

    private final EmpresaService empresaService;

    @Operation(summary = "Cadastrar empresa e gestor inicial",
            description = "Cria a empresa e concede o vínculo inicial ao gestor informado. Requer administrador FlowOps.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmpresaResponse criar(@Valid @RequestBody EmpresaCadastroRequest request) {
        return empresaService.criar(request);
    }

    @Operation(summary = "Listar empresas visíveis",
            description = "Retorna o catálogo de empresas ativas disponível aos usuários autenticados.")
    @GetMapping
    public List<EmpresaResponse> listar() {
        return empresaService.listar();
    }

    @Operation(summary = "Consultar uma empresa",
            description = "Consulta os dados cadastrais da empresa informada. Exige autenticação.")
    @GetMapping("/{id}")
    public EmpresaResponse buscarPorId(@PathVariable Long id) {
        return empresaService.buscarPorId(id);
    }

    @Operation(summary = "Atualizar dados da empresa",
            description = "Altera razão social, nome fantasia, CNPJ e situação da empresa. Requer administrador FlowOps.")
    @PutMapping("/{id}")
    public EmpresaResponse atualizar(@PathVariable Long id, @Valid @RequestBody EmpresaRequest request) {
        return empresaService.atualizar(id, request);
    }

    @Operation(summary = "Desativar empresa",
            description = "Desativa a empresa, preservando seus dados e histórico. Requer administrador FlowOps.")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        empresaService.excluir(id);
    }
}
