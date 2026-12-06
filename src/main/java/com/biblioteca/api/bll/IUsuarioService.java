package com.biblioteca.api.bll;

import java.util.List;

import com.biblioteca.api.model.Emprestimo;
import com.biblioteca.api.model.Usuario;

public interface IUsuarioService {
    Usuario cadastrar(Usuario usuario);
    Usuario login(String email, String senha);
    Usuario atualizarPerfil(Long id, Usuario dados);
    Usuario buscarPorId(Long id);
    List<Usuario> listarTodos();
    List<Emprestimo> consultarHistorico(Long usuarioId);
}
