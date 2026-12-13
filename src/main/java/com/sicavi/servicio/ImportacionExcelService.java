package com.sicavi.servicio;

import com.sicavi.dao.ConfiguracionDAO;
import com.sicavi.dao.LoteSolicitudesDAO;
import com.sicavi.modelo.BitacoraImportacion;
import com.sicavi.modelo.CatalogoCurso;
import com.sicavi.modelo.LoteCorte;
import com.sicavi.modelo.ReglaCategoriaCurso;
import com.sicavi.modelo.SolicitudCurso;
import com.sicavi.modelo.SolicitudEnrolamiento;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.SheetVisibility;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ImportacionExcelService {

    public static class ResumenImportacion {
        private String codigoLote;
        private int filasLeidas;
        private int registrosInsertados;
        private int registrosFusionados;
        private int alertasGeneradas;

        public String getCodigoLote() { return codigoLote; }
        public void setCodigoLote(String codigoLote) { this.codigoLote = codigoLote; }
        public int getFilasLeidas() { return filasLeidas; }
        public void setFilasLeidas(int filasLeidas) { this.filasLeidas = filasLeidas; }
        public int getRegistrosInsertados() { return registrosInsertados; }
        public void setRegistrosInsertados(int registrosInsertados) { this.registrosInsertados = registrosInsertados; }
        public int getRegistrosFusionados() { return registrosFusionados; }
        public void setRegistrosFusionados(int registrosFusionados) { this.registrosFusionados = registrosFusionados; }
        public int getAlertasGeneradas() { return alertasGeneradas; }
        public void setAlertasGeneradas(int alertasGeneradas) { this.alertasGeneradas = alertasGeneradas; }
    }

    public ResumenImportacion procesarArchivoExcel(InputStream inputStream,
                                                   String nombreArchivo,
                                                   Integer ooadRemitenteId,
                                                   String ooadNombreDefecto,
                                                   String usuarioSubida) throws Exception {

        ConfiguracionDAO cfgDao = new ConfiguracionDAO();
        LoteSolicitudesDAO loteDao = new LoteSolicitudesDAO();

        LoteCorte lote = loteDao.obtenerOCrearLoteAbierto(usuarioSubida);
        List<CatalogoCurso> cursosActivos = cfgDao.obtenerCursosActivos();
        Map<String, String> equivalencias = cfgDao.obtenerMapaEquivalencias();
        Set<String> dominiosValidos = cfgDao.obtenerDominiosValidos();

        // Mapear cursos por clave normalizada y por nombre normalizado
        Map<String, CatalogoCurso> mapaCursosPorAlias = new HashMap<>();
        for (CatalogoCurso c : cursosActivos) {
            mapaCursosPorAlias.put(NormalizadorUtil.normalizarEncabezado(c.getClaveCurso()), c);
            mapaCursosPorAlias.put(NormalizadorUtil.normalizarEncabezado(c.getNombreCurso()), c);
        }
        // También enlazar alias de equivalencias_columnas que apunten a una clave_curso
        for (Map.Entry<String, String> eq : equivalencias.entrySet()) {
            String destNorm = NormalizadorUtil.normalizarEncabezado(eq.getValue());
            if (mapaCursosPorAlias.containsKey(destNorm)) {
                mapaCursosPorAlias.put(eq.getKey(), mapaCursosPorAlias.get(destNorm));
            }
        }

        Map<String, SolicitudEnrolamiento> solicitudesUnicas = new LinkedHashMap<>();
        Map<String, String> correoACurpEnArchivo = new HashMap<>();
        List<BitacoraImportacion> alertas = new ArrayList<>();
        int filasLeidas = 0;

        DataFormatter formatter = new DataFormatter();

        try (Workbook wb = WorkbookFactory.create(inputStream)) {
            for (int s = 0; s < wb.getNumberOfSheets(); s++) {
                if (wb.getSheetVisibility(s) != SheetVisibility.VISIBLE) {
                    continue;
                }
                Sheet hoja = wb.getSheetAt(s);
                int filaEncabezadoIdx = detectarFilaEncabezado(hoja, formatter, equivalencias, mapaCursosPorAlias);
                if (filaEncabezadoIdx < 0) {
                    continue;
                }

                Row rowHeader = hoja.getRow(filaEncabezadoIdx);
                Map<String, Integer> colCampos = new HashMap<>();
                Map<Integer, CatalogoCurso> colCursos = new LinkedHashMap<>();

                for (int c = 0; c < rowHeader.getLastCellNum(); c++) {
                    String rawHeader = formatter.formatCellValue(rowHeader.getCell(c));
                    String normHeader = NormalizadorUtil.normalizarEncabezado(rawHeader);
                    if (normHeader.isEmpty()) continue;

                    // 1. ¿Es una columna de curso individual?
                    if (mapaCursosPorAlias.containsKey(normHeader)) {
                        colCursos.put(c, mapaCursosPorAlias.get(normHeader));
                        continue;
                    }

                    // 2. ¿Es un campo canónico o alias?
                    String campoCanonico = resolverCampoCanonico(normHeader, equivalencias);
                    if (campoCanonico != null && !colCampos.containsKey(campoCanonico)) {
                        colCampos.put(campoCanonico, c);
                    }
                }

                // Recorrer filas de datos debajo del encabezado
                for (int r = filaEncabezadoIdx + 1; r <= hoja.getLastRowNum(); r++) {
                    Row row = hoja.getRow(r);
                    if (row == null) continue;

                    String nombre = leerCelda(row, colCampos.get("Nombre"), formatter);
                    String apellido = leerCelda(row, colCampos.get("Apellido"), formatter);
                    String apPaterno = leerCelda(row, colCampos.get("Apellido paterno"), formatter);
                    String apMaterno = leerCelda(row, colCampos.get("Apellido materno"), formatter);
                    String nombreCompleto = leerCelda(row, colCampos.get("Nombre completo"), formatter);
                    String curpRaw = leerCelda(row, colCampos.get("CURP"), formatter);
                    String correoRaw = leerCelda(row, colCampos.get("Correo"), formatter);

                    if (nombre.isEmpty() && apellido.isEmpty() && nombreCompleto.isEmpty()
                            && curpRaw.isEmpty() && correoRaw.isEmpty()) {
                        continue; // Fila vacía
                    }

                    filasLeidas++;
                    int numFilaExcel = r + 1;

                    // Resolver nombre y apellido
                    if (!apPaterno.isEmpty() || !apMaterno.isEmpty()) {
                        apellido = NormalizadorUtil.limpiarTextoGeneral(apPaterno + " " + apMaterno);
                    }
                    if ((nombre.isEmpty() || apellido.isEmpty()) && !nombreCompleto.isEmpty()) {
                        String[] partes = NormalizadorUtil.separarNombreCompleto(nombreCompleto);
                        if (nombre.isEmpty()) nombre = partes[0];
                        if (apellido.isEmpty()) apellido = partes[1];
                    }
                    nombre = NormalizadorUtil.limpiarTextoGeneral(nombre).toUpperCase();
                    apellido = NormalizadorUtil.limpiarTextoGeneral(apellido).toUpperCase();

                    String curpLimpia = NormalizadorUtil.limpiarCurp(curpRaw);
                    String correoLimpio = NormalizadorUtil.limpiarCorreo(correoRaw);
                    String programaRaw = leerCelda(row, colCampos.get("Programa"), formatter);
                    String tipoPrograma = NormalizadorUtil.normalizarProgramaClave(programaRaw);
                    String programaEtiqueta = NormalizadorUtil.normalizarProgramaEtiqueta(tipoPrograma, programaRaw);
                    String ooad = NormalizadorUtil.limpiarTextoGeneral(leerCelda(row, colCampos.get("OOAD"), formatter));
                    if (ooad.isEmpty() && ooadNombreDefecto != null) {
                        ooad = ooadNombreDefecto;
                    }
                    String categoria = NormalizadorUtil.limpiarTextoGeneral(leerCelda(row, colCampos.get("Categoría"), formatter)).toUpperCase();
                    String sexo = NormalizadorUtil.resolverSexo(leerCelda(row, colCampos.get("SEXO"), formatter), curpLimpia);
                    String obsUsuario = NormalizadorUtil.limpiarTextoGeneral(leerCelda(row, colCampos.get("Observaciones"), formatter));

                    List<String> mensajesFila = new ArrayList<>();

                    // Validación de CURP
                    if (!NormalizadorUtil.esCurpValida(curpLimpia)) {
                        String msg = "CURP inválida o incompleta (" + curpLimpia + ")";
                        mensajesFila.add(msg);
                        alertas.add(crearAlerta(lote.getId(), nombreArchivo, hoja.getSheetName(), numFilaExcel, "CURP inválida", msg));
                    }

                    // Validación de Correo y Dominio
                    if (!NormalizadorUtil.esCorreoValido(correoLimpio)) {
                        String msg = "Correo inválido o vacío (" + correoLimpio + ")";
                        mensajesFila.add(msg);
                        alertas.add(crearAlerta(lote.getId(), nombreArchivo, hoja.getSheetName(), numFilaExcel, "Correo inválido", msg));
                    } else {
                        String dominio = NormalizadorUtil.extraerDominio(correoLimpio);
                        String sugerencia = NormalizadorUtil.detectarDominioSospechoso(dominio, dominiosValidos);
                        if (sugerencia != null) {
                            String msg = "Dominio sospechoso '" + dominio + "' (¿quiso decir '" + sugerencia + "'?)";
                            mensajesFila.add(msg);
                            alertas.add(crearAlerta(lote.getId(), nombreArchivo, hoja.getSheetName(), numFilaExcel, "Dominio con posible error", msg));
                        }

                        if (!curpLimpia.isEmpty() && correoACurpEnArchivo.containsKey(correoLimpio)) {
                            String curpPrevia = correoACurpEnArchivo.get(correoLimpio);
                            if (!curpPrevia.equals(curpLimpia)) {
                                String msg = "Correo compartido por distinta CURP (" + curpPrevia + " vs " + curpLimpia + ")";
                                mensajesFila.add(msg);
                                alertas.add(crearAlerta(lote.getId(), nombreArchivo, hoja.getSheetName(), numFilaExcel, "Correo duplicado", msg));
                            }
                        } else if (!curpLimpia.isEmpty()) {
                            correoACurpEnArchivo.put(correoLimpio, curpLimpia);
                        }
                    }

                    // Extraer cursos solicitados en esta fila
                    List<CatalogoCurso> cursosFila = extraerCursosDeFila(row, formatter, colCursos, colCampos.get("Cursos"), mapaCursosPorAlias);

                    // Validar reglas de categoría por curso (ej. MNF*)
                    for (CatalogoCurso curso : cursosFila) {
                        if (!cumpleReglaCategoria(curso, categoria)) {
                            String msg = "Categoría '" + categoria + "' fuera de regla para curso " + curso.getClaveCurso();
                            mensajesFila.add(msg);
                            alertas.add(crearAlerta(lote.getId(), nombreArchivo, hoja.getSheetName(), numFilaExcel, "Categoría no permitida", msg));
                        }
                    }

                    // Clave de deduplicación dentro del archivo
                    String llaveUnica = !curpLimpia.isEmpty() ? "CURP:" + curpLimpia
                            : (!correoLimpio.isEmpty() ? "MAIL:" + correoLimpio : "FILA:" + s + "_" + r);

                    if (solicitudesUnicas.containsKey(llaveUnica)) {
                        SolicitudEnrolamiento existente = solicitudesUnicas.get(llaveUnica);
                        agregarCursosSinDuplicar(existente, cursosFila);
                        if (!mensajesFila.isEmpty()) {
                            String prev = existente.getObservacionesSistema();
                            String nuevo = String.join(" | ", mensajesFila);
                            existente.setObservacionesSistema(prev == null || prev.isEmpty() ? nuevo : prev + " | " + nuevo);
                            existente.setEstatusRegistro("CON_ALERTAS");
                        }
                    } else {
                        SolicitudEnrolamiento sol = new SolicitudEnrolamiento();
                        sol.setLoteId(lote.getId());
                        sol.setOoadRemitenteId(ooadRemitenteId);
                        sol.setArchivoOrigen(nombreArchivo);
                        sol.setFilaOrigen(numFilaExcel);
                        sol.setPrograma(programaEtiqueta);
                        sol.setTipoPrograma(tipoPrograma);
                        sol.setNombre(nombre);
                        sol.setApellido(apellido);
                        sol.setCorreoLimpio(correoLimpio);
                        sol.setOoad(ooad);
                        sol.setCategoria(categoria);
                        sol.setCurpLimpia(curpLimpia);
                        sol.setSexo(sexo);
                        sol.setObservacionesUsuario(obsUsuario);

                        if (!mensajesFila.isEmpty()) {
                            sol.setEstatusRegistro("CON_ALERTAS");
                            sol.setObservacionesSistema(String.join(" | ", mensajesFila));
                        } else {
                            sol.setEstatusRegistro("VALIDO");
                        }

                        agregarCursosSinDuplicar(sol, cursosFila);
                        solicitudesUnicas.put(llaveUnica, sol);
                    }
                }
            }
        }

        List<SolicitudEnrolamiento> listaFinal = new ArrayList<>(solicitudesUnicas.values());
        int[] conteos = loteDao.guardarLoteImportado(lote.getId(), listaFinal, alertas);

        ResumenImportacion resumen = new ResumenImportacion();
        resumen.setCodigoLote(lote.getCodigoLote());
        resumen.setFilasLeidas(filasLeidas);
        resumen.setRegistrosInsertados(conteos[0]);
        resumen.setRegistrosFusionados(conteos[1]);
        resumen.setAlertasGeneradas(alertas.size());
        return resumen;
    }

    private int detectarFilaEncabezado(Sheet hoja, DataFormatter formatter,
                                       Map<String, String> equivalencias,
                                       Map<String, CatalogoCurso> mapaCursos) {
        int maxFilasRevision = Math.min(15, hoja.getLastRowNum());
        int mejorFila = -1;
        int mejorPuntaje = 0;

        for (int r = 0; r <= maxFilasRevision; r++) {
            Row row = hoja.getRow(r);
            if (row == null) continue;
            int puntaje = 0;
            for (int c = 0; c < row.getLastCellNum(); c++) {
                String norm = NormalizadorUtil.normalizarEncabezado(formatter.formatCellValue(row.getCell(c)));
                if (norm.isEmpty()) continue;
                if (resolverCampoCanonico(norm, equivalencias) != null || mapaCursos.containsKey(norm)) {
                    puntaje++;
                }
            }
            if (puntaje >= 3 && puntaje > mejorPuntaje) {
                mejorPuntaje = puntaje;
                mejorFila = r;
            }
        }
        return mejorFila;
    }

    private String resolverCampoCanonico(String normHeader, Map<String, String> equivalencias) {
        if (equivalencias.containsKey(normHeader)) {
            return equivalencias.get(normHeader);
        }
        switch (normHeader) {
            case "nombre": return "Nombre";
            case "apellido": return "Apellido";
            case "apellidopaterno": return "Apellido paterno";
            case "apellidomaterno": return "Apellido materno";
            case "nombrecompleto": return "Nombre completo";
            case "curp": return "CURP";
            case "correo": return "Correo";
            case "programa": return "Programa";
            case "ooad": return "OOAD";
            case "categoria": return "Categoría";
            case "sexo": return "SEXO";
            case "observaciones": return "Observaciones";
            case "cursos": return "Cursos";
            default: return null;
        }
    }

    private String leerCelda(Row row, Integer colIdx, DataFormatter formatter) {
        if (colIdx == null || colIdx < 0) return "";
        Cell cell = row.getCell(colIdx);
        if (cell == null) return "";
        return formatter.formatCellValue(cell).trim();
    }

    private List<CatalogoCurso> extraerCursosDeFila(Row row, DataFormatter formatter,
                                                    Map<Integer, CatalogoCurso> colCursos,
                                                    Integer colCursosTexto,
                                                    Map<String, CatalogoCurso> mapaCursosPorAlias) {
        Map<Integer, CatalogoCurso> encontrados = new LinkedHashMap<>();

        // 1. Revisar columnas individuales por curso (marcadas con X, 1, SI, etc.)
        for (Map.Entry<Integer, CatalogoCurso> entry : colCursos.entrySet()) {
            String val = NormalizadorUtil.normalizarEncabezado(leerCelda(row, entry.getKey(), formatter));
            if (val.equals("x") || val.equals("1") || val.equals("si") || val.equals("true") || val.equals("solicita")) {
                encontrados.put(entry.getValue().getId(), entry.getValue());
            }
        }

        // 2. Revisar columna combinada de texto "Cursos" (separados por coma, punto y coma o salto de línea)
        if (colCursosTexto != null) {
            String textoCursos = leerCelda(row, colCursosTexto, formatter);
            if (!textoCursos.isEmpty()) {
                String[] tokens = textoCursos.split("[,;\\n\\r|/]+");
                for (String token : tokens) {
                    String norm = NormalizadorUtil.normalizarEncabezado(token);
                    if (mapaCursosPorAlias.containsKey(norm)) {
                        CatalogoCurso c = mapaCursosPorAlias.get(norm);
                        encontrados.put(c.getId(), c);
                    }
                }
            }
        }
        return new ArrayList<>(encontrados.values());
    }

    private boolean cumpleReglaCategoria(CatalogoCurso curso, String categoriaTrabajador) {
        List<ReglaCategoriaCurso> reglas = curso.getReglasCategoria();
        if (reglas == null || reglas.isEmpty()) {
            return true; // Sin restricción
        }
        if (categoriaTrabajador == null || categoriaTrabajador.isEmpty()) {
            return false;
        }
        for (ReglaCategoriaCurso r : reglas) {
            String prefijo = r.getPrefijoCategoria().toUpperCase().trim();
            if ("TODAS".equals(prefijo) || categoriaTrabajador.startsWith(prefijo)) {
                return true;
            }
        }
        return false;
    }

    private void agregarCursosSinDuplicar(SolicitudEnrolamiento sol, List<CatalogoCurso> nuevos) {
        for (CatalogoCurso c : nuevos) {
            boolean yaTiene = sol.getCursos().stream().anyMatch(sc -> sc.getCursoId() == c.getId());
            if (!yaTiene) {
                SolicitudCurso sc = new SolicitudCurso();
                sc.setCursoId(c.getId());
                sc.setCurso(c);
                sc.setOrigen("SOLICITADO");
                sol.getCursos().add(sc);
            }
        }
    }

    private BitacoraImportacion crearAlerta(long loteId, String archivo, String hoja, int fila, String tipo, String detalle) {
        BitacoraImportacion b = new BitacoraImportacion();
        b.setLoteId(loteId);
        b.setArchivo(archivo);
        b.setHoja(hoja);
        b.setFilaExcel(fila);
        b.setTipoAlerta(tipo);
        b.setDetalle(detalle);
        return b;
    }
}
