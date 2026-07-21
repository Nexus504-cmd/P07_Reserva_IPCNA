package pe.edu.icpna.mvc.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservaTest {
    @Test
    void debeCancelarSoloUnaReservaActiva() {
        Reserva reserva = new Reserva(estudiante(), horario(9), "Practicar speaking");

        reserva.cancelar("Cambio de disponibilidad");

        assertFalse(reserva.estaActiva());
        assertEquals(EstadoReserva.CANCELADA, reserva.getEstado());
        assertEquals("Cambio de disponibilidad", reserva.getObservacion());
        assertThrows(IllegalStateException.class, () -> reserva.cancelar("Segundo intento"));
    }

    @Test
    void debeReprogramarUnaReservaConfirmada() {
        Reserva reserva = new Reserva(estudiante(), horario(9), null);
        Horario nuevoHorario = horario(11);

        reserva.reprogramar(nuevoHorario);

        assertTrue(reserva.estaActiva());
        assertSame(nuevoHorario, reserva.getHorario());
        assertEquals("Reserva reprogramada", reserva.getObservacion());
    }

    @Test
    void debeMarcarAtendidaUnaReservaConfirmada() {
        Reserva reserva = new Reserva(estudiante(), horario(15), null);

        reserva.marcarAtendida();

        assertEquals(EstadoReserva.ATENDIDA, reserva.getEstado());
        assertFalse(reserva.estaActiva());
    }

    private Estudiante estudiante() {
        Usuario usuario = new Usuario("student", "$2a$10$prueba", Rol.ESTUDIANTE);
        return new Estudiante("U20260001", "Valeria", "Mendoza", "valeria@example.com", "999999999", usuario);
    }

    private Horario horario(int hora) {
        AsesorAcademico asesor = new AsesorAcademico(
                "Michael", "Torres", "Speaking", "michael" + hora + "@example.com", "988100100");
        return new Horario(LocalDate.now().plusDays(2), LocalTime.of(hora, 0), LocalTime.of(hora + 1, 0),
                "Lima Centro", TipoAsesoria.SPEAKING, Modalidad.PRESENCIAL, 5, asesor);
    }
}
