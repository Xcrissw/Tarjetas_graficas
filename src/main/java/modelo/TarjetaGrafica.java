package modelo;

import java.time.LocalDate;

/**
 * Clase abstracta que representa una tarjeta grafica dentro del catalogo de
 * la tienda. Concentra los atributos y comportamientos comunes a todos los
 * tipos de tarjeta (Gamer, Profesional, Compacta) y deja como abstracto el
 * calculo del precio final, ya que cada subtipo aplica una logica comercial
 * distinta (recargos por caracteristicas especiales, certificaciones, etc).
 *
 * Jerarquia:
 *   TarjetaGrafica (abstracta)
 *     +-- TarjetaGamer          implements RequiereFuente
 *     +-- TarjetaProfesional    implements RequiereFuente
 *     +-- TarjetaCompacta       (se alimenta desde la placa madre, no implementa RequiereFuente)
 */
public abstract class TarjetaGrafica {

    private int id;
    private String marca;
    private String modelo;
    private int memoriaGb;
    private double precioBase;
    private int stock;
    private LocalDate fechaIngreso;

    protected TarjetaGrafica(int id, String marca, String modelo, int memoriaGb,
                              double precioBase, int stock, LocalDate fechaIngreso) {
        this.id = id;
        this.marca = marca;
        this.modelo = modelo;
        this.memoriaGb = memoriaGb;
        this.precioBase = precioBase;
        this.stock = stock;
        this.fechaIngreso = (fechaIngreso != null) ? fechaIngreso : LocalDate.now();
    }

    /**
     * Constructor de conveniencia para tarjetas nuevas (sin id asignado por la
     * base de datos todavia y con fecha de ingreso igual a hoy).
     */
    protected TarjetaGrafica(String marca, String modelo, int memoriaGb, double precioBase, int stock) {
        this(0, marca, modelo, memoriaGb, precioBase, stock, LocalDate.now());
    }

    /**
     * Calcula el precio final de venta de la tarjeta, aplicando el recargo o
     * ajuste propio de cada subtipo sobre el precio base.
     *
     * @return precio final en pesos
     */
    public abstract double calcularPrecioFinal();

    /**
     * Identifica el tipo concreto de tarjeta (usado para persistencia y para
     * mostrar en la interfaz grafica). Cada subclase retorna su propio valor.
     *
     * @return nombre corto del tipo de tarjeta
     */
    public abstract String getTipo();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getMemoriaGb() {
        return memoriaGb;
    }

    public void setMemoriaGb(int memoriaGb) {
        this.memoriaGb = memoriaGb;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    @Override
    public String toString() {
        return String.format("[%d] %s %s %s - %dGB - $%.0f (stock: %d)",
                id, getTipo(), marca, modelo, memoriaGb, calcularPrecioFinal(), stock);
    }
}
