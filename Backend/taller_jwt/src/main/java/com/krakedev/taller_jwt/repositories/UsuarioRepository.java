package com.krakedev.taller_jwt.repositories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.krakedev.taller_jwt.entidades.Usuario;

import java.util.Optional;
public interface UsuarioRepository extends JpaRepository<Usuario, Long>{
	// Método para buscar un usuario por username
    Optional<Usuario> findByUsername(String username);
    
    // Método para verificar si existe un username
    boolean existsByUsername(String username);
}
