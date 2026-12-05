package duocuc.cl.textilsur.dao;

import duocuc.cl.textilsur.exception.ValidacionNegocioException;
import duocuc.cl.textilsur.model.Cliente;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ClienteDAO {
    void insertar(Cliente cliente) throws SQLException, ValidacionNegocioException;
    Optional<Cliente> buscarPorCodigo(String codigo) throws SQLException, ValidacionNegocioException;
    List<Cliente> listarTodos() throws SQLException, ValidacionNegocioException;
}
