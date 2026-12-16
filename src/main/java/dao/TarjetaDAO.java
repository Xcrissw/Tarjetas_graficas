package dao;

import modelo.TarjetaGrafica;

import java.sql.SQLException;
import java.util.List;

/**
 * Contrato (interfaz DAO) para la persistencia de tarjetas graficas. Define
 * las operaciones CRUD sin exponer detalles de la base de datos; la
 * implementacion concreta (TarjetaDAOImpl) es la unica clase que conoce JDBC.
 */
public interface TarjetaDAO {

    /**
     * Inserta una nueva tarjeta en la base de datos.
     *
     * @return el id generado por la base de datos para la nueva tarjeta
     */
    int insertar(TarjetaGrafica tarjeta) throws SQLException;

    /**
     * Actualiza los datos de una tarjeta existente, identificada por su id.
     */
    void actualizar(TarjetaGrafica tarjeta) throws SQLException;

    /**
     * Elimina una tarjeta de la base de datos segun su id.
     */
    void eliminar(int id) throws SQLException;

    /**
     * Busca una tarjeta por su id.
     *
     * @return la tarjeta encontrada, o null si no existe
     */
    TarjetaGrafica buscarPorId(int id) throws SQLException;

    /**
     * Lista todas las tarjetas registradas en la base de datos.
     */
    List<TarjetaGrafica> listarTodas() throws SQLException;
}
