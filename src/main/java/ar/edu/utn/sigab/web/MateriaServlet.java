package ar.edu.utn.sigab.web;

import ar.edu.utn.sigab.modelo.Materia;
import ar.edu.utn.sigab.servicio.MateriaService;
import ar.edu.utn.sigab.servicio.ValidacionException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

/**
 * abm de materias, igual que {@link CarreraServlet}
 *  get  /materias, ?accion=nueva, ?accion=editar&id=n
 *  post /materias  accion=guardar | baja | reactivar
 */
@WebServlet("/materias")
public class MateriaServlet extends BaseServlet {

    private final MateriaService materiaService = new MateriaService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accion = req.getParameter("accion");
        if ("nueva".equals(accion)) {
            mostrarFormulario(req, resp, new Materia());
        } else if ("editar".equals(accion)) {
            Integer id = parametroEntero(req, "id");
            Optional<Materia> materia = id == null ? Optional.empty() : materiaService.buscar(id);
            if (materia.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            mostrarFormulario(req, resp, materia.get());
        } else {
            String q = req.getParameter("q");
            String estado = req.getParameter("estado");
            req.setAttribute("materias", materiaService.listar(q, estado));
            req.setAttribute("q", q);
            req.setAttribute("estado", estado);
            vista(req, resp, "materias/lista");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int usuarioId = usuarioActual(req).getUsuarioId();
        String accion = req.getParameter("accion");
        if ("guardar".equals(accion)) {
            Materia materia = leerFormulario(req);
            boolean nueva = materia.isNueva();
            try {
                materiaService.guardar(materia, usuarioId);
            } catch (ValidacionException e) {
                req.setAttribute("errores", e.getErrores());
                mostrarFormulario(req, resp, materia);
                return;
            }
            mensajeFlash(req, "success", "Materia " + materia.getCodigo() + (nueva ? " creada." : " modificada."));
        } else if ("baja".equals(accion) || "reactivar".equals(accion)) {
            Integer id = parametroEntero(req, "id");
            if (id == null) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            try {
                if ("baja".equals(accion)) {
                    materiaService.darDeBaja(id, req.getParameter("motivo"), usuarioId);
                    mensajeFlash(req, "success", "Materia dada de baja.");
                } else {
                    materiaService.reactivar(id, usuarioId);
                    mensajeFlash(req, "success", "Materia reactivada.");
                }
            } catch (ValidacionException e) {
                mensajeFlash(req, "danger", e.getMessage());
            }
        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        redirigir(req, resp, "/materias");
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, Materia materia)
            throws ServletException, IOException {
        req.setAttribute("materia", materia);
        vista(req, resp, "materias/form");
    }

    private Materia leerFormulario(HttpServletRequest req) {
        Materia m = new Materia();
        Integer id = parametroEntero(req, "id");
        m.setMateriaId(id == null ? 0 : id);
        m.setCodigo(req.getParameter("codigo"));
        m.setNombre(req.getParameter("nombre"));
        m.setDescripcion(req.getParameter("descripcion"));
        return m;
    }
}
