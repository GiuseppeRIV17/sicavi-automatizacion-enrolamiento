package com.sicavi.servlet;

import com.sicavi.dao.ConsultaLoteDAO;
import com.sicavi.modelo.LoteCorte;
import com.sicavi.modelo.Usuario;
import com.sicavi.servicio.ExportacionSalidasService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.OutputStream;

@WebServlet("/DownloadServlet")
public class DownloadServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Usuario usuario = (session != null) ? (Usuario) session.getAttribute("usuario") : null;
        if (usuario == null || usuario.getRolId() != 1) {
            response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
            return;
        }

        String tipo = request.getParameter("tipo");
        String loteIdStr = request.getParameter("loteId");
        if (loteIdStr == null || loteIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Falta el parámetro loteId.");
            return;
        }

        long loteId = Long.parseLong(loteIdStr);

        try {
            LoteCorte lote = new ConsultaLoteDAO().obtenerLotePorId(loteId);
            String codigoLote = (lote != null) ? lote.getCodigoLote() : ("LOTE_" + loteId);

            ExportacionSalidasService exportService = new ExportacionSalidasService();
            byte[] contenido;
            String nombreArchivo;
            String contentType;

            if ("sicavi".equalsIgnoreCase(tipo)) {
                contenido = exportService.generarCsvMoodleSicavi(loteId);
                nombreArchivo = "Enrolamiento_SICAVI_" + codigoLote + ".csv";
                contentType = "text/csv; charset=UTF-8";
            } else if ("invitaciones".equalsIgnoreCase(tipo)) {
                contenido = exportService.generarExcelInvitaciones(loteId);
                nombreArchivo = "Salida_Invitaciones_" + codigoLote + ".xlsx";
                contentType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            } else if ("reportero".equalsIgnoreCase(tipo)) {
                contenido = exportService.generarCsvReportero(loteId);
                nombreArchivo = "Salida_Fmto_enr_usua_" + codigoLote + ".csv";
                contentType = "text/csv; charset=UTF-8";
            } else {
                contenido = exportService.generarPaqueteZipCompleto(loteId, codigoLote);
                nombreArchivo = "Paquete_SICAVI_" + codigoLote + ".zip";
                contentType = "application/zip";
            }

            response.setContentType(contentType);
            response.setHeader("Content-Disposition", "attachment; filename=\"" + nombreArchivo + "\"");
            response.setContentLength(contenido.length);

            try (OutputStream out = response.getOutputStream()) {
                out.write(contenido);
                out.flush();
            }

        } catch (Exception e) {
            throw new ServletException("Error al generar archivo de salida SICAVI", e);
        }
    }
}