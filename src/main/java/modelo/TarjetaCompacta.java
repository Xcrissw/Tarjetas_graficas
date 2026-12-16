package modelo;

import java.time.LocalDate;

/**
 * Tarjeta grafica de bajo consumo, pensada para equipos de oficina o
 * ultrabooks. A diferencia de TarjetaGamer y TarjetaProfesional, NO implementa
 * RequiereFuente porque se alimenta directamente desde el slot PCIe de la
 * placa madre (consumo tipico menor a 75W).
 */
public class TarjetaCompacta extends TarjetaGrafica {

    private static final double DESCUENTO_BAJO_CONSUMO = 0.05; // 5% de descuento

    private int consumoWatts;

    public TarjetaCompacta(int id, String marca, String modelo, int memoriaGb, double precioBase,
                            int stock, LocalDate fechaIngreso, int consumoWatts) {
        super(id, marca, modelo, memoriaGb, precioBase, stock, fechaIngreso);
        this.consumoWatts = consumoWatts;
    }

    public TarjetaCompacta(String marca, String modelo, int memoriaGb, double precioBase,
                            int stock, int consumoWatts) {
        super(marca, modelo, memoriaGb, precioBase, stock);
        this.consumoWatts = consumoWatts;
    }

    @Override
    public double calcularPrecioFinal() {
        return getPrecioBase() * (1 - DESCUENTO_BAJO_CONSUMO);
    }

    @Override
    public String getTipo() {
        return "COMPACTA";
    }

    public int getConsumoWatts() {
        return consumoWatts;
    }

    public void setConsumoWatts(int consumoWatts) {
        this.consumoWatts = consumoWatts;
    }
}
