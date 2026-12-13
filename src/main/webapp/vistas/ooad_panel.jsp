<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.sicavi.modelo.Usuario" %>
<%
    Usuario usuario = (Usuario) session.getAttribute("usuario");
    if (usuario == null) {
        response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
        return;
    }
    String mensajeExito = (String) session.getAttribute("mensajeExito");
    String mensajeError = (String) session.getAttribute("mensajeError");
    session.removeAttribute("mensajeExito");
    session.removeAttribute("mensajeError");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Portal OOAD - Enrolamiento SICAVI</title>
    <style>
        body { font-family: 'Segoe UI', Arial, sans-serif; background: #f4f6f8; margin: 0; color: #222; }
        .topbar { background: #13322B; color: #fff; padding: 14px 28px; display: flex; justify-content: space-between; align-items: center; }
        .topbar h1 { margin: 0; font-size: 18px; }
        .topbar a { color: #B38E5D; text-decoration: none; font-weight: bold; }
        .container { max-width: 760px; margin: 36px auto; background: #fff; padding: 28px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.08); }
        .alert-ok { background: #e6f4ea; border-left: 4px solid #1e8e3e; padding: 12px 16px; margin-bottom: 18px; color: #137333; }
        .alert-err { background: #fce8e6; border-left: 4px solid #d93025; padding: 12px 16px; margin-bottom: 18px; color: #a50e0e; }
        .form-group { margin-bottom: 18px; }
        label { display: block; font-weight: 600; margin-bottom: 6px; }
        input[type="file"], input[type="text"] { width: 100%; padding: 10px; border: 1px solid #ccc; border-radius: 5px; box-sizing: border-box; }
        .btn { background: #285C4D; color: #fff; border: none; padding: 12px 22px; border-radius: 5px; font-size: 15px; font-weight: 600; cursor: pointer; }
        .btn:hover { background: #13322B; }
        .info-box { background: #f8f9fa; border: 1px solid #e0e0e0; padding: 14px; border-radius: 6px; font-size: 13px; line-height: 1.5; margin-top: 20px; }
    </style>
</head>
<body>
<div class="topbar">
    <h1>SICAVI | Carga de Solicitudes OOAD (<%= usuario.getLogin() %>)</h1>
    <a href="<%= request.getContextPath() %>/vistas/login.jsp">Cerrar sesión</a>
</div>

<div class="container">
    <h2>Subir Formato de Enrolamiento</h2>
    <p>Carga el archivo Excel de solicitudes de tu OOAD. El sistema validará automáticamente CURP, dominios de correo, duplicados y cursos solicitados.</p>

    <% if (mensajeExito != null) { %>
        <div class="alert-ok"><%= mensajeExito %></div>
    <% } %>
    <% if (mensajeError != null) { %>
        <div class="alert-err"><%= mensajeError %></div>
    <% } %>

    <form action="<%= request.getContextPath() %>/UploadServlet" method="post" enctype="multipart/form-data">
        <div class="form-group">
            <label for="ooadNombre">Nombre de la OOAD / UMAE (opcional si ya viene en el Excel):</label>
            <input type="text" id="ooadNombre" name="ooadNombre" placeholder="Ej. OOAD Ciudad de México Sur">
        </div>
        <div class="form-group">
            <label for="archivoExcel">Archivo Excel (.xlsx o .xls):</label>
            <input type="file" id="archivoExcel" name="archivoExcel" accept=".xlsx,.xls" required>
        </div>
        <button type="submit" class="btn">Procesar y Enviar al Corte Diario</button>
    </form>

    <div class="info-box">
        <strong>Recordatorio del corte diario:</strong>
        <ul>
            <li>Los archivos enviados antes del corte de las <strong>10:00 – 11:00 AM</strong> se integran al lote activo del día.</li>
            <li>Si un trabajador aparece en dos archivos del mismo corte con cursos distintos, el sistema fusiona sus cursos automáticamente.</li>
        </ul>
    </div>
</div>
</body>
</html>