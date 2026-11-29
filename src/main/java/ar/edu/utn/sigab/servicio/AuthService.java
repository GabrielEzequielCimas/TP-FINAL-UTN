package ar.edu.utn.sigab.servicio;

import ar.edu.utn.sigab.config.Transaccion;
import ar.edu.utn.sigab.dao.AuditoriaDao;
import ar.edu.utn.sigab.dao.UsuarioDao;
import ar.edu.utn.sigab.modelo.Usuario;
import ar.edu.utn.sigab.util.PasswordUtil;

import java.util.Optional;

/** Login y logout del personal (R1). El del portal de estudiantes va aparte. */
public class AuthService {

    private final UsuarioDao usuarioDao = new UsuarioDao();
    private final AuditoriaDao auditoriaDao = new AuditoriaDao();

    /**
     * Devuelve el usuario con sus permisos si la contraseña es correcta y el usuario y su
     * rol están activos. Si no, devuelve vacío (sin decir cuál de las dos cosas falló).
     */
    public Optional<Usuario> login(String nombreUsuario, String password, String ip) {
        if (nombreUsuario == null || nombreUsuario.isBlank() || password == null || password.isEmpty()) {
            return Optional.empty();
        }

        Optional<Usuario> encontrado = Transaccion.consultar(con -> {
            Optional<Usuario> u = usuarioDao.buscarActivo(con, nombreUsuario.strip());
            if (u.isPresent()) {
                u.get().setPermisos(usuarioDao.permisosDelRol(con, u.get().getRolId()));
            }
            return u;
        });
        if (encontrado.isEmpty() || !PasswordUtil.verificar(password, encontrado.get().getPasswordHash())) {
            return Optional.empty();
        }

        Usuario usuario = encontrado.get();
        usuario.setPasswordHash(null); // ya no hace falta y no tiene que quedar en la sesión
        Transaccion.ejecutar(con -> {
            auditoriaDao.registrarUsuario(con, usuario.getUsuarioId(), "LOGIN", "usuario", "Ingreso desde " + ip);
            return null;
        });
        return Optional.of(usuario);
    }

    public void logout(Usuario usuario, String ip) {
        Transaccion.ejecutar(con -> {
            auditoriaDao.registrarUsuario(con, usuario.getUsuarioId(), "LOGOUT", "usuario", "Salida desde " + ip);
            return null;
        });
    }
}
