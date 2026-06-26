package com.prode.service.interfaces;

import java.util.List;

import com.prode.dto.fecha.FechaRequest;
import com.prode.dto.fecha.FechaResponse;

public interface IFechaService {

    FechaResponse crear(FechaRequest dto);

    List<FechaResponse> listar(String estado);

    FechaResponse obtenerPorId(Long id);

    FechaResponse actualizar(Long id, FechaRequest dto);

    void eliminar(Long id);

    void recalcularEstado(Long fechaId);
}
