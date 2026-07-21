package pe.edu.icpna.mvc.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccesoController {

    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/acceso";
        }
        return "auth/login";
    }

    @GetMapping("/acceso")
    public String redirigirSegunRol(Authentication authentication) {
        if (tieneRol(authentication, "ROLE_ADMINISTRADOR")) return "redirect:/administracion";
        if (tieneRol(authentication, "ROLE_COORDINADOR")) return "redirect:/coordinacion";
        if (tieneRol(authentication, "ROLE_PERSONAL_ADMINISTRATIVO")) return "redirect:/asistencias";
        if (tieneRol(authentication, "ROLE_ESTUDIANTE")) return "redirect:/estudiantes/mi-panel";
        return "redirect:/acceso-denegado";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "error/403";
    }

    private boolean tieneRol(Authentication authentication, String rol) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(rol));
    }
}
