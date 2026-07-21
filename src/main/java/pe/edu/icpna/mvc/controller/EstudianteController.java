package pe.edu.icpna.mvc.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.icpna.mvc.model.EstadoReserva;
import pe.edu.icpna.mvc.model.Estudiante;
import pe.edu.icpna.mvc.model.Horario;
import pe.edu.icpna.mvc.model.Modalidad;
import pe.edu.icpna.mvc.model.Reserva;
import pe.edu.icpna.mvc.model.Rol;
import pe.edu.icpna.mvc.model.TipoAsesoria;
import pe.edu.icpna.mvc.model.Usuario;
import pe.edu.icpna.mvc.repository.EstudianteRepository;
import pe.edu.icpna.mvc.repository.HorarioRepository;
import pe.edu.icpna.mvc.repository.ReservaRepository;
import pe.edu.icpna.mvc.repository.UsuarioRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/estudiantes")
public class EstudianteController {
    private final EstudianteRepository estudiantes;
    private final UsuarioRepository usuarios;
    private final HorarioRepository horarios;
    private final ReservaRepository reservas;
    private final PasswordEncoder passwordEncoder;
    private final long cancellationHours;

    public EstudianteController(EstudianteRepository estudiantes, UsuarioRepository usuarios,
                                HorarioRepository horarios, ReservaRepository reservas,
                                PasswordEncoder passwordEncoder,
                                @Value("${app.reservation.cancellation-hours}") long cancellationHours) {
        this.estudiantes = estudiantes;
        this.usuarios = usuarios;
        this.horarios = horarios;
        this.reservas = reservas;
        this.passwordEncoder = passwordEncoder;
        this.cancellationHours = cancellationHours;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public String listar(Model model) {
        model.addAttribute("estudiantes", estudiantes.findAllByOrderByApellidosAscNombresAsc());
        return "estudiante/lista";
    }

    @PostMapping
    @Transactional
    public String registrar(@RequestParam String username, @RequestParam String contrasena,
                            @RequestParam String codigoAlumno,
                            @RequestParam String nombres, @RequestParam String apellidos,
                            @RequestParam String correo, @RequestParam(required = false) String telefono,
                            RedirectAttributes redirect) {
        try {
            if (usuarios.existsByUsernameIgnoreCase(username)) {
                throw new IllegalStateException("El nombre de usuario ya está registrado");
            }
            if (estudiantes.existsByCodigoAlumnoIgnoreCase(codigoAlumno)) {
                throw new IllegalStateException("El código de alumno ya está registrado");
            }
            if (estudiantes.existsByCorreoIgnoreCase(correo)) {
                throw new IllegalStateException("El correo ya está registrado");
            }
            if (contrasena == null || contrasena.length() < 8) {
                throw new IllegalStateException("La contraseña debe tener al menos 8 caracteres");
            }
            Usuario usuario = usuarios.save(new Usuario(username.trim(),
                    passwordEncoder.encode(contrasena), Rol.ESTUDIANTE));
            estudiantes.save(new Estudiante(codigoAlumno.trim(), nombres.trim(), apellidos.trim(),
                    correo.trim().toLowerCase(), normalize(telefono), usuario));
            redirect.addFlashAttribute("success", "El estudiante fue registrado correctamente.");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/estudiantes";
    }

    @GetMapping("/mi-panel")
    @Transactional(readOnly = true)
    public String miPanel(Authentication authentication, Model model,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                          @RequestParam(required = false) String sede,
                          @RequestParam(required = false) TipoAsesoria tipo,
                          @RequestParam(required = false) Modalidad modalidad) {
        Estudiante estudiante = estudiantes.findByUsuarioUsernameIgnoreCase(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("El usuario no tiene un estudiante asociado"));
        return cargarPanel(estudiante, model, fecha, sede, tipo, modalidad);
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public String panel(@PathVariable Long id, Authentication authentication, Model model,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                        @RequestParam(required = false) String sede,
                        @RequestParam(required = false) TipoAsesoria tipo,
                        @RequestParam(required = false) Modalidad modalidad) {
        Estudiante estudiante = buscarEstudiante(id);
        validarAcceso(estudiante, authentication);
        return cargarPanel(estudiante, model, fecha, sede, tipo, modalidad);
    }

    private String cargarPanel(Estudiante estudiante, Model model, LocalDate fecha, String sede,
                               TipoAsesoria tipo, Modalidad modalidad) {
        LocalDate desde = fecha != null ? fecha : LocalDate.now();
        List<Horario> disponibles = horarios.findByFechaGreaterThanEqualOrderByFechaAscHoraInicioAsc(desde).stream()
                .filter(Horario::tieneCupos)
                .filter(Horario::estaVigente)
                .filter(h -> sede == null || sede.isBlank() || h.getSede().equalsIgnoreCase(sede.trim()))
                .filter(h -> tipo == null || h.getTipoAsesoria() == tipo)
                .filter(h -> modalidad == null || h.getModalidad() == modalidad)
                .toList();
        List<Reserva> historial = reservas
                .findByEstudianteUsuarioUsernameIgnoreCaseOrderByFechaReservaDesc(estudiante.getUsuario().getUsername());
        model.addAttribute("estudiante", estudiante);
        model.addAttribute("horarios", disponibles);
        model.addAttribute("reservas", historial);
        model.addAttribute("reservasActivas", historial.stream().filter(Reserva::estaActiva).count());
        model.addAttribute("fechaFiltro", fecha);
        model.addAttribute("sedeFiltro", sede);
        model.addAttribute("tipoFiltro", tipo);
        model.addAttribute("modalidadFiltro", modalidad);
        return "estudiante/panel";
    }

    @PostMapping("/{estudianteId}/reservas")
    @Transactional
    public String reservar(@PathVariable Long estudianteId, @RequestParam Long horarioId,
                           @RequestParam(required = false) String observacion,
                           Authentication authentication, RedirectAttributes redirect) {
        try {
            Estudiante estudiante = buscarEstudiante(estudianteId);
            validarAcceso(estudiante, authentication);
            Horario horario = horarios.buscarBloqueado(horarioId)
                    .orElseThrow(() -> new IllegalArgumentException("Horario no encontrado"));
            validarReserva(estudiante, horario, null);
            horario.reservarCupo();
            reservas.save(new Reserva(estudiante, horario, normalize(observacion)));
            redirect.addFlashAttribute("success", "¡Reserva confirmada! El cupo quedó separado correctamente.");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return redireccionPanel(estudianteId, authentication);
    }

    @PostMapping("/{estudianteId}/reservas/{reservaId}/cancelar")
    @Transactional
    public String cancelar(@PathVariable Long estudianteId, @PathVariable Long reservaId,
                           @RequestParam(required = false) String motivo,
                           Authentication authentication, RedirectAttributes redirect) {
        try {
            validarAcceso(buscarEstudiante(estudianteId), authentication);
            Reserva reserva = reservaDelEstudiante(estudianteId, reservaId);
            LocalDateTime limite = LocalDateTime.of(reserva.getHorario().getFecha(),
                    reserva.getHorario().getHoraInicio()).minusHours(cancellationHours);
            if (!LocalDateTime.now().isBefore(limite)) {
                throw new IllegalStateException("El plazo de cancelación ha expirado");
            }
            reserva.cancelar(normalize(motivo) == null ? "Cancelada por el estudiante" : motivo.trim());
            reserva.getHorario().liberarCupo();
            redirect.addFlashAttribute("success", "Reserva cancelada y cupo liberado.");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return redireccionPanel(estudianteId, authentication);
    }

    @PostMapping("/{estudianteId}/reservas/{reservaId}/reprogramar")
    @Transactional
    public String reprogramar(@PathVariable Long estudianteId, @PathVariable Long reservaId,
                              @RequestParam Long nuevoHorarioId, Authentication authentication,
                              RedirectAttributes redirect) {
        try {
            validarAcceso(buscarEstudiante(estudianteId), authentication);
            Reserva reserva = reservaDelEstudiante(estudianteId, reservaId);
            if (reserva.getHorario().getIdHorario().equals(nuevoHorarioId)) {
                throw new IllegalStateException("Selecciona un horario diferente");
            }
            Horario nuevo = horarios.buscarBloqueado(nuevoHorarioId)
                    .orElseThrow(() -> new IllegalArgumentException("Nuevo horario no encontrado"));
            validarReserva(reserva.getEstudiante(), nuevo, reservaId);
            Horario anterior = reserva.getHorario();
            nuevo.reservarCupo();
            anterior.liberarCupo();
            reserva.reprogramar(nuevo);
            redirect.addFlashAttribute("success", "La reserva fue reprogramada correctamente.");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return redireccionPanel(estudianteId, authentication);
    }

    private void validarReserva(Estudiante estudiante, Horario horario, Long excluirReservaId) {
        if (!horario.estaVigente() || !horario.tieneCupos()) {
            throw new IllegalStateException("El horario no está disponible");
        }
        long conflictos = reservas.contarConflictos(estudiante.getIdEstudiante(), horario.getFecha(),
                horario.getHoraInicio(), horario.getHoraFin(), EstadoReserva.CONFIRMADA, excluirReservaId);
        if (conflictos > 0) throw new IllegalStateException("La reserva se superpone con otra confirmada");
    }

    private Estudiante buscarEstudiante(Long id) {
        return estudiantes.findById(id).orElseThrow(() -> new IllegalArgumentException("Estudiante no encontrado"));
    }

    private Reserva reservaDelEstudiante(Long estudianteId, Long reservaId) {
        Reserva reserva = reservas.findById(reservaId)
                .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada"));
        if (!reserva.getEstudiante().getIdEstudiante().equals(estudianteId)) {
            throw new IllegalStateException("La reserva no corresponde al estudiante");
        }
        return reserva;
    }

    private void validarAcceso(Estudiante estudiante, Authentication authentication) {
        boolean administrador = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMINISTRADOR"));
        boolean propietario = authentication != null
                && estudiante.getUsuario().getUsername().equalsIgnoreCase(authentication.getName());
        if (!administrador && !propietario) {
            throw new AccessDeniedException("No puedes gestionar las reservas de otro estudiante");
        }
    }

    private String redireccionPanel(Long estudianteId, Authentication authentication) {
        boolean estudiante = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ESTUDIANTE"));
        return estudiante ? "redirect:/estudiantes/mi-panel" : "redirect:/estudiantes/" + estudianteId;
    }

    private String normalize(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
