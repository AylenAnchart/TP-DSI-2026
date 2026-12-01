package ar.utn.donatrack.autenticacion.usuarios.domain;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Puerto de persistencia: lo declara el dominio, lo implementa la infraestructura. */
public interface UsuarioRepositorio {

    Optional<Usuario> buscarPorEmail(String email);

    /** Todas las cuentas de un donante o una entidad (una entidad puede tener varios emails). */
    List<Usuario> buscarPorReferencia(String referencia);

    Optional<Usuario> buscarPorHashActivacion(String hash);

    List<Usuario> buscarPorEmails(Collection<String> emails);

    boolean existeEmail(String email);

    void guardar(Usuario usuario);

    void guardarTodos(Collection<Usuario> usuarios);
}
