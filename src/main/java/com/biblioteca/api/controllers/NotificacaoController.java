package com.biblioteca.api.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.biblioteca.api.bll.INotificacaoService;
import com.biblioteca.api.bll.ITokenService;

@RestController
@RequestMapping("/api/notificacoes")
public class NotificacaoController {

    @Autowired
    private INotificacaoService notificacaoService;

    @Autowired
    private ITokenService tokenService;

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<?> listarPorUsuario(
            @RequestHeader(value = "X-Token", required = false) String token,
            @PathVariable Long usuarioId) {
        if (tokenService.validarToken(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token ausente, inválido ou expirado."));
        }
        return ResponseEntity.ok(notificacaoService.listarPorUsuario(usuarioId));
    }

    @PatchMapping("/{id}/lida")
    public ResponseEntity<?> marcarComoLida(
            @RequestHeader(value = "X-Token", required = false) String token,
            @PathVariable Long id) {
        if (tokenService.validarToken(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token ausente, inválido ou expirado."));
        }
        try {
            return ResponseEntity.ok(notificacaoService.marcarComoLida(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));
        }
    }
}