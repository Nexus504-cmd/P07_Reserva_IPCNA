package pe.edu.icpna.mvc.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.icpna.mvc.model.EstadoHorario;
import pe.edu.icpna.mvc.model.Horario;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface HorarioRepository extends JpaRepository<Horario, Long> {
    List<Horario> findByFechaGreaterThanEqualOrderByFechaAscHoraInicioAsc(LocalDate fecha);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select h from Horario h where h.idHorario = :id")
    Optional<Horario> buscarBloqueado(@Param("id") Long id);

    @Query("""
            select count(h) from Horario h
            where h.asesor.idAsesor = :asesorId
              and h.fecha = :fecha
              and h.estado <> :cancelado
              and (:excluirId is null or h.idHorario <> :excluirId)
              and h.horaInicio < :fin
              and h.horaFin > :inicio
            """)
    long contarConflictos(@Param("asesorId") Long asesorId,
                          @Param("fecha") LocalDate fecha,
                          @Param("inicio") LocalTime inicio,
                          @Param("fin") LocalTime fin,
                          @Param("cancelado") EstadoHorario cancelado,
                          @Param("excluirId") Long excluirId);

    long countByEstado(EstadoHorario estado);
    boolean existsByAsesorIdAsesor(Long asesorId);
}
