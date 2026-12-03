package com.vetcuida;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.validation.Validaciones;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class ValidacionLimitesTest {
    @Test @DisplayName("Texto: normaliza extremos y conserva el contenido al alcanzar el limite")
    void textoNormalizado() {
        assertEquals("Luna", Validaciones.requerido("  Luna  ", "Nombre", 4));
        assertEquals("", Validaciones.texto(null, "Opcional", 4, false));
        assertEquals("", Validaciones.texto("   ", "Opcional", 4, false));
        assertThrows(ReglaNegocioException.class,
                () -> Validaciones.texto("Lunaa", "Nombre", 4, false));
        assertThrows(ReglaNegocioException.class,
                () -> Validaciones.requerido("Lunaa", "Nombre", 4));
    }

    @ParameterizedTest @NullAndEmptySource @ValueSource(strings = {" ", "\t", "\n"})
    @DisplayName("Obligatorios: rechaza nulos y texto compuesto solo por espacios")
    void requeridoVacio(String valor) {
        assertThrows(ReglaNegocioException.class,
                () -> Validaciones.requerido(valor, "Nombre", 50));
    }

    @ParameterizedTest @ValueSource(ints = {0, 1, 7, 129})
    @DisplayName("Clave: rechaza longitudes fuera de contrato sin modificar el arreglo")
    void claveInvalida(int longitud) {
        char[] clave = "x".repeat(longitud).toCharArray();
        char[] copia = clave.clone();
        assertThrows(ReglaNegocioException.class, () -> Validaciones.clave(clave));
        assertArrayEquals(copia, clave);
    }

    @ParameterizedTest @ValueSource(ints = {8, 64, 128})
    @DisplayName("Clave: admite los dos extremos y una longitud intermedia")
    void claveValida(int longitud) {
        assertDoesNotThrow(() -> Validaciones.clave("x".repeat(longitud).toCharArray()));
    }

    @Test @DisplayName("Clave: rechaza una referencia nula con error de negocio")
    void claveNula() {
        assertThrows(ReglaNegocioException.class, () -> Validaciones.clave(null));
    }
}
