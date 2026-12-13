package com.sicavi.dao;

import com.sicavi.conexion.Conexion;
import com.sicavi.modelo.CatalogoCurso;
import com.sicavi.modelo.SolicitudCurso;
import com.sicavi.modelo.SolicitudEnrolamiento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AsignacionDAO {

    public List<SolicitudEnrolamiento> listarSolicitudesConCursosPorLote(long loteId) throws SQLException {
        Map<Long, SolicitudEnrolamiento> mapaSolicitudes = new LinkedHashMap<>();

        String sqlSol = "SELECT * FROM solicitudes_enrolamiento WHERE lote_id = ? ORDER BY id ASC";
        String sqlCursos = "SELECT sc.id AS sc_id, sc.solicitud_id, sc.curso_id, sc.origen, " +
                           "cc.clave_curso, cc.nombre_curso, cc.clave_grupo_moodle, cc.orden_columna " +
                           "FROM solicitud_cursos sc " +
                           "INNER JOIN catalogo_cursos cc ON sc.curso_id = cc.id " +
                           "INNER JOIN solicitudes_enrolamiento se ON sc.solicitud_id = se.id " +
                           "WHERE se.lote_id = ? " +
                           "ORDER BY cc.orden_columna ASC, cc.id ASC";

        try (Connection con = Conexion.getConexion()) {
            try (PreparedStatement ps = con.prepareStatement(sqlSol)) {
                ps.setLong(1, loteId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        SolicitudEnrolamiento s = new SolicitudEnrolamiento();
                        s.setId(rs.getLong("id"));
                        s.setLoteId(rs.getLong("lote_id"));
                        int ooadId = rs.getInt("ooad_remitente_id");
                        if (!rs.wasNull()) s.setOoadRemitenteId(ooadId);
                        s.setArchivoOrigen(rs.getString("archivo_origen"));
                        int filaOrig = rs.getInt("fila_origen");
                        if (!rs.wasNull()) s.setFilaOrigen(filaOrig);

                        s.setEstatusRegistro(rs.getString("estatus_registro"));
                        s.setTipoAsignacion(rs.getString("tipo_asignacion"));
                        s.setSubindiceAsignado(rs.getInt("subindice_asignado"));
                        s.setObservacionesSistema(rs.getString("observaciones_sistema"));
                        s.setObservacionesUsuario(rs.getString("observaciones_usuario"));
                        s.setUsuarioAsignado(rs.getString("usuario_asignado"));
                        s.setPasswordAsignada(rs.getString("password_asignada"));
                        s.setAsignadoManualmente(rs.getBoolean("asignado_manualmente"));
                        s.setPrograma(rs.getString("programa"));
                        s.setTipoPrograma(rs.getString("tipo_programa"));
                        s.setNombre(rs.getString("nombre"));
                        s.setApellido(rs.getString("apellido"));
                        s.setCorreoLimpio(rs.getString("correo_limpio"));
                        s.setCorreoSicavi(rs.getString("correo_sicavi"));
                        s.setOoad(rs.getString("ooad"));
                        s.setCategoria(rs.getString("categoria"));
                        s.setCurpLimpia(rs.getString("curp_limpia"));
                        s.setCurpSicavi(rs.getString("curp_sicavi"));
                        s.setSexo(rs.getString("sexo"));
                        mapaSolicitudes.put(s.getId(), s);
                    }
                }
            }

            try (PreparedStatement ps = con.prepareStatement(sqlCursos)) {
                ps.setLong(1, loteId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        long solId = rs.getLong("solicitud_id");
                        SolicitudEnrolamiento sol = mapaSolicitudes.get(solId);
                        if (sol != null) {
                            CatalogoCurso cc = new CatalogoCurso();
                            cc.setId(rs.getInt("curso_id"));
                            cc.setClaveCurso(rs.getString("clave_curso"));
                            cc.setNombreCurso(rs.getString("nombre_curso"));
                            cc.setClaveGrupoMoodle(rs.getString("clave_grupo_moodle"));
                            cc.setOrdenColumna(rs.getInt("orden_columna"));

                            SolicitudCurso sc = new SolicitudCurso();
                            sc.setId(rs.getLong("sc_id"));
                            sc.setSolicitudId(solId);
                            sc.setCursoId(cc.getId());
                            sc.setOrigen(rs.getString("origen"));
                            sc.setCurso(cc);
                            sol.getCursos().add(sc);
                        }
                    }
                }
            }
        }
        return new ArrayList<>(mapaSolicitudes.values());
    }

    public void guardarResultadosAsignacion(List<SolicitudEnrolamiento> solicitudes,
                                            List<SolicitudCurso> nuevosCursosObligatorios) throws SQLException {
        String sqlUpdateSol = "UPDATE solicitudes_enrolamiento SET " +
                "estatus_registro = ?, tipo_asignacion = ?, subindice_asignado = ?, " +
                "usuario_asignado = ?, password_asignada = ?, correo_sicavi = ?, curp_sicavi = ?, " +
                "observaciones_sistema = ? " +
                "WHERE id = ?";

        String sqlInsertCurso = "INSERT IGNORE INTO solicitud_cursos (solicitud_id, curso_id, origen) VALUES (?, ?, ?)";

        Connection con = null;
        try {
            con = Conexion.getConexion();
            con.setAutoCommit(false);

            try (PreparedStatement psSol = con.prepareStatement(sqlUpdateSol);
                 PreparedStatement psCurso = con.prepareStatement(sqlInsertCurso)) {

                for (SolicitudEnrolamiento s : solicitudes) {
                    psSol.setString(1, s.getEstatusRegistro());
                    psSol.setString(2, s.getTipoAsignacion());
                    psSol.setInt(3, s.getSubindiceAsignado());
                    psSol.setString(4, s.getUsuarioAsignado());
                    psSol.setString(5, s.getPasswordAsignada());
                    psSol.setString(6, s.getCorreoSicavi());
                    psSol.setString(7, s.getCurpSicavi());
                    psSol.setString(8, s.getObservacionesSistema());
                    psSol.setLong(9, s.getId());
                    psSol.addBatch();
                }
                psSol.executeBatch();

                for (SolicitudCurso sc : nuevosCursosObligatorios) {
                    psCurso.setLong(1, sc.getSolicitudId());
                    psCurso.setInt(2, sc.getCursoId());
                    psCurso.setString(3, sc.getOrigen());
                    psCurso.addBatch();
                }
                psCurso.executeBatch();
            }

            con.commit();
        } catch (SQLException e) {
            if (con != null) con.rollback();
            throw e;
        } finally {
            if (con != null) {
                con.setAutoCommit(true);
                con.close();
            }
        }
    }

    /**
     * Permite al administrador capturar manualmente la matrícula/usuario para registros OPD.
     */
    public void asignarUsuarioManualOPD(long solicitudId, String usuarioManual) throws SQLException {
        String sql = "UPDATE solicitudes_enrolamiento SET " +
                     "usuario_asignado = ?, asignado_manualmente = 1, " +
                     "tipo_asignacion = 'OPD_MANUAL', estatus_registro = 'VALIDO' " +
                     "WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuarioManual.trim());
            ps.setLong(2, solicitudId);
            ps.executeUpdate();
        }
    }

    public void marcarLoteComoConsolidado(Connection con, long loteId) throws SQLException {
        String sqlSolicitudes = "UPDATE solicitudes_enrolamiento SET estatus_registro = 'CONSOLIDADO' WHERE lote_id = ?";
        String sqlLote = "UPDATE lotes_corte SET estatus = 'CONSOLIDADO', fecha_consolidacion = NOW() WHERE id = ?";

        try (PreparedStatement ps1 = con.prepareStatement(sqlSolicitudes);
             PreparedStatement ps2 = con.prepareStatement(sqlLote)) {
            ps1.setLong(1, loteId);
            ps1.executeUpdate();

            ps2.setLong(1, loteId);
            ps2.executeUpdate();
        }
    }
}