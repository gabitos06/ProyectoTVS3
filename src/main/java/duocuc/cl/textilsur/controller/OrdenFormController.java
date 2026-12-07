package duocuc.cl.textilsur.controller;

import duocuc.cl.textilsur.exception.LimiteOrdenesActivasException;
import duocuc.cl.textilsur.exception.ValidacionNegocioException;
import duocuc.cl.textilsur.model.Bordado;
import duocuc.cl.textilsur.model.Cliente;
import duocuc.cl.textilsur.model.Estampado;
import duocuc.cl.textilsur.model.OrdenTextil;
import duocuc.cl.textilsur.repository.TextilRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

public class OrdenFormController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private CheckBox chkClienteNuevo;
    @FXML private ComboBox<Cliente> cmbClienteExistente;
    @FXML private GridPane panelClienteNuevo;
    @FXML private TextField txtCodigoCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtCorreoCliente;

    @FXML private VBox panelBordado;
    @FXML private TextField txtPuntadas;
    @FXML private ComboBox<String> cmbTipoHilo;

    @FXML private VBox panelEstampado;
    @FXML private ComboBox<String> cmbTamano;
    @FXML private ComboBox<String> cmbAcabado;

    @FXML private Label lblMensajeError;

    private TextilRepository repository;
    private OrdenTextil ordenEnEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Bordado", "Estampado"));
        cmbEstado.setItems(FXCollections.observableArrayList(
                OrdenTextil.ESTADO_PENDIENTE,
                OrdenTextil.ESTADO_EN_PROCESO,
                OrdenTextil.ESTADO_FINALIZADA
        ));
        cmbTipoHilo.setItems(FXCollections.observableArrayList("normal", "especial"));
        cmbTamano.setItems(FXCollections.observableArrayList("pequeño", "grande"));
        cmbAcabado.setItems(FXCollections.observableArrayList("mate", "brillante"));

        cmbTipo.setValue("Bordado");
        cmbEstado.setValue(OrdenTextil.ESTADO_PENDIENTE);
        cmbTipoHilo.setValue("normal");
        cmbTamano.setValue("pequeño");
        cmbAcabado.setValue("mate");

        cmbTipo.valueProperty().addListener((obs, ant, nuevoTipo) -> actualizarCamposPorTipo(nuevoTipo));
        actualizarCamposPorTipo("Bordado");

        chkClienteNuevo.selectedProperty().addListener((obs, ant, esNuevo) -> actualizarModoCliente(esNuevo));
        actualizarModoCliente(false);
    }

    public void inicializarDatos(TextilRepository repository, OrdenTextil ordenAEditar) {
        this.repository = repository;
        this.ordenEnEdicion = ordenAEditar;

        cargarClientesExistentes();

        if (ordenEnEdicion != null) {
            lblTituloFormulario.setText("Editar Solicitud " + ordenEnEdicion.getCodigo());
            txtCodigo.setText(ordenEnEdicion.getCodigo());
            txtCodigo.setDisable(true);
            txtDescripcion.setText(ordenEnEdicion.getDescripcion());
            txtCantidad.setText(String.valueOf(ordenEnEdicion.getCantidadPrendas()));
            cmbEstado.setValue(ordenEnEdicion.getEstado());

            for (Cliente c : cmbClienteExistente.getItems()) {
                if (c.getCodigo().equalsIgnoreCase(ordenEnEdicion.getCliente().getCodigo())) {
                    cmbClienteExistente.setValue(c);
                    break;
                }
            }

            if (ordenEnEdicion instanceof Bordado b) {
                cmbTipo.setValue("Bordado");
                txtPuntadas.setText(String.valueOf(b.getPuntadasCentenas()));
                cmbTipoHilo.setValue(b.getTipoHilo());
            } else if (ordenEnEdicion instanceof Estampado e) {
                cmbTipo.setValue("Estampado");
                cmbTamano.setValue(e.getTamano());
                cmbAcabado.setValue(e.getAcabado());
            }
        } else {
            lblTituloFormulario.setText("Registrar Nueva Solicitud");
            cmbEstado.setValue(OrdenTextil.ESTADO_PENDIENTE);
            cmbEstado.setDisable(true);
        }
    }

    private void cargarClientesExistentes() {
        try {
            List<Cliente> clientes = repository.listarClientes();
            cmbClienteExistente.setItems(FXCollections.observableArrayList(clientes));
            if (!clientes.isEmpty()) {
                cmbClienteExistente.setValue(clientes.get(0));
            }
        } catch (SQLException | ValidacionNegocioException e) {
            lblMensajeError.setText("Error al cargar clientes: " + e.getMessage());
        }
    }

    private void actualizarCamposPorTipo(String tipoSeleccionado) {
        boolean esBordado = "Bordado".equalsIgnoreCase(tipoSeleccionado);
        panelBordado.setDisable(!esBordado);
        panelEstampado.setDisable(esBordado);
    }

    private void actualizarModoCliente(boolean esClienteNuevo) {
        cmbClienteExistente.setDisable(esClienteNuevo);
        panelClienteNuevo.setDisable(!esClienteNuevo);
    }

    @FXML
    private void handleGuardar() {
        lblMensajeError.setText("");
        try {
            String codigo = txtCodigo.getText();
            String descripcion = txtDescripcion.getText();
            String estado = cmbEstado.getValue();

            int cantidad;
            try {
                cantidad = Integer.parseInt(txtCantidad.getText().trim());
            } catch (NumberFormatException e) {
                throw new ValidacionNegocioException("La cantidad de prendas debe ser un número entero válido.");
            }

            boolean esClienteNuevo = chkClienteNuevo.isSelected();
            Cliente cliente;
            if (esClienteNuevo) {
                cliente = new Cliente(
                        txtCodigoCliente.getText(),
                        txtNombreCliente.getText(),
                        txtCorreoCliente.getText()
                );
            } else {
                cliente = cmbClienteExistente.getValue();
                if (cliente == null) {
                    throw new ValidacionNegocioException("Seleccione un cliente existente o marque la opción para registrar uno nuevo.");
                }
            }

            OrdenTextil ordenConstruida;
            if ("Bordado".equalsIgnoreCase(cmbTipo.getValue())) {
                int puntadas;
                try {
                    puntadas = Integer.parseInt(txtPuntadas.getText().trim());
                } catch (NumberFormatException e) {
                    throw new ValidacionNegocioException("Las puntadas en centenas deben ser un número entero válido.");
                }
                ordenConstruida = new Bordado(
                        codigo, descripcion, cantidad, estado, cliente,
                        puntadas, cmbTipoHilo.getValue()
                );
            } else {
                ordenConstruida = new Estampado(
                        codigo, descripcion, cantidad, estado, cliente,
                        cmbTamano.getValue(), cmbAcabado.getValue()
                );
            }

            if (ordenEnEdicion == null) {
                repository.registrarOrden(ordenConstruida, esClienteNuevo);
            } else {
                repository.actualizarOrden(ordenConstruida);
            }

            guardadoExitoso = true;
            cerrarVentana();

        } catch (ValidacionNegocioException | LimiteOrdenesActivasException e) {
            lblMensajeError.setText(e.getMessage());
        } catch (SQLException e) {
            lblMensajeError.setText("Error de base de datos al guardar: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        guardadoExitoso = false;
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }
}
