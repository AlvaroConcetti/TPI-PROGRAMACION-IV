package com.prode.service.interfaces;

import java.util.List;

import com.prode.dto.pronostico.PartidoPronosticoView;
import com.prode.dto.pronostico.PronosticoAjenoResponse;
import com.prode.dto.pronostico.PronosticoRequest;
import com.prode.dto.pronostico.PronosticoResponse;

public interface IPronosticoService {

    PronosticoResponse crearOActualizar(String emailUsuario, PronosticoRequest dto);

    List<PronosticoResponse> listarPropios(String emailUsuario, String estado);

    List<PronosticoAjenoResponse> listarDePartido(Long partidoId);

    List<PartidoPronosticoView> vistaParaPronosticar(String emailUsuario);
}
