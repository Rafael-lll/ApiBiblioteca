package com.biblioteca.api.controllers;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.biblioteca.api.bll.ILivroService;
import com.biblioteca.api.bll.ITokenService;
import com.biblioteca.api.dto.ExemplarDTO;
import com.biblioteca.api.model.Exemplar;
import com.biblioteca.api.model.Livro;
import com.biblioteca.api.model.Usuario;
import com.biblioteca.api.model.enums.Perfil;

@RestController
@RequestMapping("/api/livros")
public class LivroController {

    @Autowired
    private ILivroService livroService;

    @Autowired
    private ITokenService tokenService;

    @GetMapping
    public List<Livro> listarTodos() {
        return livroService.listarTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(livroService.buscarPorId(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", e.getMessage()));
        }
    }

    @GetMapping("/buscar")
    public List<Livro> buscar(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String autor,
            @RequestParam(required = false) String categoria) {
        if (titulo != null && !titulo.isBlank()) return livroService.buscarPorTitulo(titulo);
        if (autor != null && !autor.isBlank()) return livroService.buscarPorAutor(autor);
        if (categoria != null && !categoria.isBlank()) return livroService.buscarPorCategoria(categoria);
        return livroService.listarTodos();
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(
            @RequestHeader(value = "X-Token", required = false) String token,
            @RequestBody Livro livro) {
        Usuario logado = tokenService.validarToken(token);
        if (logado == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erro", "Token inválido ou ausente. Faça login."));
        }
        if (logado.getPerfil() != Perfil.ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("erro", "Apenas ADMIN pode cadastrar livros."));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(livroService.cadastrarLivro(livro));
    }

    @PostMapping("/{id}/exemplares")
    public ResponseEntity<?> adicionarExemplar(
            @RequestHeader(value = "X-Token", required = false) String token,
            @PathVariable Long id,
            @RequestBody(required = false) ExemplarDTO dto) {
        Usuario logado = tokenService.validarToken(token);
        if (logado == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erro", "Token inválido ou ausente. Faça login."));
        }
        if (logado.getPerfil() != Perfil.ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("erro", "Apenas ADMIN pode adicionar exemplares."));
        }
        String codigo = dto != null ? dto.getCodigoPatrimonio() : null;
        return ResponseEntity.status(HttpStatus.CREATED).body(livroService.adicionarExemplar(id, codigo));
    }

    @GetMapping("/{id}/exemplares")
    public List<Exemplar> listarExemplares(@PathVariable Long id) {
        return livroService.listarExemplares(id);
    }
}
