package com.prode.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.prode.service.interfaces.IRankingService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class RankingWebController {

    private final IRankingService rankingService;

    @GetMapping("/ranking")
    public String tabla(HttpSession session, Model model) {
        WebSessionUser usuario = (WebSessionUser) session.getAttribute(WebAuthController.SESSION_USER);
        if (usuario == null) {
            return "redirect:/login";
        }
        if (usuario.isAdmin()) {
            return "redirect:/admin/partidos";
        }
        model.addAttribute("usuario", usuario);
        model.addAttribute("ranking", rankingService.global());
        return "tabla";
    }
}
