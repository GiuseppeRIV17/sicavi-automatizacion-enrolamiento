package com.sicavi.dao;

import com.sicavi.modelo.BitacoraPadron;
import com.sicavi.modelo.PadronUsuarioSicavi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class PadronDAO {

    /**
     * Busca un trabajador en el padrón histórico por CURP limpia (prioridad 1) o por correo limpio (prioridad 2).
     */
    public PadronUsuarioSicavi buscarEnPadron(Connection con, String tipoPrograma, String curpLimpia, String correoLimpio) throws SQLException {
        if (curpLimpia != null && curpLimpia.length() == 18) {
            String sqlCurp = "SELECT * FROM padron_usuarios_sicavi WHERE tipo_programa = ? AND curp_limpia = ? LIMIT 1";
            try (PreparedStatement ps = con.prepareStatement(sqlCurp)) {
                ps.setString(1, tipoPrograma);
                ps.setString(2, curpLimpia);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearPadron(rs);
                    }
                }
            }
        }

        if (correoLimpio != null && !correoLimpio.isEmpty()) {
            String sqlCorreo = "SELECT * FROM padron_usuarios_sicavi WHERE tipo_programa = ? AND correo_limpio = ? LIMIT 1";
            try (PreparedStatement ps = con.prepareStatement(sqlCorreo)) {
                ps.setString(1, tipoPrograma);
                ps.setString(2, correoLimpio);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearPadron(rs);
                    }
                }
            }
        }
        return null;
    }

    /**
     * Obtiene el máximo número de usuario registrado para Nuevo Ingreso (NI) sin perder dígitos.
     */
    public long obtenerUltimoConsecutivoNI(Connection con, long consecutivoInicial) throws SQLException {
        String sql = "SELECT MAX(CAST(usuario_sicavi AS UNSIGNED)) AS max_id " +
                     "FROM padron_usuarios_sicavi " +
                     "WHERE tipo_programa = 'NI' AND usuario_sicavi REGEXP '^[0-9]+$'";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                long maxEnBase = rs.getLong("max_id");
                if (maxEnBase >= consecutivoInicial) {
                    return maxEnBase;
                }
            }
        }
        return consecutivoInicial - 1;
    }

    /**
     * Obtiene el máximo consecutivo numérico después del prefijo (ej. "0622_") para IMSS-BIENESTAR (IB).
     */
    public long obtenerUltimoConsecutivoIB(Connection con, String prefijoIb) throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(usuario_sicavi, LENGTH(?) + 1) AS UNSIGNED)) AS max_id " +
                     "FROM padron_usuarios_sicavi " +
                     "WHERE tipo_programa = 'IB' AND usuario_sicavi LIKE CONCAT(?, '%')";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, prefijoIb);
            ps.setString(2, prefijoIb);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("max_id");
                }
            }
        }
        return 0L;
    }

    public void insertarEnPadron(Connection con, PadronUsuarioSicavi p) throws SQLException {
        String sql = "INSERT INTO padron_usuarios_sicavi (" +
                "tipo_programa, usuario_sicavi, password_sicavi, nombre, apellido, " +
                "correo_actual, correo_limpio, ooad, categoria, curp_actual, curp_limpia, " +
                "sexo, subindice_actual, ultimo_curso, fecha_ultimo_enrolamiento) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getTipoPrograma());
            ps.setString(2, p.getUsuarioSicavi());
            ps.setString(3, p.getPasswordSicavi());
            ps.setString(4, p.getNombre());
            ps.setString(5, p.getApellido());
            ps.setString(6, p.getCorreoActual());
            ps.setString(7, p.getCorreoLimpio());
            ps.setString(8, p.getOoad());
            ps.setString(9, p.getCategoria());
            ps.setString(10, p.getCurpActual());
            ps.setString(11, p.getCurpLimpia());
            ps.setString(12, p.getSexo());
            ps.setInt(13, p.getSubindiceActual());
            ps.setString(14, p.getUltimoCurso());
            ps.setDate(15, Date.valueOf(p.getFechaUltimoEnrolamiento()));
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setId(keys.getLong(1));
                }
            }
        }
    }

    public void actualizarEnPadron(Connection con, PadronUsuarioSicavi p) throws SQLException {
        String sql = "UPDATE padron_usuarios_sicavi SET " +
                "correo_actual = ?, correo_limpio = ?, ooad = ?, categoria = ?, " +
                "curp_actual = ?, curp_limpia = ?, sexo = ?, subindice_actual = ?, " +
                "ultimo_curso = ?, fecha_ultimo_enrolamiento = ? " +
                "WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getCorreoActual());
            ps.setString(2, p.getCorreoLimpio());
            ps.setString(3, p.getOoad());
            ps.setString(4, p.getCategoria());
            ps.setString(5, p.getCurpActual());
            ps.setString(6, p.getCurpLimpia());
            ps.setString(7, p.getSexo());
            ps.setInt(8, p.getSubindiceActual());
            ps.setString(9, p.getUltimoCurso());
            ps.setDate(10, Date.valueOf(p.getFechaUltimoEnrolamiento()));
            ps.setLong(11, p.getId());
            ps.executeUpdate();
        }
    }

    public void registrarBitacoraPadron(Connection con, BitacoraPadron b) throws SQLException {
        String sql = "INSERT INTO bitacora_padron (" +
                "lote_id, usuario_sistema, accion, tipo_programa, usuario_sicavi, " +
                "nombre_completo, campo_modificado, valor_anterior, valor_nuevo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            if (b.getLoteId() != null) {
                ps.setLong(1, b.getLoteId());
            } else {
                ps.setNull(1, java.sql.Types.BIGINT);
            }
            ps.setString(2, b.getUsuarioSistema());
            ps.setString(3, b.getAccion());
            ps.setString(4, b.getTipoPrograma());
            ps.setString(5, b.getUsuarioSicavi());
            ps.setString(6, b.getNombreCompleto());
            ps.setString(7, b.getCampoModificado());
            ps.setString(8, b.getValorAnterior());
            ps.setString(9, b.getValorNuevo());
            ps.executeUpdate();
        }
    }

    private PadronUsuarioSicavi mapearPadron(ResultSet rs) throws SQLException {
        PadronUsuarioSicavi p = new PadronUsuarioSicavi();
        p.setId(rs.getLong("id"));
        p.setTipoPrograma(rs.getString("tipo_programa"));
        p.setUsuarioSicavi(rs.getString("usuario_sicavi"));
        p.setPasswordSicavi(rs.getString("password_sicavi"));
        p.setNombre(rs.getString("nombre"));
        p.setApellido(rs.getString("apellido"));
        p.setCorreoActual(rs.getString("correo_actual"));
        p.setCorreoLimpio(rs.getString("correo_limpio"));
        p.setOoad(rs.getString("ooad"));
        p.setCategoria(rs.getString("categoria"));
        p.setCurpActual(rs.getString("curp_actual"));
        p.setCurpLimpia(rs.getString("curp_limpia"));
        p.setSexo(rs.getString("sexo"));
        p.setSubindiceActual(rs.getInt("subindice_actual"));
        p.setUltimoCurso(rs.getString("ultimo_curso"));
        if (rs.getDate("fecha_ultimo_enrolamiento") != null) {
            p.setFechaUltimoEnrolamiento(rs.getDate("fecha_ultimo_enrolamiento").toLocalDate());
        }
        return p;
    }
}