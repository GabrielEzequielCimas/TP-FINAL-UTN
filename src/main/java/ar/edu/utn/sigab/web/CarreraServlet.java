package ar.edu.utn.sigab.web;

import ar.edu.utn.sigab.modelo.Carrera;
import ar.edu.utn.sigab.servicio.CarreraService;
import ar.edu.utn.sigab.servicio.ValidacionException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

/**
 * abm de carreras
 *  get  /carreras                      listado, filtros q y estado
 *  get  /carreras?accion=nueva         formulario vacio
 *  get  /carreras?accion=editar&id=n   formulario con la carrera
 *  post /carreras  accion=guardar | baja | reactivar
 * post ok redirige al listado con mensaje, post-redirect-get
 */
@WebServlet("/carreras")
public class CarreraServlet extends BaseServlet {

    private final CarreraService carreraService = new CarreraService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accion = req.getParameter("accion");
        if ("nueva".equals(accion)) {
            mostrarFormulario(req, resp, new Carrera());
        } else if ("editar".equals(accion)) {
            Integer id = parametroEntero(req, "id");
            Optional<Carrera> carrera = id == null ? Optional.empty() : carreraService.buscar(id);
            if (carrera.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            mostrarFormulario(req, resp, carrera.get());
        } else {
            String q = req.getParameter("q");
            String estado = req.getParameter("estado");
            req.setAttribute("carreras", carreraService.listar(q, estado));
            req.setAttribute("q", q);
            req.setAttribute("estado", estado);
            vista(req, resp, "carreras/lista");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int usuarioId = usuarioActual(req).getUsuarioId();
        String accion = req.getParameter("accion");
        if ("guardar".equals(accion)) {
            Carrera carrera = leerFormulario(req);
            boolean nueva = carrera.isNueva();
            try {
                carreraService.guardar(carrera, usuarioId);
            } catch (ValidacionException e) {
                req.setAttribute("errores", e.getErrores());
                mostrarFormulario(req, resp, carrera);
                return;
            }
            mensajeFlash(req, "success", "Carrera " + carrera.getCodigo() + (nueva ? " creada." : " modificada."));
        } else if ("baja".equals(accion) || "reactivar".equals(accion)) {
            Integer id = parametroEntero(req, "id");
            if (id == null) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            try {
                if ("baja".equals(accion)) {
                    carreraService.darDeBaja(id, req.getParameter("motivo"), usuarioId);
                    mensajeFlash(req, "success", "Carrera dada de baja.");
                } else {
                    carreraService.reactivar(id, usuarioId);
                    mensajeFlash(req, "success", "Carrera reactivada.");
                }
            } catch (ValidacionException e) {
                mensajeFlash(req, "danger", e.getMessage());
            }
        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        redirigir(req, resp, "/carreras");
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, Carrera carrera)
            throws ServletException, IOException {
        req.setAttribute("carrera", carrera);
        vista(req, resp, "carreras/form");
    }

    private Carrera leerFormulario(HttpServletRequest req) {
        Carrera c = new Carrera();
        Integer id = parametroEntero(req, "id");
        c.setCarreraId(id == null ? 0 : id);
        c.setCodigo(req.getParameter("codigo"));
        c.setNombre(req.getParameter("nombre"));
        c.setDuracionAnios(parametroEntero(req, "duracionAnios"));
        c.setDescripcion(req.getParameter("descripcion"));
        return c;
    }
}
