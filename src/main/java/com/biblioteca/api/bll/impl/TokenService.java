package com.biblioteca.api.bll.impl;

import com.biblioteca.api.model.Usuario;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
import com.biblioteca.api.bll.ITokenService;
import com.biblioteca.api.model.Usuario;

@Service
public class TokenService implements ITokenService {

    private static class Sessao {
        Usuario usuario;
        LocalDateTime expiraEm;

        Sessao(Usuario usuario, LocalDateTime expiraEm) {
            this.usuario = usuario;
            this.expiraEm = expiraEm;
        }
    }

    private final ConcurrentHashMap<String, Sessao> tokensAtivos = new ConcurrentHashMap<>();

    @Override
    public String gerarToken(Usuario usuario) {
        String token = UUID.randomUUID().toString();
        tokensAtivos.put(token, new Sessao(usuario, LocalDateTime.now().plusHours(2)));
        return token;
    }

    @Override
    public Usuario validarToken(String token) {
        if (token == null || token.isBlank()) return null;
        Sessao sessao = tokensAtivos.get(token);
        if (sessao == null) return null;

        if (LocalDateTime.now().isAfter(sessao.expiraEm)) {
            tokensAtivos.remove(token);
            return null;
        }
        return sessao.usuario;
    }

    @Override
    public void revogarToken(String token) {
        if (token != null) {
            tokensAtivos.remove(token);
        }
    }
}
