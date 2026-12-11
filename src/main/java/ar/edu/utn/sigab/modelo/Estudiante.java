package ar.edu.utn.sigab.modelo;

/** estudiante de la facultad, tabla estudiante */
public class Estudiante {

    private int estudianteId;
    private String legajo;
    private String nombre;
    private String apellido;
    private String dni;
    private String email;
    private String telefono;
    // la carrera sale del plan
    private Integer planEstudioId;
    private String estado = "activo";

    // datos del plan y la carrera para mostrar, no se guardan
    private String planCodigo;
    private String planNombre;
    private int carreraId;
    private String carreraCodigo;
    private String carreraNombre;

    /** true si todavia no se guardo, sin id */
    public boolean isNuevo() {
        return estudianteId == 0;
    }

    public boolean isActivo() {
        return "activo".equals(estado);
    }

    public String getNombreCompleto() {
        return apellido + ", " + nombre;
    }

    public int getEstudianteId() { return estudianteId; }
    public void setEstudianteId(int estudianteId) { this.estudianteId = estudianteId; }
    public String getLegajo() { return legajo; }
    public void setLegajo(String legajo) { this.legajo = legajo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public Integer getPlanEstudioId() { return planEstudioId; }
    public void setPlanEstudioId(Integer planEstudioId) { this.planEstudioId = planEstudioId; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getPlanCodigo() { return planCodigo; }
    public void setPlanCodigo(String planCodigo) { this.planCodigo = planCodigo; }
    public String getPlanNombre() { return planNombre; }
    public void setPlanNombre(String planNombre) { this.planNombre = planNombre; }
    public int getCarreraId() { return carreraId; }
    public void setCarreraId(int carreraId) { this.carreraId = carreraId; }
    public String getCarreraCodigo() { return carreraCodigo; }
    public void setCarreraCodigo(String carreraCodigo) { this.carreraCodigo = carreraCodigo; }
    public String getCarreraNombre() { return carreraNombre; }
    public void setCarreraNombre(String carreraNombre) { this.carreraNombre = carreraNombre; }
}
