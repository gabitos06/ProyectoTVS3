package duocuc.cl.textilsur.dao;

import duocuc.cl.textilsur.conexion.ConexionBD;
import duocuc.cl.textilsur.exception.ValidacionNegocioException;
import duocuc.cl.textilsur.model.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySQLClienteDAO implements ClienteDAO {

    @Override
    public void insertar(Cliente cliente) throws SQLException, ValidacionNegocioException {
        if (buscarPorCodigo(cliente.getCodigo()).isPresent()) {
            throw new ValidacionNegocioException("Ya existe un cliente registrado con el código " + cliente.getCodigo() + ".");
        }
        String sql = "INSERT INTO cliente (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cliente.getCodigo());
            stmt.setString(2, cliente.getNombre());
            stmt.setString(3, cliente.getCorreo());
            stmt.executeUpdate();
        }
    }

    @Override
    public Optional<Cliente> buscarPorCodigo(String codigo) throws SQLException, ValidacionNegocioException {
        String sql = "SELECT codigo, nombre, correo FROM cliente WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, codigo);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Cliente(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("correo")
                    ));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Cliente> listarTodos() throws SQLException, ValidacionNegocioException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT codigo, nombre, correo FROM cliente ORDER BY codigo ASC";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                ));
            }
        }
        return clientes;
    }
}
