package cl.duoc.ecoprint.controller;
import cl.duoc.ecoprint.App;
import cl.duoc.ecoprint.dao.PersistenciaException;
import cl.duoc.ecoprint.model.*;
import cl.duoc.ecoprint.repository.OrdenRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class MainController {
    @FXML private TableView<OrdenImpresion> tabla;
    @FXML private TableColumn<OrdenImpresion, String> colCodigo, colTipo, colCliente, colEstado, colValor;
    @FXML private TextField txtBuscar;
    @FXML private Label lblCantidad, lblTotal, lblDetalle, lblMensaje;
    @FXML private Button btnEditar, btnEliminar, btnAvanzar;
    private final ObservableList<OrdenImpresion> todas = FXCollections.observableArrayList();
    private final ObservableList<OrdenImpresion> visibles = FXCollections.observableArrayList();
    private OrdenRepository repository;

    @FXML private void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCliente().getNombre()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colValor.setCellValueFactory(d -> new SimpleStringProperty(moneda(d.getValue().calcularValor())));
        colValor.setComparator((a, b) -> Long.compare(Long.parseLong(a.replaceAll("[^0-9]", "")), Long.parseLong(b.replaceAll("[^0-9]", ""))));
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.setItems(visibles);
        tabla.setPlaceholder(new Label("No hay órdenes para mostrar."));
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> filtrar());
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> actualizarSeleccion(nuevo));
        actualizarSeleccion(null);
    }
    public void setRepository(OrdenRepository repository) { this.repository = repository; }
    private String moneda(long valor) { return "$" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(valor); }
    private void actualizarSeleccion(OrdenImpresion orden) {
        boolean finalizada = orden != null && "FINALIZADA".equals(orden.getEstado());
        btnEditar.setDisable(finalizada);
        btnEliminar.setDisable(finalizada);
        btnAvanzar.setDisable(finalizada);
        lblDetalle.setText(orden == null ? "Seleccione una orden para ver su detalle." : orden.obtenerResumen() +
                (finalizada ? " | Orden finalizada: no admite cambios." : ""));
    }
    @FXML public void cargar() {
        try {
            todas.setAll(repository.obtenerTodos());
            filtrar();
            lblMensaje.setText("Datos actualizados desde MySQL.");
        } catch (PersistenciaException e) {
            todas.clear();
            filtrar();
            lblMensaje.setText("No se pudieron recuperar los datos. Revise MySQL y pulse Actualizar.");
            alerta(Alert.AlertType.ERROR, e.getMessage());
        }
    }
    private void filtrar() {
        if (repository == null) return;
        visibles.setAll(repository.buscar(txtBuscar.getText(), todas));
        tabla.sort();
        lblCantidad.setText(String.valueOf(visibles.size()));
        lblTotal.setText(moneda(repository.calcularTotal(visibles)));
        actualizarSeleccion(tabla.getSelectionModel().getSelectedItem());
    }
    @FXML private void limpiarBusqueda() { txtBuscar.clear(); }
    private OrdenImpresion seleccion() {
        OrdenImpresion orden = tabla.getSelectionModel().getSelectedItem();
        if (orden == null) alerta(Alert.AlertType.WARNING, "Seleccione una orden de la tabla.");
        return orden;
    }
    @FXML private void registrar() { abrirFormulario(null); }
    @FXML private void editar() {
        OrdenImpresion orden = seleccion();
        if (orden != null) {
            try { orden.verificarEditable(); abrirFormulario(orden); }
            catch (IllegalStateException e) { alerta(Alert.AlertType.WARNING, e.getMessage()); }
        }
    }
    private void abrirFormulario(OrdenImpresion orden) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/orden-form.fxml"));
            Scene scene = new Scene(loader.load());
            OrdenFormController controller = loader.getController();
            controller.configurar(repository, orden);
            Stage stage = new Stage();
            stage.initOwner(tabla.getScene().getWindow());
            stage.initModality(Modality.WINDOW_MODAL);
            stage.setTitle(orden == null ? "EcoPrint | Nueva orden" : "EcoPrint | Editar orden");
            stage.setScene(scene);
            stage.setMinWidth(620);
            stage.setMinHeight(580);
            stage.showAndWait();
            if (controller.isGuardado()) cargar();
        } catch (IOException | PersistenciaException e) { alerta(Alert.AlertType.ERROR, e.getMessage()); }
    }
    @FXML private void eliminar() {
        OrdenImpresion orden = seleccion();
        if (orden == null) return;
        try {
            orden.verificarEditable();
            if (!confirmar("¿Eliminar la orden " + orden.getCodigo() + "? El cliente se conservará.")) return;
            repository.eliminar(orden);
            cargar();
        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException e) { alerta(Alert.AlertType.ERROR, e.getMessage()); }
    }
    @FXML private void avanzarEstado() {
        OrdenImpresion orden = seleccion();
        if (orden == null) return;
        try {
            String siguiente = OrdenImpresion.siguienteEstado(orden.getEstado());
            String mensaje = "¿Cambiar " + orden.getCodigo() + " a " + siguiente + "?";
            if ("FINALIZADA".equals(siguiente)) mensaje += " Una vez finalizada no se puede editar ni eliminar.";
            if (!confirmar(mensaje)) return;
            repository.avanzarEstado(orden);
            cargar();
        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException e) { alerta(Alert.AlertType.ERROR, e.getMessage()); }
    }
    private boolean confirmar(String mensaje) {
        Alert alert = crearAlerta(Alert.AlertType.CONFIRMATION, mensaje);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
    private Alert crearAlerta(Alert.AlertType tipo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.initOwner(tabla.getScene().getWindow());
        alert.setTitle("EcoPrint");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.getDialogPane().getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());
        return alert;
    }
    private void alerta(Alert.AlertType tipo, String mensaje) { crearAlerta(tipo, mensaje).showAndWait(); }
}
