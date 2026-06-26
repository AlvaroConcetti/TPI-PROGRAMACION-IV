package com.prode.service.interfaces;

import java.util.List;

import com.prode.dto.equipo.EquipoRequest;
import com.prode.dto.equipo.EquipoResponse;

public interface IEquipoService {

    EquipoResponse crear(EquipoRequest dto);

    List<EquipoResponse> listar(String nombre);

    EquipoResponse obtenerPorId(Long id);

    EquipoResponse actualizar(Long id, EquipoRequest dto);

    void eliminar(Long id);
}
