package pe.edu.icpna.mvc.controller;

import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.icpna.mvc.model.Asistencia;
import pe.edu.icpna.mvc.model.EstadoAsistencia;
import pe.edu.icpna.mvc.model.EstadoReserva;
import pe.edu.icpna.mvc.model.Reserva;
import pe.edu.icpna.mvc.model.Rol;
import pe.edu.icpna.mvc.model.Usuario;
import pe.edu.icpna.mvc.repository.AsistenciaRepository;
import pe.edu.icpna.mvc.repository.ReservaRepository;
import pe.edu.icpna.mvc.repository.UsuarioRepository;

import java.time.LocalDate;

@Controller
@RequestMapping("/asistencias")
public class AsistenciaController {
    private final ReservaRepository reservas;
    private final AsistenciaRepository asistencias;
    private final UsuarioRepository usuarios;

    public AsistenciaController(ReservaRepository reservas, AsistenciaRepository asistencias,
                                UsuarioRepository usuarios) {
        this.reservas = reservas;
        this.asistencias = asistencias;
        this.usuarios = usuarios;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public String panel(Model model) {
        var lista = reservas.findAllByOrderByFechaReservaDesc();
        model.addAttribute("reservas", lista);
        model.addAttribute("confirmadas", lista.stream().filter(Reserva::estaActiva).count());
        model.addAttribute("hoy", lista.stream().filter(r -> r.getHorario().getFecha().equals(LocalDate.now())).count());
        model.addAttribute("atendidas", lista.stream().filter(r -> r.getEstado() == EstadoReserva.ATENDIDA).count());
        return "personal/panel";
    }

    @PostMapping("/registrar")
    @Transactional
    public String registrar(@RequestParam Long reservaId, @RequestParam EstadoAsistencia estado,
                            Authentication authentication, RedirectAttributes redirect) {
        try {
            Reserva reserva = reservas.findById(reservaId)
                    .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada"));
            Usuario personal = usuarios.findByUsernameIgnoreCase(authentication.getName())
                    .orElseThrow(() -> new IllegalArgumentException("Personal no encontrado"));
            var existente = asistencias.findByReservaIdReserva(reservaId);
            if (existente.isEmpty() && !reserva.estaActiva()) {
                throw new IllegalStateException("Solo se registra asistencia de una reserva confirmada");
            }
            Asistencia asistencia = existente.map(actual -> {
                actual.actualizarEstado(estado, personal);
                return actual;
            }).orElseGet(() -> new Asistencia(estado, reserva, personal));
            if (reserva.estaActiva()) reserva.marcarAtendida();
            asistencias.save(asistencia);
            redirect.addFlashAttribute("success", "El control de asistencia fue registrado.");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/asistencias";
    }
}
