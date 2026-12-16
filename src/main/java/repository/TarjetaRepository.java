package repository;

import dao.TarjetaDAO;
import dao.TarjetaDAOImpl;
import modelo.RequiereFuente;
import modelo.TarjetaGrafica;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Centraliza las operaciones sobre tarjetas graficas para el resto de la
 * aplicacion. El controlador (vista) SOLO conoce e interactua con esta clase;
 * nunca llama directamente al DAO. Ademas de delegar el CRUD, agrega
 * operaciones de negocio que trabajan sobre colecciones en memoria (reportes
 * que exige el caso de negocio: stock bajo, fuente total recomendada, etc).
 */
public class TarjetaRepository {

    private static final int UMBRAL_STOCK_BAJO = 5;

    private final TarjetaDAO dao;

    public TarjetaRepository() {
        this.dao = new TarjetaDAOImpl();
    }

    /** Permite inyectar un DAO alternativo (por ejemplo, para pruebas). */
    public TarjetaRepository(TarjetaDAO dao) {
        this.dao = dao;
    }

    public int agregar(TarjetaGrafica tarjeta) throws SQLException {
        return dao.insertar(tarjeta);
    }

    public void modificar(TarjetaGrafica tarjeta) throws SQLException {
        dao.actualizar(tarjeta);
    }

    public void eliminar(int id) throws SQLException {
        dao.eliminar(id);
    }

    public TarjetaGrafica buscarPorId(int id) throws SQLException {
        return dao.buscarPorId(id);
    }

    public List<TarjetaGrafica> listarTodas() throws SQLException {
        return dao.listarTodas();
    }

    /**
     * Retorna solo las tarjetas que requieren una fuente de poder dedicada
     * (TarjetaGamer y TarjetaProfesional), usando el contrato RequiereFuente
     * en vez de preguntar por el tipo concreto.
     */
    public List<TarjetaGrafica> listarQueRequierenFuente() throws SQLException {
        List<TarjetaGrafica> resultado = new ArrayList<>();
        for (TarjetaGrafica t : dao.listarTodas()) {
            if (t instanceof RequiereFuente) {
                resultado.add(t);
            }
        }
        return resultado;
    }

    /**
     * Suma la potencia de fuente recomendada de todas las tarjetas del
     * catalogo que la requieren. Util para un reporte de "si vendo todo el
     * stock gamer/profesional junto, que fuente necesita el cliente".
     */
    public int calcularFuenteTotalRecomendada() throws SQLException {
        int total = 0;
        for (TarjetaGrafica t : dao.listarTodas()) {
            if (t instanceof RequiereFuente rf) {
                total += rf.calcularFuenteRecomendada();
            }
        }
        return total;
    }

    /** Retorna las tarjetas cuyo stock esta por debajo del umbral definido. */
    public List<TarjetaGrafica> listarStockBajo() throws SQLException {
        List<TarjetaGrafica> resultado = new ArrayList<>();
        for (TarjetaGrafica t : dao.listarTodas()) {
            if (t.getStock() < UMBRAL_STOCK_BAJO) {
                resultado.add(t);
            }
        }
        return resultado;
    }

    /** Valor total del inventario, usando el precio final (polimorfico) de cada tarjeta. */
    public double calcularValorTotalInventario() throws SQLException {
        double total = 0;
        for (TarjetaGrafica t : dao.listarTodas()) {
            total += t.calcularPrecioFinal() * t.getStock();
        }
        return total;
    }
}
