package pe.edu.icpna.mvc.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HorarioTest {
    private final AsesorAcademico asesor = new AsesorAcademico(
            "Andrea", "Salazar", "Writing", "andrea@example.com", "999999999");

    @Test
    void debeConsumirYLiberarCuposActualizandoElEstado() {
        Horario horario = crearHorario(2);

        horario.reservarCupo();
        horario.reservarCupo();

        assertEquals(0, horario.getCuposDisponibles());
        assertEquals(EstadoHorario.COMPLETO, horario.getEstado());
        assertThrows(IllegalStateException.class, horario::reservarCupo);

        horario.liberarCupo();
        assertEquals(1, horario.getCuposDisponibles());
        assertEquals(EstadoHorario.DISPONIBLE, horario.getEstado());
    }

    @Test
    void debeDetectarSuperposicionSinBloquearHorariosContiguos() {
        Horario horario = crearHorario(5);

        assertTrue(horario.seSuperpone(LocalTime.of(9, 30), LocalTime.of(10, 30)));
        assertFalse(horario.seSuperpone(LocalTime.of(10, 0), LocalTime.of(11, 0)));
        assertFalse(horario.seSuperpone(LocalTime.of(8, 0), LocalTime.of(9, 0)));
    }

    @Test
    void debeRechazarRangoHorarioInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Horario(
                LocalDate.now().plusDays(1), LocalTime.of(10, 0), LocalTime.of(9, 0),
                "Lima Centro", TipoAsesoria.WRITING, Modalidad.PRESENCIAL, 2, asesor));
    }

    private Horario crearHorario(int cupos) {
        return new Horario(LocalDate.now().plusDays(1), LocalTime.of(9, 0), LocalTime.of(10, 0),
                "Lima Centro", TipoAsesoria.WRITING, Modalidad.PRESENCIAL, cupos, asesor);
    }
}
