package modelo;

/**
 * Contrato para las tarjetas graficas que necesitan una fuente de poder
 * dedicada (consumen mas energia de la que la placa madre puede entregar por
 * el slot PCIe). Lo implementan TarjetaGamer y TarjetaProfesional.
 * TarjetaCompacta no lo implementa porque se alimenta desde la placa madre.
 */
public interface RequiereFuente {

    /**
     * Calcula la potencia de la fuente de poder recomendada para operar la
     * tarjeta con margen de seguridad.
     *
     * @return potencia recomendada en watts
     */
    int calcularFuenteRecomendada();
}
