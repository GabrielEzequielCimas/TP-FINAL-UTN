<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Materias del plan ${plan.codigo}" scope="request" />
<%@ include file="../fragmentos/encabezado.jspf" %>
<div class="d-flex justify-content-between align-items-center mb-1">
  <h1 class="h3 mb-0">Materias del plan <c:out value="${plan.codigo}" /></h1>
  <a class="btn btn-link" href="${ctx}/planes">Volver a planes</a>
</div>
<p class="text-muted">
  <c:out value="${plan.nombre}" /> · <c:out value="${plan.carreraNombre}" /> · vigente desde <c:out value="${plan.anioVigencia}" />
  <c:if test="${not plan.activo}"><span class="badge text-bg-secondary ms-1">Dado de baja</span></c:if>
</p>

<%-- asignar solo se muestra con el plan activo --%>
<c:if test="${plan.activo}">
  <div class="card mb-4">
    <div class="card-body">
      <form method="post" action="${ctx}/planes" class="row g-2 align-items-end">
        <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="accion" value="asignar">
        <input type="hidden" name="id" value="${plan.planEstudioId}">
        <div class="col-md-7">
          <label class="form-label" for="materiaId">Materia</label>
          <select class="form-select" id="materiaId" name="materiaId" required>
            <option value="">Elegí una materia</option>
            <c:forEach var="m" items="${materias}">
              <option value="${m.materiaId}"><c:out value="${m.codigo}" /> - <c:out value="${m.nombre}" /></option>
            </c:forEach>
          </select>
        </div>
        <div class="col-md-2">
          <label class="form-label" for="anioNivel">Año</label>
          <input class="form-control" type="number" id="anioNivel" name="anioNivel" min="1" max="${duracion}" value="1" required>
        </div>
        <div class="col-auto">
          <button class="btn btn-primary">Agregar al plan</button>
        </div>
      </form>
    </div>
  </div>
</c:if>

<c:choose>
  <c:when test="${empty asignadas}">
    <p class="text-muted">El plan todavía no tiene materias.</p>
  </c:when>
  <c:otherwise>
    <div class="table-responsive">
      <table class="table table-hover align-middle bg-white">
        <thead>
          <tr><th>Año</th><th>Código</th><th>Materia</th><th class="text-end">Acciones</th></tr>
        </thead>
        <tbody>
          <c:forEach var="a" items="${asignadas}">
            <tr>
              <td><c:out value="${a.anioNivel}" />°</td>
              <td><c:out value="${a.materiaCodigo}" /></td>
              <td><c:out value="${a.materiaNombre}" /></td>
              <td class="text-end">
                <form method="post" action="${ctx}/planes" class="d-inline" data-codigo="<c:out value='${a.materiaCodigo}' />"
                      onsubmit="return confirm('¿Quitar ' + this.dataset.codigo + ' del plan?');">
                  <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
                  <input type="hidden" name="accion" value="quitar">
                  <input type="hidden" name="id" value="${plan.planEstudioId}">
                  <input type="hidden" name="materiaId" value="${a.materiaId}">
                  <button class="btn btn-sm btn-outline-danger">Quitar</button>
                </form>
              </td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
    <p class="text-muted small">${asignadas.size()} materia(s).</p>
  </c:otherwise>
</c:choose>
<%@ include file="../fragmentos/pie.jspf" %>
