package com.biblioteca.api.bll.impl;

import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.biblioteca.api.bll.ILivroService;
import com.biblioteca.api.dal.ExemplarRepository;
import com.biblioteca.api.dal.LivroRepository;
import com.biblioteca.api.model.Exemplar;
import com.biblioteca.api.model.Livro;
import com.biblioteca.api.model.enums.StatusExemplar;

@Service
public class LivroService implements ILivroService {

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private ExemplarRepository exemplarRepository;

    @Override
    public Livro cadastrarLivro(Livro livro) {
        return livroRepository.save(livro);
    }

    @Override
    public List<Livro> listarTodos() {
        return livroRepository.findAll();
    }

    @Override
    public Livro buscarPorId(Long id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Livro não encontrado."));
    }

    @Override
    public List<Livro> buscarPorTitulo(String titulo) {
        return livroRepository.findByTituloContainingIgnoreCase(titulo);
    }

    @Override
    public List<Livro> buscarPorAutor(String autor) {
        return livroRepository.findByAutorContainingIgnoreCase(autor);
    }

    @Override
    public List<Livro> buscarPorCategoria(String categoria) {
        return livroRepository.findByCategoriaIgnoreCase(categoria);
    }

    @Override
    public Exemplar adicionarExemplar(Long livroId, String codigoPatrimonio) {
        Livro livro = buscarPorId(livroId);
        Exemplar exemplar = new Exemplar();
        exemplar.setLivro(livro);
        exemplar.setStatus(StatusExemplar.DISPONIVEL);

        if (codigoPatrimonio == null || codigoPatrimonio.isBlank()) {
            exemplar.setCodigoPatrimonio("TOMBO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        } else {
            exemplar.setCodigoPatrimonio(codigoPatrimonio);
        }
        return exemplarRepository.save(exemplar);
    }

    @Override
    public List<Exemplar> listarExemplares(Long livroId) {
        return exemplarRepository.findByLivroId(livroId);
    }
}
