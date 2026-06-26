package com.prode.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.prode.model.Partido;

@Repository
public interface PartidoRepository extends JpaRepository<Partido, Long> {

    boolean existsByEquipoLocalIdOrEquipoVisitanteId(Long equipoLocalId, Long equipoVisitanteId);

    boolean existsByFechaId(Long fechaId);

    List<Partido> findByFechaId(Long fechaId);

    List<Partido> findByFechaIdOrderByFechaHoraInicioAsc(Long fechaId);

    List<Partido> findAllByOrderByFechaHoraInicioAsc();
}
