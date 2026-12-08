package ar.edu.utn.sigab.web;

import ar.edu.utn.sigab.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/** clase madre de los servlets de sigab, lo comun a todos */
public abstract class BaseServlet extends HttpServlet {

    /** usuario logueado, AuthFilter garantiza que hay uno (menos en /login) */
    protected Usuario usuarioActual(HttpServletRequest req) {
        return (Usuario) req.getSession().getAttribute(AuthFilter.SESION_USUARIO);
    }

    /** muestra una jsp de WEB-INF/jsp, ej vista(req, resp, "inicio") */
    protected void vista(HttpServletRequest req, HttpServletResponse resp, String nombre)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/" + nombre + ".jsp").forward(req, resp);
    }

    /** redirige a una ruta de la app, ej redirigir(req, resp, "/inicio") */
    protected void redirigir(HttpServletRequest req, HttpServletResponse resp, String ruta) throws IOException {
        resp.sendRedirect(req.getContextPath() + ruta);
    }

    /**
     * mensaje para la proxima pagina despues de un redirect, lo muestra y borra encabezado.jspf
     * tipo es el color de alerta de bootstrap, "success", "danger"...
     */
    protected void mensajeFlash(HttpServletRequest req, String tipo, String texto) {
        req.getSession().setAttribute("flash", Map.of("tipo", tipo, "texto", texto));
    }

    /** parametro como entero, null si falta o no es numero */
    protected Integer parametroEntero(HttpServletRequest req, String nombre) {
        String valor = req.getParameter(nombre);
        if (valor == null) {
            return null;
        }
        try {
            return Integer.valueOf(valor.strip());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
