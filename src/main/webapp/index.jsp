<%-- la raiz de la app manda al inicio (y AuthFilter al login si no hay sesion) --%>
<% response.sendRedirect(request.getContextPath() + "/inicio"); %>
