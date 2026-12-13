package cl.duoc.controller;

import cl.duoc.App;
import cl.duoc.dao.PersistenciaException;
import cl.duoc.model.Criatura;
import cl.duoc.model.Playa;
import cl.duoc.repository.CriaturaRepository;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.io.IOException;

public class PlayaController {

    private static final int ID_HABITAT = 3;

    private final CriaturaRepository repo = App.getRepositorio();

    private Criatura enEdicion;

    private final ObservableList<Criatura> criaturas = FXCollections.observableArrayList();
    private FilteredList<Criatura> filtradas;

    @FXML
    private Label lblTitulo, lblDescripcion, lblMensaje, lblTotal;
    @FXML
    private TextField txtNombre, txtEspecie, txtPeso, txtBuscar;
    @FXML
    private ComboBox<String> cmbTipo, cmbAdaptacion;
    @FXML
    private CheckBox chkPeligro;
    @FXML
    private TableView<Criatura> tblCriaturas;
    @FXML
    private TableColumn<Criatura, Integer> colId;
    @FXML
    private TableColumn<Criatura, String> colNombre, colEspecie, colTipo,
            colPeso, colAdaptacion, colPoder, colPeligro;

    @FXML
    private void initialize() {
        lblTitulo.setText("REGISTRO " + Playa.HABITAT);
        lblDescripcion.setText("Criaturas adaptadas a la playa");

        cmbTipo.setItems(FXCollections.observableArrayList(Criatura.TIPOS_ANIMAL));
        cmbAdaptacion.setItems(FXCollections.observableArrayList(Playa.RESPIRACIONES));

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colEspecie.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEspecie()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoAnimal()));
        colPeso.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("%.2f", c.getValue().getPeso())));
        colAdaptacion.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDescripcionAdaptacion()));
        colPoder.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("%.2f", c.getValue().calcularPoder())));
        colPeligro.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().isEnPeligroExtincion() ? "Sí" : "No"));

        tblCriaturas.setPlaceholder(new Label("No hay criaturas registradas."));

        filtradas = new FilteredList<>(criaturas, c -> true);
        tblCriaturas.setItems(filtradas);
        txtBuscar.textProperty().addListener((obs, antes, ahora) -> aplicarFiltro());

        limpiarFormulario();
        cargarTabla();
    }

    private void cargarTabla() {
        try {
            criaturas.setAll(repo.listarPorHabitat(ID_HABITAT));
            lblTotal.setText("Total " + Playa.HABITAT + ": " + criaturas.size());
            aplicarFiltro();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        filtradas.setPredicate(c -> texto.isEmpty()
                || c.getNombre().toLowerCase().contains(texto)
                || c.getEspecie().toLowerCase().contains(texto));
    }

    @FXML
    private void guardar() {
        boolean editando = enEdicion != null;
        try {
            String nombre = txtNombre.getText();
            String especie = txtEspecie.getText();
            String tipo = cmbTipo.getValue();
            String respiracion = cmbAdaptacion.getValue();

            if (tipo == null) {
                throw new IllegalArgumentException("Selecciona el tipo de animal.");
            }
            if (respiracion == null) {
                throw new IllegalArgumentException("Selecciona la respiración.");
            }

            double peso = leerPeso(txtPeso.getText());

            Playa playa = new Playa(nombre, especie, tipo, peso,
                    chkPeligro.isSelected(), respiracion);

            Integer idExcluir = enEdicion == null ? null : enEdicion.getId();
            if (existeNombre(nombre, idExcluir)) {
                throw new IllegalArgumentException(
                        "Ya existe una criatura con ese nombre en este hábitat.");
            }
            if (editando) {
                playa.setId(enEdicion.getId());
            }

            repo.guardar(playa);
            cargarTabla();
            limpiarFormulario();
            mostrarExito(editando ? "Criatura actualizada." : "Criatura registrada.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void editar() {
        Criatura seleccionada = tblCriaturas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una criatura de la tabla.");
            return;
        }
        if (!(seleccionada instanceof Playa playa)) {
            mostrarError("La criatura seleccionada no pertenece a la playa.");
            return;
        }

        enEdicion = playa;
        txtNombre.setText(playa.getNombre());
        txtEspecie.setText(playa.getEspecie());
        cmbTipo.setValue(playa.getTipoAnimal());
        txtPeso.setText(String.valueOf(playa.getPeso()));
        cmbAdaptacion.setValue(playa.getRespiracion());
        chkPeligro.setSelected(playa.isEnPeligroExtincion());

        mostrarInfo("Editando " + playa.getNombre());
    }

    @FXML
    private void eliminar() {
        Criatura seleccionada = tblCriaturas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una criatura de la tabla.");
            return;
        }
        try {
            repo.eliminar(seleccionada.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionada.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito("Criatura eliminada.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        limpiarFormulario();
        mostrarInfo("Formulario limpiado.");
    }

    @FXML
    private void volver() throws IOException {
        App.cambiarVista("main-view.fxml");
    }

    private void limpiarFormulario() {
        enEdicion = null;
        txtNombre.clear();
        txtEspecie.clear();
        txtPeso.clear();
        cmbTipo.setValue(null);
        cmbAdaptacion.setValue(null);
        chkPeligro.setSelected(false);
        tblCriaturas.getSelectionModel().clearSelection();
    }

    private boolean existeNombre(String nombre, Integer idExcluir) {
        String buscado = nombre.trim().toLowerCase();
        return criaturas.stream().anyMatch(c ->
                c.getNombre().toLowerCase().equals(buscado)
                        && (idExcluir == null || c.getId() != idExcluir));
    }

    private double leerPeso(String texto) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("El peso debe ser un número mayor que cero.");
        }
    }

    private void mostrarExito(String m) { mostrarMensaje(m, "#eef5ec", "#a9cfa1", "#1e4620"); }
    private void mostrarInfo(String m)  { mostrarMensaje(m, "#eef3f8", "#a8c1d9", "#1f3a56"); }
    private void mostrarError(String m) { mostrarMensaje(m, "#fbeeee", "#e0a3a3", "#8a1f1f"); }

    private void mostrarMensaje(String m, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(m);
    }
}