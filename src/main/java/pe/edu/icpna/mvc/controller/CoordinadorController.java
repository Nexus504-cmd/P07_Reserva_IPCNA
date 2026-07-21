package pe.edu.icpna.mvc.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.icpna.mvc.model.AsesorAcademico;
import pe.edu.icpna.mvc.model.EstadoAsesor;
import pe.edu.icpna.mvc.model.EstadoHorario;
import pe.edu.icpna.mvc.model.Horario;
import pe.edu.icpna.mvc.model.Modalidad;
import pe.edu.icpna.mvc.model.TipoAsesoria;
import pe.edu.icpna.mvc.repository.AsesorAcademicoRepository;
import pe.edu.icpna.mvc.repository.HorarioRepository;
import pe.edu.icpna.mvc.repository.ReservaRepository;

import java.time.LocalDate;
import java.time.LocalTime;

@Controller
@RequestMapping("/coordinacion")
public class CoordinadorController {
    private final HorarioRepository horarios;
    private final AsesorAcademicoRepository asesores;
    private final ReservaRepository reservas;

    public CoordinadorController(HorarioRepository horarios, AsesorAcademicoRepository asesores,
                                 ReservaRepository reservas) {
        this.horarios = horarios;
        this.asesores = asesores;
        this.reservas = reservas;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public String panel(Model model) {
        var listaHorarios = horarios.findByFechaGreaterThanEqualOrderByFechaAscHoraInicioAsc(LocalDate.now());
        var listaAsesores = asesores.findAllByOrderByApellidosAscNombresAsc();
        model.addAttribute("horarios", listaHorarios);
        model.addAttribute("asesores", listaAsesores);
        model.addAttribute("horariosDisponibles", listaHorarios.stream().filter(Horario::tieneCupos).count());
        model.addAttribute("asesoresActivos", listaAsesores.stream()
                .filter(a -> a.getEstado() == EstadoAsesor.ACTIVO).count());
        return "coordinador/panel";
    }

    @GetMapping("/horarios/nuevo")
    public String nuevoHorario(Model model) {
        prepararHorario(model, null);
        return "coordinador/horario-form";
    }

    @GetMapping("/horarios/{id}/editar")
    @Transactional(readOnly = true)
    public String editarHorario(@PathVariable Long id, Model model) {
        prepararHorario(model, buscarHorario(id));
        return "coordinador/horario-form";
    }

    @PostMapping("/horarios/guardar")
    @Transactional
    public String guardarHorario(@RequestParam(required = false) Long id,
                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaInicio,
                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaFin,
                                 @RequestParam String sede, @RequestParam TipoAsesoria tipoAsesoria,
                                 @RequestParam Modalidad modalidad, @RequestParam int cuposTotales,
                                 @RequestParam Long asesorId, RedirectAttributes redirect) {
        try {
            validarHorario(id, fecha, horaInicio, horaFin, cuposTotales, asesorId);
            AsesorAcademico asesor = buscarAsesor(asesorId);
            if (id == null) {
                horarios.save(new Horario(fecha, horaInicio, horaFin, sede.trim(), tipoAsesoria,
                        modalidad, cuposTotales, asesor));
                redirect.addFlashAttribute("success", "La asesoría fue publicada correctamente.");
            } else {
                buscarHorario(id).actualizar(fecha, horaInicio, horaFin, sede.trim(), tipoAsesoria,
                        modalidad, cuposTotales, asesor);
                redirect.addFlashAttribute("success", "El horario de la asesoría fue actualizado.");
            }
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/coordinacion";
    }

    @PostMapping("/horarios/{id}/cancelar")
    @Transactional
    public String cancelarHorario(@PathVariable Long id, RedirectAttributes redirect) {
        buscarHorario(id).cancelar();
        redirect.addFlashAttribute("success", "La asesoría fue cancelada.");
        return "redirect:/coordinacion";
    }

    @PostMapping("/horarios/{id}/eliminar")
    @Transactional
    public String eliminarHorario(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            Horario horario = buscarHorario(id);
            if (reservas.countByHorarioIdHorario(id) > 0) {
                throw new IllegalStateException("El horario tiene reservas asociadas; puedes cancelarlo, pero no eliminarlo");
            }
            horarios.delete(horario);
            redirect.addFlashAttribute("success", "El horario fue eliminado.");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/coordinacion";
    }

    @GetMapping("/asesores/nuevo")
    public String nuevoAsesor(Model model) {
        model.addAttribute("asesor", null);
        return "coordinador/asesor-form";
    }

    @GetMapping("/asesores/{id}/editar")
    @Transactional(readOnly = true)
    public String editarAsesor(@PathVariable Long id, Model model) {
        model.addAttribute("asesor", buscarAsesor(id));
        return "coordinador/asesor-form";
    }

    @PostMapping("/asesores/guardar")
    @Transactional
    public String guardarAsesor(@RequestParam(required = false) Long id,
                                @RequestParam String nombres, @RequestParam String apellidos,
                                @RequestParam String especialidad, @RequestParam String correo,
                                @RequestParam(required = false) String telefono,
                                RedirectAttributes redirect) {
        try {
            boolean correoDuplicado = id == null
                    ? asesores.existsByCorreoIgnoreCase(correo)
                    : asesores.existsByCorreoIgnoreCaseAndIdAsesorNot(correo, id);
            if (correoDuplicado) throw new IllegalStateException("El correo del asesor ya está registrado");
            if (id == null) {
                asesores.save(new AsesorAcademico(nombres.trim(), apellidos.trim(), especialidad.trim(),
                        correo.trim().toLowerCase(), normalize(telefono)));
                redirect.addFlashAttribute("success", "El asesor académico fue registrado.");
            } else {
                buscarAsesor(id).actualizarDatos(nombres.trim(), apellidos.trim(), especialidad.trim(),
                        correo.trim().toLowerCase(), normalize(telefono));
                redirect.addFlashAttribute("success", "La información del asesor fue actualizada.");
            }
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/coordinacion";
    }

    @PostMapping("/asesores/{id}/desactivar")
    @Transactional
    public String desactivarAsesor(@PathVariable Long id, RedirectAttributes redirect) {
        buscarAsesor(id).desactivar();
        redirect.addFlashAttribute("success", "El asesor fue desactivado.");
        return "redirect:/coordinacion";
    }

    @PostMapping("/asesores/{id}/eliminar")
    @Transactional
    public String eliminarAsesor(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            AsesorAcademico asesor = buscarAsesor(id);
            if (horarios.existsByAsesorIdAsesor(id)) {
                throw new IllegalStateException("El asesor tiene horarios asignados; puedes desactivarlo, pero no eliminarlo");
            }
            asesores.delete(asesor);
            redirect.addFlashAttribute("success", "El asesor fue eliminado.");
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/coordinacion";
    }

    private void validarHorario(Long id, LocalDate fecha, LocalTime inicio, LocalTime fin,
                                int cupos, Long asesorId) {
        if (!fin.isAfter(inicio)) throw new IllegalStateException("La hora final debe ser posterior");
        if (cupos < 1) throw new IllegalStateException("Debe existir al menos un cupo");
        AsesorAcademico asesor = buscarAsesor(asesorId);
        if (asesor.getEstado() != EstadoAsesor.ACTIVO) throw new IllegalStateException("El asesor está inactivo");
        if (horarios.contarConflictos(asesorId, fecha, inicio, fin, EstadoHorario.CANCELADO, id) > 0) {
            throw new IllegalStateException("El asesor ya tiene un horario superpuesto");
        }
    }

    private void prepararHorario(Model model, Horario horario) {
        model.addAttribute("horario", horario);
        model.addAttribute("asesores", asesores.findAllByOrderByApellidosAscNombresAsc().stream()
                .filter(a -> a.getEstado() == EstadoAsesor.ACTIVO).toList());
    }

    private Horario buscarHorario(Long id) {
        return horarios.findById(id).orElseThrow(() -> new IllegalArgumentException("Horario no encontrado"));
    }
    private AsesorAcademico buscarAsesor(Long id) {
        return asesores.findById(id).orElseThrow(() -> new IllegalArgumentException("Asesor no encontrado"));
    }
    private String normalize(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
