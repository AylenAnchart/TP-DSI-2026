package ar.utn.donatrack.soporte.web;

import ar.utn.donatrack.contratos.errores.OperacionNoPermitidaException;
import ar.utn.donatrack.contratos.errores.RecursoNoEncontradoException;
import ar.utn.donatrack.contratos.errores.ReglaDeNegocioException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Traduce excepciones de dominio a respuestas RFC 9457 (Problem Details). El dominio nunca
 * conoce HTTP: es este adaptador el que decide el código de estado.
 */
@RestControllerAdvice
public class ManejadorErroresApi {

    private static final Logger log = LoggerFactory.getLogger(ManejadorErroresApi.class);

    @ExceptionHandler(ReglaDeNegocioException.class)
    public ProblemDetail reglaDeNegocio(ReglaDeNegocioException e) {
        return problema(HttpStatus.UNPROCESSABLE_ENTITY, "Regla de negocio violada", e.getMessage());
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail noEncontrado(RecursoNoEncontradoException e) {
        return problema(HttpStatus.NOT_FOUND, "Recurso no encontrado", e.getMessage());
    }

    @ExceptionHandler(OperacionNoPermitidaException.class)
    public ProblemDetail noPermitida(OperacionNoPermitidaException e) {
        return problema(HttpStatus.FORBIDDEN, "Operación no permitida", e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail argumentoInvalido(IllegalArgumentException e) {
        return problema(HttpStatus.BAD_REQUEST, "Datos inválidos", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validacion(MethodArgumentNotValidException e) {
        Map<String, String> errores = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> errores.putIfAbsent(f.getField(), f.getDefaultMessage()));
        ProblemDetail p = problema(HttpStatus.BAD_REQUEST, "Datos inválidos", "Revisá los campos marcados");
        p.setProperty("errores", errores);
        return p;
    }

    /**
     * Red de seguridad: un dato que la base rechaza (texto más largo que su columna, valor único repetido
     * por una carrera) es un error del pedido, no un 500. El detalle técnico va al log, nunca a la respuesta.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail datoRechazadoPorLaBase(DataIntegrityViolationException e) {
        log.warn("Dato rechazado por la base: {}", e.getMostSpecificCause().getMessage());
        return problema(HttpStatus.CONFLICT, "No se pudo guardar",
                "Algún dato es demasiado largo o ya está registrado. Revisá los datos e intentá de nuevo.");
    }

    @ExceptionHandler(DateTimeParseException.class)
    public ProblemDetail fechaInvalida(DateTimeParseException e) {
        return problema(HttpStatus.BAD_REQUEST, "Fecha inválida",
                "'" + e.getParsedString() + "' no es una fecha o período válido (formatos: AAAA-MM-DD o AAAA-MM)");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail parametroInvalido(MethodArgumentTypeMismatchException e) {
        return problema(HttpStatus.BAD_REQUEST, "Parámetro inválido",
                "El parámetro '" + e.getName() + "' tiene un valor inválido: " + e.getValue());
    }

    private ProblemDetail problema(HttpStatus estado, String titulo, String detalle) {
        log.debug("{}: {}", titulo, detalle);
        ProblemDetail p = ProblemDetail.forStatusAndDetail(estado, detalle);
        p.setTitle(titulo);
        return p;
    }
}
