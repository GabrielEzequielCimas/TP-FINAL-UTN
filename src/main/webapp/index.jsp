<%-- La raíz de la app manda al inicio (y AuthFilter al login si no hay sesión) --%>
<% response.sendRedirect(request.getContextPath() + "/inicio"); %>
