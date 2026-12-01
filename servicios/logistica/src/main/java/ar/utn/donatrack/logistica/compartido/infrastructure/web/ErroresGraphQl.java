package ar.utn.donatrack.logistica.compartido.infrastructure.web;

import ar.utn.donatrack.contratos.errores.OperacionNoPermitidaException;
import ar.utn.donatrack.contratos.errores.RecursoNoEncontradoException;
import ar.utn.donatrack.contratos.errores.ReglaDeNegocioException;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

/**
 * Equivalente GraphQL de ManejadorErroresApi (REST): las excepciones de dominio llegan al cliente con su
 * tipo y su mensaje. Sin esto, Spring GraphQL las convertía en INTERNAL_ERROR genérico y el mensaje útil
 * ("'desde' debe ser ISO-8601...") se perdía.
 */
@Component
class ErroresGraphQl extends DataFetcherExceptionResolverAdapter {

    @Override
    protected GraphQLError resolveToSingleError(Throwable e, DataFetchingEnvironment env) {
        ErrorType tipo;
        if (e instanceof ReglaDeNegocioException) {
            tipo = ErrorType.BAD_REQUEST;
        } else if (e instanceof RecursoNoEncontradoException) {
            tipo = ErrorType.NOT_FOUND;
        } else if (e instanceof OperacionNoPermitidaException) {
            tipo = ErrorType.FORBIDDEN;
        } else {
            return null; // lo demás sigue siendo INTERNAL_ERROR, sin exponer detalles
        }
        return GraphqlErrorBuilder.newError(env).errorType(tipo).message(e.getMessage()).build();
    }
}
