package br.com.flowopsbackend.controller;

import br.com.flowopsbackend.dto.request.AtualizarUsuarioRequest;
import br.com.flowopsbackend.dto.request.CadastroUsuarioAdminRequest;
import br.com.flowopsbackend.dto.response.UsuarioAdministracaoResponse;
import br.com.flowopsbackend.dto.response.UsuarioResponse;
import br.com.flowopsbackend.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;

import java.util.List;

@Tag(name = "02 · Usuários", description = "Perfil atual e administração de pessoas e acessos.")
@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService service;

    @Operation(summary = "Listar usuários ativos",
            description = "Lista usuários ativos disponíveis para a operação. Requer administrador FlowOps.")
    @GetMapping
    public List<UsuarioResponse> listarAtivos() {
        return service.listarAtivos();
    }

    @Operation(summary = "Consultar meu perfil",
            description = "Retorna os dados do usuário identificado pelo token JWT.")
    @GetMapping("/me")
    public UsuarioResponse buscarAtual() {
        return service.buscarAtual();
    }

    @Operation(summary = "Atualizar meu perfil",
            description = "Atualiza nome, e-mail e data de nascimento do usuário autenticado.")
    @PutMapping("/me")
    public UsuarioResponse atualizarAtual(@Valid @RequestBody AtualizarUsuarioRequest request) {
        return service.atualizarAtual(request);
    }

    @Operation(summary = "Listar usuários e acessos",
            description = "Lista pessoas com seus vínculos empresariais e permissões. Requer administrador FlowOps.")
    @GetMapping("/administracao")
    public List<UsuarioAdministracaoResponse> listarAdministracao() {
        return service.listarAdministracao();
    }

    @Operation(summary = "Cadastrar usuário e definir acesso",
            description = "Cria uma pessoa, seu vínculo e os projetos permitidos. Perfis usuais: COORDENADOR, GESTOR_PROJETOS e COLABORADOR. Requer administrador FlowOps.")
    @PostMapping("/administracao")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioAdministracaoResponse cadastrarAdministrativamente(
            @Valid @RequestBody CadastroUsuarioAdminRequest request) {
        return service.cadastrarAdministrativamente(request);
    }
}
