<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="${materia.nueva ? 'Nueva materia' : 'Editar materia'}" scope="request" />
<%@ include file="../fragmentos/encabezado.jspf" %>
<h1 class="h3 mb-3"><c:out value="${titulo}" /></h1>
<%@ include file="../fragmentos/errores.jspf" %>

<div class="card">
  <div class="card-body">
    <form method="post" action="${ctx}/materias">
      <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
      <input type="hidden" name="accion" value="guardar">
      <input type="hidden" name="id" value="${materia.nueva ? '' : materia.materiaId}">
      <div class="row g-3">
        <div class="col-md-3">
          <label class="form-label" for="codigo">Código</label>
          <input class="form-control text-uppercase" id="codigo" name="codigo" maxlength="20" required
                 value="<c:out value='${materia.codigo}' />">
        </div>
        <div class="col-md-9">
          <label class="form-label" for="nombre">Nombre</label>
          <input class="form-control" id="nombre" name="nombre" maxlength="120" required
                 value="<c:out value='${materia.nombre}' />">
        </div>
        <div class="col-12">
          <label class="form-label" for="descripcion">Descripción <span class="text-muted">(opcional)</span></label>
          <textarea class="form-control" id="descripcion" name="descripcion" rows="3" maxlength="255"><c:out value="${materia.descripcion}" /></textarea>
        </div>
      </div>
      <div class="mt-4">
        <button class="btn btn-primary">Guardar</button>
        <a class="btn btn-link" href="${ctx}/materias">Cancelar</a>
      </div>
    </form>
  </div>
</div>
<%@ include file="../fragmentos/pie.jspf" %>
