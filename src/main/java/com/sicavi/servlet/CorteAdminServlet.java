package com.sicavi.servlet;

import com.sicavi.dao.AsignacionDAO;
import com.sicavi.dao.ConfiguracionDAO;
import com.sicavi.dao.ConsultaLoteDAO;
import com.sicavi.dao.LoteSolicitudesDAO;
import com.sicavi.modelo.BitacoraImportacion;
import com.sicavi.modelo.ConfiguracionCorte;
import com.sicavi.modelo.LoteCorte;
import com.sicavi.modelo.SolicitudEnrolamiento;
import com.sicavi.modelo.Usuario;
import com.sicavi.servicio.AsignacionConsolidacionService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/CorteAdminServlet")
public class CorteAdminServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Usuario usuario = (session != null) ? (Usuario) session.getAttribute("usuario") : null;
        if (usuario == null || usuario.getRolId() != 1) {
            response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
            return;
        }

        try {
            ConfiguracionDAO cfgDao = new ConfiguracionDAO();
            LoteSolicitudesDAO loteDao = new LoteSolicitudesDAO();
            ConsultaLoteDAO consultaDao = new ConsultaLoteDAO();
            AsignacionDAO asigDao = new AsignacionDAO();

            ConfiguracionCorte config = cfgDao.obtenerConfiguracionActiva();
            LoteCorte loteActivo;

            String loteIdParam = request.getParameter("loteId");
            if (loteIdParam != null && !loteIdParam.isEmpty()) {
                loteActivo = consultaDao.obtenerLotePorId(Long.parseLong(loteIdParam));
                if (loteActivo == null) {
                    loteActivo = loteDao.obtenerOCrearLoteAbierto(usuario.getLogin());
                }
            } else {
                loteActivo = loteDao.obtenerOCrearLoteAbierto(usuario.getLogin());
            }

            List<SolicitudEnrolamiento> solicitudes = asigDao.listarSolicitudesConCursosPorLote(loteActivo.getId());
            List<BitacoraImportacion> alertas = consultaDao.listarAlertasPorLote(loteActivo.getId());
            List<LoteCorte> historialLotes = consultaDao.listarUltimosLotes(15);

            request.setAttribute("configCorte", config);
            request.setAttribute("loteActivo", loteActivo);
            request.setAttribute("solicitudesLote", solicitudes);
            request.setAttribute("alertasLote", alertas);
            request.setAttribute("historialLotes", historialLotes);

            request.getRequestDispatcher("/vistas/admin_panel.jsp").forward(request, response);

        } catch (Exception e) {
            throw new ServletException("Error al cargar el panel de administración SICAVI", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        Usuario usuario = (session != null) ? (Usuario) session.getAttribute("usuario") : null;
        if (usuario == null || usuario.getRolId() != 1) {
            response.sendRedirect(request.getContextPath() + "/vistas/login.jsp");
            return;
        }

        String accion = request.getParameter("accion");
        String loteIdStr = request.getParameter("loteId");
        long loteId = (loteIdStr != null && !loteIdStr.isEmpty()) ? Long.parseLong(loteIdStr) : 0L;

        try {
            AsignacionConsolidacionService motorService = new AsignacionConsolidacionService();
            ConsultaLoteDAO consultaDao = new ConsultaLoteDAO();

            if ("asignar".equals(accion)) {
                AsignacionConsolidacionService.ResumenAsignacion res = motorService.procesarAsignacionesLote(loteId);
                session.setAttribute("mensajeExito",
                        "Asignación ejecutada: " + res.getTotalProcesados() + " procesados (" +
                        res.getNuevos() + " nuevos, " + res.getReinscripciones() + " reinscripciones, " +
                        res.getYaInscritos() + " ya inscritos en periodo, " +
                        res.getOpdPendientesManual() + " OPD pendientes).");

            } else if ("asignar_opd".equals(accion)) {
                long solicitudId = Long.parseLong(request.getParameter("solicitudId"));
                String usuarioManual = request.getParameter("usuarioManual");
                if (usuarioManual != null && !usuarioManual.trim().isEmpty()) {
                    new AsignacionDAO().asignarUsuarioManualOPD(solicitudId, usuarioManual);
                    session.setAttribute("mensajeExito", "Usuario OPD asignado manualmente: " + usuarioManual.trim());
                }

            } else if ("consolidar".equals(accion)) {
                AsignacionConsolidacionService.ResumenConsolidacion res =
                        motorService.consolidarLoteEnPadron(loteId, usuario.getLogin());
                session.setAttribute("mensajeExito",
                        "Lote consolidado en padrón histórico: " + res.getAltasPadron() + " altas, " +
                        res.getActualizacionesPadron() + " actualizaciones (" +
                        res.getCambiosAuditados() + " cambios auditados en bitácora).");

            } else if ("actualizar_config".equals(accion)) {
                LocalDate inicio = LocalDate.parse(request.getParameter("periodoInicio"));
                String finStr = request.getParameter("periodoFin");
                LocalDate fin = (finStr != null && !finStr.isEmpty()) ? LocalDate.parse(finStr) : null;
                String password = request.getParameter("passwordPeriodo");
                consultaDao.actualizarConfiguracionCorte(inicio, fin, password, usuario.getLogin());
                session.setAttribute("mensajeExito", "Parámetros del periodo actualizados correctamente.");
            }

        } catch (Exception e) {
            session.setAttribute("mensajeError", "Atención: " + e.getMessage());
        }

        String redirectUrl = request.getContextPath() + "/CorteAdminServlet";
        if (loteId > 0) {
            redirectUrl += "?loteId=" + loteId;
        }
        response.sendRedirect(redirectUrl);
    }
} 