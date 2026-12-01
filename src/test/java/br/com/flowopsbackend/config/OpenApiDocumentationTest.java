package br.com.flowopsbackend.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true",
        "flowops.api-docs.public=true"})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OpenApiDocumentationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired RequestMappingHandlerMapping mappings;

    @Test
    void documentaTodasAsRotasDeNegocioComDescricaoEGrupo() throws Exception {
        JsonNode api = specification();
        mappings.getHandlerMethods().forEach((mapping, handler) -> {
            if (!handler.getBeanType().getPackageName().equals("br.com.flowopsbackend.controller")) return;
            mapping.getPatternValues().forEach(path -> mapping.getMethodsCondition().getMethods().forEach(method -> {
                JsonNode operation = api.path("paths").path(path).path(method.name().toLowerCase());
                assertThat(operation.path("summary").asText()).as(method + " " + path).isNotBlank();
                assertThat(operation.path("description").asText()).isNotBlank();
                assertThat(operation.path("tags").size()).isEqualTo(1);
                JsonNode responses = operation.path("responses");
                assertThat(responses.has("200") || responses.has("201") || responses.has("204"))
                        .as("Resposta de sucesso de " + method + " " + path).isTrue();
            }));
        });
        assertThat(api.path("components").path("schemas").has("ApiErrorResponse")).isTrue();
        assertThat(api.path("components").path("securitySchemes").path("bearerAuth").path("scheme").asText())
                .isEqualTo("bearer");
        assertThat(api.path("security").get(0).has("bearerAuth")).isTrue();
    }

    @Test
    void loginECadastroSaoPublicosEASenhaEEscritaApenas() throws Exception {
        JsonNode api = specification();
        for (String path : new String[]{"/api/auth/login", "/api/auth/cadastro"}) {
            JsonNode security = api.path("paths").path(path).path("post").path("security");
            assertThat(security.isArray()).isTrue();
            assertThat(security.isEmpty()).isTrue();
        }
        JsonNode senha = api.path("components").path("schemas").path("LoginRequest").path("properties").path("senha");
        assertThat(senha.path("writeOnly").asBoolean()).isTrue();
        assertThat(senha.path("format").asText()).isEqualTo("password");
        assertThat(api.path("paths").path("/api/auth/login").path("post").path("responses").has("429")).isTrue();
    }

    @Test
    void interfaceLocalAbreMasAsRotasDeNegocioContinuamExigindoToken() throws Exception {
        mvc.perform(get("/swagger-ui.html")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs.yaml")).andExpect(status().isOk());
        mvc.perform(get("/api/usuarios/me")).andExpect(status().isUnauthorized());
    }

    private JsonNode specification() throws Exception {
        return mapper.readTree(mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
    }
}
