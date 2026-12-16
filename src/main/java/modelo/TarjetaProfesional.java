package modelo;

import java.time.LocalDate;

/**
 * Tarjeta grafica orientada a diseno/render y calculo profesional (CAD,
 * modelado 3D, IA). Agrega la certificacion ISV (Independent Software Vendor)
 * que valida su compatibilidad con software profesional, lo que incrementa su
 * precio final. Requiere fuente de poder dedicada.
 */
public class TarjetaProfesional extends TarjetaGrafica implements RequiereFuente {

    private static final double RECARGO_CERTIFICACION = 0.15; // 15% sobre el precio base

    private String certificacionIsv; // p.ej. "Autodesk", "Adobe", "Solidworks"
    private boolean soportaEcc; // memoria con correccion de errores

    public TarjetaProfesional(int id, String marca, String modelo, int memoriaGb, double precioBase,
                               int stock, LocalDate fechaIngreso, String certificacionIsv, boolean soportaEcc) {
        super(id, marca, modelo, memoriaGb, precioBase, stock, fechaIngreso);
        this.certificacionIsv = certificacionIsv;
        this.soportaEcc = soportaEcc;
    }

    public TarjetaProfesional(String marca, String modelo, int memoriaGb, double precioBase,
                               int stock, String certificacionIsv, boolean soportaEcc) {
        super(marca, modelo, memoriaGb, precioBase, stock);
        this.certificacionIsv = certificacionIsv;
        this.soportaEcc = soportaEcc;
    }

    @Override
    public double calcularPrecioFinal() {
        boolean tieneCertificacion = certificacionIsv != null && !certificacionIsv.isBlank();
        double recargo = tieneCertificacion ? getPrecioBase() * RECARGO_CERTIFICACION : 0;
        return getPrecioBase() + recargo;
    }

    @Override
    public int calcularFuenteRecomendada() {
        return 450 + 20 * getMemoriaGb();
    }

    @Override
    public String getTipo() {
        return "PROFESIONAL";
    }

    public String getCertificacionIsv() {
        return certificacionIsv;
    }

    public void setCertificacionIsv(String certificacionIsv) {
        this.certificacionIsv = certificacionIsv;
    }

    public boolean isSoportaEcc() {
        return soportaEcc;
    }

    public void setSoportaEcc(boolean soportaEcc) {
        this.soportaEcc = soportaEcc;
    }
}
