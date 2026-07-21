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
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "horario")
public class Horario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_horario")
    private Long idHorario;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @Column(nullable = false, length = 50)
    private String sede;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_asesoria", nullable = false, length = 30)
    private TipoAsesoria tipoAsesoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Modalidad modalidad;

    @Column(name = "cupos_totales", nullable = false)
    private int cuposTotales;

    @Column(name = "cupos_disponibles", nullable = false)
    private int cuposDisponibles;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoHorario estado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_asesor", nullable = false)
    private AsesorAcademico asesor;

    @Version
    private Long version;

    protected Horario() {
    }

    public Horario(LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String sede,
                   TipoAsesoria tipoAsesoria, Modalidad modalidad, int cuposTotales,
                   AsesorAcademico asesor) {
        actualizar(fecha, horaInicio, horaFin, sede, tipoAsesoria, modalidad, cuposTotales, asesor);
        this.cuposDisponibles = cuposTotales;
        this.estado = EstadoHorario.DISPONIBLE;
    }

    public void actualizar(LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String sede,
                           TipoAsesoria tipoAsesoria, Modalidad modalidad, int cuposTotales,
                           AsesorAcademico asesor) {
        if (!horaFin.isAfter(horaInicio)) {
            throw new IllegalArgumentException("La hora de fin debe ser posterior a la hora de inicio");
        }
        if (cuposTotales < 1) {
            throw new IllegalArgumentException("Debe existir al menos un cupo");
        }
        int ocupados = this.cuposTotales > 0 ? this.cuposTotales - this.cuposDisponibles : 0;
        if (cuposTotales < ocupados) {
            throw new IllegalArgumentException("Los cupos totales no pueden ser menores a las reservas activas");
        }
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.sede = sede;
        this.tipoAsesoria = tipoAsesoria;
        this.modalidad = modalidad;
        this.cuposTotales = cuposTotales;
        this.cuposDisponibles = cuposTotales - ocupados;
        this.asesor = asesor;
        if (estado != EstadoHorario.CANCELADO) {
            estado = cuposDisponibles > 0 ? EstadoHorario.DISPONIBLE : EstadoHorario.COMPLETO;
        }
    }

    public boolean tieneCupos() {
        return estado == EstadoHorario.DISPONIBLE && cuposDisponibles > 0;
    }

    public void reservarCupo() {
        if (!tieneCupos()) {
            throw new IllegalStateException("El horario no tiene cupos disponibles");
        }
        cuposDisponibles--;
        if (cuposDisponibles == 0) {
            estado = EstadoHorario.COMPLETO;
        }
    }

    public void liberarCupo() {
        if (cuposDisponibles < cuposTotales) {
            cuposDisponibles++;
        }
        if (estado != EstadoHorario.CANCELADO) {
            estado = EstadoHorario.DISPONIBLE;
        }
    }

    public void cancelar() {
        estado = EstadoHorario.CANCELADO;
    }

    public boolean estaVigente() {
        return LocalDateTime.of(fecha, horaInicio).isAfter(LocalDateTime.now())
                && estado != EstadoHorario.CANCELADO;
    }

    public boolean seSuperpone(LocalTime inicio, LocalTime fin) {
        return horaInicio.isBefore(fin) && horaFin.isAfter(inicio);
    }

    public Long getIdHorario() { return idHorario; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public String getSede() { return sede; }
    public TipoAsesoria getTipoAsesoria() { return tipoAsesoria; }
    public Modalidad getModalidad() { return modalidad; }
    public int getCuposTotales() { return cuposTotales; }
    public int getCuposDisponibles() { return cuposDisponibles; }
    public EstadoHorario getEstado() { return estado; }
    public AsesorAcademico getAsesor() { return asesor; }
}
