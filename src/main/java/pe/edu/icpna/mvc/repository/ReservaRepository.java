package pe.edu.icpna.mvc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.icpna.mvc.model.EstadoReserva;
import pe.edu.icpna.mvc.model.Reserva;
import pe.edu.icpna.mvc.model.TipoAsesoria;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    List<Reserva> findByEstudianteUsuarioUsernameIgnoreCaseOrderByFechaReservaDesc(String username);
    List<Reserva> findAllByOrderByFechaReservaDesc();
    long countByEstado(EstadoReserva estado);
    long countByHorarioIdHorario(Long horarioId);
    long countByHorarioTipoAsesoria(TipoAsesoria tipoAsesoria);

    @Query("""
            select count(r) from Reserva r join r.horario h
            where r.estudiante.idEstudiante = :estudianteId
              and r.estado = :estado
              and h.fecha = :fecha
              and (:excluirReservaId is null or r.idReserva <> :excluirReservaId)
              and h.horaInicio < :fin
              and h.horaFin > :inicio
            """)
    long contarConflictos(@Param("estudianteId") Long estudianteId,
                          @Param("fecha") LocalDate fecha,
                          @Param("inicio") LocalTime inicio,
                          @Param("fin") LocalTime fin,
                          @Param("estado") EstadoReserva estado,
                          @Param("excluirReservaId") Long excluirReservaId);
}
