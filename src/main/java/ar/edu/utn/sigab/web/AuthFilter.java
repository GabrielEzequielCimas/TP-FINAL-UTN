package ar.edu.utn.sigab.web;

import ar.edu.utn.sigab.modelo.Usuario;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Pasa antes de cada pedido:
 *  - pone todo en UTF-8,
 *  - si no hay sesión iniciada manda al login (menos /login y los archivos estáticos),
 *  - en los POST controla el token CSRF,
 *  - controla que el rol tenga el permiso que pide la ruta (ver {@link Permisos}).
 */
@WebFilter("/*")
public class AuthFilter extends HttpFilter {

    public static final String SESION_USUARIO = "usuario";
    public static final String SESION_CSRF = "csrf";
    public static final String PARAM_CSRF = "_csrf";

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String ruta = req.getRequestURI().substring(req.getContextPath().length());
        if (esPublica(ruta)) {
            chain.doFilter(req, resp);
            return;
        }

        HttpSession sesion = req.getSession(false);
        Usuario usuario = sesion == null ? null : (Usuario) sesion.getAttribute(SESION_USUARIO);
        if (usuario == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if ("POST".equals(req.getMethod())) {
            String token = (String) sesion.getAttribute(SESION_CSRF);
            if (token == null || !token.equals(req.getParameter(PARAM_CSRF))) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "El formulario venció o no es válido. Volvé a cargar la página.");
                return;
            }
        }

        String permiso = Permisos.requeridoPara(ruta);
        if (permiso != null && !usuario.tienePermiso(permiso)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Tu rol no tiene permiso para entrar acá.");
            return;
        }

        // Que el navegador no guarde páginas con datos de la sesión
        resp.setHeader("Cache-Control", "no-store");
        chain.doFilter(req, resp);
    }

    private static boolean esPublica(String ruta) {
        return ruta.equals("/login") || ruta.startsWith("/css/") || ruta.equals("/favicon.ico");
    }
}
