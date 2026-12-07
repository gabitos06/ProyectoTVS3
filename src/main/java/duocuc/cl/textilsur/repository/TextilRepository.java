package duocuc.cl.textilsur.repository;

import duocuc.cl.textilsur.dao.ClienteDAO;
import duocuc.cl.textilsur.dao.OrdenTextilDAO;
import duocuc.cl.textilsur.exception.LimiteOrdenesActivasException;
import duocuc.cl.textilsur.exception.ValidacionNegocioException;
import duocuc.cl.textilsur.model.CalculadoraTaller;
import duocuc.cl.textilsur.model.Cliente;
import duocuc.cl.textilsur.model.OrdenTextil;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TextilRepository {
    private static final int MAX_BORDADOS_ACTIVOS = 10;
    private static final int MAX_ESTAMPADOS_ACTIVOS = 8;

    private final OrdenTextilDAO ordenDAO;
    private final ClienteDAO clienteDAO;
    private final CalculadoraTaller calculadora;

    // Inyección de dependencias mediante interfaces DAO (IE 2.7.1 / IE 3.4.1)
    public TextilRepository(OrdenTextilDAO ordenDAO, ClienteDAO clienteDAO) {
        this.ordenDAO = ordenDAO;
        this.clienteDAO = clienteDAO;
        this.calculadora = new CalculadoraTaller();
    }

    public List<OrdenTextil> listarOrdenes() throws SQLException, ValidacionNegocioException {
        return ordenDAO.listarTodas();
    }

    public List<Cliente> listarClientes() throws SQLException, ValidacionNegocioException {
        return clienteDAO.listarTodos();
    }

    public List<OrdenTextil> buscarOrdenes(String criterio) throws SQLException, ValidacionNegocioException {
        List<OrdenTextil> todas = ordenDAO.listarTodas();
        if (criterio == null || criterio.trim().isEmpty()) {
            return todas;
        }
        List<OrdenTextil> filtradas = new ArrayList<>();
        for (OrdenTextil orden : todas) {
            if (orden.coincideCon(criterio)) {
                filtradas.add(orden);
            }
        }
        return filtradas;
    }

    public void registrarOrden(OrdenTextil nuevaOrden, boolean esClienteNuevo)
            throws SQLException, ValidacionNegocioException, LimiteOrdenesActivasException {

        List<OrdenTextil> actuales = ordenDAO.listarTodas();

        // 1. Verificar código de orden único (C5 / C7)
        for (OrdenTextil existente : actuales) {
            if (existente.getCodigo().equalsIgnoreCase(nuevaOrden.getCodigo())) {
                throw new ValidacionNegocioException("Ya existe una solicitud con el código " + nuevaOrden.getCodigo() + ".");
            }
        }

        // 2. Validar regla de negocio R3 (máximo 10 Bordados y 8 Estampados activos)
        validarCupoActivoR3(actuales, nuevaOrden, null);

        // 3. Si el cliente es nuevo, validar que no exista su código y registrarlo primero
        if (esClienteNuevo) {
            Cliente cliente = nuevaOrden.getCliente();
            if (clienteDAO.buscarPorCodigo(cliente.getCodigo()).isPresent()){
                throw new ValidacionNegocioException("Ya existe un cliente registrado con el código " + cliente.getCodigo() + ".");
            }
            clienteDAO.insertar(cliente);
        }

        // 4. Persistir la orden en MySQL
        ordenDAO.insertar(nuevaOrden);
    }

    public void actualizarOrden(OrdenTextil ordenEditada)
            throws SQLException, ValidacionNegocioException, LimiteOrdenesActivasException {

        List<OrdenTextil> actuales = ordenDAO.listarTodas();
        OrdenTextil versionAnterior = null;
        for (OrdenTextil item : actuales) {
            if (item.getCodigo().equalsIgnoreCase(ordenEditada.getCodigo())) {
                versionAnterior = item;
                break;
            }
        }

        if (versionAnterior == null) {
            throw new ValidacionNegocioException("No se encontró la solicitud " + ordenEditada.getCodigo() + " para actualizar.");
        }

        // Validar cupo R3 en caso de cambiar tipo o reactivar una orden Finalizada
        validarCupoActivoR3(actuales, ordenEditada, versionAnterior);

        ordenDAO.actualizar(ordenEditada);
    }

    public void eliminarOrden(String codigo) throws SQLException, ValidacionNegocioException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new ValidacionNegocioException("Debe seleccionar una solicitud válida para eliminar.");
        }
        ordenDAO.eliminar(codigo.trim());
    }

    private void validarCupoActivoR3(List<OrdenTextil> actuales, OrdenTextil candidata, OrdenTextil anterior)
            throws LimiteOrdenesActivasException {

        // Si la solicitud queda Finalizada, no ocupa cupo activo
        if (OrdenTextil.ESTADO_FINALIZADA.equalsIgnoreCase(candidata.getEstado())) {
            return;
        }

        int activasDelTipo = calculadora.contarOrdenesActivasPorTipo(actuales, candidata.getTipo());

        // Si estamos editando y la orden anterior ya estaba activa con ese mismo tipo, no se suma dos veces
        if (anterior != null
                && anterior.getTipo().equalsIgnoreCase(candidata.getTipo())
                && !OrdenTextil.ESTADO_FINALIZADA.equalsIgnoreCase(anterior.getEstado())) {
            activasDelTipo--;
        }

        if (candidata.getTipo().equalsIgnoreCase("Bordado") && activasDelTipo >= MAX_BORDADOS_ACTIVOS) {
            throw new LimiteOrdenesActivasException(
                    "Límite R3 alcanzado: no se permiten más de " + MAX_BORDADOS_ACTIVOS + " solicitudes de Bordado activas.");
        }

        if (candidata.getTipo().equalsIgnoreCase("Estampado") && activasDelTipo >= MAX_ESTAMPADOS_ACTIVOS) {
            throw new LimiteOrdenesActivasException(
                    "Límite R3 alcanzado: no se permiten más de " + MAX_ESTAMPADOS_ACTIVOS + " solicitudes de Estampado activas.");
        }
    }

    public int obtenerTotalOrdenes(List<OrdenTextil> ordenes) {
        return ordenes != null ? ordenes.size() : 0;
    }

    public int obtenerSumaValores(List<OrdenTextil> ordenes) {
        return ordenes != null ? calculadora.calcularTotalGeneral(ordenes) : 0;
    }
}
