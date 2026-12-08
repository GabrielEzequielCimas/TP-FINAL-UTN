<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Carreras" scope="request" />
<%@ include file="../fragmentos/encabezado.jspf" %>
<div class="d-flex justify-content-between align-items-center mb-3">
  <h1 class="h3 mb-0">Carreras</h1>
  <a class="btn btn-primary" href="${ctx}/carreras?accion=nueva">Nueva carrera</a>
</div>

<form method="get" action="${ctx}/carreras" class="row g-2 mb-3">
  <div class="col-sm-6 col-md-5">
    <input class="form-control" name="q" placeholder="Buscar por código o nombre" value="<c:out value='${q}' />">
  </div>
  <div class="col-sm-3 col-md-3">
    <select class="form-select" name="estado">
      <option value="">Todas</option>
      <option value="activa" ${estado == 'activa' ? 'selected' : ''}>Activas</option>
      <option value="inactiva" ${estado == 'inactiva' ? 'selected' : ''}>Dadas de baja</option>
    </select>
  </div>
  <div class="col-auto">
    <button class="btn btn-outline-primary">Filtrar</button>
    <a class="btn btn-link" href="${ctx}/carreras">Limpiar</a>
  </div>
</form>

<c:choose>
  <c:when test="${empty carreras}">
    <p class="text-muted">No hay carreras que coincidan con la búsqueda.</p>
  </c:when>
  <c:otherwise>
    <div class="table-responsive">
      <table class="table table-hover align-middle bg-white">
        <thead>
          <tr><th>Código</th><th>Nombre</th><th>Duración</th><th>Estado</th><th class="text-end">Acciones</th></tr>
        </thead>
        <tbody>
          <c:forEach var="c" items="${carreras}">
            <tr>
              <td><c:out value="${c.codigo}" /></td>
              <td><c:out value="${c.nombre}" /></td>
              <td><c:out value="${c.duracionAnios}" /> ${c.duracionAnios == 1 ? 'año' : 'años'}</td>
              <td>
                <span class="badge ${c.activa ? 'text-bg-success' : 'text-bg-secondary'}">
                  ${c.activa ? 'Activa' : 'Dada de baja'}
                </span>
              </td>
              <td class="text-end text-nowrap">
                <a class="btn btn-sm btn-outline-primary" href="${ctx}/carreras?accion=editar&id=${c.carreraId}">Editar</a>
                <c:choose>
                  <c:when test="${c.activa}">
                    <button type="button" class="btn btn-sm btn-outline-danger" data-bs-toggle="modal"
                            data-bs-target="#modalBaja" data-id="${c.carreraId}"
                            data-nombre="<c:out value='${c.codigo}' />">Dar de baja</button>
                  </c:when>
                  <c:otherwise>
                    <form method="post" action="${ctx}/carreras" class="d-inline">
                      <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
                      <input type="hidden" name="accion" value="reactivar">
                      <input type="hidden" name="id" value="${c.carreraId}">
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
    <p class="text-muted small">${carreras.size()} carrera(s).</p>
  </c:otherwise>
</c:choose>

<c:set var="rutaBaja" value="/carreras" />
<%@ include file="../fragmentos/modalBaja.jspf" %>
<%@ include file="../fragmentos/pie.jspf" %>
