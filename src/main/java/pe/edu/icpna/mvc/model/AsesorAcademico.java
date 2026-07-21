package pe.edu.icpna.mvc.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "asesor_academico")
public class AsesorAcademico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asesor")
    private Long idAsesor;

    @Column(nullable = false, length = 80)
    private String nombres;

    @Column(nullable = false, length = 80)
    private String apellidos;

    @Column(nullable = false, length = 50)
    private String especialidad;

    @Column(nullable = false, unique = true, length = 100)
    private String correo;

    @Column(length = 15)
    private String telefono;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoAsesor estado;

    protected AsesorAcademico() {
    }

    public AsesorAcademico(String nombres, String apellidos, String especialidad,
                           String correo, String telefono) {
        actualizarDatos(nombres, apellidos, especialidad, correo, telefono);
        estado = EstadoAsesor.ACTIVO;
    }

    @PrePersist
    void prePersist() {
        if (estado == null) {
            estado = EstadoAsesor.ACTIVO;
        }
    }

    public void actualizarDatos(String nombres, String apellidos, String especialidad,
                                String correo, String telefono) {
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.especialidad = especialidad;
        this.correo = correo;
        this.telefono = telefono;
    }

    public void activar() { estado = EstadoAsesor.ACTIVO; }
    public void desactivar() { estado = EstadoAsesor.INACTIVO; }
    public String nombreCompleto() { return nombres + " " + apellidos; }

    public Long getIdAsesor() { return idAsesor; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public String getEspecialidad() { return especialidad; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
    public EstadoAsesor getEstado() { return estado; }
}
