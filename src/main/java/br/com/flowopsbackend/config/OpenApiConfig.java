package br.com.flowopsbackend.config;

import br.com.flowopsbackend.dto.response.ApiErrorResponse;
import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    private static final String BEARER_AUTH = "bearerAuth";

    @Bean
    OpenAPI flowOpsOpenApi() {
        Components components = new Components().addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                .name(BEARER_AUTH)
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Cole somente o token retornado pelo login, sem o prefixo Bearer."));
        return new OpenAPI()
                .info(new Info().title("FlowOps API").version("1.0.0")
                        .description("""
                                Empresas, pessoas, projetos, tarefas e auditorias em um fluxo integrado.

                                **Como testar:** execute `POST /api/auth/login` com CPF e senha; copie o `token`
                                da resposta e informe-o em **Authorize**. Cadastro e login são públicos;
                                as demais operações exigem JWT e respeitam as permissões do usuário.

                                **Perfis:** Administrador FlowOps, Gestor de projetos, Coordenador e Colaborador.
                                A revisão de uma entrega deve ser feita por outra pessoa autorizada.
                                Erros de validação identificam os campos em `campos`.
                                """))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH))
                .components(components);
    }

    @Bean
    OpenApiCustomizer flowOpsApiResponses() {
        return api -> {
            var errorSchema = ModelConverters.getInstance(true)
                    .resolveAsResolvedSchema(new AnnotatedType(ApiErrorResponse.class).resolveAsRef(true));
            errorSchema.referencedSchemas.forEach(api.getComponents()::addSchemas);
            api.getPaths().values().forEach(path -> path.readOperationsMap().forEach((method, operation) -> {
                boolean publicEndpoint = operation.getTags() != null
                        && operation.getTags().contains("01 · Autenticação");
                if (publicEndpoint) {
                    operation.setSecurity(List.of());
                }
                var responses = operation.getResponses();
                responses.putIfAbsent("400", errorResponse("Requisição inválida; consulte campos para corrigir a validação"));
                if (!publicEndpoint || "login".equals(operation.getOperationId())) {
                    responses.putIfAbsent("401", errorResponse("Credenciais inválidas ou token ausente, inválido ou expirado"));
                }
                if (!publicEndpoint) {
                    responses.putIfAbsent("403", errorResponse("Usuário sem permissão para a operação"));
                }
                if (method == io.swagger.v3.oas.models.PathItem.HttpMethod.POST
                        || method == io.swagger.v3.oas.models.PathItem.HttpMethod.PUT
                        || method == io.swagger.v3.oas.models.PathItem.HttpMethod.PATCH) {
                    if (!"login".equals(operation.getOperationId())) {
                        responses.putIfAbsent("409", errorResponse("Conflito de dados ou transição de status inválida"));
                    }
                }
                responses.putIfAbsent("500", errorResponse("Erro interno inesperado"));
            }));
        };
    }

    private ApiResponse errorResponse(String description) {
        return new ApiResponse().description(description)
                .content(new Content().addMediaType("application/json", new MediaType()
                        .schema(new Schema<>().$ref("#/components/schemas/ApiErrorResponse"))));
    }
}
