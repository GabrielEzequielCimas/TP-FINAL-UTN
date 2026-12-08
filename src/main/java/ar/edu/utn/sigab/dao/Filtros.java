package ar.edu.utn.sigab.dao;

/** arma los where de los listados */
final class Filtros {

    private Filtros() {
    }

    static String contiene(String texto) {
        String escapado = texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + escapado + "%";
    }
}
