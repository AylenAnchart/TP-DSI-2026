package ar.utn.donatrack.soporte.web;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Informe de pruebas (problemas 5 y 6): entradas inválidas terminaban en 500 con el formato por defecto de
 * Spring (un texto demasiado largo para su columna, un período "hola"). Toda entrada inválida es un 4xx en
 * Problem Details, sin exponer detalles internos.
 */
class ErroresSin500Test {

    @RestController
    static class ControladorDePrueba {
        @PostMapping("/textos")
        void guardar() {
            throw new DataIntegrityViolationException(
                    "could not execute statement [Value too long for column \"DESCRIPCION CHARACTER VARYING(500)\"]");
        }

        @PostMapping("/rankings/{periodo}/generacion")
        String generar(@PathVariable String periodo) {
            return YearMonth.parse(periodo).toString();
        }

        @GetMapping("/entregas/{id}")
        String entrega(@PathVariable UUID id) {
            return id.toString();
        }
    }

    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new ControladorDePrueba())
            .setControllerAdvice(new ManejadorErroresApi()).build();

    @Test
    void unDatoQueLaBaseNoAceptaEsUnConflictoSinDetallesInternos() throws Exception {
        mvc.perform(post("/textos"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").exists())
                .andExpect(content().string(not(containsString("VARYING"))))
                .andExpect(content().string(not(containsString("statement"))));
    }

    @Test
    void unPeriodoMalFormadoEsUn400QueExplicaElFormato() throws Exception {
        mvc.perform(post("/rankings/hola/generacion"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("hola")));
    }

    @Test
    void unParametroDeTipoInvalidoEsUn400() throws Exception {
        mvc.perform(get("/entregas/no-es-un-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("id")));
    }
}
