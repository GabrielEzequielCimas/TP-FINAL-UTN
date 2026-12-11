package ar.edu.utn.sigab.web;

import java.util.Map;

/**
 * permiso (tabla permiso) que pide cada ruta
 * rutas que no estan aca solo piden sesion iniciada
 *
 * al sumar un modulo agregar su ruta con Map.entry(...), vale tambien para
 * subrutas (/carreras/editar, etc)
 */
public final class Permisos {

    private static final Map<String, String> POR_RUTA = Map.ofEntries(
            Map.entry("/carreras", "ACADEMICO_ADMINISTRAR"),
            Map.entry("/materias", "ACADEMICO_ADMINISTRAR"),
            Map.entry("/planes", "ACADEMICO_ADMINISTRAR"),
            Map.entry("/estudiantes", "ACADEMICO_ADMINISTRAR")
    );

    private Permisos() {
    }

    /** permiso que pide la ruta, null si alcanza con estar logueado */
    public static String requeridoPara(String ruta) {
        for (Map.Entry<String, String> e : POR_RUTA.entrySet()) {
            if (ruta.equals(e.getKey()) || ruta.startsWith(e.getKey() + "/")) {
                return e.getValue();
            }
        }
        return null;
    }
}
