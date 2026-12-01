package ar.utn.donatrack.autenticacion.usuarios.domain;

import ar.utn.donatrack.contratos.errores.ReglaDeNegocioException;

/** Política mínima de contraseñas: 8+ caracteres, al menos una letra y un número. */
public final class PoliticaClaves {

    public static final int LONGITUD_MINIMA = 8;
    /** Límite de BCrypt: sólo usa los primeros 72 BYTES (en UTF-8 la ñ y las letras con tilde ocupan 2). */
    public static final int BYTES_MAXIMOS = 72;

    private PoliticaClaves() {
    }

    public static void validar(String clave) {
        if (clave == null || clave.length() < LONGITUD_MINIMA
                || clave.chars().noneMatch(Character::isLetter)
                || clave.chars().noneMatch(Character::isDigit)) {
            throw new ReglaDeNegocioException(
                    "La contraseña debe tener al menos " + LONGITUD_MINIMA + " caracteres, con letras y números");
        }
        // Sin esto, BCrypt respondía "password cannot be more than 72 bytes" (en inglés y técnico).
        if (clave.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > BYTES_MAXIMOS) {
            throw new ReglaDeNegocioException("La contraseña es demasiado larga: hasta " + BYTES_MAXIMOS
                    + " caracteres (las letras con tilde y la ñ cuentan doble)");
        }
    }
}
