package com.biblioteca.api.bll.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biblioteca.api.bll.IUsuarioService;
import com.biblioteca.api.dal.EmprestimoRepository;
import com.biblioteca.api.dal.UsuarioRepository;
import com.biblioteca.api.model.Emprestimo;
import com.biblioteca.api.model.Usuario;
import com.biblioteca.api.model.enums.Perfil;

@Service
public class UsuarioService implements IUsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EmprestimoRepository emprestimoRepository;

    @Override
    public Usuario cadastrar(Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new IllegalArgumentException("Já existe um usuário cadastrado com este e-mail.");
        }
        if (usuario.getPerfil() == null) {
            usuario.setPerfil(Perfil.CLIENTE);
        }
        return usuarioRepository.save(usuario);
    }

    @Override
    public Usuario login(String email, String senha) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("E-mail ou senha inválidos."));

        if (!usuario.getSenha().equals(senha)) {
            throw new IllegalArgumentException("E-mail ou senha inválidos.");
        }
        return usuario;
    }

    @Override
    public Usuario atualizarPerfil(Long id, Usuario dados) {
        Usuario usuario = buscarPorId(id);
        usuario.setNome(dados.getNome());
        usuario.setTelefone(dados.getTelefone());
        usuario.setEndereco(dados.getEndereco());
        return usuarioRepository.save(usuario);
    }

    @Override
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
    }

    @Override
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    @Override
    public List<Emprestimo> consultarHistorico(Long usuarioId) {
        return emprestimoRepository.findByUsuarioId(usuarioId);
    }
}
