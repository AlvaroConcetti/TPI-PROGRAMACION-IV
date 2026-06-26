package com.prode.model;

import java.util.ArrayList;
import java.util.List;

import com.prode.common.enums.EstadoFecha;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "fechas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Fecha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EstadoFecha estado = EstadoFecha.PROGRAMADA;

    @OneToMany(mappedBy = "fecha")
    @Builder.Default
    private List<Partido> partidos = new ArrayList<>();
}
