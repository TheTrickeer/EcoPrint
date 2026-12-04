package cl.duoc.ecoprint.controller;
import cl.duoc.ecoprint.App;
import cl.duoc.ecoprint.dao.PersistenciaException;
import cl.duoc.ecoprint.model.*;
import cl.duoc.ecoprint.repository.OrdenRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class OrdenFormController {
    @FXML private Label lblTitulo, lblEstado, lblError;
    @FXML private TextField txtCodigo, txtDescripcion, txtCopias, txtPaginas, txtClienteCodigo, txtClienteNombre, txtClienteCorreo;
    @FXML private ComboBox<String> cboTipo;
    @FXML private ComboBox<Cliente> cboCliente;
    @FXML private ComboBox<String> cboModalidad;
    @FXML private ComboBox<String> cboTamano;
    @FXML private ComboBox<String> cboAcabado;
    @FXML private CheckBox chkNuevoCliente;
    @FXML private GridPane camposDocumento, camposAfiche, camposCliente;
    private OrdenRepository repository;
    private OrdenImpresion anterior;
    private boolean guardado;

    @FXML private void initialize() {
        cboTipo.getItems().setAll("Documento", "Afiche");
        cboModalidad.getItems().setAll("BLANCO_Y_NEGRO", "COLOR");
        cboTamano.getItems().setAll("A3", "A2");
        cboAcabado.getItems().setAll("MATE", "BRILLANTE");
        cboTipo.valueProperty().addListener((obs, anterior, nuevo) -> cambiarTipo());
        chkNuevoCliente.selectedProperty().addListener((obs, anterior, nuevo) -> cambiarCliente());
        cboTipo.setValue("Documento");
        cambiarTipo();
        cambiarCliente();
    }
    public void configurar(OrdenRepository repository, OrdenImpresion orden) {
        this.repository = repository;
        this.anterior = orden;
        cboCliente.getItems().setAll(repository.obtenerClientes());
        if (orden == null) {
            lblTitulo.setText("Registrar orden");
            lblEstado.setText("PENDIENTE");
            if (cboCliente.getItems().isEmpty()) chkNuevoCliente.setSelected(true);
            return;
        }
        orden.verificarEditable();
        lblTitulo.setText("Editar orden");
        lblEstado.setText(orden.getEstado());
        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setEditable(false);
        txtCodigo.setDisable(true);
        txtDescripcion.setText(orden.getDescripcion());
        txtCopias.setText(String.valueOf(orden.getCantidadCopias()));
        cboTipo.setValue(orden.getTipo());
        for (Cliente cliente : cboCliente.getItems()) {
            if (cliente.getCodigo().equals(orden.getCliente().getCodigo())) { cboCliente.setValue(cliente); break; }
        }
        if (orden instanceof Documento) {
            Documento documento = (Documento) orden;
            txtPaginas.setText(String.valueOf(documento.getNumeroPaginas()));
            cboModalidad.setValue(documento.getModalidad());
        } else if (orden instanceof Afiche) {
            Afiche afiche = (Afiche) orden;
            cboTamano.setValue(afiche.getTamano());
            cboAcabado.setValue(afiche.getAcabado());
        }
    }
    private void cambiarTipo() {
        boolean documento = "Documento".equals(cboTipo.getValue());
        camposDocumento.setDisable(!documento);
        camposAfiche.setDisable(documento);
    }
    private void cambiarCliente() {
        boolean nuevo = chkNuevoCliente.isSelected();
        camposCliente.setDisable(!nuevo);
        cboCliente.setDisable(nuevo);
    }
    private int entero(TextField campo, String nombre) {
        try { return Integer.parseInt(campo.getText().strip()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException(nombre + " debe ser un número entero."); }
    }
    @FXML private void guardar() {
        lblError.setText("");
        try {
            boolean clienteNuevo = chkNuevoCliente.isSelected();
            Cliente cliente = clienteNuevo ? new Cliente(txtClienteCodigo.getText().strip(), txtClienteNombre.getText(), txtClienteCorreo.getText().strip()) : cboCliente.getValue();
            String codigo = txtCodigo.getText().strip();
            String descripcion = txtDescripcion.getText();
            int copias = entero(txtCopias, "La cantidad de copias");
            String estado = anterior == null ? "PENDIENTE" : anterior.getEstado();
            OrdenImpresion orden;
            if ("Documento".equals(cboTipo.getValue())) {
                orden = new Documento(codigo, descripcion, copias, cliente, entero(txtPaginas, "El número de páginas"), cboModalidad.getValue(), estado);
            } else if ("Afiche".equals(cboTipo.getValue())) {
                orden = new Afiche(codigo, descripcion, copias, cliente, cboTamano.getValue(), cboAcabado.getValue(), estado);
            } else throw new IllegalArgumentException("Seleccione el tipo de orden.");
            if (anterior == null) repository.registrar(orden, clienteNuevo);
            else repository.editar(anterior, orden, clienteNuevo);
            guardado = true;
            cerrar();
        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }
    @FXML private void cancelar() { cerrar(); }
    private void cerrar() { ((Stage) txtCodigo.getScene().getWindow()).close(); }
    public boolean isGuardado() { return guardado; }
}
