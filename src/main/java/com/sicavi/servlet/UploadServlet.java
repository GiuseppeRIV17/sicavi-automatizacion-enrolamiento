package com.sicavi.servlet;

import com.sicavi.modelo.Usuario;
import com.sicavi.servicio.ImportacionExcelService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Paths;

@WebServlet("/UploadServlet")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2,
    maxFileSize = 1024 * 1024 * 25,
    maxRequestSize = 1024 * 1024 * 30
)
public class UploadServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        Usuario usuario = (session != null) ? (Usuario) session.getAttribute("usuario") : null;

        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
            return;
        }

        boolean esAdmin = (usuario.getRolId() == 1);
        String urlDestino = esAdmin
                ? request.getContextPath() + "/CorteAdminServlet"
                : request.getContextPath() + "/vistas/ooad_panel.jsp";

        try {
            Part filePart = request.getPart("archivoExcel");
            if (filePart == null || filePart.getSize() == 0) {
                session.setAttribute("mensajeError", "Selecciona un archivo Excel (.xlsx o .xls) válido.");
                response.sendRedirect(urlDestino);
                return;
            }

            String nombreArchivo = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
            String nombreLower = nombreArchivo.toLowerCase();
            if (!nombreLower.endsWith(".xlsx") && !nombreLower.endsWith(".xls")) {
                session.setAttribute("mensajeError", "Formato no permitido. Solo se aceptan archivos .xlsx o .xls.");
                response.sendRedirect(urlDestino);
                return;
            }

            Integer ooadId = esAdmin ? null : usuario.getDependenciaId();
            String ooadDefecto = request.getParameter("ooadNombre");

            ImportacionExcelService servicio = new ImportacionExcelService();
            try (InputStream is = filePart.getInputStream()) {
                ImportacionExcelService.ResumenImportacion res = servicio.procesarArchivoExcel(
                        is,
                        nombreArchivo,
                        ooadId,
                        ooadDefecto,
                        usuario.getLogin()
                );

                String mensaje = "Archivo '" + nombreArchivo + "' integrado al lote " + res.getCodigoLote() +
                        ": " + res.getFilasLeidas() + " filas leídas, " +
                        res.getRegistrosInsertados() + " trabajadores nuevos en el corte, " +
                        res.getRegistrosFusionados() + " fusionados y " +
                        res.getAlertasGeneradas() + " alertas de revisión.";

                session.setAttribute("mensajeExito", mensaje);
            }

        } catch (Exception e) {
            session.setAttribute("mensajeError", "Error al procesar el archivo Excel: " + e.getMessage());
        }

        response.sendRedirect(urlDestino);
    }
}