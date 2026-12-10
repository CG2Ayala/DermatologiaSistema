package com.clinica.citasdermatologicas.config;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Set;

@ControllerAdvice
public class AtributosGlobales {

    private static boolean tiene(Authentication auth, String... roles) {
        if (auth == null) return false;
        Set<String> r = Set.of(roles);
        return auth.getAuthorities().stream().anyMatch(a -> r.contains(a.getAuthority()));
    }

    @ModelAttribute("esAdmin")
    public boolean esAdmin(Authentication auth) {
        return tiene(auth, "ROLE_ADMIN");
    }

    @ModelAttribute("puedeClinica")
    public boolean puedeClinica(Authentication auth) {
        return tiene(auth, "ROLE_ADMIN", "ROLE_DOCTOR");
    }

    @ModelAttribute("usuarioActual")
    public String usuarioActual(Authentication auth) {
        return auth == null ? null : auth.getName();
    }
}