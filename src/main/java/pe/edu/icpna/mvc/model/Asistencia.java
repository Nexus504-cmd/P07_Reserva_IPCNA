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
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "asistencia")
public class Asistencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asistencia")
    private Long idAsistencia;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_asistencia", nullable = false, length = 20)
    private EstadoAsistencia estadoAsistencia;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_reserva", nullable = false, unique = true)
    private Reserva reserva;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_personal", nullable = false)
    private Usuario registradoPor;

    protected Asistencia() {
    }

    public Asistencia(EstadoAsistencia estadoAsistencia, Reserva reserva, Usuario registradoPor) {
        this.estadoAsistencia = estadoAsistencia;
        this.reserva = reserva;
        this.registradoPor = registradoPor;
    }

    @PrePersist
    void prePersist() {
        if (fechaRegistro == null) {
            fechaRegistro = LocalDateTime.now();
        }
    }

    public void actualizarEstado(EstadoAsistencia estado, Usuario usuario) {
        estadoAsistencia = estado;
        registradoPor = usuario;
        fechaRegistro = LocalDateTime.now();
    }

    public Long getIdAsistencia() { return idAsistencia; }
    public EstadoAsistencia getEstadoAsistencia() { return estadoAsistencia; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public Reserva getReserva() { return reserva; }
    public Usuario getRegistradoPor() { return registradoPor; }
}
