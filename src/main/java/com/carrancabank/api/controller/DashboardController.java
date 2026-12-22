package com.carrancabank.api.controller;

import com.carrancabank.api.domain.model.Usuario;
import com.carrancabank.api.service.TransacaoService;
import com.carrancabank.api.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final UsuarioService usuarioService;
    private final TransacaoService transacaoService;

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        Usuario u = usuarioService.buscarPorEmail(auth.getName());
        model.addAttribute("usuario", u);
        model.addAttribute("conta", u.getConta());
        model.addAttribute("ultimas", transacaoService.ultimasTransacoes(u.getConta().getId(), 5));
        model.addAttribute("chart", transacaoService.chartData(u.getConta().getId()));
        return "dashboard";
    }
}