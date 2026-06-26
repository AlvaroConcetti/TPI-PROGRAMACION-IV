package com.prode.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.prode.common.enums.EstadoPartido;
import com.prode.model.Pronostico;

@Repository
public interface PronosticoRepository extends JpaRepository<Pronostico, Long> {

    boolean existsByPartidoId(Long partidoId);

    Optional<Pronostico> findByUsuarioIdAndPartidoId(Long usuarioId, Long partidoId);

    List<Pronostico> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);

    List<Pronostico> findByUsuarioIdAndPartido_EstadoOrderByFechaCreacionDesc(
            Long usuarioId, EstadoPartido estado);

    List<Pronostico> findByPartidoId(Long partidoId);

    // Fecha del primer pronostico de cada usuario (desempate del ranking, RF7.2).
    @Query("SELECT p.usuario.id, MIN(p.fechaCreacion) FROM Pronostico p GROUP BY p.usuario.id")
    List<Object[]> minFechaCreacionPorUsuario();
}
