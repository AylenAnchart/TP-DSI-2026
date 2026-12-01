package ar.utn.donatrack.autenticacion.usuarios.application;

import ar.utn.donatrack.autenticacion.usuarios.domain.PoliticaAltaCuentas;
import ar.utn.donatrack.autenticacion.usuarios.domain.Rol;
import ar.utn.donatrack.autenticacion.usuarios.domain.Usuario;
import ar.utn.donatrack.autenticacion.usuarios.domain.UsuarioRepositorio;
import ar.utn.donatrack.contratos.errores.OperacionNoPermitidaException;

import java.util.Collection;
import java.util.List;

/**
 * Baja de las cuentas de un donante o una entidad (por su referencia). Antes la baja en Donaciones no
 * llegaba hasta acá y la persona seguía pudiendo ingresar. Mismo criterio de privilegios que el alta: un
 * servicio sólo maneja cuentas de donantes y entidades, nunca de administración ni choferes.
 */
public class DarDeBajaCuentas {

    private final UsuarioRepositorio usuarios;

    public DarDeBajaCuentas(UsuarioRepositorio usuarios) {
        this.usuarios = usuarios;
    }

    /** @return cuántas cuentas quedaron dadas de baja (0 si la referencia no tiene cuentas) */
    public int ejecutar(String referencia, Collection<String> autoridades) {
        List<Usuario> cuentas = usuarios.buscarPorReferencia(referencia);
        cuentas.forEach(u -> PoliticaAltaCuentas.exigir(autoridades, u.rol())); // todas o ninguna
        // Esta baja es la de donantes y entidades: ni un admin bloquea por acá cuentas de administración o
        // choferes (en la prueba en vivo un admin se bloqueó a sí mismo y la app quedó sin administración).
        cuentas.stream().filter(u -> u.rol() != Rol.DONANTE && u.rol() != Rol.BENEFICIARIA).findAny().ifPresent(u -> {
            throw new OperacionNoPermitidaException("Sólo se pueden dar de baja cuentas de donantes o entidades");
        });
        cuentas.forEach(Usuario::darDeBaja);
        usuarios.guardarTodos(cuentas);
        return cuentas.size();
    }
}
