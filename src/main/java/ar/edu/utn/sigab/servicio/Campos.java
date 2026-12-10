package ar.edu.utn.sigab.servicio;

import java.util.List;
import java.util.Locale;

/** limpia y valida lo que llega de los formularios */
final class Campos {

    private Campos() {
    }

    /** saca espacios de las puntas, vacio devuelve null */
    static String limpiar(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.strip();
        return limpio.isEmpty() ? null : limpio;
    }

    /** limpiar() pasando a mayusculas, para codigos */
    static String codigo(String valor) {
        String limpio = limpiar(valor);
        return limpio == null ? null : limpio.toUpperCase(Locale.ROOT);
    }

    static void obligatorio(List<String> errores, String valor, String campo, int largoMaximo) {
        if (valor == null) {
            errores.add("El campo " + campo + " es obligatorio.");
        } else {
            largo(errores, valor, campo, largoMaximo);
        }
    }

    static void largo(List<String> errores, String valor, String campo, int largoMaximo) {
        if (valor != null && valor.length() > largoMaximo) {
            errores.add("El campo " + campo + " admite hasta " + largoMaximo + " caracteres.");
        }
    }

    /** estado para filtrar listados, "activa", "inactiva", null todas */
    static String estadoFiltro(String estado) {
        return "activa".equals(estado) || "inactiva".equals(estado) ? estado : null;
    }

    /** igual que estadoFiltro() para tablas con "activo" e "inactivo" */
    static String estadoFiltroMasculino(String estado) {
        return "activo".equals(estado) || "inactivo".equals(estado) ? estado : null;
    }

    /** motivo de baja, obligatorio, hasta 255 caracteres */
    static String motivo(String motivo) {
        String limpio = limpiar(motivo);
        if (limpio == null) {
            throw new ValidacionException("Para dar de baja hay que indicar el motivo.");
        }
        if (limpio.length() > 255) {
            throw new ValidacionException("El motivo admite hasta 255 caracteres.");
        }
        return limpio;
    }
}
