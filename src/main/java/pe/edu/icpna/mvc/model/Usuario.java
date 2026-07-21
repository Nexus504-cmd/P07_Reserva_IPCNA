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

import java.time.LocalDateTime;

@Entity
@Table(name = "usuario")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 255)
    private String contrasena;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Rol rol;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoUsuario estado;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    protected Usuario() {
    }

    public Usuario(String username, String contrasena, Rol rol) {
        this.username = username;
        this.contrasena = contrasena;
        this.rol = rol;
        this.estado = EstadoUsuario.ACTIVO;
    }

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
        if (estado == null) {
            estado = EstadoUsuario.ACTIVO;
        }
    }

    public void activar() {
        estado = EstadoUsuario.ACTIVO;
    }

    public void bloquear() {
        estado = EstadoUsuario.BLOQUEADO;
    }

    public void desactivar() {
        estado = EstadoUsuario.INACTIVO;
    }

    public void cambiarRol(Rol nuevoRol) {
        rol = nuevoRol;
    }

    public void cambiarContrasena(String nuevaContrasena) {
        contrasena = nuevaContrasena;
    }

    public Long getIdUsuario() { return idUsuario; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getContrasena() { return contrasena; }
    public Rol getRol() { return rol; }
    public EstadoUsuario getEstado() { return estado; }
    public void setEstado(EstadoUsuario estado) { this.estado = estado; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
}
