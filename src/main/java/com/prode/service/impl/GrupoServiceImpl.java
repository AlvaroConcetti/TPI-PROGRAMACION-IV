package com.prode.service.impl;

import java.security.SecureRandom;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.prode.common.exception.BadRequestException;
import com.prode.common.exception.NotFoundException;
import com.prode.common.exception.UnauthorizedException;
import com.prode.dto.grupo.GrupoRequest;
import com.prode.dto.grupo.GrupoResponse;
import com.prode.dto.ranking.RankingItemResponse;
import com.prode.model.Grupo;
import com.prode.model.Usuario;
import com.prode.repository.GrupoRepository;
import com.prode.repository.UsuarioRepository;
import com.prode.service.interfaces.IGrupoService;
import com.prode.service.interfaces.IRankingService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class GrupoServiceImpl implements IGrupoService {

    // Sin O/0 ni I/1 para que el codigo no se confunda al leerlo.
    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LARGO_CODIGO = 6;
    private final SecureRandom random = new SecureRandom();

    private final GrupoRepository grupoRepository;
    private final UsuarioRepository usuarioRepository;
    private final IRankingService rankingService;

    @Override
    public GrupoResponse crear(String emailUsuario, GrupoRequest dto) {
        Usuario usuario = buscarUsuario(emailUsuario);
        Grupo grupo = Grupo.builder()
                .nombre(dto.getNombre().trim())
                .codigoInvitacion(generarCodigoUnico())
                .build();
        Grupo guardado = grupoRepository.save(grupo);
        // El creador queda como miembro del grupo.
        usuario.setGrupo(guardado);
        usuarioRepository.save(usuario);
        return toResponse(guardado);
    }

    @Override
    public GrupoResponse unirse(String emailUsuario, String codigo) {
        Usuario usuario = buscarUsuario(emailUsuario);
        Grupo grupo = grupoRepository.findByCodigoInvitacion(codigo.trim().toUpperCase())
                .orElseThrow(() -> new NotFoundException("No existe un grupo con ese código de invitación"));
        usuario.setGrupo(grupo);
        usuarioRepository.save(usuario);
        return toResponse(grupo);
    }

    @Override
    @Transactional(readOnly = true)
    public GrupoResponse miGrupo(String emailUsuario) {
        Usuario usuario = buscarUsuario(emailUsuario);
        return usuario.getGrupo() == null ? null : toResponse(usuario.getGrupo());
    }

    @Override
    public void salir(String emailUsuario) {
        Usuario usuario = buscarUsuario(emailUsuario);
        Grupo grupo = usuario.getGrupo();
        if (grupo == null) {
            throw new BadRequestException("No pertenecés a ningún grupo");
        }
        usuario.setGrupo(null);
        usuarioRepository.save(usuario);
        // Si el grupo quedó sin miembros, se elimina para no dejarlo huérfano.
        if (usuarioRepository.countByGrupoId(grupo.getId()) == 0) {
            grupoRepository.delete(grupo);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<RankingItemResponse> rankingDeMiGrupo(String emailUsuario) {
        Usuario usuario = buscarUsuario(emailUsuario);
        if (usuario.getGrupo() == null) {
            throw new BadRequestException("No pertenecés a ningún grupo");
        }
        return rankingService.grupo(usuario.getGrupo().getId());
    }

    private String generarCodigoUnico() {
        String codigo;
        do {
            StringBuilder sb = new StringBuilder(LARGO_CODIGO);
            for (int i = 0; i < LARGO_CODIGO; i++) {
                sb.append(ALFABETO.charAt(random.nextInt(ALFABETO.length())));
            }
            codigo = sb.toString();
        } while (grupoRepository.existsByCodigoInvitacion(codigo));
        return codigo;
    }

    private GrupoResponse toResponse(Grupo grupo) {
        return GrupoResponse.builder()
                .id(grupo.getId())
                .nombre(grupo.getNombre())
                .codigoInvitacion(grupo.getCodigoInvitacion())
                .cantidadMiembros((int) usuarioRepository.countByGrupoId(grupo.getId()))
                .build();
    }

    private Usuario buscarUsuario(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Usuario no autenticado"));
    }
}
