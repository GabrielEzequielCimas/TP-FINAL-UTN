<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Planes de estudio" scope="request" />
<%@ include file="../fragmentos/encabezado.jspf" %>
<div class="d-flex justify-content-between align-items-center mb-3">
  <h1 class="h3 mb-0">Planes de estudio</h1>
  <a class="btn btn-primary" href="${ctx}/planes?accion=nuevo">Nuevo plan</a>
</div>

<form method="get" action="${ctx}/planes" class="row g-2 mb-3">
  <div class="col-sm-6 col-md-4">
    <input class="form-control" name="q" placeholder="Buscar por código o nombre" value="<c:out value='${q}' />">
  </div>
  <div class="col-sm-6 col-md-3">
    <select class="form-select" name="carrera">
      <option value="">Todas las carreras</option>
      <c:forEach var="ca" items="${carreras}">
        <option value="${ca.carreraId}" ${carrera == ca.carreraId ? 'selected' : ''}><c:out value="${ca.nombre}" /></option>
      </c:forEach>
    </select>
  </div>
  <div class="col-sm-3 col-md-2">
    <select class="form-select" name="estado">
      <option value="">Todos</option>
      <option value="activo" ${estado == 'activo' ? 'selected' : ''}>Activos</option>
      <option value="inactivo" ${estado == 'inactivo' ? 'selected' : ''}>Dados de baja</option>
    </select>
  </div>
  <div class="col-auto">
    <button class="btn btn-outline-primary">Filtrar</button>
    <a class="btn btn-link" href="${ctx}/planes">Limpiar</a>
  </div>
</form>

<c:choose>
  <c:when test="${empty planes}">
    <p class="text-muted">No hay planes de estudio que coincidan con la búsqueda.</p>
  </c:when>
  <c:otherwise>
    <div class="table-responsive">
      <table class="table table-hover align-middle bg-white">
        <thead>
          <tr><th>Código</th><th>Nombre</th><th>Carrera</th><th>Vigencia</th><th>Materias</th><th>Estado</th><th class="text-end">Acciones</th></tr>
        </thead>
        <tbody>
          <c:forEach var="p" items="${planes}">
            <tr>
              <td><c:out value="${p.codigo}" /></td>
              <td><c:out value="${p.nombre}" /></td>
              <td><c:out value="${p.carreraCodigo}" /></td>
              <td><c:out value="${p.anioVigencia}" /></td>
              <td><c:out value="${p.cantidadMaterias}" /></td>
              <td>
                <span class="badge ${p.activo ? 'text-bg-success' : 'text-bg-secondary'}">
                  ${p.activo ? 'Activo' : 'Dado de baja'}
                </span>
              </td>
              <td class="text-end text-nowrap">
                <a class="btn btn-sm btn-outline-secondary" href="${ctx}/planes?accion=materias&id=${p.planEstudioId}">Materias</a>
                <a class="btn btn-sm btn-outline-primary" href="${ctx}/planes?accion=editar&id=${p.planEstudioId}">Editar</a>
                <c:choose>
                  <c:when test="${p.activo}">
                    <button type="button" class="btn btn-sm btn-outline-danger" data-bs-toggle="modal"
                            data-bs-target="#modalBaja" data-id="${p.planEstudioId}"
                            data-nombre="<c:out value='${p.codigo}' />">Dar de baja</button>
                  </c:when>
                  <c:otherwise>
                    <form method="post" action="${ctx}/planes" class="d-inline">
                      <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
                      <input type="hidden" name="accion" value="reactivar">
                      <input type="hidden" name="id" value="${p.planEstudioId}">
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
    <p class="text-muted small">${planes.size()} plan(es).</p>
  </c:otherwise>
</c:choose>

<c:set var="rutaBaja" value="/planes" />
<%@ include file="../fragmentos/modalBaja.jspf" %>
<%@ include file="../fragmentos/pie.jspf" %>
