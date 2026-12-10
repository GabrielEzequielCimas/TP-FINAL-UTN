package ar.edu.utn.sigab.modelo;

/** materia asignada a un plan con su año, tabla plan_estudio_materia */
public class PlanEstudioMateria {

    private int planEstudioId;
    private int materiaId;
    private String materiaCodigo;
    private String materiaNombre;
    private int anioNivel;
    private String estado = "activo";

    public boolean isActivo() {
        return "activo".equals(estado);
    }

    public int getPlanEstudioId() { return planEstudioId; }
    public void setPlanEstudioId(int planEstudioId) { this.planEstudioId = planEstudioId; }
    public int getMateriaId() { return materiaId; }
    public void setMateriaId(int materiaId) { this.materiaId = materiaId; }
    public String getMateriaCodigo() { return materiaCodigo; }
    public void setMateriaCodigo(String materiaCodigo) { this.materiaCodigo = materiaCodigo; }
    public String getMateriaNombre() { return materiaNombre; }
    public void setMateriaNombre(String materiaNombre) { this.materiaNombre = materiaNombre; }
    public int getAnioNivel() { return anioNivel; }
    public void setAnioNivel(int anioNivel) { this.anioNivel = anioNivel; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
