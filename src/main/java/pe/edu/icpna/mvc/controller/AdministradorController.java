package pe.edu.icpna.mvc.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.icpna.mvc.model.EstadoAsistencia;
import pe.edu.icpna.mvc.model.EstadoReserva;
import pe.edu.icpna.mvc.model.EstadoUsuario;
import pe.edu.icpna.mvc.model.Reporte;
import pe.edu.icpna.mvc.model.Rol;
import pe.edu.icpna.mvc.model.TipoReporte;
import pe.edu.icpna.mvc.model.TipoAsesoria;
import pe.edu.icpna.mvc.model.Usuario;
import pe.edu.icpna.mvc.repository.AsesorAcademicoRepository;
import pe.edu.icpna.mvc.repository.AsistenciaRepository;
import pe.edu.icpna.mvc.repository.EstudianteRepository;
import pe.edu.icpna.mvc.repository.HorarioRepository;
import pe.edu.icpna.mvc.repository.ReporteRepository;
import pe.edu.icpna.mvc.repository.ReservaRepository;
import pe.edu.icpna.mvc.repository.UsuarioRepository;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Controller
@RequestMapping("/administracion")
public class AdministradorController {
    private final UsuarioRepository usuarios;
    private final EstudianteRepository estudiantes;
    private final AsesorAcademicoRepository asesores;
    private final HorarioRepository horarios;
    private final ReservaRepository reservas;
    private final AsistenciaRepository asistencias;
    private final ReporteRepository reportes;
    private final PasswordEncoder passwordEncoder;

    public AdministradorController(UsuarioRepository usuarios, EstudianteRepository estudiantes,
                                   AsesorAcademicoRepository asesores, HorarioRepository horarios,
                                   ReservaRepository reservas, AsistenciaRepository asistencias,
                                   ReporteRepository reportes, PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.estudiantes = estudiantes;
        this.asesores = asesores;
        this.horarios = horarios;
        this.reservas = reservas;
        this.asistencias = asistencias;
        this.reportes = reportes;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public String panel(Model model) {
        model.addAttribute("usuarios", usuarios.findAllByOrderByUsernameAsc());
        model.addAttribute("indicadores", indicadores());
        model.addAttribute("reportesRecientes", reportes.findTop5ByOrderByFechaGeneracionDesc());
        return "admin/panel";
    }

    @PostMapping("/usuarios")
    @Transactional
    public String crearUsuario(@RequestParam String username, @RequestParam String contrasena,
                               @RequestParam Rol rol,
                               RedirectAttributes redirect) {
        try {
            if (usuarios.existsByUsernameIgnoreCase(username)) {
                throw new IllegalStateException("El nombre de usuario ya existe");
            }
            if (username.isBlank()) throw new IllegalStateException("Ingresa un nombre de usuario");
            validarContrasena(contrasena);
            usuarios.save(new Usuario(username.trim(), passwordEncoder.encode(contrasena), rol));
            redirect.addFlashAttribute("success", "El usuario fue registrado correctamente.");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/administracion";
    }

    @PostMapping("/usuarios/{id}")
    @Transactional
    public String actualizarUsuario(@PathVariable Long id, @RequestParam Rol rol,
                                    @RequestParam EstadoUsuario estado, Authentication authentication,
                                    RedirectAttributes redirect) {
        Usuario usuario = buscarUsuario(id);
        if (usuario.getUsername().equalsIgnoreCase(authentication.getName())
                && (rol != Rol.ADMINISTRADOR || estado != EstadoUsuario.ACTIVO)) {
            redirect.addFlashAttribute("error", "Tu cuenta debe conservar el rol administrador y el estado activo durante la sesión.");
            return "redirect:/administracion";
        }
        usuario.cambiarRol(rol);
        usuario.setEstado(estado);
        redirect.addFlashAttribute("success", "El usuario fue actualizado.");
        return "redirect:/administracion";
    }

    @PostMapping("/usuarios/{id}/desactivar")
    @Transactional
    public String desactivarUsuario(@PathVariable Long id, Authentication authentication,
                                    RedirectAttributes redirect) {
        Usuario usuario = buscarUsuario(id);
        if (usuario.getUsername().equalsIgnoreCase(authentication.getName())) {
            redirect.addFlashAttribute("error", "No puedes desactivar tu propia cuenta mientras la utilizas.");
        } else {
            usuario.desactivar();
            redirect.addFlashAttribute("success", "El usuario fue desactivado.");
        }
        return "redirect:/administracion";
    }

    @PostMapping("/usuarios/{id}/eliminar")
    @Transactional
    public String eliminarUsuario(@PathVariable Long id, Authentication authentication,
                                  RedirectAttributes redirect) {
        try {
            Usuario usuario = buscarUsuario(id);
            if (usuario.getUsername().equalsIgnoreCase(authentication.getName())) {
                throw new IllegalStateException("No puedes eliminar tu propia cuenta mientras la utilizas");
            }
            boolean tieneActividad = estudiantes.existsByUsuarioIdUsuario(id)
                    || asistencias.existsByRegistradoPorIdUsuario(id)
                    || reportes.existsByGeneradoPorIdUsuario(id);
            if (tieneActividad) {
                throw new IllegalStateException("El usuario tiene actividad asociada; puedes desactivarlo, pero no eliminarlo");
            }
            usuarios.delete(usuario);
            redirect.addFlashAttribute("success", "El usuario fue eliminado.");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/administracion";
    }

    @GetMapping(value = "/reportes/exportar", produces = "text/csv")
    @Transactional
    public ResponseEntity<byte[]> exportar(@RequestParam(defaultValue = "USO") TipoReporte tipo,
                                           Authentication authentication) {
        Indicadores i = indicadores();
        String csv = crearCsv(tipo, i);
        usuarios.findByUsernameIgnoreCase(authentication.getName())
                .ifPresent(admin -> reportes.save(new Reporte(tipo,
                        "Reporte de " + tipo.name().toLowerCase(Locale.ROOT) + " exportado", admin)));
        String archivo = "reporte-" + tipo.name().toLowerCase(Locale.ROOT) + "-icpna.csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + archivo)
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    private String crearCsv(TipoReporte tipo, Indicadores i) {
        return "\uFEFF" + switch (tipo) {
            case USO -> "indicador;valor\n"
                    + "usuarios;" + i.usuarios() + "\n"
                    + "estudiantes;" + i.estudiantes() + "\n"
                    + "asesores;" + i.asesores() + "\n"
                    + "horarios;" + i.horarios() + "\n"
                    + "reservas;" + i.reservas() + "\n"
                    + "confirmadas;" + i.confirmadas() + "\n"
                    + "canceladas;" + i.canceladas() + "\n"
                    + "atendidas;" + i.atendidas() + "\n"
                    + "tasa_cancelacion;" + i.tasaCancelacion() + "%\n";
            case DEMANDA -> "tipo_asesoria;reservas\n"
                    + "Speaking;" + reservas.countByHorarioTipoAsesoria(TipoAsesoria.SPEAKING) + "\n"
                    + "Writing;" + reservas.countByHorarioTipoAsesoria(TipoAsesoria.WRITING) + "\n"
                    + "Administrativa;" + reservas.countByHorarioTipoAsesoria(TipoAsesoria.ADMINISTRATIVA) + "\n";
            case ASISTENCIA -> "resultado;total\n"
                    + "Asistio;" + i.asistencias() + "\n"
                    + "Tardanza;" + i.tardanzas() + "\n"
                    + "Inasistencia;" + i.inasistencias() + "\n"
                    + "Tasa_asistencia;" + i.tasaAsistencia() + "%\n";
        };
    }

    private Indicadores indicadores() {
        long totalReservas = reservas.count();
        long confirmadas = reservas.countByEstado(EstadoReserva.CONFIRMADA);
        long canceladas = reservas.countByEstado(EstadoReserva.CANCELADA);
        long atendidas = reservas.countByEstado(EstadoReserva.ATENDIDA);
        long asistencia = asistencias.countByEstadoAsistencia(EstadoAsistencia.ASISTIO);
        long tardanzas = asistencias.countByEstadoAsistencia(EstadoAsistencia.TARDANZA);
        long inasistencias = asistencias.countByEstadoAsistencia(EstadoAsistencia.INASISTENCIA);
        long controles = asistencia + tardanzas + inasistencias;
        return new Indicadores(usuarios.count(), estudiantes.count(), asesores.count(), horarios.count(),
                totalReservas, confirmadas, canceladas, atendidas, asistencia, tardanzas, inasistencias,
                porcentaje(asistencia + tardanzas, controles), porcentaje(canceladas, totalReservas));
    }

    private Usuario buscarUsuario(Long id) {
        return usuarios.findById(id).orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
    }
    private void validarContrasena(String contrasena) {
        if (contrasena == null || contrasena.length() < 8) {
            throw new IllegalStateException("La contraseña debe tener al menos 8 caracteres");
        }
    }
    private double porcentaje(long valor, long total) {
        return total == 0 ? 0 : Math.round(valor * 10000.0 / total) / 100.0;
    }

    public record Indicadores(long usuarios, long estudiantes, long asesores, long horarios,
                              long reservas, long confirmadas, long canceladas, long atendidas,
                              long asistencias, long tardanzas, long inasistencias,
                              double tasaAsistencia, double tasaCancelacion) {
    }
}
