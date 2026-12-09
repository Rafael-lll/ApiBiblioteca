package com.biblioteca.api.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.biblioteca.api.bll.IEmprestimoService;
import com.biblioteca.api.bll.ITokenService;
import com.biblioteca.api.bll.IUsuarioService;
import com.biblioteca.api.model.Usuario;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    @Autowired
    private IUsuarioService usuarioService;

    @Autowired
    private IEmprestimoService emprestimoService;

    @Autowired
    private ITokenService tokenService;

    @GetMapping
    public ResponseEntity<?> listarTodos(
            @RequestHeader(value = "X-Token", required = false) String token) {
        if (tokenService.validarToken(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token ausente, inválido ou expirado."));
        }
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(
            @RequestHeader(value = "X-Token", required = false) String token,
            @PathVariable Long id) {
        if (tokenService.validarToken(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token ausente, inválido ou expirado."));
        }
        try {
            return ResponseEntity.ok(usuarioService.buscarPorId(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarPerfil(
            @RequestHeader(value = "X-Token", required = false) String token,
            @PathVariable Long id,
            @RequestBody Usuario dados) {
        if (tokenService.validarToken(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token ausente, inválido ou expirado."));
        }
        try {
            return ResponseEntity.ok(usuarioService.atualizarPerfil(id, dados));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    @GetMapping("/{id}/historico")
    public ResponseEntity<?> consultarHistorico(
            @RequestHeader(value = "X-Token", required = false) String token,
            @PathVariable Long id) {
        if (tokenService.validarToken(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token ausente, inválido ou expirado."));
        }
        return ResponseEntity.ok(emprestimoService.listarPorUsuario(id));
    }
}
