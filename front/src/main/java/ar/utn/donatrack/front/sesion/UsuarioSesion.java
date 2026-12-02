package ar.utn.donatrack.front.sesion;

import java.io.Serial;
import java.io.Serializable;

/**
 * Principal guardado en la sesión HTTP del servidor. Incluye el JWT emitido por Autenticación,
 * que se usa para llamar a las APIs en nombre del usuario.
 */
public record UsuarioSesion(String id, String email, String nombre, String rol, String perfil, String referencia,
                            String token) implements Serializable {

    /** Desde la respuesta de Autenticación (login con clave o login social): misma sesión en los dos casos. */
    public static UsuarioSesion desde(java.util.Map<String, Object> sesion) {
        @SuppressWarnings("unchecked")
        java.util.Map<String, Object> token = (java.util.Map<String, Object>) sesion.get("token");
        return new UsuarioSesion(str(sesion.get("usuarioId")), str(sesion.get("email")), str(sesion.get("nombre")),
                str(sesion.get("rol")), str(sesion.get("perfil")), str(sesion.get("referencia")),
                token == null ? null : str(token.get("accessToken")));
    }

    private static String str(Object o) {
        return o == null ? null : o.toString();
    }

    @Serial
    private static final long serialVersionUID = 1L;

    public boolean esDonanteHumano() {
        return "DONANTE".equals(rol) && "HUMANA".equals(perfil);
    }

    public String inicial() {
        return nombre == null || nombre.isBlank() ? "?" : nombre.substring(0, 1).toUpperCase();
    }

    @Override
    public String toString() {
        return email; // nunca loguear el token
    }
}
