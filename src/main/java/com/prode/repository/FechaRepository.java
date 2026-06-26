package com.prode.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.prode.common.enums.EstadoFecha;
import com.prode.model.Fecha;

@Repository
public interface FechaRepository extends JpaRepository<Fecha, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    List<Fecha> findAllByOrderByIdAsc();

    List<Fecha> findByEstadoOrderByIdAsc(EstadoFecha estado);
}
