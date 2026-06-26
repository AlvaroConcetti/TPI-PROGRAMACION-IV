package com.prode.service.interfaces;

import java.util.List;

import com.prode.dto.partido.PartidoRequest;
import com.prode.dto.partido.PartidoResponse;
import com.prode.dto.partido.PartidoUpdateRequest;
import com.prode.dto.partido.ResultadoRequest;

public interface IPartidoService {

    PartidoResponse crear(PartidoRequest dto);

    List<PartidoResponse> listar(Long fechaId);

    PartidoResponse obtenerPorId(Long id);

    PartidoResponse actualizar(Long id, PartidoUpdateRequest dto);

    PartidoResponse cambiarEstado(Long id, String estado);

    void eliminar(Long id);

    PartidoResponse cargarResultado(Long id, ResultadoRequest dto);
}
