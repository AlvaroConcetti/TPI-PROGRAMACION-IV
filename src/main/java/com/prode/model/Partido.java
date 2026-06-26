package com.prode.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.prode.common.enums.Desenlace;
import com.prode.common.enums.EstadoPartido;
import com.prode.common.enums.Tendencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "partidos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Partido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "fecha_id", nullable = false)
    private Fecha fecha;

    @ManyToOne(optional = false)
    @JoinColumn(name = "equipo_local_id", nullable = false)
    private Equipo equipoLocal;

    @ManyToOne(optional = false)
    @JoinColumn(name = "equipo_visitante_id", nullable = false)
    private Equipo equipoVisitante;

    @Column(name = "fecha_hora_inicio", nullable = false)
    private Instant fechaHoraInicio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EstadoPartido estado = EstadoPartido.POR_JUGARSE;

    @Column(name = "goles_local_real")
    private Integer golesLocalReal;

    @Column(name = "goles_visitante_real")
    private Integer golesVisitanteReal;

    @Enumerated(EnumType.STRING)
    @Column(name = "resultado_real", length = 10)
    private Tendencia resultadoReal;

    @Enumerated(EnumType.STRING)
    @Column(length = 15)
    @Builder.Default
    private Desenlace desenlace = Desenlace.NORMAL;

    @Column(name = "goles_local_desempate")
    private Integer golesLocalDesempate;

    @Column(name = "goles_visitante_desempate")
    private Integer golesVisitanteDesempate;

    @OneToMany(mappedBy = "partido")
    @Builder.Default
    private List<Pronostico> pronosticos = new ArrayList<>();
}
