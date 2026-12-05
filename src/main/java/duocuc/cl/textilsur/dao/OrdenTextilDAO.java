package duocuc.cl.textilsur.dao;

import duocuc.cl.textilsur.exception.ValidacionNegocioException;
import duocuc.cl.textilsur.model.OrdenTextil;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface OrdenTextilDAO {
    void insertar(OrdenTextil orden) throws SQLException;
    void actualizar(OrdenTextil orden) throws SQLException;
    void eliminar(String codigo) throws SQLException;
    Optional<OrdenTextil> buscarPorCodigo(String codigo) throws SQLException, ValidacionNegocioException;
    List<OrdenTextil> listarTodas() throws SQLException, ValidacionNegocioException;
}
