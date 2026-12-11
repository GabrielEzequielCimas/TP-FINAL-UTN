<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Estudiantes" scope="request" />
<%@ include file="../fragmentos/encabezado.jspf" %>
<div class="d-flex justify-content-between align-items-center mb-3">
  <h1 class="h3 mb-0">Estudiantes</h1>
  <a class="btn btn-primary" href="${ctx}/estudiantes?accion=nuevo">Nuevo estudiante</a>
</div>

<form method="get" action="${ctx}/estudiantes" class="row g-2 mb-3">
  <div class="col-md-4">
    <input class="form-control" name="q" placeholder="Legajo, DNI, apellido, nombre o correo" value="<c:out value='${q}' />">
  </div>
  <div class="col-sm-6 col-md-3">
    <%-- al cambiar la carrera se recarga para filtrar los planes --%>
    <select class="form-select" name="carrera" onchange="this.form.plan.value=''; this.form.submit()">
      <option value="">Todas las carreras</option>
      <c:forEach var="ca" items="${carreras}">
        <option value="${ca.carreraId}" ${carrera == ca.carreraId ? 'selected' : ''}><c:out value="${ca.nombre}" /></option>
      </c:forEach>
    </select>
  </div>
  <div class="col-sm-6 col-md-2">
    <select class="form-select" name="plan">
      <option value="">Todos los planes</option>
      <c:forEach var="p" items="${planes}">
        <option value="${p.planEstudioId}" ${plan == p.planEstudioId ? 'selected' : ''}><c:out value="${p.codigo}" /></option>
      </c:forEach>
    </select>
  </div>
  <div class="col-sm-4 col-md-2">
    <select class="form-select" name="estado">
      <option value="">Todos</option>
      <option value="activo" ${estado == 'activo' ? 'selected' : ''}>Activos</option>
      <option value="inactivo" ${estado == 'inactivo' ? 'selected' : ''}>Dados de baja</option>
    </select>
  </div>
  <div class="col-auto">
    <button class="btn btn-outline-primary">Filtrar</button>
    <a class="btn btn-link" href="${ctx}/estudiantes">Limpiar</a>
  </div>
</form>

<c:choose>
  <c:when test="${empty estudiantes}">
    <p class="text-muted">No hay estudiantes que coincidan con la búsqueda.</p>
  </c:when>
  <c:otherwise>
    <div class="table-responsive">
      <table class="table table-hover align-middle bg-white">
        <thead>
          <tr><th>Legajo</th><th>Apellido y nombre</th><th>DNI</th><th>Carrera</th><th>Plan</th><th>Estado</th><th class="text-end">Acciones</th></tr>
        </thead>
        <tbody>
          <c:forEach var="e" items="${estudiantes}">
            <tr>
              <td><c:out value="${e.legajo}" /></td>
              <td><c:out value="${e.nombreCompleto}" /></td>
              <td><c:out value="${e.dni}" /></td>
              <td><c:out value="${e.carreraCodigo}" /></td>
              <td><c:out value="${e.planCodigo}" /></td>
              <td>
                <span class="badge ${e.activo ? 'text-bg-success' : 'text-bg-secondary'}">
                  ${e.activo ? 'Activo' : 'Dado de baja'}
                </span>
              </td>
              <td class="text-end text-nowrap">
                <a class="btn btn-sm btn-outline-primary" href="${ctx}/estudiantes?accion=editar&id=${e.estudianteId}">Editar</a>
                <c:choose>
                  <c:when test="${e.activo}">
                    <button type="button" class="btn btn-sm btn-outline-danger" data-bs-toggle="modal"
                            data-bs-target="#modalBaja" data-id="${e.estudianteId}"
                            data-nombre="<c:out value='${e.legajo}' />">Dar de baja</button>
                  </c:when>
                  <c:otherwise>
                    <form method="post" action="${ctx}/estudiantes" class="d-inline">
                      <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
                      <input type="hidden" name="accion" value="reactivar">
                      <input type="hidden" name="id" value="${e.estudianteId}">
                      <button class="btn btn-sm btn-outline-success">Reactivar</button>
                    </form>
                  </c:otherwise>
                </c:choose>
              </td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
    <p class="text-muted small">${estudiantes.size()} estudiante(s).</p>
  </c:otherwise>
</c:choose>

<c:set var="rutaBaja" value="/estudiantes" />
<%@ include file="../fragmentos/modalBaja.jspf" %>
<%@ include file="../fragmentos/pie.jspf" %>
