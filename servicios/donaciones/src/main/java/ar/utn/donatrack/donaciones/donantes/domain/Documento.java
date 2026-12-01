package ar.utn.donatrack.donaciones.donantes.domain;

import ar.utn.donatrack.contratos.errores.ReglaDeNegocioException;

public record Documento(TipoDocumento tipo, String numero) {

    public Documento {
        if (tipo == null || numero == null || numero.isBlank()) {
            throw new ReglaDeNegocioException("El documento requiere tipo y número");
        }
        String ingresado = numero.trim();
        if (tipo != TipoDocumento.PASAPORTE) {
            // Sólo se quitan separadores habituales (12.345.678, 30-12345678-9): una letra NO se descarta en
            // silencio ("1234abc5678" no puede convertirse en el DNI válido 12345678).
            numero = ingresado.matches("[0-9.\\-\\s]+") ? ingresado.replaceAll("[^0-9]", "") : "";
        } else {
            numero = ingresado.toUpperCase();
        }
        boolean valido = switch (tipo) {
            case DNI, LE, LC -> numero.matches("\\d{6,9}");
            case CUIT, CUIL -> numero.matches("\\d{11}");
            case PASAPORTE -> numero.matches("[A-Z0-9]{5,15}");
        };
        if (!valido) {
            throw new ReglaDeNegocioException("Número de " + tipo + " inválido: " + ingresado); // lo que escribió la persona
        }
    }
}
