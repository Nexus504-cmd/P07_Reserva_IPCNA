package pe.edu.icpna.mvc.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.LocalDateTime;

@Entity
@Table(name = "reserva")
public class Reserva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reserva")
    private Long idReserva;

    @Column(name = "fecha_reserva", nullable = false)
    private LocalDateTime fechaReserva;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoReserva estado;

    @Column(columnDefinition = "TEXT")
    private String observacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_estudiante", nullable = false)
    private Estudiante estudiante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_horario", nullable = false)
    private Horario horario;

    @Version
    private Long version;

    protected Reserva() {
    }

    public Reserva(Estudiante estudiante, Horario horario, String observacion) {
        this.estudiante = estudiante;
        this.horario = horario;
        this.observacion = observacion;
        this.estado = EstadoReserva.CONFIRMADA;
    }

    @PrePersist
    void prePersist() {
        if (fechaReserva == null) {
            fechaReserva = LocalDateTime.now();
        }
    }

    public void confirmar() { estado = EstadoReserva.CONFIRMADA; }

    public void cancelar(String motivo) {
        if (!estaActiva()) {
            throw new IllegalStateException("Solo una reserva confirmada puede cancelarse");
        }
        estado = EstadoReserva.CANCELADA;
        observacion = motivo;
    }

    public void reprogramar(Horario nuevoHorario) {
        if (!estaActiva()) {
            throw new IllegalStateException("Solo una reserva confirmada puede reprogramarse");
        }
        horario = nuevoHorario;
        fechaReserva = LocalDateTime.now();
        observacion = "Reserva reprogramada";
    }

    public void marcarAtendida() {
        if (!estaActiva()) {
            throw new IllegalStateException("La reserva no esta confirmada");
        }
        estado = EstadoReserva.ATENDIDA;
    }

    public boolean estaActiva() { return estado == EstadoReserva.CONFIRMADA; }

    public Long getIdReserva() { return idReserva; }
    public LocalDateTime getFechaReserva() { return fechaReserva; }
    public EstadoReserva getEstado() { return estado; }
    public String getObservacion() { return observacion; }
    public Estudiante getEstudiante() { return estudiante; }
    public Horario getHorario() { return horario; }
}
