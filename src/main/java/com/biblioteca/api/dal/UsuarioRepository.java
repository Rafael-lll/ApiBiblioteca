package com.biblioteca.api.dal;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.biblioteca.api.model.Usuario;
import java.util.List;


public interface UsuarioRepository extends JpaRepository<Usuario, Long>{
	Optional<Usuario> findByEmail(String email);
	boolean existsByEmail(String email);
	List<Usuario> findByAtivoTrue();
	
	
}