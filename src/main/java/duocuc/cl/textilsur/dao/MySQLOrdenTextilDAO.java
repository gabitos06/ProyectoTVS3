package duocuc.cl.textilsur.dao;

import duocuc.cl.textilsur.conexion.ConexionBD;
import duocuc.cl.textilsur.exception.ValidacionNegocioException;
import duocuc.cl.textilsur.model.Bordado;
import duocuc.cl.textilsur.model.Cliente;
import duocuc.cl.textilsur.model.Estampado;
import duocuc.cl.textilsur.model.OrdenTextil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySQLOrdenTextilDAO implements OrdenTextilDAO {

    @Override
    public void insertar(OrdenTextil orden) throws SQLException {
        String sql = "INSERT INTO orden_textil (codigo, tipo, descripcion, cantidad_prendas, estado, cliente_codigo, " +
                "puntadas_centenas, tipo_hilo, tamano, acabado) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, orden.getCodigo());
            stmt.setString(2, orden.getTipo().toUpperCase());
            stmt.setString(3, orden.getDescripcion());
            stmt.setInt(4, orden.getCantidadPrendas());
            stmt.setString(5, orden.getEstado());
            stmt.setString(6, orden.getCliente().getCodigo());

            if (orden instanceof Bordado b) {
                stmt.setInt(7, b.getPuntadasCentenas());
                stmt.setString(8, b.getTipoHilo());
                stmt.setNull(9, Types.VARCHAR);
                stmt.setNull(10, Types.VARCHAR);
            } else if (orden instanceof Estampado e) {
                stmt.setNull(7, Types.INTEGER);
                stmt.setNull(8, Types.VARCHAR);
                stmt.setString(9, e.getTamano());
                stmt.setString(10, e.getAcabado());
            }
            stmt.executeUpdate();
        }
    }

    @Override
    public void actualizar(OrdenTextil orden) throws SQLException {
        String sql = "UPDATE orden_textil SET tipo = ?, descripcion = ?, cantidad_prendas = ?, estado = ?, " +
                "cliente_codigo = ?, puntadas_centenas = ?, tipo_hilo = ?, tamano = ?, acabado = ? " +
                "WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, orden.getTipo().toUpperCase());
            stmt.setString(2, orden.getDescripcion());
            stmt.setInt(3, orden.getCantidadPrendas());
            stmt.setString(4, orden.getEstado());
            stmt.setString(5, orden.getCliente().getCodigo());

            if (orden instanceof Bordado b) {
                stmt.setInt(6, b.getPuntadasCentenas());
                stmt.setString(7, b.getTipoHilo());
                stmt.setNull(8, Types.VARCHAR);
                stmt.setNull(9, Types.VARCHAR);
            } else if (orden instanceof Estampado e) {
                stmt.setNull(6, Types.INTEGER);
                stmt.setNull(7, Types.VARCHAR);
                stmt.setString(8, e.getTamano());
                stmt.setString(9, e.getAcabado());
            }
            stmt.setString(10, orden.getCodigo());
            stmt.executeUpdate();
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM orden_textil WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, codigo);
            stmt.executeUpdate();
        }
    }

    @Override
    public Optional<OrdenTextil> buscarPorCodigo(String codigo) throws SQLException, ValidacionNegocioException {
        String sql = "SELECT o.*, c.nombre AS cliente_nombre, c.correo AS cliente_correo " +
                "FROM orden_textil o INNER JOIN cliente c ON o.cliente_codigo = c.codigo " +
                "WHERE o.codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, codigo);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearOrden(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<OrdenTextil> listarTodas() throws SQLException, ValidacionNegocioException {
        List<OrdenTextil> lista = new ArrayList<>();
        String sql = "SELECT o.*, c.nombre AS cliente_nombre, c.correo AS cliente_correo " +
                "FROM orden_textil o INNER JOIN cliente c ON o.cliente_codigo = c.codigo " +
                "ORDER BY o.codigo ASC";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearOrden(rs));
            }
        }
        return lista;
    }

    private OrdenTextil mapearOrden(ResultSet rs) throws SQLException, ValidacionNegocioException {
        Cliente cliente = new Cliente(
                rs.getString("cliente_codigo"),
                rs.getString("cliente_nombre"),
                rs.getString("cliente_correo")
        );
        String tipo = rs.getString("tipo");
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        int cantidadPrendas = rs.getInt("cantidad_prendas");
        String estado = rs.getString("estado");

        if ("BORDADO".equalsIgnoreCase(tipo)) {
            return new Bordado(
                    codigo, descripcion, cantidadPrendas, estado, cliente,
                    rs.getInt("puntadas_centenas"), rs.getString("tipo_hilo")
            );
        } else {
            return new Estampado(
                    codigo, descripcion, cantidadPrendas, estado, cliente,
                    rs.getString("tamano"), rs.getString("acabado")
            );
        }
    }
}