<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.sicavi.modelo.*" %>
<%
    Usuario usuario = (Usuario) session.getAttribute("usuario");
    if (usuario == null || usuario.getRolId() != 1) {
        response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
        return;
    }
    ConfiguracionCorte configCorte = (ConfiguracionCorte) request.getAttribute("configCorte");
    if (configCorte == null) {
        response.sendRedirect(request.getContextPath() + "/CorteAdminServlet");
        return;
    }

    LoteCorte loteActivo = (LoteCorte) request.getAttribute("loteActivo");
    List<SolicitudEnrolamiento> solicitudes = (List<SolicitudEnrolamiento>) request.getAttribute("solicitudesLote");
    List<BitacoraImportacion> alertas = (List<BitacoraImportacion>) request.getAttribute("alertasLote");
    List<LoteCorte> historialLotes = (List<LoteCorte>) request.getAttribute("historialLotes");

    String mensajeExito = (String) session.getAttribute("mensajeExito");
    String mensajeError = (String) session.getAttribute("mensajeError");
    session.removeAttribute("mensajeExito");
    session.removeAttribute("mensajeError");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Administración SICAVI - Consolidación de Cortes</title>
    <style>
        body { font-family: 'Segoe UI', Arial, sans-serif; background: #f0f2f5; margin: 0; color: #222; }
        .topbar { background: #13322B; color: #fff; padding: 14px 28px; display: flex; justify-content: space-between; align-items: center; }
        .topbar h1 { margin: 0; font-size: 18px; }
        .topbar a { color: #B38E5D; text-decoration: none; font-weight: bold; }
        .wrapper { max-width: 1360px; margin: 24px auto; padding: 0 20px; }
        .grid-top { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-bottom: 20px; }
        .card { background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 1px 6px rgba(0,0,0,0.08); margin-bottom: 20px; }
        .card h3 { margin-top: 0; color: #13322B; border-bottom: 2px solid #B38E5D; padding-bottom: 6px; }
        .alert-ok { background: #e6f4ea; border-left: 4px solid #1e8e3e; padding: 12px 16px; margin-bottom: 16px; color: #137333; }
        .alert-err { background: #fce8e6; border-left: 4px solid #d93025; padding: 12px 16px; margin-bottom: 16px; color: #a50e0e; }
        .btn { display: inline-block; background: #285C4D; color: #fff; border: none; padding: 9px 15px; border-radius: 5px; font-size: 13px; font-weight: 600; cursor: pointer; text-decoration: none; margin-right: 6px; margin-bottom: 6px; }
        .btn:hover { background: #13322B; }
        .btn-gold { background: #B38E5D; color: #111; }
        .btn-danger { background: #9f2241; }
        .form-inline { display: flex; gap: 10px; flex-wrap: wrap; align-items: end; }
        .form-inline label { display: block; font-size: 12px; font-weight: 600; margin-bottom: 4px; }
        .form-inline input { padding: 7px 9px; border: 1px solid #ccc; border-radius: 4px; }
        table { width: 100%; border-collapse: collapse; font-size: 12.5px; }
        th, td { border: 1px solid #e0e0e0; padding: 7px 9px; text-align: left; }
        th { background: #13322B; color: #fff; position: sticky; top: 0; }
        tr:nth-child(even) { background: #fafafa; }
        .badge { padding: 3px 7px; border-radius: 4px; font-size: 11px; font-weight: 700; }
        .b-nuevo { background: #e6f4ea; color: #137333; }
        .b-reins { background: #fef7e0; color: #b06000; }
        .b-ins { background: #e8f0fe; color: #1967d2; }
        .b-alerta { background: #fce8e6; color: #c5221f; }
        .table-scroll { max-height: 460px; overflow-y: auto; }
    </style>
</head>
<body>
<div class="topbar">
    <h1>SICAVI | Panel Central de Consolidación (<%= usuario.getLogin() %>)</h1>
    <div>
        <form action="<%= request.getContextPath() %>/CorteAdminServlet" method="get" style="display:inline; margin-right:15px;">
            <select name="loteId" onchange="this.form.submit()" style="padding:5px; border-radius:4px;">
                <% if (historialLotes != null) {
                    for (LoteCorte l : historialLotes) { %>
                        <option value="<%= l.getId() %>" <%= (l.getId() == loteActivo.getId()) ? "selected" : "" %>>
                            <%= l.getCodigoLote() %> [<%= l.getEstatus() %> - <%= l.getTotalRegistros() %> reg.]
                        </option>
                <%  }
                   } %>
            </select>
        </form>
        <a href="<%= request.getContextPath() %>/vistas/login.jsp">Cerrar sesión</a>
    </div>
</div>

<div class="wrapper">
    <% if (mensajeExito != null) { %>
        <div class="alert-ok"><%= mensajeExito %></div>
    <% } %>
    <% if (mensajeError != null) { %>
        <div class="alert-err"><%= mensajeError %></div>
    <% } %>

    <div class="grid-top">
        <!-- Parámetros del periodo -->
        <div class="card">
            <h3>1. Parámetros del Periodo Activo</h3>
            <form action="<%= request.getContextPath() %>/CorteAdminServlet" method="post" class="form-inline">
                <input type="hidden" name="accion" value="actualizar_config">
                <input type="hidden" name="loteId" value="<%= loteActivo.getId() %>">
                <div>
                    <label>Inicio Periodo:</label>
                    <input type="date" name="periodoInicio" value="<%= configCorte.getPeriodoInicio() %>" required>
                </div>
                <div>
                    <label>Fin Periodo:</label>
                    <input type="date" name="periodoFin" value="<%= configCorte.getPeriodoFin() != null ? configCorte.getPeriodoFin() : "" %>">
                </div>
                <div>
                    <label>Contraseña Periodo:</label>
                    <input type="text" name="passwordPeriodo" value="<%= configCorte.getPasswordPeriodo() %>" required>
                </div>
                <button type="submit" class="btn">Guardar Parámetros</button>
            </form>

            <hr style="margin:16px 0; border:0; border-top:1px solid #eee;">
            <form action="<%= request.getContextPath() %>/UploadServlet" method="post" enctype="multipart/form-data" class="form-inline">
                <div>
                    <label>Carga directa de Excel (Admin):</label>
                    <input type="file" name="archivoExcel" accept=".xlsx,.xls" required>
                </div>
                <button type="submit" class="btn btn-gold">Importar al Lote</button>
            </form>
        </div>

        <!-- Acciones del Corte y Descargas -->
        <div class="card">
            <h3>2. Procesamiento y Entregables Oficiales (<%= loteActivo.getCodigoLote() %>)</h3>
            <p style="font-size:13px; margin-top:0;">
                Estatus del lote: <strong><%= loteActivo.getEstatus() %></strong> |
                Total trabajadores únicos: <strong><%= loteActivo.getTotalRegistros() %></strong>
            </p>

            <% if ("ABIERTO".equals(loteActivo.getEstatus())) { %>
                <form action="<%= request.getContextPath() %>/CorteAdminServlet" method="post" style="display:inline;">
                    <input type="hidden" name="accion" value="asignar">
                    <input type="hidden" name="loteId" value="<%= loteActivo.getId() %>">
                    <button type="submit" class="btn">Paso A: Calcular Usuarios y Reinscripciones</button>
                </form>

                <form action="<%= request.getContextPath() %>/CorteAdminServlet" method="post" style="display:inline;"
                      onsubmit="return confirm('¿Confirmas consolidar este lote en el padrón histórico? Esta acción cerrará el corte.');">
                    <input type="hidden" name="accion" value="consolidar">
                    <input type="hidden" name="loteId" value="<%= loteActivo.getId() %>">
                    <button type="submit" class="btn btn-danger">Paso B: Consolidar Padrón y Cerrar Corte</button>
                </form>
            <% } %>

            <div style="margin-top:14px;">
                <strong style="display:block; font-size:12px; margin-bottom:6px;">Descarga de Archivos Generados:</strong>
                <a class="btn btn-gold" href="<%= request.getContextPath() %>/DownloadServlet?tipo=zip&loteId=<%= loteActivo.getId() %>">Descargar Todo (.ZIP)</a>
                <a class="btn" href="<%= request.getContextPath() %>/DownloadServlet?tipo=sicavi&loteId=<%= loteActivo.getId() %>">1. Enrolamiento SICAVI (.csv)</a>
                <a class="btn" href="<%= request.getContextPath() %>/DownloadServlet?tipo=invitaciones&loteId=<%= loteActivo.getId() %>">2. Invitaciones (.xlsx)</a>
                <a class="btn" href="<%= request.getContextPath() %>/DownloadServlet?tipo=reportero&loteId=<%= loteActivo.getId() %>">3. Fmto_enr_usua (.csv)</a>
            </div>
        </div>
    </div>

    <!-- Tabla de Solicitudes del Lote -->
    <div class="card">
        <h3>3. Registros Consolidados en el Lote (<%= solicitudes != null ? solicitudes.size() : 0 %>)</h3>
        <div class="table-scroll">
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Tipo</th>
                        <th>Usuario SICAVI</th>
                        <th>Contraseña</th>
                        <th>Programa</th>
                        <th>Nombre Completo</th>
                        <th>Correo Limpio / SICAVI</th>
                        <th>CURP Limpia / SICAVI</th>
                        <th>OOAD</th>
                        <th>Cursos</th>
                        <th>Observaciones / Acción OPD</th>
                    </tr>
                </thead>
                <tbody>
                <% if (solicitudes != null) {
                    for (SolicitudEnrolamiento s : solicitudes) {
                        String badgeClass = "b-ins";
                        if ("NUEVO".equals(s.getTipoAsignacion())) badgeClass = "b-nuevo";
                        else if ("REINSCRIPCION".equals(s.getTipoAsignacion())) badgeClass = "b-reins";
                        else if ("CON_ALERTAS".equals(s.getEstatusRegistro())) badgeClass = "b-alerta";
                %>
                    <tr>
                        <td><%= s.getId() %></td>
                        <td><span class="badge <%= badgeClass %>"><%= s.getTipoAsignacion() %></span></td>
                        <td><strong><%= s.getUsuarioAsignado() != null ? s.getUsuarioAsignado() : "-" %></strong></td>
                        <td><%= s.getPasswordAsignada() != null ? s.getPasswordAsignada() : "-" %></td>
                        <td><%= s.getPrograma() %></td>
                        <td><%= s.getNombre() %> <%= s.getApellido() %></td>
                        <td>
                            <%= s.getCorreoLimpio() != null ? s.getCorreoLimpio() : "" %>
                            <% if (s.getSubindiceAsignado() > 1) { %>
                                <br><small style="color:#b06000;">SICAVI: <%= s.getCorreoSicavi() %></small>
                            <% } %>
                        </td>
                        <td>
                            <%= s.getCurpLimpia() != null ? s.getCurpLimpia() : "" %>
                            <% if (s.getSubindiceAsignado() > 1) { %>
                                <br><small style="color:#b06000;">SICAVI: <%= s.getCurpSicavi() %></small>
                            <% } %>
                        </td>
                        <td><%= s.getOoad() != null ? s.getOoad() : "" %></td>
                        <td>
                            <% for (SolicitudCurso sc : s.getCursos()) { %>
                                <span class="badge b-ins"><%= sc.getCurso() != null ? sc.getCurso().getClaveCurso() : sc.getCursoId() %></span>
                            <% } %>
                        </td>
                        <td>
                            <% if ("OPD".equals(s.getTipoPrograma()) && "ABIERTO".equals(loteActivo.getEstatus())) { %>
                                <form action="<%= request.getContextPath() %>/CorteAdminServlet" method="post" style="display:flex; gap:4px;">
                                    <input type="hidden" name="accion" value="asignar_opd">
                                    <input type="hidden" name="loteId" value="<%= loteActivo.getId() %>">
                                    <input type="hidden" name="solicitudId" value="<%= s.getId() %>">
                                    <input type="text" name="usuarioManual" placeholder="Matrícula OPD" style="width:110px; padding:4px;" required>
                                    <button type="submit" class="btn" style="padding:4px 8px; margin:0;">OK</button>
                                </form>
                            <% } %>
                            <small style="color:#c5221f;"><%= s.getObservacionesSistema() != null ? s.getObservacionesSistema() : "" %></small>
                        </td>
                    </tr>
                <%  }
                   } %>
                </tbody>
            </table>
        </div>
    </div>

    <!-- Bitácora de Alertas de Importación -->
    <% if (alertas != null && !alertas.isEmpty()) { %>
    <div class="card">
        <h3>4. Bitácora de Alertas de Validación (<%= alertas.size() %>)</h3>
        <div class="table-scroll" style="max-height:240px;">
            <table>
                <thead>
                    <tr>
                        <th>Archivo</th>
                        <th>Hoja</th>
                        <th>Fila Excel</th>
                        <th>Tipo de Alerta</th>
                        <th>Detalle</th>
                    </tr>
                </thead>
                <tbody>
                <% for (BitacoraImportacion a : alertas) { %>
                    <tr>
                        <td><%= a.getArchivo() %></td>
                        <td><%= a.getHoja() %></td>
                        <td><%= a.getFilaExcel() != null ? a.getFilaExcel() : "-" %></td>
                        <td><span class="badge b-alerta"><%= a.getTipoAlerta() %></span></td>
                        <td><%= a.getDetalle() %></td>
                    </tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </div>
    <% } %>
</div>
</body>
</html>