package com.prode.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.prode.common.exception.CustomException;
import com.prode.dto.pronostico.PronosticoRequest;
import com.prode.service.interfaces.IPronosticoService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class PronosticoWebController {

    private final IPronosticoService pronosticoService;

    @GetMapping("/partidos")
    public String partidos(HttpSession session, Model model) {
        WebSessionUser usuario = usuarioDeSesion(session);
        if (usuario == null) {
            return "redirect:/login";
        }
        if (usuario.isAdmin()) {

            return "redirect:/admin/partidos";
        }
        model.addAttribute("usuario", usuario);
        model.addAttribute("partidos", pronosticoService.vistaParaPronosticar(usuario.getEmail()));
        return "partidos";
    }

    @PostMapping("/pronosticos")
    public String guardar(@RequestParam Long partidoId,
                          @RequestParam Integer golesLocalPred,
                          @RequestParam Integer golesVisitantePred,
                          HttpSession session, RedirectAttributes ra) {
        WebSessionUser usuario = usuarioDeSesion(session);
        if (usuario == null) {
            return "redirect:/login";
        }
        if (usuario.isAdmin()) {

            return "redirect:/admin/partidos";
        }
        try {
            pronosticoService.crearOActualizar(usuario.getEmail(),
                    new PronosticoRequest(partidoId, golesLocalPred, golesVisitantePred));
            ra.addFlashAttribute("mensajeExito", "Pronóstico guardado correctamente");
        } catch (CustomException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/partidos";
    }

    @GetMapping("/mis-pronosticos")
    public String misPronosticos(HttpSession session, Model model) {
        WebSessionUser usuario = usuarioDeSesion(session);
        if (usuario == null) {
            return "redirect:/login";
        }
        if (usuario.isAdmin()) {

            return "redirect:/admin/partidos";
        }
        model.addAttribute("usuario", usuario);
        model.addAttribute("pronosticos", pronosticoService.listarPropios(usuario.getEmail(), null));
        return "mis-pronosticos";
    }

    private WebSessionUser usuarioDeSesion(HttpSession session) {
        return (WebSessionUser) session.getAttribute(WebAuthController.SESSION_USER);
    }
}
