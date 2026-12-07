package duocuc.cl.textilsur.controller;

import duocuc.cl.textilsur.dao.MySQLClienteDAO;
import duocuc.cl.textilsur.dao.MySQLOrdenTextilDAO;
import duocuc.cl.textilsur.exception.ValidacionNegocioException;
import duocuc.cl.textilsur.model.OrdenTextil;
import duocuc.cl.textilsur.repository.TextilRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<OrdenTextil> tablaOrdenes;
    @FXML private TableColumn<OrdenTextil, String> colCodigo;
    @FXML private TableColumn<OrdenTextil, String> colTipo;
    @FXML private TableColumn<OrdenTextil, String> colCliente;
    @FXML private TableColumn<OrdenTextil, String> colEstado;
    @FXML private TableColumn<OrdenTextil, String> colValor;
    @FXML private Label lblCantidadTotal;
    @FXML private Label lblSumaValores;

    private final TextilRepository repository;
    private final ObservableList<OrdenTextil> listaObservable;

    public MainController() {
        this.repository = new TextilRepository(new MySQLOrdenTextilDAO(), new MySQLClienteDAO());
        this.listaObservable = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        configurarColumnas();
        tablaOrdenes.setItems(listaObservable);
        txtBuscar.textProperty().addListener((obs, anterior, nuevoTexto) -> filtrarEnTiempoReal(nuevoTexto));
        cargarDatosDesdeBD();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getCodigo()));
        colTipo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getTipo()));
        colCliente.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getNombreCliente()));
        colEstado.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getEstado()));
        colValor.setCellValueFactory(dato ->
                new SimpleStringProperty(String.format("$%,d", dato.getValue().calcularValor())));
    }

    private void cargarDatosDesdeBD() {
        try {
            List<OrdenTextil> ordenes = repository.listarOrdenes();
            listaObservable.setAll(ordenes);
            actualizarTotalesI4(ordenes);
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudo conectar con MySQL para cargar las solicitudes:\n" + e.getMessage());
        } catch (ValidacionNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inconsistentes", e.getMessage());
        }
    }

    private void filtrarEnTiempoReal(String criterio) {
        try {
            List<OrdenTextil> filtradas = repository.buscarOrdenes(criterio);
            listaObservable.setAll(filtradas);
            actualizarTotalesI4(filtradas);
        } catch (SQLException | ValidacionNegocioException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al filtrar", e.getMessage());
        }
    }

    private void actualizarTotalesI4(List<OrdenTextil> ordenesVisibles) {
        int cantidad = repository.obtenerTotalOrdenes(ordenesVisibles);
        int suma = repository.obtenerSumaValores(ordenesVisibles);
        lblCantidadTotal.setText(String.valueOf(cantidad));
        lblSumaValores.setText(String.format("$%,d", suma));
    }

    @FXML
    private void handleLimpiarBusqueda() {
        txtBuscar.clear();
        cargarDatosDesdeBD();
    }

    @FXML
    private void handleNuevaSolicitud() {
        abrirFormulario(null);
    }

    @FXML
    private void handleEditarSolicitud() {
        OrdenTextil seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección",
                    "Seleccione una solicitud de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void handleEliminarSolicitud() {
        OrdenTextil seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección",
                    "Seleccione una solicitud de la tabla antes de eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la solicitud " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Cliente: " + seleccionada.getNombreCliente()
                + "\nEsta acción eliminará el registro permanentemente de la base de datos.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarOrden(seleccionada.getCodigo());
                filtrarEnTiempoReal(txtBuscar.getText());
                mostrarAlerta(Alert.AlertType.INFORMATION, "Solicitud eliminada",
                        "La solicitud " + seleccionada.getCodigo() + " fue eliminada correctamente.");
            } catch (SQLException | ValidacionNegocioException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormulario(OrdenTextil ordenAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/duocuc/cl/textilsur/view/orden-form-view.fxml"));
            Parent root = loader.load();

            OrdenFormController formController = loader.getController();
            formController.inicializarDatos(repository, ordenAEditar);

            Stage stage = new Stage();
            stage.setTitle(ordenAEditar == null ? "Registrar Nueva Solicitud" : "Editar Solicitud " + ordenAEditar.getCodigo());
            stage.initModality(Modality.APPLICATION_MODAL);

            Scene scene = new Scene(root);
            // Descomentar al final cuando agregues estilos.css:
            // scene.getStylesheets().add(getClass().getResource("/duocuc/cl/textilsur/css/estilos.css").toExternalForm());
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();

            if (formController.isGuardadoExitoso()) {
                filtrarEnTiempoReal(txtBuscar.getText());
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz",
                    "No se pudo abrir el formulario secundario:\n" + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
