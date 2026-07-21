package pe.edu.icpna.mvc.controller;

import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pe.edu.icpna.mvc.repository.AsesorAcademicoRepository;
import pe.edu.icpna.mvc.repository.EstudianteRepository;
import pe.edu.icpna.mvc.repository.HorarioRepository;
import pe.edu.icpna.mvc.repository.ReservaRepository;

import java.time.LocalDate;

@Controller
public class HomeController {
    private final EstudianteRepository estudiantes;
    private final AsesorAcademicoRepository asesores;
    private final HorarioRepository horarios;
    private final ReservaRepository reservas;

    public HomeController(EstudianteRepository estudiantes, AsesorAcademicoRepository asesores,
                          HorarioRepository horarios, ReservaRepository reservas) {
        this.estudiantes = estudiantes;
        this.asesores = asesores;
        this.horarios = horarios;
        this.reservas = reservas;
    }

    @GetMapping("/")
    @Transactional(readOnly = true)
    public String inicio(Model model) {
        model.addAttribute("totalEstudiantes", estudiantes.count());
        model.addAttribute("totalAsesores", asesores.count());
        model.addAttribute("totalHorarios", horarios.count());
        model.addAttribute("totalReservas", reservas.count());
        model.addAttribute("proximosHorarios", horarios
                .findByFechaGreaterThanEqualOrderByFechaAscHoraInicioAsc(LocalDate.now())
                .stream()
                .filter(horario -> horario.tieneCupos() && horario.estaVigente())
                .limit(2)
                .toList());
        return "index";
    }
}
