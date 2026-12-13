package com.sicavi.servicio;

import java.text.Normalizer;
import java.util.Set;
import java.util.regex.Pattern;

public class NormalizadorUtil {

    private static final Pattern PATRON_CURP = Pattern.compile("^[A-Z]{4}\\d{6}[HM][A-Z]{5}[0-9A-Z]\\d$");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$");

    /**
     * Convierte a minúsculas, quita acentos, espacios y signos para comparar encabezados.
     */
    public static String normalizarEncabezado(String texto) {
        if (texto == null) return "";
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return sinAcentos.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    /**
     * Limpia espacios dobles y mayúsculas/minúsculas en nombres y categorías.
     */
    public static String limpiarTextoGeneral(String texto) {
        if (texto == null) return "";
        return texto.trim().replaceAll("\\s+", " ");
    }

    public static String normalizarProgramaClave(String raw) {
        if (raw == null) return "NI";
        String norm = normalizarEncabezado(raw);
        if (norm.contains("opd")) {
            return "OPD";
        }
        if (norm.contains("bienestar") || norm.equals("ib")) {
            return "IB";
        }
        return "NI";
    }

    public static String normalizarProgramaEtiqueta(String tipoPrograma, String rawOriginal) {
        if ("OPD".equals(tipoPrograma)) return "OPD";
        if ("IB".equals(tipoPrograma)) return "IMSS-BIENESTAR";
        if (rawOriginal != null && !rawOriginal.trim().isEmpty()) {
            return limpiarTextoGeneral(rawOriginal).toUpperCase();
        }
        return "NUEVO INGRESO";
    }

    public static String limpiarCurp(String raw) {
        if (raw == null) return "";
        return raw.trim().toUpperCase().replaceAll("\\s+", "");
    }

    public static boolean esCurpValida(String curp) {
        if (curp == null || curp.length() != 18) return false;
        return PATRON_CURP.matcher(curp).matches();
    }

    public static String resolverSexo(String sexoRaw, String curpLimpia) {
        if (sexoRaw != null && !sexoRaw.trim().isEmpty()) {
            String s = sexoRaw.trim().toUpperCase();
            if (s.startsWith("H") || s.startsWith("MASC")) return "H";
            if (s.startsWith("M") || s.startsWith("FEM")) return "M";
        }
        if (curpLimpia != null && curpLimpia.length() >= 11) {
            char c = curpLimpia.charAt(10);
            if (c == 'H') return "H";
            if (c == 'M') return "M";
        }
        return "";
    }

    public static String limpiarCorreo(String raw) {
        if (raw == null) return "";
        return raw.trim().toLowerCase().replaceAll("\\s+", "");
    }

    public static boolean esCorreoValido(String correo) {
        if (correo == null || correo.isEmpty()) return false;
        return PATRON_CORREO.matcher(correo).matches();
    }

    public static String extraerDominio(String correo) {
        if (correo == null || !correo.contains("@")) return "";
        return correo.substring(correo.indexOf('@') + 1).toLowerCase();
    }

    /**
     * Si el dominio no está en la lista válida, busca alguno a distancia <= 2 (ej. gmial.com -> gmail.com).
     */
    public static String detectarDominioSospechoso(String dominio, Set<String> dominiosValidos) {
        if (dominio == null || dominio.isEmpty() || dominiosValidos.contains(dominio)) {
            return null;
        }
        String mejorSugerencia = null;
        int mejorDistancia = 3;
        for (String valido : dominiosValidos) {
            int d = distanciaLevenshtein(dominio, valido);
            if (d <= 2 && d < mejorDistancia) {
                mejorDistancia = d;
                mejorSugerencia = valido;
            }
        }
        return mejorSugerencia;
    }

    public static int distanciaLevenshtein(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) dp[i][0] = i;
        for (int j = 0; j <= b.length(); j++) dp[0][j] = j;

        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int costo = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                dp[i][j] = Math.min(
                        Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                        dp[i - 1][j - 1] + costo
                );
            }
        }
        return dp[a.length()][b.length()];
    }

    /**
     * Separa un nombre completo en [Nombre(s), Apellido(s)] cuando el Excel trae una sola columna.
     */
    public static String[] separarNombreCompleto(String nombreCompleto) {
        String limpio = limpiarTextoGeneral(nombreCompleto);
        if (limpio.isEmpty()) return new String[]{"", ""};

        String[] partes = limpio.split(" ");
        if (partes.length == 1) {
            return new String[]{partes[0], ""};
        }
        if (partes.length == 2) {
            return new String[]{partes[0], partes[1]};
        }
        // Con 3 o más palabras: últimas 2 como apellidos, el resto como nombre(s)
        StringBuilder nombres = new StringBuilder();
        for (int i = 0; i < partes.length - 2; i++) {
            if (i > 0) nombres.append(" ");
            nombres.append(partes[i]);
        }
        String apellidos = partes[partes.length - 2] + " " + partes[partes.length - 1];
        return new String[]{nombres.toString(), apellidos};
    }
}