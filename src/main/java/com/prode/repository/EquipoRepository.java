package com.prode.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.prode.model.Equipo;

@Repository
public interface EquipoRepository extends JpaRepository<Equipo, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    List<Equipo> findAllByOrderByNombreAsc();

    List<Equipo> findByNombreContainingIgnoreCaseOrderByNombreAsc(String nombre);
}
