package ar.edu.utn.sigab.modelo;

/** carrera de la facultad, tabla carrera */
public class Carrera {

    private int carreraId;
    private String codigo;
    private String nombre;
    // Integer y no int, si escriben algo que no es numero queda null, lo marca la validacion
    private Integer duracionAnios;
    private String descripcion;
    private String estado = "activa";

    /** true si todavia no se guardo, sin id */
    public boolean isNueva() {
        return carreraId == 0;
    }

    public boolean isActiva() {
        return "activa".equals(estado);
    }

    public int getCarreraId() { return carreraId; }
    public void setCarreraId(int carreraId) { this.carreraId = carreraId; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Integer getDuracionAnios() { return duracionAnios; }
    public void setDuracionAnios(Integer duracionAnios) { this.duracionAnios = duracionAnios; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
