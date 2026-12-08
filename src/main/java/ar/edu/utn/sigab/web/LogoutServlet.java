package ar.edu.utn.sigab.web;

import ar.edu.utn.sigab.servicio.AuthService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** cierra la sesion*/
@WebServlet("/logout")
public class LogoutServlet extends BaseServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        authService.logout(usuarioActual(req), req.getRemoteAddr());
        req.getSession().invalidate();
        redirigir(req, resp, "/login");
    }
}
