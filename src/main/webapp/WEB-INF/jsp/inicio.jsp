<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Inicio" scope="request" />
<%@ include file="fragmentos/encabezado.jspf" %>
<h1 class="h3 mb-1">Hola, <c:out value="${u.nombre}" /></h1>
<p class="text-muted">Entraste como <c:out value="${u.rolNombre}" />.</p>

<c:if test="${u.tienePermiso('ACADEMICO_ADMINISTRAR')}">
  <div class="row g-3 mb-4">
    <div class="col-sm-6 col-lg-4">
      <a class="card acceso h-100" href="${ctx}/carreras">
        <div class="card-body">
          <h2 class="h6 mb-1">Carreras</h2>
          <p class="text-muted small mb-0">Alta, modificación y baja de carreras.</p>
        </div>
      </a>
    </div>
    <div class="col-sm-6 col-lg-4">
      <a class="card acceso h-100" href="${ctx}/materias">
        <div class="card-body">
          <h2 class="h6 mb-1">Materias</h2>
          <p class="text-muted small mb-0">Alta, modificación y baja de materias.</p>
        </div>
      </a>
    </div>
    <div class="col-sm-6 col-lg-4">
      <a class="card acceso h-100" href="${ctx}/planes">
        <div class="card-body">
          <h2 class="h6 mb-1">Planes de estudio</h2>
          <p class="text-muted small mb-0">Planes por carrera y sus materias por año.</p>
        </div>
      </a>
    </div>
    <div class="col-sm-6 col-lg-4">
      <a class="card acceso h-100" href="${ctx}/estudiantes">
        <div class="card-body">
          <h2 class="h6 mb-1">Estudiantes</h2>
          <p class="text-muted small mb-0">Alta con legajo, datos de contacto, carrera y plan.</p>
        </div>
      </a>
    </div>
  </div>
</c:if>

<div class="card">
  <div class="card-body">
    <h2 class="h6">Permisos de tu rol</h2>
    <c:choose>
      <c:when test="${empty u.permisos}">
        <p class="text-muted mb-0">Tu rol no tiene permisos asignados.</p>
      </c:when>
      <c:otherwise>
        <ul class="mb-0">
          <c:forEach var="p" items="${u.permisos}">
            <li><c:out value="${p}" /></li>
          </c:forEach>
        </ul>
      </c:otherwise>
    </c:choose>
  </div>
</div>
<%@ include file="fragmentos/pie.jspf" %>
