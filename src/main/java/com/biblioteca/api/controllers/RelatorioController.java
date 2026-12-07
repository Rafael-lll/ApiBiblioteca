package com.biblioteca.api.controllers;

import java.time.LocalDate;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.biblioteca.api.bll.IRelatorioService;
import com.biblioteca.api.bll.IUsuarioService;
import com.biblioteca.api.model.Usuario;
import com.biblioteca.api.model.enums.Perfil;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    @Autowired
    private IRelatorioService relatorioService;

    @Autowired
    private IUsuarioService usuarioService;

    private boolean isAdmin(Long usuarioId) {
        if (usuarioId == null) return false;
        try {
            Usuario u = usuarioService.buscarPorId(usuarioId);
            return u.getPerfil() == Perfil.ADMIN;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @GetMapping("/mais-alugados")
    public ResponseEntity<?> livrosMaisAlugados(
            @RequestHeader(value = "X-Usuario-Id", required = false) Long usuarioId) {
        if (!isAdmin(usuarioId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("erro", "Apenas ADMIN pode acessar relatórios."));
        }
        return ResponseEntity.ok(relatorioService.livrosMaisAlugados());
    }

    @GetMapping("/usuarios-ativos")
    public ResponseEntity<?> usuariosAtivos(
            @RequestHeader(value = "X-Usuario-Id", required = false) Long usuarioId) {
        if (!isAdmin(usuarioId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("erro", "Apenas ADMIN pode acessar relatórios."));
        }
        return ResponseEntity.ok(relatorioService.usuariosAtivos());
    }

    @GetMapping("/inadimplentes")
    public ResponseEntity<?> inadimplentes(
            @RequestHeader(value = "X-Usuario-Id", required = false) Long usuarioId) {
        if (!isAdmin(usuarioId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("erro", "Apenas ADMIN pode acessar relatórios."));
        }
        return ResponseEntity.ok(relatorioService.inadimplentes());
    }

    @GetMapping("/movimentacao")
    public ResponseEntity<?> movimentacao(
            @RequestHeader(value = "X-Usuario-Id", required = false) Long usuarioId,
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fim) {
        if (!isAdmin(usuarioId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("erro", "Apenas ADMIN pode acessar relatórios."));
        }
        return ResponseEntity.ok(relatorioService.movimentacaoAcervo(inicio, fim));
    }
}