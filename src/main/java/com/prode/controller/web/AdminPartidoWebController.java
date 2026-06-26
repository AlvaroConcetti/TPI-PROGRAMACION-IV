package com.prode.controller.web;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.prode.common.exception.CustomException;
import com.prode.dto.partido.PartidoRequest;
import com.prode.dto.partido.PartidoResponse;
import com.prode.dto.partido.PartidoUpdateRequest;
import com.prode.dto.partido.ResultadoRequest;
import com.prode.service.interfaces.IEquipoService;
import com.prode.service.interfaces.IFechaService;
import com.prode.service.interfaces.IPartidoService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin/partidos")
@RequiredArgsConstructor
public class AdminPartidoWebController {

    private final IPartidoService partidoService;
    private final IFechaService fechaService;
    private final IEquipoService equipoService;
    private final ZoneId zonaHoraria;

    @GetMapping
    public String lista(HttpSession session, Model model) {
        String redir = exigirAdmin(session);
        if (redir != null) {
            return redir;
        }
        model.addAttribute("usuario", usuarioDeSesion(session));
        model.addAttribute("partidos", partidoService.listar(null));
        model.addAttribute("fechas", fechaService.listar(null));
        model.addAttribute("equipos", equipoService.listar(null));
        return "admin/partidos";
    }

    @PostMapping
    public String crear(@RequestParam Long fechaId,
                        @RequestParam Long equipoLocalId,
                        @RequestParam Long equipoVisitanteId,
                        @RequestParam String fechaHoraInicio,
                        HttpSession session, RedirectAttributes ra) {
        String redir = exigirAdmin(session);
        if (redir != null) {
            return redir;
        }
        try {
            Instant inicio = parsearInstante(fechaHoraInicio);
            partidoService.crear(new PartidoRequest(fechaId, equipoLocalId, equipoVisitanteId, inicio));
            ra.addFlashAttribute("mensajeExito", "Partido creado correctamente");
        } catch (CustomException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        } catch (DateTimeParseException ex) {
            ra.addFlashAttribute("mensajeError", "La fecha y hora de inicio no es válida");
        }
        return "redirect:/admin/partidos";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam String estado,
                                HttpSession session, RedirectAttributes ra) {
        String redir = exigirAdmin(session);
        if (redir != null) {
            return redir;
        }
        try {
            partidoService.cambiarEstado(id, estado);
            ra.addFlashAttribute("mensajeExito", "Estado del partido actualizado a " + estado);
        } catch (CustomException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin/partidos";
    }

    @PostMapping("/{id}/resultado")
    public String cargarResultado(@PathVariable Long id,
                                  @RequestParam Integer golesLocalReal,
                                  @RequestParam Integer golesVisitanteReal,
                                  @RequestParam(required = false) Integer golesLocalDesempate,
                                  @RequestParam(required = false) Integer golesVisitanteDesempate,
                                  HttpSession session, RedirectAttributes ra) {
        String redir = exigirAdmin(session);
        if (redir != null) {
            return redir;
        }
        try {
            ResultadoRequest req = new ResultadoRequest();
            req.setGolesLocalReal(golesLocalReal);
            req.setGolesVisitanteReal(golesVisitanteReal);
            req.setGolesLocalDesempate(golesLocalDesempate);
            req.setGolesVisitanteDesempate(golesVisitanteDesempate);
            partidoService.cargarResultado(id, req);
            ra.addFlashAttribute("mensajeExito", "Resultado cargado y puntos repartidos");
        } catch (CustomException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin/partidos";
    }

    @GetMapping("/{id}/editar")
    public String editarForm(@PathVariable Long id, HttpSession session, Model model) {
        String redir = exigirAdmin(session);
        if (redir != null) {
            return redir;
        }
        PartidoResponse partido = partidoService.obtenerPorId(id);
        model.addAttribute("usuario", usuarioDeSesion(session));
        model.addAttribute("partido", partido);
        model.addAttribute("fechas", fechaService.listar(null));
        model.addAttribute("equipos", equipoService.listar(null));

        model.addAttribute("inicioInput",
                LocalDateTime.ofInstant(partido.getFechaHoraInicio(), zonaHoraria)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
        return "admin/partido-editar";
    }

    @PostMapping("/{id}/editar")
    public String editar(@PathVariable Long id,
                        @RequestParam Long fechaId,
                        @RequestParam Long equipoLocalId,
                        @RequestParam Long equipoVisitanteId,
                        @RequestParam String fechaHoraInicio,
                        HttpSession session, RedirectAttributes ra) {
        String redir = exigirAdmin(session);
        if (redir != null) {
            return redir;
        }
        try {
            PartidoUpdateRequest req = new PartidoUpdateRequest(
                    fechaId, equipoLocalId, equipoVisitanteId, parsearInstante(fechaHoraInicio));
            partidoService.actualizar(id, req);
            ra.addFlashAttribute("mensajeExito", "Partido actualizado correctamente");
        } catch (CustomException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        } catch (DateTimeParseException ex) {
            ra.addFlashAttribute("mensajeError", "La fecha y hora de inicio no es válida");
        }
        return "redirect:/admin/partidos";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        String redir = exigirAdmin(session);
        if (redir != null) {
            return redir;
        }
        try {
            partidoService.eliminar(id);
            ra.addFlashAttribute("mensajeExito", "Partido eliminado correctamente");
        } catch (CustomException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin/partidos";
    }

    // La hora que escribe el admin esta en zona local; se guarda en UTC.
    private Instant parsearInstante(String valor) {
        return LocalDateTime.parse(valor).atZone(zonaHoraria).toInstant();
    }

    private String exigirAdmin(HttpSession session) {
        WebSessionUser usuario = usuarioDeSesion(session);
        if (usuario == null) {
            return "redirect:/login";
        }
        if (!usuario.isAdmin()) {
            return "redirect:/partidos";
        }
        return null;
    }

    private WebSessionUser usuarioDeSesion(HttpSession session) {
        return (WebSessionUser) session.getAttribute(WebAuthController.SESSION_USER);
    }
}
