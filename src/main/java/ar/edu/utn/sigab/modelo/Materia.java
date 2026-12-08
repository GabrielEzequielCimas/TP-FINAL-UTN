package ar.edu.utn.sigab.modelo;

/** tabla materia, carrera y año salen del plan de estudio */
public class Materia {

    private int materiaId;
    private String codigo;
    private String nombre;
    private String descripcion;
    private String estado = "activa";

    /** true si todavia no se guardo, sin id */
    public boolean isNueva() {
        return materiaId == 0;
    }

    public boolean isActiva() {
        return "activa".equals(estado);
    }

    public int getMateriaId() { return materiaId; }
    public void setMateriaId(int materiaId) { this.materiaId = materiaId; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
