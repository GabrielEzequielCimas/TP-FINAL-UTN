<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Inicio" scope="request" />
<%@ include file="fragmentos/encabezado.jspf" %>
<h1 class="h3 mb-1">Hola, <c:out value="${u.nombre}" /></h1>
<p class="text-muted">Entraste como <c:out value="${u.rolNombre}" />.</p>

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
