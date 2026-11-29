package ar.edu.utn.sigab.web;

import ar.edu.utn.sigab.modelo.Usuario;
import ar.edu.utn.sigab.servicio.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;

@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession sesion = req.getSession(false);
        if (sesion != null && sesion.getAttribute(AuthFilter.SESION_USUARIO) != null) {
            redirigir(req, resp, "/inicio");
            return;
        }
        vista(req, resp, "login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String nombreUsuario = req.getParameter("nombreUsuario");
        Optional<Usuario> usuario = authService.login(nombreUsuario, req.getParameter("password"), req.getRemoteAddr());
        if (usuario.isEmpty()) {
            req.setAttribute("error", "Usuario o contraseña incorrectos.");
            req.setAttribute("nombreUsuario", nombreUsuario);
            vista(req, resp, "login");
            return;
        }

        // Sesión nueva al entrar, así nadie puede reusar un id de sesión de antes del login
        HttpSession vieja = req.getSession(false);
        if (vieja != null) {
            vieja.invalidate();
        }
        HttpSession sesion = req.getSession(true);
        sesion.setAttribute(AuthFilter.SESION_USUARIO, usuario.get());
        sesion.setAttribute(AuthFilter.SESION_CSRF, nuevoToken());
        redirigir(req, resp, "/inicio");
    }

    /** Token al azar que tienen que mandar todos los formularios POST (campo _csrf). */
    private static String nuevoToken() {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
