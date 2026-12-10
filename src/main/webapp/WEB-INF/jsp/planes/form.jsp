<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="${plan.nuevo ? 'Nuevo plan de estudio' : 'Editar plan de estudio'}" scope="request" />
<%@ include file="../fragmentos/encabezado.jspf" %>
<h1 class="h3 mb-3"><c:out value="${titulo}" /></h1>
<%@ include file="../fragmentos/errores.jspf" %>

<div class="card">
  <div class="card-body">
    <form method="post" action="${ctx}/planes">
      <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
      <input type="hidden" name="accion" value="guardar">
      <input type="hidden" name="id" value="${plan.nuevo ? '' : plan.planEstudioId}">
      <div class="row g-3">
        <div class="col-md-3">
          <label class="form-label" for="codigo">Código</label>
          <input class="form-control text-uppercase" id="codigo" name="codigo" maxlength="20" required
                 value="<c:out value='${plan.codigo}' />">
        </div>
        <div class="col-md-6">
          <label class="form-label" for="nombre">Nombre</label>
          <input class="form-control" id="nombre" name="nombre" maxlength="120" required
                 value="<c:out value='${plan.nombre}' />">
        </div>
        <div class="col-md-3">
          <label class="form-label" for="anioVigencia">Año de vigencia</label>
          <input class="form-control" type="number" id="anioVigencia" name="anioVigencia" min="1950" max="2100" required
                 value="<c:out value='${plan.anioVigencia}' />">
        </div>
        <div class="col-md-6">
          <label class="form-label" for="carreraId">Carrera</label>
          <select class="form-select" id="carreraId" name="carreraId" required>
            <option value="">Elegí una carrera</option>
            <c:forEach var="ca" items="${carreras}">
              <option value="${ca.carreraId}" ${plan.carreraId == ca.carreraId ? 'selected' : ''}>
                <c:out value="${ca.codigo}" /> - <c:out value="${ca.nombre}" />${ca.activa ? '' : ' (dada de baja)'}
              </option>
            </c:forEach>
          </select>
        </div>
      </div>
      <div class="mt-4">
        <button class="btn btn-primary">Guardar</button>
        <a class="btn btn-link" href="${ctx}/planes">Cancelar</a>
      </div>
    </form>
  </div>
</div>
<%@ include file="../fragmentos/pie.jspf" %>
