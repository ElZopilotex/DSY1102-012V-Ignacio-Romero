package cl.duoc.dentagest.dentagest.util;

import cl.duoc.dentagest.dentagest.exception.DatoInvalidoException;

public class Validador {

    public static void validarTextoObligatorio(String valor, String nombreCampo) throws DatoInvalidoException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new DatoInvalidoException("El campo '" + nombreCampo + "' es obligatorio.");
        }
    }

    public static void validarRut(String rut) throws DatoInvalidoException {
        validarTextoObligatorio(rut, "RUT");

        String limpio = rut.trim().replace(".", "");

        if (!limpio.contains("-")) {
            throw new DatoInvalidoException("El RUT debe llevar guion antes del dígito verificador (ej: 12345678-5).");
        }

        String[] partes = limpio.split("-");
        if (partes.length != 2) {
            throw new DatoInvalidoException("El RUT '" + rut + "' no tiene un formato válido.");
        }

        String cuerpo = partes[0];
        String digitoIngresado = partes[1].toUpperCase();

        if (cuerpo.length() < 7 || cuerpo.length() > 8) {
            throw new DatoInvalidoException("El RUT debe tener 7 u 8 dígitos antes del guion.");
        }

        for (int i = 0; i < cuerpo.length(); i++) {
            if (!Character.isDigit(cuerpo.charAt(i))) {
                throw new DatoInvalidoException("El RUT solo puede tener números antes del guion.");
            }
        }

        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            int digito = Integer.parseInt(cuerpo.substring(i, i + 1));
            suma = suma + digito * multiplicador;
            multiplicador++;
            if (multiplicador > 7) {
                multiplicador = 2;
            }
        }

        int resto = 11 - (suma % 11);
        String digitoCorrecto;
        if (resto == 11) {
            digitoCorrecto = "0";
        } else if (resto == 10) {
            digitoCorrecto = "K";
        } else {
            digitoCorrecto = String.valueOf(resto);
        }

        if (!digitoIngresado.equals(digitoCorrecto)) {
            throw new DatoInvalidoException("El dígito verificador del RUT '" + rut + "' no es correcto.");
        }
    }

    public static void validarCodigoTratamiento(String codigo) throws DatoInvalidoException {
        validarTextoObligatorio(codigo, "Código de tratamiento");
        String limpio = codigo.trim();

        if (limpio.length() != 9 || !limpio.startsWith("TRTO-")) {
            throw new DatoInvalidoException("El código '" + codigo + "' debe tener el formato TRTO-XXXX (4 dígitos).");
        }

        for (int i = 5; i < 9; i++) {
            if (!Character.isDigit(limpio.charAt(i))) {
                throw new DatoInvalidoException("El código '" + codigo + "' debe terminar en 4 dígitos (ej: TRTO-0001).");
            }
        }
    }

    public static void validarPiezaDental(int pieza) throws DatoInvalidoException {
        if (pieza < 11 || pieza > 48) {
            throw new DatoInvalidoException("La pieza dental " + pieza + " debe estar entre 11 y 48.");
        }
    }

    public static void validarCostoBase(double costo) throws DatoInvalidoException {
        if (costo <= 0) {
            throw new DatoInvalidoException("El costo base debe ser mayor a 0.");
        }
    }

    public static void validarDuracionMeses(int meses) throws DatoInvalidoException {
        if (meses <= 0) {
            throw new DatoInvalidoException("La duración en meses debe ser mayor a 0.");
        }
    }
}