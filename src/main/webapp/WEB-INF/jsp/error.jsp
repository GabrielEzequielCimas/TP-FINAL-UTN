<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- sin encabezado, se puede mostrar sin sesion (ej un 404) --%>
<c:set var="codigo" value="${requestScope['jakarta.servlet.error.status_code']}" />
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Error · SIGAB</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="container py-5">
<c:choose>
  <c:when test="${codigo == 400}">
    <h1 class="h3">Pedido no válido</h1>
    <p class="text-muted">Faltan datos o no tienen el formato esperado.</p>
  </c:when>
  <c:when test="${codigo == 403}">
    <h1 class="h3">Sin permiso</h1>
    <p class="text-muted"><c:out value="${requestScope['jakarta.servlet.error.message']}" /></p>
  </c:when>
  <c:when test="${codigo == 404}">
    <h1 class="h3">Página no encontrada</h1>
    <p class="text-muted">La dirección no existe.</p>
  </c:when>
  <c:when test="${codigo == 405}">
    <h1 class="h3">Acción no permitida</h1>
    <p class="text-muted">Esa página no se puede usar de esa forma.</p>
  </c:when>
  <c:otherwise>
    <%-- el detalle tecnico no se muestra, queda en el log de tomcat --%>
    <h1 class="h3">Ocurrió un error</h1>
    <p class="text-muted">Probá de nuevo en un rato. Si sigue pasando, avisá al administrador.</p>
  </c:otherwise>
</c:choose>
<a href="${pageContext.request.contextPath}/inicio" class="btn btn-primary">Volver al inicio</a>
</body>
</html>
