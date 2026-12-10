package com.clinica.citasdermatologicas.controller;

import com.clinica.citasdermatologicas.service.UsuarioGestionService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/admin/usuarios")
public class UsuarioAdminController {

    private final UsuarioGestionService service;

    public UsuarioAdminController(UsuarioGestionService service) {
        this.service = service;
    }

    private String vista(Model model) {
        model.addAttribute("usuarios", service.listar());
        model.addAttribute("roles", UsuarioGestionService.ROLES);
        return "admin/usuarios";
    }

    @GetMapping
    public String listar(Model model) {
        return vista(model);
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam String username, @RequestParam String password,
                          @RequestParam String rol, Model model) {
        Map<String, String> errores = service.validarNuevo(username, password, rol);
        if (!errores.isEmpty()) {
            model.addAttribute("errores", errores);
            model.addAttribute("usernameVal", username);
            model.addAttribute("rolSel", rol);
            return vista(model);
        }
        service.crear(username.trim(), password, rol);
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        String error = service.eliminar(id, auth.getName());
        if (error != null) ra.addFlashAttribute("error", error);
        return "redirect:/admin/usuarios";
    }
}