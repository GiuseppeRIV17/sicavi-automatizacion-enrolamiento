package com.sicavi.servicio;

import com.sicavi.conexion.Conexion;
import com.sicavi.dao.AsignacionDAO;
import com.sicavi.dao.ConfiguracionDAO;
import com.sicavi.dao.PadronDAO;
import com.sicavi.modelo.BitacoraPadron;
import com.sicavi.modelo.CatalogoCurso;
import com.sicavi.modelo.ConfiguracionCorte;
import com.sicavi.modelo.PadronUsuarioSicavi;
import com.sicavi.modelo.SolicitudCurso;
import com.sicavi.modelo.SolicitudEnrolamiento;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class AsignacionConsolidacionService {

    public static class ResumenAsignacion {
        private int totalProcesados;
        private int nuevos;
        private int reinscripciones;
        private int yaInscritos;
        private int opdPendientesManual;
        private int duplicadosLote;
        private int cursosObligatoriosAgregados;

        public int getTotalProcesados() { return totalProcesados; }
        public int getNuevos() { return nuevos; }
        public int getReinscripciones() { return reinscripciones; }
        public int getYaInscritos() { return yaInscritos; }
        public int getOpdPendientesManual() { return opdPendientesManual; }
        public int getDuplicadosLote() { return duplicadosLote; }
        public int getCursosObligatoriosAgregados() { return cursosObligatoriosAgregados; }
    }

    public static class ResumenConsolidacion {
        private int altasPadron;
        private int actualizacionesPadron;
        private int cambiosAuditados;

        public int getAltasPadron() { return altasPadron; }
        public int getActualizacionesPadron() { return actualizacionesPadron; }
        public int getCambiosAuditados() { return cambiosAuditados; }
    }

    /**
     * FASE 1: Calcula usuarios, contraseñas, subíndices R0x_ y cursos obligatorios en el lote abierto.
     */
    public ResumenAsignacion procesarAsignacionesLote(long loteId) throws SQLException {
        ConfiguracionDAO cfgDao = new ConfiguracionDAO();
        AsignacionDAO asigDao = new AsignacionDAO();
        PadronDAO padronDao = new PadronDAO();

        ConfiguracionCorte cfg = cfgDao.obtenerConfiguracionActiva();
        List<CatalogoCurso> cursosActivos = cfgDao.obtenerCursosActivos();
        List<SolicitudEnrolamiento> solicitudes = asigDao.listarSolicitudesConCursosPorLote(loteId);
        List<SolicitudCurso> nuevosCursosObligatorios = new ArrayList<>();

        ResumenAsignacion resumen = new ResumenAsignacion();
        resumen.totalProcesados = solicitudes.size();

        Set<String> curpsVistasEnLote = new HashSet<>();
        Set<String> correosVistosEnLote = new HashSet<>();

        try (Connection con = Conexion.getConexion()) {
            long contadorNi = padronDao.obtenerUltimoConsecutivoNI(con, cfg.getConsecutivoInicialNi());
            long contadorIb = padronDao.obtenerUltimoConsecutivoIB(con, cfg.getPrefijoIdIb());

            for (SolicitudEnrolamiento sol : solicitudes) {
                // 1. Inyectar cursos obligatorios según el programa (NI, IB, OPD)
                inyectarCursosObligatorios(sol, cursosActivos, nuevosCursosObligatorios, resumen);

                String tipoProg = sol.getTipoPrograma();
                String curpLimpia = sol.getCurpLimpia() != null ? sol.getCurpLimpia() : "";
                String correoLimpio = sol.getCorreoLimpio() != null ? sol.getCorreoLimpio() : "";

                // 2. Verificar duplicados residuales dentro del mismo corte
                boolean esDuplicado = false;
                if (curpLimpia.length() == 18) {
                    if (curpsVistasEnLote.contains(curpLimpia)) {
                        esDuplicado = true;
                    } else {
                        curpsVistasEnLote.add(curpLimpia);
                    }
                } else if (!correoLimpio.isEmpty()) {
                    if (correosVistosEnLote.contains(correoLimpio)) {
                        esDuplicado = true;
                    } else {
                        correosVistosEnLote.add(correoLimpio);
                    }
                }

                if (esDuplicado) {
                    sol.setTipoAsignacion("DUPLICADO_LOTE");
                    sol.setEstatusRegistro("CON_ALERTAS");
                    agregarObservacionSistema(sol, "Registro duplicado dentro del mismo lote");
                    resumen.duplicadosLote++;
                    continue;
                }

                // 3. Caso OPD: requiere asignación manual de matrícula
                if ("OPD".equals(tipoProg)) {
                    sol.setSubindiceAsignado(1);
                    sol.setCorreoSicavi(correoLimpio);
                    sol.setCurpSicavi(curpLimpia);
                    if (sol.getPasswordAsignada() == null || sol.getPasswordAsignada().isEmpty()) {
                        sol.setPasswordAsignada(cfg.getPasswordPeriodo());
                    }

                    if (sol.isAsignadoManualmente() && sol.getUsuarioAsignado() != null
                            && !sol.getUsuarioAsignado().isEmpty()
                            && !sol.getUsuarioAsignado().startsWith("OPD:")) {
                        sol.setTipoAsignacion("OPD_MANUAL");
                        if (sol.getObservacionesSistema() == null || sol.getObservacionesSistema().isEmpty()) {
                            sol.setEstatusRegistro("VALIDO");
                        }
                    } else {
                        sol.setTipoAsignacion("OPD_MANUAL");
                        sol.setUsuarioAsignado("OPD: ASIGNAR USUARIO A MANO");
                        sol.setEstatusRegistro("CON_ALERTAS");
                        resumen.opdPendientesManual++;
                    }
                    continue;
                }

                // 4. Caso NI (Usuario Médica) o IB (IMSS-BIENESTAR): buscar en padrón histórico
                PadronUsuarioSicavi enPadron = padronDao.buscarEnPadron(con, tipoProg, curpLimpia, correoLimpio);

                if (enPadron != null) {
                    // Conserva su usuario y contraseña originales
                    sol.setUsuarioAsignado(enPadron.getUsuarioSicavi());
                    sol.setPasswordAsignada(enPadron.getPasswordSicavi());

                    LocalDate fechaUltimo = enPadron.getFechaUltimoEnrolamiento();
                    boolean mismoPeriodo = (fechaUltimo != null && !fechaUltimo.isBefore(cfg.getPeriodoInicio()));

                    if (mismoPeriodo) {
                        int subActual = Math.max(1, enPadron.getSubindiceActual());
                        sol.setTipoAsignacion("YA_INSCRITO");
                        sol.setSubindiceAsignado(subActual);
                        sol.setCorreoSicavi(formatearCorreoSicavi(correoLimpio, subActual, cfg));
                        sol.setCurpSicavi(formatearCurpSicavi(curpLimpia, tipoProg, subActual, cfg));
                        resumen.yaInscritos++;
                    } else {
                        int nuevoSub = Math.max(1, enPadron.getSubindiceActual()) + 1;
                        sol.setTipoAsignacion("REINSCRIPCION");
                        sol.setSubindiceAsignado(nuevoSub);
                        sol.setCorreoSicavi(formatearCorreoSicavi(correoLimpio, nuevoSub, cfg));
                        sol.setCurpSicavi(formatearCurpSicavi(curpLimpia, tipoProg, nuevoSub, cfg));
                        resumen.reinscripciones++;
                    }
                } else {
                    // Usuario de primera vez: generar nuevo ID consecutivo
                    String nuevoUsuario;
                    if ("IB".equals(tipoProg)) {
                        contadorIb++;
                        nuevoUsuario = cfg.getPrefijoIdIb() + String.format("%0" + cfg.getAnchoIdIb() + "d", contadorIb);
                    } else {
                        contadorNi++;
                        nuevoUsuario = String.valueOf(contadorNi);
                    }

                    sol.setTipoAsignacion("NUEVO");
                    sol.setSubindiceAsignado(1);
                    sol.setUsuarioAsignado(nuevoUsuario);
                    sol.setPasswordAsignada(cfg.getPasswordPeriodo());
                    sol.setCorreoSicavi(correoLimpio);
                    sol.setCurpSicavi(curpLimpia);
                    resumen.nuevos++;
                }

                if (sol.getObservacionesSistema() == null || sol.getObservacionesSistema().isEmpty()) {
                    sol.setEstatusRegistro("VALIDO");
                } else {
                    sol.setEstatusRegistro("CON_ALERTAS");
                }
            }
        }

        asigDao.guardarResultadosAsignacion(solicitudes, nuevosCursosObligatorios);
        return resumen;
    }

    /**
     * FASE 2: Impacta el padrón histórico (altas y actualizaciones), audita en bitacora_padron y cierra el lote.
     */
    public ResumenConsolidacion consolidarLoteEnPadron(long loteId, String usuarioAdmin) throws Exception {
        AsignacionDAO asigDao = new AsignacionDAO();
        PadronDAO padronDao = new PadronDAO();
        List<SolicitudEnrolamiento> solicitudes = asigDao.listarSolicitudesConCursosPorLote(loteId);

        // Validar que no haya registros OPD sin usuario asignado
        for (SolicitudEnrolamiento s : solicitudes) {
            if ("DUPLICADO_LOTE".equals(s.getTipoAsignacion())) continue;
            if (s.getUsuarioAsignado() == null || s.getUsuarioAsignado().isEmpty()
                    || s.getUsuarioAsignado().startsWith("OPD:")) {
                throw new IllegalStateException("Existen registros OPD sin usuario asignado manualmente (" +
                        s.getNombre() + " " + s.getApellido() + "). Asígnalos antes de consolidar.");
            }
        }

        ResumenConsolidacion resumen = new ResumenConsolidacion();
        LocalDate hoy = LocalDate.now();
        Connection con = null;

        try {
            con = Conexion.getConexion();
            con.setAutoCommit(false);

            for (SolicitudEnrolamiento sol : solicitudes) {
                if ("DUPLICADO_LOTE".equals(sol.getTipoAsignacion())) continue;
                if (!"NI".equals(sol.getTipoPrograma()) && !"IB".equals(sol.getTipoPrograma())) {
                    // Los OPD no entran a las bases históricas NI/IB
                    continue;
                }

                String cursosTexto = sol.getCursos().stream()
                        .map(sc -> sc.getCurso() != null ? sc.getCurso().getClaveCurso() : String.valueOf(sc.getCursoId()))
                        .collect(Collectors.joining(", "));

                String nombreCompleto = (sol.getNombre() + " " + sol.getApellido()).trim();
                PadronUsuarioSicavi existente = padronDao.buscarEnPadron(
                        con, sol.getTipoPrograma(), sol.getCurpLimpia(), sol.getCorreoLimpio());

                if (existente == null) {
                    PadronUsuarioSicavi nuevo = new PadronUsuarioSicavi();
                    nuevo.setTipoPrograma(sol.getTipoPrograma());
                    nuevo.setUsuarioSicavi(sol.getUsuarioAsignado());
                    nuevo.setPasswordSicavi(sol.getPasswordAsignada());
                    nuevo.setNombre(sol.getNombre());
                    nuevo.setApellido(sol.getApellido());
                    nuevo.setCorreoActual(sol.getCorreoSicavi());
                    nuevo.setCorreoLimpio(sol.getCorreoLimpio());
                    nuevo.setOoad(sol.getOoad());
                    nuevo.setCategoria(sol.getCategoria());
                    nuevo.setCurpActual(sol.getCurpSicavi());
                    nuevo.setCurpLimpia(sol.getCurpLimpia());
                    nuevo.setSexo(sol.getSexo());
                    nuevo.setSubindiceActual(sol.getSubindiceAsignado());
                    nuevo.setUltimoCurso(cursosTexto);
                    nuevo.setFechaUltimoEnrolamiento(hoy);

                    padronDao.insertarEnPadron(con, nuevo);

                    BitacoraPadron bit = new BitacoraPadron();
                    bit.setLoteId(loteId);
                    bit.setUsuarioSistema(usuarioAdmin);
                    bit.setAccion("ALTA");
                    bit.setTipoPrograma(sol.getTipoPrograma());
                    bit.setUsuarioSicavi(nuevo.getUsuarioSicavi());
                    bit.setNombreCompleto(nombreCompleto);
                    bit.setCampoModificado("REGISTRO_NUEVO");
                    bit.setValorAnterior(null);
                    bit.setValorNuevo("CURP=" + nuevo.getCurpLimpia() + ", Correo=" + nuevo.getCorreoLimpio() + ", Cursos=" + cursosTexto);
                    padronDao.registrarBitacoraPadron(con, bit);

                    resumen.altasPadron++;
                    resumen.cambiosAuditados++;
                } else {
                    int cambiosFila = 0;
                    cambiosFila += auditarCampo(con, padronDao, loteId, usuarioAdmin, sol.getTipoPrograma(),
                            existente.getUsuarioSicavi(), nombreCompleto, "correo_actual",
                            existente.getCorreoActual(), sol.getCorreoSicavi());
                    cambiosFila += auditarCampo(con, padronDao, loteId, usuarioAdmin, sol.getTipoPrograma(),
                            existente.getUsuarioSicavi(), nombreCompleto, "curp_actual",
                            existente.getCurpActual(), sol.getCurpSicavi());
                    cambiosFila += auditarCampo(con, padronDao, loteId, usuarioAdmin, sol.getTipoPrograma(),
                            existente.getUsuarioSicavi(), nombreCompleto, "ooad",
                            existente.getOoad(), sol.getOoad());
                    cambiosFila += auditarCampo(con, padronDao, loteId, usuarioAdmin, sol.getTipoPrograma(),
                            existente.getUsuarioSicavi(), nombreCompleto, "categoria",
                            existente.getCategoria(), sol.getCategoria());
                    cambiosFila += auditarCampo(con, padronDao, loteId, usuarioAdmin, sol.getTipoPrograma(),
                            existente.getUsuarioSicavi(), nombreCompleto, "subindice_actual",
                            String.valueOf(existente.getSubindiceActual()), String.valueOf(sol.getSubindiceAsignado()));
                    cambiosFila += auditarCampo(con, padronDao, loteId, usuarioAdmin, sol.getTipoPrograma(),
                            existente.getUsuarioSicavi(), nombreCompleto, "ultimo_curso",
                            existente.getUltimoCurso(), cursosTexto);

                    existente.setCorreoActual(sol.getCorreoSicavi());
                    if (sol.getCorreoLimpio() != null && !sol.getCorreoLimpio().isEmpty()) {
                        existente.setCorreoLimpio(sol.getCorreoLimpio());
                    }
                    if (sol.getCurpLimpia() != null && !sol.getCurpLimpia().isEmpty()) {
                        existente.setCurpLimpia(sol.getCurpLimpia());
                    }
                    existente.setCurpActual(sol.getCurpSicavi());
                    existente.setOoad(sol.getOoad());
                    existente.setCategoria(sol.getCategoria());
                    if (sol.getSexo() != null && !sol.getSexo().isEmpty()) {
                        existente.setSexo(sol.getSexo());
                    }
                    existente.setSubindiceActual(sol.getSubindiceAsignado());
                    existente.setUltimoCurso(cursosTexto);
                    existente.setFechaUltimoEnrolamiento(hoy);

                    padronDao.actualizarEnPadron(con, existente);
                    resumen.actualizacionesPadron++;
                    resumen.cambiosAuditados += cambiosFila;
                }
            }

            asigDao.marcarLoteComoConsolidado(con, loteId);
            con.commit();
            return resumen;

        } catch (Exception e) {
            if (con != null) con.rollback();
            throw e;
        } finally {
            if (con != null) {
                con.setAutoCommit(true);
                con.close();
            }
        }
    }

    private void inyectarCursosObligatorios(SolicitudEnrolamiento sol,
                                            List<CatalogoCurso> cursosActivos,
                                            List<SolicitudCurso> nuevosCursosObligatorios,
                                            ResumenAsignacion resumen) {
        String tipoProg = sol.getTipoPrograma();
        for (CatalogoCurso c : cursosActivos) {
            boolean esObligatorio = ("NI".equals(tipoProg) && c.isObligatorioNi())
                    || ("IB".equals(tipoProg) && c.isObligatorioIb())
                    || ("OPD".equals(tipoProg) && c.isObligatorioOpd());

            if (esObligatorio) {
                boolean yaLoTiene = sol.getCursos().stream().anyMatch(sc -> sc.getCursoId() == c.getId());
                if (!yaLoTiene) {
                    SolicitudCurso sc = new SolicitudCurso();
                    sc.setSolicitudId(sol.getId());
                    sc.setCursoId(c.getId());
                    sc.setCurso(c);
                    sc.setOrigen("OBLIGATORIO_PROGRAMA");
                    sol.getCursos().add(sc);
                    nuevosCursosObligatorios.add(sc);
                    resumen.cursosObligatoriosAgregados++;
                }
            }
        }
    }

    private String formatearCorreoSicavi(String correoLimpio, int subindice, ConfiguracionCorte cfg) {
        if (correoLimpio == null || correoLimpio.isEmpty()) return "";
        if (subindice <= 1) return correoLimpio;
        String prefijo = cfg.getPrefijoReinscripcion() + String.format("%02d_", subindice);
        return prefijo + correoLimpio;
    }

    private String formatearCurpSicavi(String curpLimpia, String tipoPrograma, int subindice, ConfiguracionCorte cfg) {
        if (curpLimpia == null || curpLimpia.isEmpty()) return "";
        if (subindice <= 1) return curpLimpia;
        String prefijoProg = "IB".equals(tipoPrograma) ? cfg.getPrefijoCurpIb() : cfg.getPrefijoCurpNi();
        String prefijoSub = cfg.getPrefijoReinscripcion() + String.format("%02d_", subindice);
        return prefijoProg + prefijoSub + curpLimpia;
    }

    private void agregarObservacionSistema(SolicitudEnrolamiento sol, String mensaje) {
        String actual = sol.getObservacionesSistema();
        if (actual == null || actual.isEmpty()) {
            sol.setObservacionesSistema(mensaje);
        } else if (!actual.contains(mensaje)) {
            sol.setObservacionesSistema(actual + " | " + mensaje);
        }
    }

    private int auditarCampo(Connection con, PadronDAO padronDao, long loteId, String admin,
                             String tipoProg, String usuarioSicavi, String nombreCompleto,
                             String campo, String anterior, String nuevo) throws SQLException {
        String antNorm = anterior == null ? "" : anterior.trim();
        String nvoNorm = nuevo == null ? "" : nuevo.trim();
        if (!Objects.equals(antNorm, nvoNorm)) {
            BitacoraPadron bit = new BitacoraPadron();
            bit.setLoteId(loteId);
            bit.setUsuarioSistema(admin);
            bit.setAccion("ACTUALIZACION");
            bit.setTipoPrograma(tipoProg);
            bit.setUsuarioSicavi(usuarioSicavi);
            bit.setNombreCompleto(nombreCompleto);
            bit.setCampoModificado(campo);
            bit.setValorAnterior(antNorm);
            bit.setValorNuevo(nvoNorm);
            padronDao.registrarBitacoraPadron(con, bit);
            return 1;
        }
        return 0;
    }
}