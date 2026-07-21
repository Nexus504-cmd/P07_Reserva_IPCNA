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

import java.time.LocalDateTime;

@Entity
@Table(name = "reporte")
public class Reporte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reporte")
    private Long idReporte;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_reporte", nullable = false, length = 50)
    private TipoReporte tipoReporte;

    @Column(name = "fecha_generacion", nullable = false)
    private LocalDateTime fechaGeneracion;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario generadoPor;

    protected Reporte() {
    }

    public Reporte(TipoReporte tipoReporte, String descripcion, Usuario generadoPor) {
        this.tipoReporte = tipoReporte;
        this.descripcion = descripcion;
        this.generadoPor = generadoPor;
    }

    @PrePersist
    void prePersist() {
        if (fechaGeneracion == null) {
            fechaGeneracion = LocalDateTime.now();
        }
    }

    public Long getIdReporte() { return idReporte; }
    public TipoReporte getTipoReporte() { return tipoReporte; }
    public LocalDateTime getFechaGeneracion() { return fechaGeneracion; }
    public String getDescripcion() { return descripcion; }
    public Usuario getGeneradoPor() { return generadoPor; }
}
