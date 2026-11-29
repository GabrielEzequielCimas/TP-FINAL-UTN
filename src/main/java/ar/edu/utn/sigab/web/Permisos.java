package ar.edu.utn.sigab.web;

import java.util.Map;

/**
 * Qué permiso (de la tabla permiso) hace falta para entrar a cada ruta.
 * Las rutas que no están acá solo piden haber iniciado sesión.
 *
 * Cuando sumen un módulo, agregan su ruta, por ejemplo:
 *   Map.entry("/carreras", "ACADEMICO_ADMINISTRAR")
 * y vale también para las subrutas (/carreras/editar, etc.).
 */
public final class Permisos {

    private static final Map<String, String> POR_RUTA = Map.ofEntries(
            // Todavía no hay módulos con permiso propio
    );

    private Permisos() {
    }

    /** El permiso que pide la ruta, o null si alcanza con estar logueado. */
    public static String requeridoPara(String ruta) {
        for (Map.Entry<String, String> e : POR_RUTA.entrySet()) {
            if (ruta.equals(e.getKey()) || ruta.startsWith(e.getKey() + "/")) {
                return e.getValue();
            }
        }
        return null;
    }
}
