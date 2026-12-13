package cl.duoc.controller;

import cl.duoc.App;
import cl.duoc.model.Criatura;
import cl.duoc.model.Montaña;
import cl.duoc.repository.CriaturaRepository;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;

/**
 * Controlador de la vista del hábitat Montaña.
 */
public class MontanaController {

    private static final String HABITAT = Montaña.NOMBRE;
    private static final int CAPACIDAD = Montaña.CAPACIDAD;

    @FXML
    private Label lblTitulo;
    @FXML
    private Label lblDescripcion;
    @FXML
    private Label lblMensaje;
    @FXML
    private Label lblTotal;

    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtEspecie;
    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private TextField txtPeso;
    @FXML
    private ComboBox<String> cmbAlimentacion;
    @FXML
    private CheckBox chkPeligro;

    @FXML
    private TableView<Criatura> tblCriaturas;
    @FXML
    private TableColumn<Criatura, String> colNombre;
    @FXML
    private TableColumn<Criatura, String> colEspecie;
    @FXML
    private TableColumn<Criatura, String> colTipo;
    @FXML
    private TableColumn<Criatura, Integer> colEdad;
    @FXML
    private TableColumn<Criatura, Double> colPeso;
    @FXML
    private TableColumn<Criatura, String> colAlimentacion;
    @FXML
    private TableColumn<Criatura, Boolean> colPeligro;

    @FXML
    private void initialize() {
        lblTitulo.setText("REGISTRO " + HABITAT.toUpperCase());
        lblDescripcion.setText(new Montaña().getDescripcion());

        cmbTipo.setItems(FXCollections.observableArrayList(Montaña.TIPOS_ACEPTADOS));
        cmbAlimentacion.setItems(FXCollections.observableArrayList(Criatura.ALIMENTACIONES));

        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEspecie.setCellValueFactory(new PropertyValueFactory<>("especie"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colEdad.setCellValueFactory(new PropertyValueFactory<>("edadMeses"));
        colPeso.setCellValueFactory(new PropertyValueFactory<>("pesoKg"));
        colAlimentacion.setCellValueFactory(new PropertyValueFactory<>("alimentacion"));
        colPeligro.setCellValueFactory(new PropertyValueFactory<>("enPeligroExtincion"));
        colPeligro.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean valor, boolean vacio) {
                super.updateItem(valor, vacio);
                setText(vacio || valor == null ? null : (valor ? "Sí" : "No"));
            }
        });

        tblCriaturas.setItems(CriaturaRepository.obtenerPorHabitat(HABITAT));
        actualizarTotal();
    }

    @FXML
    private void guardar() {
        String nombre = txtNombre.getText().trim();
        String especie = txtEspecie.getText().trim();
        String textoPeso = txtPeso.getText().trim();
        String tipo = cmbTipo.getValue();
        String alimentacion = cmbAlimentacion.getValue();

        // Validación 1: campos obligatorios
        if (nombre.isBlank() || especie.isBlank()
                || textoPeso.isBlank() || tipo == null || alimentacion == null) {
            lblMensaje.setText("Debe completar todos los campos");
            return;
        }

        // Validación 2: nombre mínimo
        if (nombre.length() < 3) {
            lblMensaje.setText("El nombre debe tener al menos 3 caracteres");
            return;
        }

        try {
            double peso = Double.parseDouble(textoPeso.replace(',', '.'));

            // Validación 3: valores numéricos válidos
            if (peso <= 0) {
                lblMensaje.setText("El peso debe ser mayor que cero");
                return;
            }

            // Validación 4: capacidad del hábitat
            if (CriaturaRepository.contarEn(HABITAT) >= CAPACIDAD) {
                lblMensaje.setText("El hábitat está lleno (" + CAPACIDAD + " criaturas)");
                return;
            }

            // Validación 5: registro duplicado en el mismo hábitat
            Criatura criatura = new Criatura(nombre, especie, tipo, HABITAT,
                    0, peso, alimentacion, chkPeligro.isSelected());
            if (!CriaturaRepository.agregarSiNoExiste(criatura)) {
                lblMensaje.setText("Ya existe una criatura con ese nombre en este hábitat");
                return;
            }

            lblMensaje.setText("Criatura registrada correctamente");
            limpiarFormulario();
            actualizarTotal();
        } catch (NumberFormatException e) {
            lblMensaje.setText("El peso debe ser un número");
        }
    }

    @FXML
    private void eliminar() {
        Criatura seleccionada = tblCriaturas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensaje.setText("Seleccione una criatura de la tabla");
            return;
        }
        CriaturaRepository.eliminar(seleccionada);
        lblMensaje.setText("Criatura eliminada correctamente");
        actualizarTotal();
    }

    @FXML
    private void volver() throws IOException {
        App.cambiarVista("main-view.fxml");
    }

    private void limpiarFormulario() {
        txtNombre.clear();
        txtEspecie.clear();
        txtPeso.clear();
        cmbTipo.getSelectionModel().clearSelection();
        cmbAlimentacion.getSelectionModel().clearSelection();
        chkPeligro.setSelected(false);
    }

    private void actualizarTotal() {
        lblTotal.setText("Total " + HABITAT + ": " + tblCriaturas.getItems().size()
                + " / " + CAPACIDAD);
    }
}
