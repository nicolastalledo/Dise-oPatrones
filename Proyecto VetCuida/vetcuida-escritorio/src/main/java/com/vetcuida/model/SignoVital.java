package com.vetcuida.model;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad de dominio. Lombok genera acceso a campos y constructor vacio.
 */
@Getter
@Setter
@NoArgsConstructor
public final class SignoVital {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Consulta id.
     */
    private Long consultaId;

    /**
     * Peso.
     */
    private BigDecimal peso;

    /**
     * Temperatura.
     */
    private BigDecimal temperatura;

    /**
     * Frecuencia cardiaca.
     */
    private Integer frecuenciaCardiaca;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorConsultaId Valor consulta id
     * @param valorPeso Valor peso
     * @param valorTemperatura Valor temperatura
     * @param valorFrecuenciaCardiaca Valor frecuencia cardiaca
     * @return resultado de la operacion
     */
    public static SignoVital paraRegistro1(final Long valorConsultaId, final
            BigDecimal valorPeso, final BigDecimal valorTemperatura, final
            Integer valorFrecuenciaCardiaca) {
        var r = new SignoVital();
        r.setConsultaId(valorConsultaId);
        r.setPeso(valorPeso);
        r.setTemperatura(valorTemperatura);
        r.setFrecuenciaCardiaca(valorFrecuenciaCardiaca);
        return r;
    }
}

