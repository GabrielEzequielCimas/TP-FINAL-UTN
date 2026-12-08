<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Materias" scope="request" />
<%@ include file="../fragmentos/encabezado.jspf" %>
<div class="d-flex justify-content-between align-items-center mb-3">
  <h1 class="h3 mb-0">Materias</h1>
  <a class="btn btn-primary" href="${ctx}/materias?accion=nueva">Nueva materia</a>
</div>

<form method="get" action="${ctx}/materias" class="row g-2 mb-3">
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
    <a class="btn btn-link" href="${ctx}/materias">Limpiar</a>
  </div>
</form>

<c:choose>
  <c:when test="${empty materias}">
    <p class="text-muted">No hay materias que coincidan con la búsqueda.</p>
  </c:when>
  <c:otherwise>
    <div class="table-responsive">
      <table class="table table-hover align-middle bg-white">
        <thead>
          <tr><th>Código</th><th>Nombre</th><th>Descripción</th><th>Estado</th><th class="text-end">Acciones</th></tr>
        </thead>
        <tbody>
          <c:forEach var="m" items="${materias}">
            <tr>
              <td><c:out value="${m.codigo}" /></td>
              <td><c:out value="${m.nombre}" /></td>
              <td class="text-muted small"><c:out value="${m.descripcion}" /></td>
              <td>
                <span class="badge ${m.activa ? 'text-bg-success' : 'text-bg-secondary'}">
                  ${m.activa ? 'Activa' : 'Dada de baja'}
                </span>
              </td>
              <td class="text-end text-nowrap">
                <a class="btn btn-sm btn-outline-primary" href="${ctx}/materias?accion=editar&id=${m.materiaId}">Editar</a>
                <c:choose>
                  <c:when test="${m.activa}">
                    <button type="button" class="btn btn-sm btn-outline-danger" data-bs-toggle="modal"
                            data-bs-target="#modalBaja" data-id="${m.materiaId}"
                            data-nombre="<c:out value='${m.codigo}' />">Dar de baja</button>
                  </c:when>
                  <c:otherwise>
                    <form method="post" action="${ctx}/materias" class="d-inline">
                      <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
                      <input type="hidden" name="accion" value="reactivar">
                      <input type="hidden" name="id" value="${m.materiaId}">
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
    <p class="text-muted small">${materias.size()} materia(s).</p>
  </c:otherwise>
</c:choose>

<c:set var="rutaBaja" value="/materias" />
<%@ include file="../fragmentos/modalBaja.jspf" %>
<%@ include file="../fragmentos/pie.jspf" %>
