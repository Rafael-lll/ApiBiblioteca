package com.biblioteca.api.controllers;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.biblioteca.api.bll.IRelatorioService;
import com.biblioteca.api.bll.ITokenService;
import com.biblioteca.api.model.Usuario;
import com.biblioteca.api.model.enums.Perfil;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    @Autowired
    private IRelatorioService relatorioService;

    @Autowired
    private ITokenService tokenService;

    private ResponseEntity<?> validarAcessoGerencial(String token) {
        Usuario logado = tokenService.validarToken(token);
        if (logado == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token ausente, inválido ou expirado."));
        }
        if (logado.getPerfil() != Perfil.ADMIN && logado.getPerfil() != Perfil.OPERADOR) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("erro", "Acesso restrito a ADMIN ou OPERADOR."));
        }
        return null;
    }

    @GetMapping("/mais-alugados")
    public ResponseEntity<?> livrosMaisAlugados(
            @RequestHeader(value = "X-Token", required = false) String token) {
        ResponseEntity<?> erro = validarAcessoGerencial(token);
        if (erro != null) return erro;
        return ResponseEntity.ok(relatorioService.livrosMaisAlugados());
    }

    @GetMapping("/usuarios-ativos")
    public ResponseEntity<?> usuariosAtivos(
            @RequestHeader(value = "X-Token", required = false) String token) {
        ResponseEntity<?> erro = validarAcessoGerencial(token);
        if (erro != null) return erro;
        return ResponseEntity.ok(relatorioService.usuariosAtivos());
    }

    @GetMapping("/inadimplentes")
    public ResponseEntity<?> inadimplentes(
            @RequestHeader(value = "X-Token", required = false) String token) {
        ResponseEntity<?> erro = validarAcessoGerencial(token);
        if (erro != null) return erro;
        return ResponseEntity.ok(relatorioService.inadimplentes());
    }

    @GetMapping("/movimentacao")
    public ResponseEntity<?> movimentacaoPorPeriodo(
            @RequestHeader(value = "X-Token", required = false) String token,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        ResponseEntity<?> erro = validarAcessoGerencial(token);
        if (erro != null) return erro;
        return ResponseEntity.ok(relatorioService.movimentacaoAcervo(inicio, fim));
    }
}