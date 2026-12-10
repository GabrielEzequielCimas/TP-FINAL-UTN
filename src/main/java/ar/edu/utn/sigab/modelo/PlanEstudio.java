package ar.edu.utn.sigab.modelo;

/** plan de estudio de una carrera, tabla plan_estudio */
public class PlanEstudio {

    private int planEstudioId;
    private String codigo;
    private String nombre;
    // Integer, si no eligen carrera o el año no es numero queda null y lo marca la validacion
    private Integer carreraId;
    private Integer anioVigencia;
    private String estado = "activo";

    // datos de la carrera para mostrar, no se guardan
    private String carreraCodigo;
    private String carreraNombre;
    private int cantidadMaterias;

    /** true si todavia no se guardo, sin id */
    public boolean isNuevo() {
        return planEstudioId == 0;
    }

    public boolean isActivo() {
        return "activo".equals(estado);
    }

    public int getPlanEstudioId() { return planEstudioId; }
    public void setPlanEstudioId(int planEstudioId) { this.planEstudioId = planEstudioId; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Integer getCarreraId() { return carreraId; }
    public void setCarreraId(Integer carreraId) { this.carreraId = carreraId; }
    public Integer getAnioVigencia() { return anioVigencia; }
    public void setAnioVigencia(Integer anioVigencia) { this.anioVigencia = anioVigencia; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getCarreraCodigo() { return carreraCodigo; }
    public void setCarreraCodigo(String carreraCodigo) { this.carreraCodigo = carreraCodigo; }
    public String getCarreraNombre() { return carreraNombre; }
    public void setCarreraNombre(String carreraNombre) { this.carreraNombre = carreraNombre; }
    public int getCantidadMaterias() { return cantidadMaterias; }
    public void setCantidadMaterias(int cantidadMaterias) { this.cantidadMaterias = cantidadMaterias; }
}
