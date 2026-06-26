package com.prode.service.interfaces;

import com.prode.model.Partido;

public interface IPuntuacionService {

    void procesarPartido(Partido partido);

    int calcularPuntos(int golesLocalPred, int golesVisitantePred,
                       int golesLocalReal, int golesVisitanteReal);
}
