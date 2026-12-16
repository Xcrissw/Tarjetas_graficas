package modelo;

import java.time.LocalDate;

/**
 * Tarjeta grafica orientada a videojuegos. Agrega iluminacion RGB (que
 * incrementa el precio final) y la velocidad de reloj del nucleo grafico.
 * Requiere fuente de poder dedicada.
 */
public class TarjetaGamer extends TarjetaGrafica implements RequiereFuente {

    private static final double RECARGO_RGB = 0.08; // 8% sobre el precio base

    private boolean iluminacionRgb;
    private int velocidadReloj; // en MHz

    public TarjetaGamer(int id, String marca, String modelo, int memoriaGb, double precioBase,
                         int stock, LocalDate fechaIngreso, boolean iluminacionRgb, int velocidadReloj) {
        super(id, marca, modelo, memoriaGb, precioBase, stock, fechaIngreso);
        this.iluminacionRgb = iluminacionRgb;
        this.velocidadReloj = velocidadReloj;
    }

    public TarjetaGamer(String marca, String modelo, int memoriaGb, double precioBase,
                         int stock, boolean iluminacionRgb, int velocidadReloj) {
        super(marca, modelo, memoriaGb, precioBase, stock);
        this.iluminacionRgb = iluminacionRgb;
        this.velocidadReloj = velocidadReloj;
    }

    @Override
    public double calcularPrecioFinal() {
        double recargo = iluminacionRgb ? getPrecioBase() * RECARGO_RGB : 0;
        return getPrecioBase() + recargo;
    }

    @Override
    public int calcularFuenteRecomendada() {
        return 400 + 15 * getMemoriaGb();
    }

    @Override
    public String getTipo() {
        return "GAMER";
    }

    public boolean isIluminacionRgb() {
        return iluminacionRgb;
    }

    public void setIluminacionRgb(boolean iluminacionRgb) {
        this.iluminacionRgb = iluminacionRgb;
    }

    public int getVelocidadReloj() {
        return velocidadReloj;
    }

    public void setVelocidadReloj(int velocidadReloj) {
        this.velocidadReloj = velocidadReloj;
    }
}
