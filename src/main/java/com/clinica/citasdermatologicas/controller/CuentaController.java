package com.clinica.citasdermatologicas.controller;

import com.clinica.citasdermatologicas.service.UsuarioGestionService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cuenta")
public class CuentaController {

    private final UsuarioGestionService service;

    public CuentaController(UsuarioGestionService service) {
        this.service = service;
    }

    @GetMapping("/password")
    public String formulario() {
        return "cuenta/password";
    }

    @PostMapping("/password")
    public String cambiar(@RequestParam String actual, @RequestParam String nueva,
                          @RequestParam String confirmar, Authentication auth, RedirectAttributes ra) {
        String error = !nueva.equals(confirmar)
                ? "La confirmación no coincide con la nueva contraseña."
                : service.cambiarPassword(auth.getName(), actual, nueva);
        if (error != null) {
            ra.addFlashAttribute("error", error);
        } else {
            ra.addFlashAttribute("mensaje", "Contraseña actualizada correctamente.");
        }
        return "redirect:/cuenta/password";
    }
}