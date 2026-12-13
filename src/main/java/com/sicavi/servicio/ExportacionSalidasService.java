package com.sicavi.servicio;

import com.sicavi.dao.AsignacionDAO;
import com.sicavi.dao.ConfiguracionDAO;
import com.sicavi.modelo.CatalogoCurso;
import com.sicavi.modelo.SolicitudCurso;
import com.sicavi.modelo.SolicitudEnrolamiento;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class ExportacionSalidasService {

    private static final byte[] UTF8_BOM = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    /**
     * 1. Archivo masivo para Moodle (Enrolamiento_SICAVI.csv)
     * Usa correo_sicavi (con R0x_) y curp_sicavi (con NIR0x_ / IBR0x_).
     */
    public byte[] generarCsvMoodleSicavi(long loteId) throws Exception {
        List<SolicitudEnrolamiento> solicitudes = obtenerSolicitudesExportables(loteId);

        int maxCursos = 1;
        for (SolicitudEnrolamiento s : solicitudes) {
            if (s.getCursos().size() > maxCursos) {
                maxCursos = s.getCursos().size();
            }
        }

        StringBuilder sb = new StringBuilder();
        List<String> headers = new ArrayList<>();
        headers.add("username");
        headers.add("password");
        headers.add("firstname");
        headers.add("lastname");
        headers.add("email");
        headers.add("idnumber");
        headers.add("institution");
        headers.add("department");
        for (int i = 1; i <= maxCursos; i++) {
            headers.add("course" + i);
            headers.add("group" + i);
        }
        sb.append(lineaCsv(headers)).append("\r\n");

        for (SolicitudEnrolamiento s : solicitudes) {
            List<String> fila = new ArrayList<>();
            fila.add(valorSeguro(s.getUsuarioAsignado()));
            fila.add(valorSeguro(s.getPasswordAsignada()));
            fila.add(valorSeguro(s.getNombre()));
            fila.add(valorSeguro(s.getApellido()));
            fila.add(valorSeguro(s.getCorreoSicavi() != null ? s.getCorreoSicavi() : s.getCorreoLimpio()));
            fila.add(valorSeguro(s.getCurpSicavi() != null ? s.getCurpSicavi() : s.getCurpLimpia()));
            fila.add(valorSeguro(s.getOoad()));
            fila.add(valorSeguro(s.getCategoria()));

            List<SolicitudCurso> cursos = s.getCursos();
            for (int i = 0; i < maxCursos; i++) {
                if (i < cursos.size() && cursos.get(i).getCurso() != null) {
                    CatalogoCurso cc = cursos.get(i).getCurso();
                    fila.add(valorSeguro(cc.getClaveCurso()));
                    fila.add(valorSeguro(cc.getClaveGrupoMoodle()));
                } else {
                    fila.add("");
                    fila.add("");
                }
            }
            sb.append(lineaCsv(fila)).append("\r\n");
        }

        return combinarBomYTexto(sb.toString());
    }

    /**
     * 2. Excel para combinar correspondencia en Outlook (Salida_Invitaciones.xlsx)
     * Usa correo_limpio (SIN R0x_) y fuerza formato Texto "@" para evitar 8E+11.
     */
    public byte[] generarExcelInvitaciones(long loteId) throws Exception {
        List<SolicitudEnrolamiento> solicitudes = obtenerSolicitudesExportables(loteId);

        try (XSSFWorkbook wb = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = wb.createSheet("Invitaciones");

            DataFormat fmt = wb.createDataFormat();
            CellStyle estiloTexto = wb.createCellStyle();
            estiloTexto.setDataFormat(fmt.getFormat("@"));

            CellStyle estiloHeader = wb.createCellStyle();
            Font fontHeader = wb.createFont();
            fontHeader.setBold(true);
            estiloHeader.setFont(fontHeader);

            String[] columnas = {
                "Usuario", "Contraseña", "Nombre", "Apellido", "Nombre_Completo",
                "Correo", "OOAD", "Programa", "Tipo_Asignacion", "Cursos_Inscritos"
            };

            Row rowHeader = sheet.createRow(0);
            for (int c = 0; c < columnas.length; c++) {
                Cell cell = rowHeader.createCell(c);
                cell.setCellValue(columnas[c]);
                cell.setCellStyle(estiloHeader);
            }

            int rIdx = 1;
            for (SolicitudEnrolamiento s : solicitudes) {
                Row row = sheet.createRow(rIdx++);
                String nombreCompleto = (valorSeguro(s.getNombre()) + " " + valorSeguro(s.getApellido())).trim();
                String cursosNombres = s.getCursos().stream()
                        .map(sc -> sc.getCurso() != null ? sc.getCurso().getNombreCurso() : "")
                        .filter(txt -> !txt.isEmpty())
                        .collect(Collectors.joining(" | "));

                String[] valores = {
                    valorSeguro(s.getUsuarioAsignado()),
                    valorSeguro(s.getPasswordAsignada()),
                    valorSeguro(s.getNombre()),
                    valorSeguro(s.getApellido()),
                    nombreCompleto,
                    valorSeguro(s.getCorreoLimpio()),
                    valorSeguro(s.getOoad()),
                    valorSeguro(s.getPrograma()),
                    valorSeguro(s.getTipoAsignacion()),
                    cursosNombres
                };

                for (int c = 0; c < valores.length; c++) {
                    Cell cell = row.createCell(c);
                    cell.setCellStyle(estiloTexto);
                    cell.setCellValue(valores[c]);
                }
            }

            for (int c = 0; c < columnas.length; c++) {
                sheet.autoSizeColumn(c);
            }

            wb.write(out);
            return out.toByteArray();
        }
    }

    /**
     * 3. Archivo para phpMyAdmin / Reporteador Institucional (Salida_Fmto_enr_usua.csv)
     * Usa correo_limpio y curp_limpia (SIN subíndices R0x_) + matriz de cursos.
     */
    public byte[] generarCsvReportero(long loteId) throws Exception {
        List<SolicitudEnrolamiento> solicitudes = obtenerSolicitudesExportables(loteId);
        List<CatalogoCurso> cursosActivos = new ConfiguracionDAO().obtenerCursosActivos();

        StringBuilder sb = new StringBuilder();
        List<String> headers = new ArrayList<>();
        headers.add("Usuario");
        headers.add("Contraseña");
        headers.add("Programa");
        headers.add("Nombre");
        headers.add("Apellido");
        headers.add("Correo");
        headers.add("OOAD");
        headers.add("Categoria");
        headers.add("CURP");
        headers.add("Sexo");
        for (CatalogoCurso cc : cursosActivos) {
            headers.add(cc.getClaveCurso());
        }
        sb.append(lineaCsv(headers)).append("\r\n");

        for (SolicitudEnrolamiento s : solicitudes) {
            Set<Integer> idsCursosAlumno = s.getCursos().stream()
                    .map(SolicitudCurso::getCursoId)
                    .collect(Collectors.toSet());

            List<String> fila = new ArrayList<>();
            fila.add(valorSeguro(s.getUsuarioAsignado()));
            fila.add(valorSeguro(s.getPasswordAsignada()));
            fila.add(valorSeguro(s.getPrograma()));
            fila.add(valorSeguro(s.getNombre()));
            fila.add(valorSeguro(s.getApellido()));
            fila.add(valorSeguro(s.getCorreoLimpio()));
            fila.add(valorSeguro(s.getOoad()));
            fila.add(valorSeguro(s.getCategoria()));
            fila.add(valorSeguro(s.getCurpLimpia()));
            fila.add(valorSeguro(s.getSexo()));

            for (CatalogoCurso cc : cursosActivos) {
                fila.add(idsCursosAlumno.contains(cc.getId()) ? "X" : "");
            }
            sb.append(lineaCsv(fila)).append("\r\n");
        }

        return combinarBomYTexto(sb.toString());
    }

    /**
     * Empaqueta los 3 entregables oficiales en un solo archivo ZIP.
     */
    public byte[] generarPaqueteZipCompleto(long loteId, String codigoLote) throws Exception {
        String sufijo = (codigoLote != null && !codigoLote.isEmpty()) ? "_" + codigoLote : "";
        byte[] csvMoodle = generarCsvMoodleSicavi(loteId);
        byte[] xlsxInvitaciones = generarExcelInvitaciones(loteId);
        byte[] csvReportero = generarCsvReportero(loteId);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ZipOutputStream zos = new ZipOutputStream(baos)) {

            agregarEntradaZip(zos, "Enrolamiento_SICAVI" + sufijo + ".csv", csvMoodle);
            agregarEntradaZip(zos, "Salida_Invitaciones" + sufijo + ".xlsx", xlsxInvitaciones);
            agregarEntradaZip(zos, "Salida_Fmto_enr_usua" + sufijo + ".csv", csvReportero);

            zos.finish();
            return baos.toByteArray();
        }
    }

    private List<SolicitudEnrolamiento> obtenerSolicitudesExportables(long loteId) throws Exception {
        List<SolicitudEnrolamiento> todas = new AsignacionDAO().listarSolicitudesConCursosPorLote(loteId);
        return todas.stream()
                .filter(s -> !"DUPLICADO_LOTE".equals(s.getTipoAsignacion()))
                .collect(Collectors.toList());
    }

    private void agregarEntradaZip(ZipOutputStream zos, String nombreArchivo, byte[] contenido) throws Exception {
        ZipEntry entry = new ZipEntry(nombreArchivo);
        zos.putNextEntry(entry);
        zos.write(contenido);
        zos.closeEntry();
    }

    private byte[] combinarBomYTexto(String texto) {
        byte[] datos = texto.getBytes(StandardCharsets.UTF_8);
        byte[] resultado = new byte[UTF8_BOM.length + datos.length];
        System.arraycopy(UTF8_BOM, 0, resultado, 0, UTF8_BOM.length);
        System.arraycopy(datos, 0, resultado, UTF8_BOM.length, datos.length);
        return resultado;
    }

    private String lineaCsv(List<String> celdas) {
        return celdas.stream()
                .map(this::escaparCsv)
                .collect(Collectors.joining(","));
    }

    private String escaparCsv(String val) {
        if (val == null) return "";
        boolean requiereComillas = val.contains(",") || val.contains("\"") || val.contains("\n") || val.contains("\r");
        if (requiereComillas) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }

    private String valorSeguro(String val) {
        return val == null ? "" : val.trim();
    }
}