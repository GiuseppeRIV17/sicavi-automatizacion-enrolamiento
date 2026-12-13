package com.sicavi.dao;

import com.sicavi.conexion.Conexion;
import com.sicavi.modelo.BitacoraImportacion;
import com.sicavi.modelo.LoteCorte;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ConsultaLoteDAO {

    public LoteCorte obtenerLotePorId(long loteId) throws SQLException {
        String sql = "SELECT * FROM lotes_corte WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, loteId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearLote(rs);
                }
            }
        }
        return null;
    }

    public List<LoteCorte> listarUltimosLotes(int limite) throws SQLException {
        List<LoteCorte> lista = new ArrayList<>();
        String sql = "SELECT * FROM lotes_corte ORDER BY id DESC LIMIT ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearLote(rs));
                }
            }
        }
        return lista;
    }

    public List<BitacoraImportacion> listarAlertasPorLote(long loteId) throws SQLException {
        List<BitacoraImportacion> alertas = new ArrayList<>();
        String sql = "SELECT * FROM bitacora_importacion WHERE lote_id = ? ORDER BY id ASC";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, loteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BitacoraImportacion b = new BitacoraImportacion();
                    b.setId(rs.getLong("id"));
                    b.setLoteId(rs.getLong("lote_id"));
                    long solId = rs.getLong("solicitud_id");
                    if (!rs.wasNull()) b.setSolicitudId(solId);
                    b.setArchivo(rs.getString("archivo"));
                    b.setHoja(rs.getString("hoja"));
                    int fila = rs.getInt("fila_excel");
                    if (!rs.wasNull()) b.setFilaExcel(fila);
                    b.setTipoAlerta(rs.getString("tipo_alerta"));
                    b.setDetalle(rs.getString("detalle"));
                    b.setResuelto(rs.getBoolean("resuelto"));
                    alertas.add(b);
                }
            }
        }
        return alertas;
    }

    public void actualizarConfiguracionCorte(LocalDate periodoInicio,
                                             LocalDate periodoFin,
                                             String passwordPeriodo,
                                             String actualizadoPor) throws SQLException {
        String sql = "UPDATE configuracion_corte SET " +
                     "periodo_inicio = ?, periodo_fin = ?, password_periodo = ?, actualizado_por = ? " +
                     "WHERE id = 1";
        String sqlLoteAbierto = "UPDATE lotes_corte SET periodo_inicio_aplicado = ?, password_aplicada = ? " +
                                "WHERE estatus = 'ABIERTO'";

        try (Connection con = Conexion.getConexion()) {
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(periodoInicio));
                if (periodoFin != null) {
                    ps.setDate(2, Date.valueOf(periodoFin));
                } else {
                    ps.setNull(2, java.sql.Types.DATE);
                }
                ps.setString(3, passwordPeriodo.trim());
                ps.setString(4, actualizadoPor);
                ps.executeUpdate();
            }

            try (PreparedStatement psLote = con.prepareStatement(sqlLoteAbierto)) {
                psLote.setDate(1, Date.valueOf(periodoInicio));
                psLote.setString(2, passwordPeriodo.trim());
                psLote.executeUpdate();
            }
        }
    }

    private LoteCorte mapearLote(ResultSet rs) throws SQLException {
        LoteCorte lote = new LoteCorte();
        lote.setId(rs.getLong("id"));
        lote.setCodigoLote(rs.getString("codigo_lote"));
        if (rs.getDate("fecha_corte") != null) {
            lote.setFechaCorte(rs.getDate("fecha_corte").toLocalDate());
        }
        if (rs.getDate("periodo_inicio_aplicado") != null) {
            lote.setPeriodoInicioAplicado(rs.getDate("periodo_inicio_aplicado").toLocalDate());
        }
        lote.setPasswordAplicada(rs.getString("password_aplicada"));
        lote.setEstatus(rs.getString("estatus"));
        lote.setTotalRegistros(rs.getInt("total_registros"));
        lote.setCreadoPor(rs.getString("creado_por"));
        return lote;
    }
}