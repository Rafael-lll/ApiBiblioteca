package com.biblioteca.api.dto;

import com.biblioteca.api.model.Usuario;

public class RespostaLoginDTO {
    private boolean autenticado;
    private String token;
    private String expiraEm;
    private Usuario usuario;

    public RespostaLoginDTO(boolean autenticado, String token, String expiraEm, Usuario usuario) {
        this.autenticado = autenticado;
        this.token = token;
        this.expiraEm = expiraEm;
        this.usuario = usuario;
    }

    public boolean isAutenticado() { return autenticado; }
    public String getToken() { return token; }
    public String getExpiraEm() { return expiraEm; }
    public Usuario getUsuario() { return usuario; }
}