package br.com.flowopsbackend.dto.request;

import br.com.flowopsbackend.model.enums.PapelEmpresa;
import br.com.flowopsbackend.model.enums.PerfilSistema;
import br.com.flowopsbackend.model.enums.TipoAcessoUsuario;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class TipoAcessoUsuarioTest {
    private final ObjectMapper json = new ObjectMapper();

    @Test
    void tiposDoCadastroMapeiamAsPermissoesExistentes() throws Exception {
        assertThat(json.readValue("\"COORDENADOR\"", TipoAcessoUsuario.class).papelEmpresa()).isEqualTo(PapelEmpresa.COORDENADOR);
        assertThat(json.readValue("\"GESTOR_PROJETOS\"", TipoAcessoUsuario.class).papelEmpresa()).isEqualTo(PapelEmpresa.GESTOR);
        assertThat(json.readValue("\"COLABORADOR\"", TipoAcessoUsuario.class).papelEmpresa()).isEqualTo(PapelEmpresa.FUNCIONARIO);
        assertThat(TipoAcessoUsuario.COLABORADOR.perfilSistema()).isEqualTo(PerfilSistema.USUARIO);
    }

    @Test
    void contratosAntigosContinuamCompativeisSemCriarNovosPapeisNoBanco() throws Exception {
        assertThat(json.readValue("\"GESTOR\"", TipoAcessoUsuario.class)).isEqualTo(TipoAcessoUsuario.GESTOR_PROJETOS);
        assertThat(json.readValue("\"FUNCIONARIO\"", TipoAcessoUsuario.class)).isEqualTo(TipoAcessoUsuario.COLABORADOR);
        assertThatThrownBy(() -> json.readValue("\"SUPERVISOR\"", TipoAcessoUsuario.class))
                .isInstanceOf(com.fasterxml.jackson.databind.JsonMappingException.class);
    }
}
