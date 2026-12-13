<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="es">
<head> 
    <meta charset="UTF-8">
    <title>SICAVI - Iniciar Sesión</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light d-flex align-items-center justify-content-center vh-100">

    <div class="card shadow p-4" style="width: 400px;">
        <div class="text-center mb-4">
            <h3 class="text-primary fw-bold">SICAVI IMSS</h3>
            <p class="text-muted small">Sistema de Enrolamiento y Capacitación</p>
        </div>

        <% 
            String error = (String) request.getAttribute("error");
            if (error != null) { 
        %>
            <div class="alert alert-danger text-center py-2"><%= error %></div>
        <% } %>

        <form action="${pageContext.request.contextPath}/LoginServlet" method="POST">
            <div class="mb-3">
                <label class="form-label">Usuario (Login)</label>
                <input type="text" name="txtLogin" class="form-control" placeholder="Ej. admin_sicavi o 01-AGS" required>
            </div>
            <div class="mb-3">
                <label class="form-label">Contraseña</label>
                <input type="password" name="txtPassword" class="form-control" placeholder="********" required>
            </div>
            <button type="submit" class="btn btn-primary w-100">Ingresar al Sistema</button>
        </form>
    </div>

</body>
</html>