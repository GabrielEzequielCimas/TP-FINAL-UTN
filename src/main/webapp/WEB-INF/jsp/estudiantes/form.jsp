<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="${estudiante.nuevo ? 'Nuevo estudiante' : 'Editar estudiante'}" scope="request" />
<%@ include file="../fragmentos/encabezado.jspf" %>
<h1 class="h3 mb-3">
  <c:out value="${titulo}" />
  <c:if test="${not estudiante.nuevo}"><span class="text-muted h5">legajo <c:out value="${estudiante.legajo}" /></span></c:if>
</h1>
<%@ include file="../fragmentos/errores.jspf" %>

<div class="card">
  <div class="card-body">
    <form method="post" action="${ctx}/estudiantes">
      <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
      <input type="hidden" name="accion" value="guardar">
      <input type="hidden" name="id" value="${estudiante.nuevo ? '' : estudiante.estudianteId}">
      <input type="hidden" name="legajo" value="<c:out value='${estudiante.legajo}' />">
      <div class="row g-3">
        <div class="col-md-6">
          <label class="form-label" for="apellido">Apellido</label>
          <input class="form-control" id="apellido" name="apellido" maxlength="80" required
                 value="<c:out value='${estudiante.apellido}' />">
        </div>
        <div class="col-md-6">
          <label class="form-label" for="nombre">Nombre</label>
          <input class="form-control" id="nombre" name="nombre" maxlength="80" required
                 value="<c:out value='${estudiante.nombre}' />">
        </div>
        <div class="col-md-3">
          <label class="form-label" for="dni">DNI</label>
          <input class="form-control" id="dni" name="dni" maxlength="15" required inputmode="numeric"
                 value="<c:out value='${estudiante.dni}' />">
        </div>
        <div class="col-md-5">
          <label class="form-label" for="email">Correo electrónico</label>
          <input class="form-control" type="email" id="email" name="email" maxlength="120" required
                 value="<c:out value='${estudiante.email}' />">
        </div>
        <div class="col-md-4">
          <label class="form-label" for="telefono">Teléfono</label>
          <input class="form-control" id="telefono" name="telefono" maxlength="30" required
                 value="<c:out value='${estudiante.telefono}' />">
        </div>
        <div class="col-md-8">
          <label class="form-label" for="planEstudioId">Carrera y plan de estudio</label>
          <%-- planes agrupados por carrera, vienen ordenados por carrera --%>
          <select class="form-select" id="planEstudioId" name="planEstudioId" required>
            <option value="">Elegí el plan</option>
            <c:set var="grupo" value="" />
            <c:forEach var="p" items="${planes}">
              <c:if test="${p.carreraNombre != grupo}">
                <c:if test="${not empty grupo}"></optgroup></c:if>
                <optgroup label="<c:out value='${p.carreraNombre}' />">
                <c:set var="grupo" value="${p.carreraNombre}" />
              </c:if>
              <option value="${p.planEstudioId}" ${estudiante.planEstudioId == p.planEstudioId ? 'selected' : ''}>
                <c:out value="${p.codigo}" /> - <c:out value="${p.nombre}" />${p.activo ? '' : ' (dado de baja)'}
              </option>
            </c:forEach>
            <c:if test="${not empty grupo}"></optgroup></c:if>
          </select>
          <c:if test="${estudiante.nuevo}">
            <div class="form-text">El legajo se asigna solo al guardar.</div>
          </c:if>
        </div>
      </div>
      <div class="mt-4">
        <button class="btn btn-primary">Guardar</button>
        <a class="btn btn-link" href="${ctx}/estudiantes">Cancelar</a>
      </div>
    </form>
  </div>
</div>
<%@ include file="../fragmentos/pie.jspf" %>
