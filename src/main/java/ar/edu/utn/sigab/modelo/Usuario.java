package ar.edu.utn.sigab.modelo;

import java.io.Serializable;
import java.util.Set;

/** Alguien del personal que usa el sistema (tabla usuario). Se guarda en la sesión al loguearse. */
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    private int usuarioId;
    private String legajo;
    private String nombre;
    private String apellido;
    private String email;
    private String nombreUsuario;
    // transient: no viaja si Tomcat guarda la sesión en disco
    private transient String passwordHash;
    private int rolId;
    private String rolNombre;
    private Set<String> permisos = Set.of();

    public boolean tienePermiso(String permiso) {
        return permisos.contains(permiso);
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    public String getLegajo() { return legajo; }
    public void setLegajo(String legajo) { this.legajo = legajo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public int getRolId() { return rolId; }
    public void setRolId(int rolId) { this.rolId = rolId; }
    public String getRolNombre() { return rolNombre; }
    public void setRolNombre(String rolNombre) { this.rolNombre = rolNombre; }
    public Set<String> getPermisos() { return permisos; }
    public void setPermisos(Set<String> permisos) { this.permisos = Set.copyOf(permisos); }
}
