package com.biblioteca.api.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.biblioteca.api.bll.IReservaService;
import com.biblioteca.api.bll.ITokenService;
import com.biblioteca.api.dto.ReservaDTO;
import com.biblioteca.api.model.Reserva;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    @Autowired
    private IReservaService reservaService;

    @Autowired
    private ITokenService tokenService;

    @PostMapping
    public ResponseEntity<?> solicitarReserva(
            @RequestHeader(value = "X-Token", required = false) String token,
            @RequestBody ReservaDTO dto) {
        if (tokenService.validarToken(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token ausente, inválido ou expirado."));
        }
        try {
            Reserva reserva = reservaService.solicitarReserva(dto.getUsuarioId(), dto.getLivroId());
            return ResponseEntity.status(HttpStatus.CREATED).body(reserva);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("erro", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    @GetMapping("/livro/{livroId}")
    public ResponseEntity<?> listarFilaDoLivro(
            @RequestHeader(value = "X-Token", required = false) String token,
            @PathVariable Long livroId) {
        if (tokenService.validarToken(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token ausente, inválido ou expirado."));
        }
        return ResponseEntity.ok(reservaService.listarFilaDoLivro(livroId));
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<?> listarPorUsuario(
            @RequestHeader(value = "X-Token", required = false) String token,
            @PathVariable Long usuarioId) {
        if (tokenService.validarToken(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token ausente, inválido ou expirado."));
        }
        return ResponseEntity.ok(reservaService.listarPorUsuario(usuarioId));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelar(
            @RequestHeader(value = "X-Token", required = false) String token,
            @PathVariable Long id) {
        if (tokenService.validarToken(token) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token ausente, inválido ou expirado."));
        }
        try {
            return ResponseEntity.ok(reservaService.cancelarReserva(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("erro", e.getMessage()));
        }
    }
}