package com.sicavi.dao;

import com.sicavi.conexion.Conexion;
import com.sicavi.modelo.BitacoraImportacion;
import com.sicavi.modelo.ConfiguracionCorte;
import com.sicavi.modelo.LoteCorte;
import com.sicavi.modelo.SolicitudCurso;
import com.sicavi.modelo.SolicitudEnrolamiento;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class LoteSolicitudesDAO {

    public LoteCorte obtenerOCrearLoteAbierto(String usuarioCreador) throws SQLException {
        String sqlBuscar = "SELECT * FROM lotes_corte WHERE estatus = 'ABIERTO' ORDER BY id DESC LIMIT 1";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sqlBuscar);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                LoteCorte lote = new LoteCorte();
                lote.setId(rs.getLong("id"));
                lote.setCodigoLote(rs.getString("codigo_lote"));
                lote.setFechaCorte(rs.getDate("fecha_corte").toLocalDate());
                lote.setPeriodoInicioAplicado(rs.getDate("periodo_inicio_aplicado").toLocalDate());
                lote.setPasswordAplicada(rs.getString("password_aplicada"));
                lote.setEstatus(rs.getString("estatus"));
                lote.setTotalRegistros(rs.getInt("total_registros"));
                lote.setCreadoPor(rs.getString("creado_por"));
                return lote;
            }
        }

        ConfiguracionCorte cfg = new ConfiguracionDAO().obtenerConfiguracionActiva();
        LocalDate hoy = LocalDate.now();
        String codigoBase = "CORTE-" + hoy.format(DateTimeFormatter.ISO_LOCAL_DATE) + "-" + (System.currentTimeMillis() % 10000);

        String sqlInsert = "INSERT INTO lotes_corte (codigo_lote, fecha_corte, periodo_inicio_aplicado, password_aplicada, estatus, total_registros, creado_por) " +
                           "VALUES (?, ?, ?, ?, 'ABIERTO', 0, ?)";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, codigoBase);
            ps.setDate(2, Date.valueOf(hoy));
            ps.setDate(3, Date.valueOf(cfg.getPeriodoInicio()));
            ps.setString(4, cfg.getPasswordPeriodo());
            ps.setString(5, usuarioCreador);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    LoteCorte nuevo = new LoteCorte();
                    nuevo.setId(keys.getLong(1));
                    nuevo.setCodigoLote(codigoBase);
                    nuevo.setFechaCorte(hoy);
                    nuevo.setPeriodoInicioAplicado(cfg.getPeriodoInicio());
                    nuevo.setPasswordAplicada(cfg.getPasswordPeriodo());
                    nuevo.setEstatus("ABIERTO");
                    nuevo.setCreadoPor(usuarioCreador);
                    return nuevo;
                }
            }
        }
        throw new SQLException("No se pudo crear un lote abierto.");
    }

    public int[] guardarLoteImportado(long loteId,
                                      List<SolicitudEnrolamiento> solicitudes,
                                      List<BitacoraImportacion> alertas) throws SQLException {
        int insertados = 0;
        int fusionados = 0;

        String sqlInsertSol = "INSERT INTO solicitudes_enrolamiento (" +
                "lote_id, ooad_remitente_id, archivo_origen, fila_origen, estatus_registro, tipo_asignacion, " +
                "observaciones_sistema, observaciones_usuario, programa, tipo_programa, nombre, apellido, " +
                "correo_limpio, ooad, categoria, curp_limpia, sexo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String sqlInsertCurso = "INSERT IGNORE INTO solicitud_cursos (solicitud_id, curso_id, origen) VALUES (?, ?, ?)";

        String sqlInsertAlerta = "INSERT INTO bitacora_importacion " +
                "(lote_id, solicitud_id, archivo, hoja, fila_excel, tipo_alerta, detalle) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        String sqlUpdateTotal = "UPDATE lotes_corte SET total_registros = (SELECT COUNT(*) FROM solicitudes_enrolamiento WHERE lote_id = ?) WHERE id = ?";

        Connection con = null;
        try {
            con = Conexion.getConexion();
            con.setAutoCommit(false);

            try (PreparedStatement psSol = con.prepareStatement(sqlInsertSol, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psCurso = con.prepareStatement(sqlInsertCurso);
                 PreparedStatement psAlerta = con.prepareStatement(sqlInsertAlerta)) {

                for (SolicitudEnrolamiento sol : solicitudes) {
                    Long idExistente = buscarSolicitudExistenteEnLote(con, loteId, sol.getCurpLimpia(), sol.getCorreoLimpio());

                    if (idExistente != null) {
                        // Fusión de cursos (equivale a Macro2 cuando el trabajador ya estaba en el corte)
                        for (SolicitudCurso sc : sol.getCursos()) {
                            psCurso.setLong(1, idExistente);
                            psCurso.setInt(2, sc.getCursoId());
                            psCurso.setString(3, sc.getOrigen());
                            psCurso.addBatch();
                        }
                        fusionados++;
                    } else {
                        psSol.setLong(1, loteId);
                        if (sol.getOoadRemitenteId() != null) {
                            psSol.setInt(2, sol.getOoadRemitenteId());
                        } else {
                            psSol.setNull(2, Types.INTEGER);
                        }
                        psSol.setString(3, sol.getArchivoOrigen());
                        if (sol.getFilaOrigen() != null) {
                            psSol.setInt(4, sol.getFilaOrigen());
                        } else {
                            psSol.setNull(4, Types.INTEGER);
                        }
                        psSol.setString(5, sol.getEstatusRegistro());
                        psSol.setString(6, sol.getTipoAsignacion());
                        psSol.setString(7, sol.getObservacionesSistema());
                        psSol.setString(8, sol.getObservacionesUsuario());
                        psSol.setString(9, sol.getPrograma());
                        psSol.setString(10, sol.getTipoPrograma());
                        psSol.setString(11, sol.getNombre());
                        psSol.setString(12, sol.getApellido());
                        psSol.setString(13, sol.getCorreoLimpio());
                        psSol.setString(14, sol.getOoad());
                        psSol.setString(15, sol.getCategoria());
                        psSol.setString(16, sol.getCurpLimpia());
                        psSol.setString(17, sol.getSexo());
                        psSol.executeUpdate();

                        long nuevaSolicitudId = 0;
                        try (ResultSet keys = psSol.getGeneratedKeys()) {
                            if (keys.next()) {
                                nuevaSolicitudId = keys.getLong(1);
                                sol.setId(nuevaSolicitudId);
                            }
                        }

                        for (SolicitudCurso sc : sol.getCursos()) {
                            psCurso.setLong(1, nuevaSolicitudId);
                            psCurso.setInt(2, sc.getCursoId());
                            psCurso.setString(3, sc.getOrigen());
                            psCurso.addBatch();
                        }
                        insertados++;
                    }
                }
                psCurso.executeBatch();

                for (BitacoraImportacion alerta : alertas) {
                    psAlerta.setLong(1, loteId);
                    if (alerta.getSolicitudId() != null && alerta.getSolicitudId() > 0) {
                        psAlerta.setLong(2, alerta.getSolicitudId());
                    } else {
                        psAlerta.setNull(2, Types.BIGINT);
                    }
                    psAlerta.setString(3, alerta.getArchivo());
                    psAlerta.setString(4, alerta.getHoja());
                    if (alerta.getFilaExcel() != null) {
                        psAlerta.setInt(5, alerta.getFilaExcel());
                    } else {
                        psAlerta.setNull(5, Types.INTEGER);
                    }
                    psAlerta.setString(6, alerta.getTipoAlerta());
                    psAlerta.setString(7, alerta.getDetalle());
                    psAlerta.addBatch();
                }
                psAlerta.executeBatch();
            }

            try (PreparedStatement psTotal = con.prepareStatement(sqlUpdateTotal)) {
                psTotal.setLong(1, loteId);
                psTotal.setLong(2, loteId);
                psTotal.executeUpdate();
            }

            con.commit();
            return new int[]{insertados, fusionados};

        } catch (SQLException e) {
            if (con != null) {
                con.rollback();
            }
            throw e;
        } finally {
            if (con != null) {
                con.setAutoCommit(true);
                con.close();
            }
        }
    }

    private Long buscarSolicitudExistenteEnLote(Connection con, long loteId, String curpLimpia, String correoLimpio) throws SQLException {
        if (curpLimpia != null && curpLimpia.length() == 18) {
            String sqlCurp = "SELECT id FROM solicitudes_enrolamiento WHERE lote_id = ? AND curp_limpia = ? LIMIT 1";
            try (PreparedStatement ps = con.prepareStatement(sqlCurp)) {
                ps.setLong(1, loteId);
                ps.setString(2, curpLimpia);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return rs.getLong("id");
                }
            }
        }
        if (correoLimpio != null && !correoLimpio.isEmpty()) {
            String sqlCorreo = "SELECT id FROM solicitudes_enrolamiento WHERE lote_id = ? AND correo_limpio = ? LIMIT 1";
            try (PreparedStatement ps = con.prepareStatement(sqlCorreo)) {
                ps.setLong(1, loteId);
                ps.setString(2, correoLimpio);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return rs.getLong("id");
                }
            }
        }
        return null;
    }
}
