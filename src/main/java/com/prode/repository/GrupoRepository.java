package com.prode.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.prode.model.Grupo;

@Repository
public interface GrupoRepository extends JpaRepository<Grupo, Long> {

    boolean existsByCodigoInvitacion(String codigoInvitacion);

    Optional<Grupo> findByCodigoInvitacion(String codigoInvitacion);
}
