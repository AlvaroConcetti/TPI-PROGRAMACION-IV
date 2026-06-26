package com.prode.config;

import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.prode.common.FechaUtil;

// Define la zona horaria de la interfaz (recibir y mostrar fechas).
// El almacenamiento y las comparaciones siguen en UTC (RNF2).
@Configuration
public class ZonaConfig {

    @Bean
    public ZoneId zonaHoraria(@Value("${app.zona-horaria}") String zonaId) {
        ZoneId zona = ZoneId.of(zonaId);
        FechaUtil.setZona(zona);
        return zona;
    }
}
