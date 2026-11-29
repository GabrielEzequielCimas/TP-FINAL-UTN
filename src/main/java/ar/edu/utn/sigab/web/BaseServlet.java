package ar.edu.utn.sigab.web;

import ar.edu.utn.sigab.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Clase madre de los servlets de SIGAB, con lo que usan todos. */
public abstract class BaseServlet extends HttpServlet {

    /** El usuario logueado. AuthFilter ya garantiza que hay uno (menos en /login). */
    protected Usuario usuarioActual(HttpServletRequest req) {
        return (Usuario) req.getSession().getAttribute(AuthFilter.SESION_USUARIO);
    }

    /** Muestra una JSP de WEB-INF/jsp, por ejemplo vista(req, resp, "inicio"). */
    protected void vista(HttpServletRequest req, HttpServletResponse resp, String nombre)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/" + nombre + ".jsp").forward(req, resp);
    }

    /** Redirige a una ruta de la app, por ejemplo redirigir(req, resp, "/inicio"). */
    protected void redirigir(HttpServletRequest req, HttpServletResponse resp, String ruta) throws IOException {
        resp.sendRedirect(req.getContextPath() + ruta);
    }
}
