package com.prode.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.prode.common.exception.CustomException;
import com.prode.dto.equipo.EquipoRequest;
import com.prode.service.interfaces.IEquipoService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin/equipos")
@RequiredArgsConstructor
public class AdminEquipoWebController {

    private final IEquipoService equipoService;

    @GetMapping
    public String lista(@RequestParam(required = false) String nombre, HttpSession session, Model model) {
        String redir = exigirAdmin(session);
        if (redir != null) {
            return redir;
        }
        model.addAttribute("usuario", usuarioDeSesion(session));
        model.addAttribute("equipos", equipoService.listar(nombre));
        model.addAttribute("nombreBusqueda", nombre);
        if (!model.containsAttribute("equipoForm")) {
            model.addAttribute("equipoForm", new EquipoRequest());
        }
        return "admin/equipos";
    }

    @PostMapping
    public String crear(@RequestParam String nombre, HttpSession session, RedirectAttributes ra) {
        String redir = exigirAdmin(session);
        if (redir != null) {
            return redir;
        }
        try {
            equipoService.crear(new EquipoRequest(nombre));
            ra.addFlashAttribute("mensajeExito", "Equipo creado correctamente");
        } catch (CustomException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin/equipos";
    }

    @PostMapping("/{id}/editar")
    public String editar(@PathVariable Long id, @RequestParam String nombre,
                         HttpSession session, RedirectAttributes ra) {
        String redir = exigirAdmin(session);
        if (redir != null) {
            return redir;
        }
        try {
            equipoService.actualizar(id, new EquipoRequest(nombre));
            ra.addFlashAttribute("mensajeExito", "Equipo actualizado correctamente");
        } catch (CustomException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin/equipos";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        String redir = exigirAdmin(session);
        if (redir != null) {
            return redir;
        }
        try {
            equipoService.eliminar(id);
            ra.addFlashAttribute("mensajeExito", "Equipo eliminado correctamente");
        } catch (CustomException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin/equipos";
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
