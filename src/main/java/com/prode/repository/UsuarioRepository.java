package com.prode.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.prode.common.enums.Rol;
import com.prode.model.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    // Jugadores para el ranking global (excluye al admin).
    List<Usuario> findByRol(Rol rol);

    // Miembros de un grupo (para el ranking del grupo).
    List<Usuario> findByGrupoId(Long grupoId);

    long countByGrupoId(Long grupoId);
}
