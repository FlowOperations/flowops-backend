package br.com.flowopsbackend.model.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum TipoAcessoUsuario {
    ADMIN_FLOWOPS,
    GESTOR_PROJETOS,
    COORDENADOR,
    COLABORADOR;

    @JsonCreator
    public static TipoAcessoUsuario fromValue(String value) {
        return switch (value) {
            case "GESTOR" -> GESTOR_PROJETOS;
            case "FUNCIONARIO" -> COLABORADOR;
            default -> valueOf(value);
        };
    }

    public PerfilSistema perfilSistema() {
        return this == ADMIN_FLOWOPS ? PerfilSistema.ADMIN_FLOWOPS : PerfilSistema.USUARIO;
    }

    public PapelEmpresa papelEmpresa() {
        return switch (this) {
            case ADMIN_FLOWOPS -> null;
            case GESTOR_PROJETOS -> PapelEmpresa.GESTOR;
            case COORDENADOR -> PapelEmpresa.COORDENADOR;
            case COLABORADOR -> PapelEmpresa.FUNCIONARIO;
        };
    }
}
