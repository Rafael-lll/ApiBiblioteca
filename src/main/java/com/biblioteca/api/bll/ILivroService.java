package com.biblioteca.api.bll;

import java.util.List;

import com.biblioteca.api.model.Exemplar;
import com.biblioteca.api.model.Livro;

public interface ILivroService {
    Livro cadastrarLivro(Livro livro);
    List<Livro> listarTodos();
    Livro buscarPorId(Long id);
    List<Livro> buscarPorTitulo(String titulo);
    List<Livro> buscarPorAutor(String autor);
    List<Livro> buscarPorCategoria(String categoria);
    Exemplar adicionarExemplar(Long livroId, String codigoPatrimonio);
    List<Exemplar> listarExemplares(Long livroId);
}