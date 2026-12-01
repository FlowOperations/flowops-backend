package br.com.flowopsbackend.controller;

import br.com.flowopsbackend.dto.request.CadastroUsuarioRequest;
import br.com.flowopsbackend.dto.request.LoginRequest;
import br.com.flowopsbackend.dto.response.AuthResponse;
import br.com.flowopsbackend.dto.response.UsuarioResponse;
import br.com.flowopsbackend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "01 · Autenticação", description = "Cadastro público e autenticação por CPF e senha.")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Criar uma conta",
            description = "Cria uma conta sem vínculo empresarial. O acesso às empresas depende da aprovação de um vínculo.")
    @SecurityRequirements
    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse cadastrar(@Valid @RequestBody CadastroUsuarioRequest request) {
        return authService.cadastrar(request);
    }

    @Operation(summary = "Entrar e obter o token JWT",
            description = "Informe CPF com 11 dígitos e senha. Use o token retornado no botão Authorize. Muitas tentativas inválidas retornam HTTP 429.")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "Login realizado; retorna o token JWT e o perfil do usuário",
            content = @Content(schema = @Schema(implementation = AuthResponse.class)))
    @ApiResponse(responseCode = "429", description = "Limite de tentativas de login excedido")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.autenticar(request);
    }
}
