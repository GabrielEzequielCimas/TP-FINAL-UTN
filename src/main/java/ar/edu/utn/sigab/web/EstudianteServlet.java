package ar.edu.utn.sigab.web;

import ar.edu.utn.sigab.modelo.Estudiante;
import ar.edu.utn.sigab.servicio.CarreraService;
import ar.edu.utn.sigab.servicio.EstudianteService;
import ar.edu.utn.sigab.servicio.PlanEstudioService;
import ar.edu.utn.sigab.servicio.ValidacionException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

/**
 * abm de estudiantes, igual que {@link CarreraServlet}
 *  get  /estudiantes, ?accion=nuevo, ?accion=editar&id=n
 *  filtros del listado q, carrera, plan y estado
 *  post /estudiantes  accion=guardar | baja | reactivar
 */
@WebServlet("/estudiantes")
public class EstudianteServlet extends BaseServlet {

    private final EstudianteService estudianteService = new EstudianteService();
    private final PlanEstudioService planService = new PlanEstudioService();
    private final CarreraService carreraService = new CarreraService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accion = req.getParameter("accion");
        if ("nuevo".equals(accion)) {
            mostrarFormulario(req, resp, new Estudiante());
        } else if ("editar".equals(accion)) {
            Integer id = parametroEntero(req, "id");
            Optional<Estudiante> estudiante = id == null ? Optional.empty() : estudianteService.buscar(id);
            if (estudiante.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            mostrarFormulario(req, resp, estudiante.get());
        } else {
            String q = req.getParameter("q");
            Integer carrera = parametroEntero(req, "carrera");
            Integer plan = parametroEntero(req, "plan");
            String estado = req.getParameter("estado");
            req.setAttribute("estudiantes", estudianteService.listar(q, carrera, plan, estado));
            req.setAttribute("carreras", carreraService.listar(null, null));
            req.setAttribute("planes", planService.listar(null, carrera, null));
            req.setAttribute("q", q);
            req.setAttribute("carrera", carrera);
            req.setAttribute("plan", plan);
            req.setAttribute("estado", estado);
            vista(req, resp, "estudiantes/lista");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int usuarioId = usuarioActual(req).getUsuarioId();
        String accion = req.getParameter("accion");
        if ("guardar".equals(accion)) {
            Estudiante estudiante = leerFormulario(req);
            boolean nuevo = estudiante.isNuevo();
            try {
                estudianteService.guardar(estudiante, usuarioId);
            } catch (ValidacionException e) {
                req.setAttribute("errores", e.getErrores());
                mostrarFormulario(req, resp, estudiante);
                return;
            }
            mensajeFlash(req, "success", nuevo
                    ? "Estudiante registrado con legajo " + estudiante.getLegajo() + "."
                    : "Estudiante " + estudiante.getLegajo() + " modificado.");
        } else if ("baja".equals(accion) || "reactivar".equals(accion)) {
            Integer id = parametroEntero(req, "id");
            if (id == null) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            try {
                if ("baja".equals(accion)) {
                    estudianteService.darDeBaja(id, req.getParameter("motivo"), usuarioId);
                    mensajeFlash(req, "success", "Estudiante dado de baja.");
                } else {
                    estudianteService.reactivar(id, usuarioId);
                    mensajeFlash(req, "success", "Estudiante reactivado.");
                }
            } catch (ValidacionException e) {
                mensajeFlash(req, "danger", e.getMessage());
            }
        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        redirigir(req, resp, "/estudiantes");
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, Estudiante estudiante)
            throws ServletException, IOException {
        req.setAttribute("estudiante", estudiante);
        // en el alta solo planes activos, al editar todos para no perder el que ya tiene
        req.setAttribute("planes", planService.listar(null, null, estudiante.isNuevo() ? "activo" : null));
        vista(req, resp, "estudiantes/form");
    }

    private Estudiante leerFormulario(HttpServletRequest req) {
        Estudiante e = new Estudiante();
        Integer id = parametroEntero(req, "id");
        e.setEstudianteId(id == null ? 0 : id);
        // solo para mostrarlo si vuelve el formulario con errores, el servicio usa el de la base
        e.setLegajo(req.getParameter("legajo"));
        e.setNombre(req.getParameter("nombre"));
        e.setApellido(req.getParameter("apellido"));
        e.setDni(req.getParameter("dni"));
        e.setEmail(req.getParameter("email"));
        e.setTelefono(req.getParameter("telefono"));
        e.setPlanEstudioId(parametroEntero(req, "planEstudioId"));
        return e;
    }
}
