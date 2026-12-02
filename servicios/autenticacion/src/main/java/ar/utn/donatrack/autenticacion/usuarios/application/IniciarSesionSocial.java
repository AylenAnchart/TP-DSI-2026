package ar.utn.donatrack.autenticacion.usuarios.application;

import ar.utn.donatrack.autenticacion.usuarios.domain.Usuario;
import ar.utn.donatrack.autenticacion.usuarios.domain.UsuarioRepositorio;
import ar.utn.donatrack.contratos.errores.OperacionNoPermitidaException;
import ar.utn.donatrack.contratos.errores.ReglaDeNegocioException;

/**
 * Login social (bonus "SSO con social login"). El front ya verificó la identidad con el proveedor (Google, vía
 * OpenID Connect, con email verificado) y canjea ese email por la sesión de la cuenta de DonaTrack que ya existe.
 * <p>
 * Esto entrega un token con sólo un email, así que SÓLO puede pedirlo el front, autenticado como servicio con sus
 * propias credenciales (client credentials). No se crean cuentas: una cuenta de DonaTrack está atada a un donante
 * o a una entidad registrados, que se dan de alta con sus datos.
 */
public class IniciarSesionSocial {

    /** Sujeto del token de servicio del front (ver JwtEmisorTokens#paraServicio). */
    static final String SOLICITANTE_HABILITADO = "servicio:front";

    private final UsuarioRepositorio usuarios;
    private final EmisorTokens emisor;

    public IniciarSesionSocial(UsuarioRepositorio usuarios, EmisorTokens emisor) {
        this.usuarios = usuarios;
        this.emisor = emisor;
    }

    public Sesion ejecutar(String emailVerificado, String solicitante) {
        if (!SOLICITANTE_HABILITADO.equals(solicitante)) {
            throw new OperacionNoPermitidaException("Sólo el front puede iniciar sesiones con un proveedor externo");
        }
        Usuario usuario = usuarios.buscarPorEmail(Usuario.normalizarEmail(emailVerificado))
                .orElseThrow(() -> new ReglaDeNegocioException(
                        "No hay una cuenta de DonaTrack con ese email: registrate primero y después podés ingresar con Google"));
        usuario.verificarHabilitadoParaIngresar();
        return new Sesion(emisor.paraUsuario(usuario), usuario.id(), usuario.email(), usuario.nombre(),
                usuario.rol().name(), usuario.perfil(), usuario.referencia());
    }
}
