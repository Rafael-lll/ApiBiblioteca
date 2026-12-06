package com.biblioteca.api.bll;

import java.time.LocalDate;
import java.util.List;

import com.biblioteca.api.dto.RelatorioLivroDTO;
import com.biblioteca.api.model.Emprestimo;
import com.biblioteca.api.model.Usuario;

public interface IRelatorioService {
	List<RelatorioLivroDTO> livrosMaisAlugados();
    List<Usuario> usuariosAtivos();
    List<Emprestimo> inadimplentes();
    List<Emprestimo> movimentacaoAcervo(LocalDate inicio, LocalDate fim);
}
