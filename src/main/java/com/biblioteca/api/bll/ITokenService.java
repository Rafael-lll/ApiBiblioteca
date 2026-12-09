package com.biblioteca.api.bll;

import com.biblioteca.api.model.Usuario;

public interface ITokenService {
    String gerarToken(Usuario usuario);
    Usuario validarToken(String token);
    void revogarToken(String token);
}
