<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Ingresar · SIGAB</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="${ctx}/css/sigab.css" rel="stylesheet">
</head>
<body class="d-flex align-items-center min-vh-100">
<div class="container">
  <div class="card shadow-sm mx-auto tarjeta-login">
    <div class="card-body p-4">
      <h1 class="h4 mb-1 text-center">SIGAB</h1>
      <p class="text-muted text-center small mb-4">Sistema de Gestión de Aranceles y Becas</p>
      <c:if test="${not empty error}">
        <div class="alert alert-danger py-2"><c:out value="${error}" /></div>
      </c:if>
      <form method="post" action="${ctx}/login">
        <div class="mb-3">
          <label class="form-label" for="nombreUsuario">Usuario</label>
          <input class="form-control" id="nombreUsuario" name="nombreUsuario" required autofocus
                 autocomplete="username" value="<c:out value='${nombreUsuario}' />">
        </div>
        <div class="mb-3">
          <label class="form-label" for="password">Contraseña</label>
          <input class="form-control" type="password" id="password" name="password" required
                 autocomplete="current-password">
        </div>
        <button class="btn btn-primary w-100">Ingresar</button>
      </form>
    </div>
  </div>
</div>
</body>
</html>
