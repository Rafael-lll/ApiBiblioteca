package com.biblioteca.api.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.biblioteca.api.bll.IEmprestimoService;
import com.biblioteca.api.bll.ITokenService;
import com.biblioteca.api.dto.LocacaoDTO;
import com.biblioteca.api.model.Emprestimo;
import com.biblioteca.api.model.Usuario;
import com.biblioteca.api.model.enums.Perfil;

@RestController
@RequestMapping("/api/emprestimos")
public class EmprestimoController {

    @Autowired
    private IEmprestimoService emprestimoService;

    @Autowired
    private ITokenService tokenService;

    @PostMapping
    public ResponseEntity<?> solicitarLocacao(
            @RequestHeader(value = "X-Token", required = false) String token,
            @RequestBody LocacaoDTO dto) {
        if (tokenService.validarToken(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token ausente, inválido ou expirado."));
        }
        try {
            Emprestimo emp = emprestimoService.solicitarLocacao(
                    dto.getUsuarioId(), dto.getLivroId(), dto.getTipoRetirada());
            return ResponseEntity.status(HttpStatus.CREATED).body(emp);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("erro", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> listarTodos(
            @RequestHeader(value = "X-Token", required = false) String token) {
        if (tokenService.validarToken(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token ausente, inválido ou expirado."));
        }
        return ResponseEntity.ok(emprestimoService.listarTodos());
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<?> listarPorUsuario(
            @RequestHeader(value = "X-Token", required = false) String token,
            @PathVariable Long usuarioId) {
        if (tokenService.validarToken(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token ausente, inválido ou expirado."));
        }
        return ResponseEntity.ok(emprestimoService.listarPorUsuario(usuarioId));
    }

    @PatchMapping("/{id}/renovar")
    public ResponseEntity<?> renovar(
            @RequestHeader(value = "X-Token", required = false) String token,
            @PathVariable Long id) {
        if (tokenService.validarToken(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token ausente, inválido ou expirado."));
        }
        try {
            return ResponseEntity.ok(emprestimoService.renovarEmprestimo(id));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("erro", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/devolver")
    public ResponseEntity<?> devolver(
            @RequestHeader(value = "X-Token", required = false) String token,
            @PathVariable Long id) {
        Usuario logado = tokenService.validarToken(token);
        if (logado == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token ausente, inválido ou expirado."));
        }
        if (logado.getPerfil() != Perfil.OPERADOR && logado.getPerfil() != Perfil.ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("erro", "Apenas OPERADOR ou ADMIN pode registrar devoluções."));
        }
        try {
            return ResponseEntity.ok(emprestimoService.registrarDevolucao(id));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("erro", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));
        }
    }
}
