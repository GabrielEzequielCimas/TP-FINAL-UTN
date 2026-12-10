package ar.edu.utn.sigab.web;

import ar.edu.utn.sigab.modelo.PlanEstudio;
import ar.edu.utn.sigab.servicio.CarreraService;
import ar.edu.utn.sigab.servicio.MateriaService;
import ar.edu.utn.sigab.servicio.PlanEstudioService;
import ar.edu.utn.sigab.servicio.ValidacionException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

/**
 * abm de planes de estudio, funciona igual que {@link CarreraServlet}
 *  get  /planes                         listado, filtros q, carrera y estado
 *  get  /planes?accion=nuevo            formulario vacio
 *  get  /planes?accion=editar&id=n      formulario con el plan
 *  get  /planes?accion=materias&id=n    materias del plan por año
 *  post /planes  accion=guardar | baja | reactivar | asignar | quitar
 */
@WebServlet("/planes")
public class PlanEstudioServlet extends BaseServlet {

    private final PlanEstudioService planService = new PlanEstudioService();
    private final CarreraService carreraService = new CarreraService();
    private final MateriaService materiaService = new MateriaService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accion = req.getParameter("accion");
        if ("nuevo".equals(accion)) {
            mostrarFormulario(req, resp, new PlanEstudio());
        } else if ("editar".equals(accion) || "materias".equals(accion)) {
            Integer id = parametroEntero(req, "id");
            Optional<PlanEstudio> plan = id == null ? Optional.empty() : planService.buscar(id);
            if (plan.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if ("editar".equals(accion)) {
                mostrarFormulario(req, resp, plan.get());
            } else {
                mostrarMaterias(req, resp, plan.get());
            }
        } else {
            String q = req.getParameter("q");
            Integer carrera = parametroEntero(req, "carrera");
            String estado = req.getParameter("estado");
            req.setAttribute("planes", planService.listar(q, carrera, estado));
            req.setAttribute("carreras", carreraService.listar(null, null));
            req.setAttribute("q", q);
            req.setAttribute("carrera", carrera);
            req.setAttribute("estado", estado);
            vista(req, resp, "planes/lista");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int usuarioId = usuarioActual(req).getUsuarioId();
        String accion = req.getParameter("accion");
        Integer id = parametroEntero(req, "id");
        if ("guardar".equals(accion)) {
            PlanEstudio plan = leerFormulario(req);
            boolean nuevo = plan.isNuevo();
            try {
                planService.guardar(plan, usuarioId);
            } catch (ValidacionException e) {
                req.setAttribute("errores", e.getErrores());
                mostrarFormulario(req, resp, plan);
                return;
            }
            mensajeFlash(req, "success", "Plan " + plan.getCodigo() + (nuevo ? " creado." : " modificado."));
            redirigir(req, resp, "/planes");
        } else if (id == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } else if ("baja".equals(accion) || "reactivar".equals(accion)) {
            try {
                if ("baja".equals(accion)) {
                    planService.darDeBaja(id, req.getParameter("motivo"), usuarioId);
                    mensajeFlash(req, "success", "Plan dado de baja.");
                } else {
                    planService.reactivar(id, usuarioId);
                    mensajeFlash(req, "success", "Plan reactivado.");
                }
            } catch (ValidacionException e) {
                mensajeFlash(req, "danger", e.getMessage());
            }
            redirigir(req, resp, "/planes");
        } else if ("asignar".equals(accion) || "quitar".equals(accion)) {
            Integer materiaId = parametroEntero(req, "materiaId");
            try {
                if ("asignar".equals(accion)) {
                    planService.asignarMateria(id, materiaId, parametroEntero(req, "anioNivel"), usuarioId);
                    mensajeFlash(req, "success", "Materia agregada al plan.");
                } else if (materiaId == null) {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
                } else {
                    planService.quitarMateria(id, materiaId, usuarioId);
                    mensajeFlash(req, "success", "Materia quitada del plan.");
                }
            } catch (ValidacionException e) {
                mensajeFlash(req, "danger", e.getMessage());
            }
            redirigir(req, resp, "/planes?accion=materias&id=" + id);
        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, PlanEstudio plan)
            throws ServletException, IOException {
        req.setAttribute("plan", plan);
        // en el alta solo carreras activas, al editar todas para no perder la que ya tiene
        req.setAttribute("carreras", carreraService.listar(null, plan.isNuevo() ? "activa" : null));
        vista(req, resp, "planes/form");
    }

    private void mostrarMaterias(HttpServletRequest req, HttpServletResponse resp, PlanEstudio plan)
            throws ServletException, IOException {
        req.setAttribute("plan", plan);
        req.setAttribute("asignadas", planService.listarMaterias(plan.getPlanEstudioId()));
        req.setAttribute("materias", materiaService.listar(null, "activa"));
        req.setAttribute("duracion", carreraService.buscar(plan.getCarreraId())
                .map(c -> c.getDuracionAnios()).orElse(1));
        vista(req, resp, "planes/materias");
    }

    private PlanEstudio leerFormulario(HttpServletRequest req) {
        PlanEstudio p = new PlanEstudio();
        Integer id = parametroEntero(req, "id");
        p.setPlanEstudioId(id == null ? 0 : id);
        p.setCodigo(req.getParameter("codigo"));
        p.setNombre(req.getParameter("nombre"));
        p.setCarreraId(parametroEntero(req, "carreraId"));
        p.setAnioVigencia(parametroEntero(req, "anioVigencia"));
        return p;
    }
}
