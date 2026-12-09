package com.biblioteca.api.controllers;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.biblioteca.api.bll.ITokenService;
import com.biblioteca.api.bll.IUsuarioService;
import com.biblioteca.api.dto.LoginDTO;
import com.biblioteca.api.dto.RespostaLoginDTO;
import com.biblioteca.api.model.Usuario;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private IUsuarioService usuarioService;

    @Autowired
    private ITokenService tokenService;

    @PostMapping("/register")
    public ResponseEntity<?> registrar(@RequestBody Usuario usuario) {
        try {
            Usuario criado = usuarioService.cadastrar(usuario);
            return ResponseEntity.status(HttpStatus.CREATED).body(criado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO dto) {
        try {
            Usuario usuario = usuarioService.login(dto.getEmail(), dto.getSenha());
            String token = tokenService.gerarToken(usuario);
            String expiraEm = LocalDateTime.now().plusHours(2)
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

            return ResponseEntity.ok(new RespostaLoginDTO(true, token, expiraEm, usuario));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader(value = "X-Token", required = false) String token) {
        tokenService.revogarToken(token);
        return ResponseEntity.ok(Map.of("mensagem", "Logout realizado com sucesso."));
    }
}