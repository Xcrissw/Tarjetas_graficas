package dao;

import modelo.TarjetaCompacta;
import modelo.TarjetaGamer;
import modelo.TarjetaGrafica;
import modelo.TarjetaProfesional;
import util.ConexionBD;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion concreta de TarjetaDAO sobre una base de datos relacional
 * (MySQL) usando JDBC. Toda sentencia SQL se ejecuta con PreparedStatement
 * (sin concatenacion de valores) para evitar inyeccion SQL.
 *
 * La tabla "tarjetas_graficas" usa una unica tabla con una columna
 * discriminadora "tipo" (GAMER / PROFESIONAL / COMPACTA) y columnas
 * especificas de cada subtipo, que quedan en NULL cuando no aplican. Este DAO
 * se encarga de mapear cada fila al subtipo correcto (polimorfismo al leer).
 */
public class TarjetaDAOImpl implements TarjetaDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO tarjetas_graficas " +
            "(tipo, marca, modelo, memoria_gb, precio_base, stock, fecha_ingreso, " +
            " iluminacion_rgb, velocidad_reloj, certificacion_isv, soporta_ecc, consumo_watts) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE tarjetas_graficas SET tipo = ?, marca = ?, modelo = ?, memoria_gb = ?, " +
            "precio_base = ?, stock = ?, fecha_ingreso = ?, iluminacion_rgb = ?, velocidad_reloj = ?, " +
            "certificacion_isv = ?, soporta_ecc = ?, consumo_watts = ? WHERE id = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM tarjetas_graficas WHERE id = ?";

    private static final String SQL_BUSCAR_POR_ID =
            "SELECT * FROM tarjetas_graficas WHERE id = ?";

    private static final String SQL_LISTAR_TODAS =
            "SELECT * FROM tarjetas_graficas ORDER BY id";

    @Override
    public int insertar(TarjetaGrafica tarjeta) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            mapearParametrosComunes(ps, tarjeta);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new SQLException("No se pudo insertar la tarjeta, ninguna fila afectada.");
            }

            try (ResultSet generadas = ps.getGeneratedKeys()) {
                if (generadas.next()) {
                    int idGenerado = generadas.getInt(1);
                    tarjeta.setId(idGenerado);
                    return idGenerado;
                }
                throw new SQLException("No se pudo obtener el id generado para la tarjeta.");
            }
        }
    }

    @Override
    public void actualizar(TarjetaGrafica tarjeta) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {

            mapearParametrosComunes(ps, tarjeta);
            ps.setInt(13, tarjeta.getId());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new SQLException("No existe una tarjeta con id " + tarjeta.getId() + " para actualizar.");
            }
        }
    }

    @Override
    public void eliminar(int id) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {

            ps.setInt(1, id);
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new SQLException("No existe una tarjeta con id " + id + " para eliminar.");
            }
        }
    }

    @Override
    public TarjetaGrafica buscarPorId(int id) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_POR_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearFila(rs);
                }
                return null;
            }
        }
    }

    @Override
    public List<TarjetaGrafica> listarTodas() throws SQLException {
        List<TarjetaGrafica> tarjetas = new ArrayList<>();

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR_TODAS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tarjetas.add(mapearFila(rs));
            }
        }
        return tarjetas;
    }

    /**
     * Carga en el PreparedStatement los 12 parametros comunes a insertar y
     * actualizar, dejando en NULL las columnas que no correspondan al subtipo
     * concreto de la tarjeta recibida.
     */
    private void mapearParametrosComunes(PreparedStatement ps, TarjetaGrafica tarjeta) throws SQLException {
        ps.setString(1, tarjeta.getTipo());
        ps.setString(2, tarjeta.getMarca());
        ps.setString(3, tarjeta.getModelo());
        ps.setInt(4, tarjeta.getMemoriaGb());
        ps.setDouble(5, tarjeta.getPrecioBase());
        ps.setInt(6, tarjeta.getStock());
        ps.setDate(7, Date.valueOf(tarjeta.getFechaIngreso()));

        if (tarjeta instanceof TarjetaGamer gamer) {
            ps.setBoolean(8, gamer.isIluminacionRgb());
            ps.setInt(9, gamer.getVelocidadReloj());
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.BOOLEAN);
            ps.setNull(12, Types.INTEGER);
        } else if (tarjeta instanceof TarjetaProfesional profesional) {
            ps.setNull(8, Types.BOOLEAN);
            ps.setNull(9, Types.INTEGER);
            ps.setString(10, profesional.getCertificacionIsv());
            ps.setBoolean(11, profesional.isSoportaEcc());
            ps.setNull(12, Types.INTEGER);
        } else if (tarjeta instanceof TarjetaCompacta compacta) {
            ps.setNull(8, Types.BOOLEAN);
            ps.setNull(9, Types.INTEGER);
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.BOOLEAN);
            ps.setInt(12, compacta.getConsumoWatts());
        } else {
            throw new IllegalArgumentException("Subtipo de TarjetaGrafica no soportado: " + tarjeta.getClass());
        }
    }

    /**
     * Reconstruye el objeto polimorfico correcto (TarjetaGamer,
     * TarjetaProfesional o TarjetaCompacta) a partir de una fila del
     * ResultSet, segun la columna discriminadora "tipo".
     */
    private TarjetaGrafica mapearFila(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String tipo = rs.getString("tipo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int memoriaGb = rs.getInt("memoria_gb");
        double precioBase = rs.getDouble("precio_base");
        int stock = rs.getInt("stock");
        LocalDate fechaIngreso = rs.getDate("fecha_ingreso").toLocalDate();

        return switch (tipo) {
            case "GAMER" -> new TarjetaGamer(
                    id, marca, modelo, memoriaGb, precioBase, stock, fechaIngreso,
                    rs.getBoolean("iluminacion_rgb"), rs.getInt("velocidad_reloj"));

            case "PROFESIONAL" -> new TarjetaProfesional(
                    id, marca, modelo, memoriaGb, precioBase, stock, fechaIngreso,
                    rs.getString("certificacion_isv"), rs.getBoolean("soporta_ecc"));

            case "COMPACTA" -> new TarjetaCompacta(
                    id, marca, modelo, memoriaGb, precioBase, stock, fechaIngreso,
                    rs.getInt("consumo_watts"));

            default -> throw new IllegalStateException("Tipo de tarjeta desconocido en la base de datos: " + tipo);
        };
    }
}
