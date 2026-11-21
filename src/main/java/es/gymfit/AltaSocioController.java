package es.gymfit;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Controlador de la pantalla "Alta de socio".
 * Incluye validación con mensajes que explican qué ha pasado y cómo solucionarlo,
 * y confirmación antes de cualquier acción destructiva.
 */
public class AltaSocioController {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final List<String> PROVINCIAS = List.of(
            "A Coruña", "Álava", "Albacete", "Alicante", "Almería", "Asturias", "Ávila", "Badajoz",
            "Barcelona", "Bizkaia", "Burgos", "Cáceres", "Cádiz", "Cantabria", "Castellón", "Ceuta",
            "Ciudad Real", "Córdoba", "Cuenca", "Gipuzkoa", "Girona", "Granada", "Guadalajara", "Huelva",
            "Huesca", "Illes Balears", "Jaén", "La Rioja", "Las Palmas", "León", "Lleida", "Lugo",
            "Madrid", "Málaga", "Melilla", "Murcia", "Navarra", "Ourense", "Palencia", "Pontevedra",
            "Salamanca", "Santa Cruz de Tenerife", "Segovia", "Sevilla", "Soria", "Tarragona", "Teruel",
            "Toledo", "Valencia", "Valladolid", "Zamora", "Zaragoza");

    private static final List<String> CLASES = List.of(
            "Aquagym", "Bodypump", "Bodycombat", "Boxeo", "Calistenia", "Cardio box", "Ciclo indoor",
            "Core", "Crossfit", "Danza del vientre", "Entrenamiento funcional", "Estiramientos", "GAP",
            "HIIT", "Hipopresivos", "Jumping", "Kickboxing", "Mantenimiento senior", "Natación adultos",
            "Natación infantil", "Pilates", "Pilates máquina", "Running club", "Salsa", "Spinning",
            "Step", "Stretching", "Taichí", "TRX", "Yoga", "Yoga dinámico", "Zumba", "Zumba kids",
            "Defensa personal");

    // ---- Zona superior ----
    @FXML private ToolBar barraHerramientas;
    @FXML private CheckMenuItem chkVerHerramientas;
    @FXML private CheckMenuItem chkVerListado;

    // ---- Formulario ----
    @FXML private HBox cajaError;
    @FXML private Label lblErrorTitulo;
    @FXML private Label lblErrorDetalle;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido1;
    @FXML private TextField txtApellido2;
    @FXML private DatePicker dpFechaNacimiento;
    @FXML private ToggleGroup grupoSexo;
    @FXML private ComboBox<String> cbProvincia;
    @FXML private ToggleGroup grupoCuota;
    @FXML private TextField txtFiltroClases;
    @FXML private ListView<String> lvClases;
    @FXML private Label lblClasesElegidas;
    @FXML private TextField txtIban;

    // ---- Listado ----
    @FXML private VBox panelListado;
    @FXML private Label lblTituloTabla;
    @FXML private TextField txtBuscar;
    @FXML private TableView<Socio> tablaSocios;
    @FXML private TableColumn<Socio, String> colNombre;
    @FXML private TableColumn<Socio, String> colApellidos;
    @FXML private TableColumn<Socio, String> colCuota;
    @FXML private TableColumn<Socio, String> colAlta;

    @FXML private Label lblEstado;

    private final ObservableList<Socio> socios = FXCollections.observableArrayList();
    private final Map<String, BooleanProperty> claseElegida = new LinkedHashMap<>();

    @FXML
    private void initialize() {
        configurarFecha();
        cbProvincia.setItems(FXCollections.observableArrayList(PROVINCIAS));
        configurarClases();
        configurarTabla();
        cargarSociosDeEjemplo();

        // Al corregir un campo, se quita su marca de error
        for (Control c : List.of(txtNombre, txtApellido1, txtIban)) {
            ((TextField) c).textProperty().addListener((o, a, b) -> quitarMarca(c));
        }
        dpFechaNacimiento.getEditor().textProperty().addListener((o, a, b) -> quitarMarca(dpFechaNacimiento));
        cbProvincia.valueProperty().addListener((o, a, b) -> quitarMarca(cbProvincia));

        Platform.runLater(() -> txtNombre.requestFocus());
    }

    // ===================== Configuración =====================

    private void configurarFecha() {
        dpFechaNacimiento.setConverter(new StringConverter<>() {
            @Override public String toString(LocalDate d) { return d == null ? "" : FORMATO_FECHA.format(d); }
            @Override public LocalDate fromString(String s) {
                try { return (s == null || s.isBlank()) ? null : LocalDate.parse(s.trim(), FORMATO_FECHA); }
                catch (DateTimeParseException e) { return null; }
            }
        });
        // No se puede elegir una fecha futura
        dpFechaNacimiento.setDayCellFactory(p -> new DateCell() {
            @Override public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setDisable(empty || item.isAfter(LocalDate.now()));
            }
        });
    }

    private void configurarClases() {
        for (String clase : CLASES.stream().sorted().toList()) {
            BooleanProperty prop = new SimpleBooleanProperty(false);
            prop.addListener((o, a, b) -> actualizarResumenClases());
            claseElegida.put(clase, prop);
        }
        FilteredList<String> filtradas = new FilteredList<>(
                FXCollections.observableArrayList(claseElegida.keySet()), s -> true);
        txtFiltroClases.textProperty().addListener((o, a, texto) -> {
            String t = texto == null ? "" : texto.trim().toLowerCase();
            filtradas.setPredicate(c -> t.isEmpty() || c.toLowerCase().contains(t));
        });
        lvClases.setItems(filtradas);
        lvClases.setCellFactory(CheckBoxListCell.forListView(claseElegida::get));
    }

    private void configurarTabla() {
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colApellidos.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getApellidos()));
        colCuota.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCuota()));
        colAlta.setCellValueFactory(c -> new SimpleStringProperty(FORMATO_FECHA.format(c.getValue().getFechaAlta())));

        FilteredList<Socio> filtrados = new FilteredList<>(socios, s -> true);
        txtBuscar.textProperty().addListener((o, a, texto) -> {
            String t = texto == null ? "" : texto.trim().toLowerCase();
            filtrados.setPredicate(s -> t.isEmpty()
                    || (s.getNombre() + " " + s.getApellidos()).toLowerCase().contains(t));
        });
        tablaSocios.setItems(filtrados);
        socios.addListener((javafx.collections.ListChangeListener<Socio>) ch -> actualizarTituloTabla());
    }

    private void cargarSociosDeEjemplo() {
        LocalDate hoy = LocalDate.now();
        socios.addAll(
                new Socio("Ana", "Martín López", LocalDate.of(1990, 3, 2), "Sevilla", "Plus", List.of("Pilates"), "", hoy.minusDays(40)),
                new Socio("Luis", "Pérez Gil", LocalDate.of(1985, 7, 9), "Sevilla", "Básica", List.of(), "", hoy.minusDays(21)),
                new Socio("Marta", "Ruiz Sanz", LocalDate.of(2001, 1, 15), "Cádiz", "Joven", List.of("Zumba"), "", hoy.minusDays(9)),
                new Socio("José", "Díaz Mora", LocalDate.of(1958, 11, 30), "Huelva", "Senior", List.of("Aquagym"), "", hoy.minusDays(2)));
        actualizarTituloTabla();
    }

    // ===================== Acciones =====================

    @FXML
    private void onGuardar() {
        List<String> faltan = new ArrayList<>();
        List<Control> conError = new ArrayList<>();
        String detalleExtra = null;

        if (vacio(txtNombre)) { faltan.add("nombre"); conError.add(txtNombre); }
        if (vacio(txtApellido1)) { faltan.add("primer apellido"); conError.add(txtApellido1); }

        String textoFecha = dpFechaNacimiento.getEditor().getText();
        LocalDate fecha = dpFechaNacimiento.getConverter().fromString(textoFecha);
        if (textoFecha == null || textoFecha.isBlank()) {
            faltan.add("fecha de nacimiento"); conError.add(dpFechaNacimiento);
        } else if (fecha == null) {
            conError.add(dpFechaNacimiento);
            detalleExtra = "La fecha «" + textoFecha.trim() + "» no es válida. Escríbela como dd/mm/aaaa "
                    + "(por ejemplo, 14/05/2003) o elígela en el calendario.";
        } else if (fecha.isAfter(LocalDate.now())) {
            conError.add(dpFechaNacimiento);
            detalleExtra = "La fecha de nacimiento no puede ser posterior a hoy. Revisa el año.";
        }

        if (cbProvincia.getValue() == null) { faltan.add("provincia"); conError.add(cbProvincia); }
        if (grupoCuota.getSelectedToggle() == null) { faltan.add("tipo de cuota"); }

        String iban = txtIban.getText() == null ? "" : txtIban.getText().replace(" ", "").toUpperCase();
        if (!iban.isEmpty() && !iban.matches("ES\\d{22}")) {
            conError.add(txtIban);
            String msg = "El IBAN debe empezar por ES seguido de 22 números (puedes dejar espacios). "
                    + "Si no lo tienes ahora, deja el campo vacío y añádelo más tarde.";
            detalleExtra = detalleExtra == null ? msg : detalleExtra + " " + msg;
        }

        if (!faltan.isEmpty() || detalleExtra != null) {
            conError.forEach(this::marcar);
            StringBuilder sb = new StringBuilder();
            if (!faltan.isEmpty()) {
                sb.append("Falta").append(faltan.size() > 1 ? "n: " : ": ")
                  .append(String.join(", ", faltan)).append(". Rellena los campos marcados en rojo");
                sb.append(detalleExtra == null ? " y vuelve a pulsar «Guardar socio»." : ". ");
            }
            if (detalleExtra != null) sb.append(detalleExtra);
            mostrarError("No se ha podido guardar el socio", sb.toString());
            if (!conError.isEmpty()) conError.get(0).requestFocus();
            return;
        }

        String apellidos = (txtApellido1.getText().trim() + " " +
                (txtApellido2.getText() == null ? "" : txtApellido2.getText().trim())).trim();
        String cuota = (String) grupoCuota.getSelectedToggle().getUserData();
        List<String> clases = claseElegida.entrySet().stream()
                .filter(e -> e.getValue().get()).map(Map.Entry::getKey).toList();

        Socio nuevo = new Socio(txtNombre.getText().trim(), apellidos, fecha, cbProvincia.getValue(),
                cuota, clases, iban, LocalDate.now());
        socios.add(nuevo);
        tablaSocios.getSelectionModel().select(nuevo);
        tablaSocios.scrollTo(nuevo);

        limpiarFormulario();
        lblEstado.setText("✔ " + nuevo.getNombre() + " " + nuevo.getApellidos()
                + " se ha dado de alta correctamente (cuota " + cuota + ").");
    }

    @FXML
    private void onNuevo() {
        if (hayDatos() && !confirmar("¿Empezar un alta nueva?",
                "Se perderá lo que has escrito en el formulario actual.", "Empezar de nuevo")) {
            return;
        }
        limpiarFormulario();
        lblEstado.setText("Formulario listo para un socio nuevo.");
    }

    @FXML
    private void onCancelar() {
        if (hayDatos() && !confirmar("¿Descartar este alta?",
                "Lo que has escrito no se guardará.", "Descartar")) {
            return;
        }
        limpiarFormulario();
        lblEstado.setText("Alta cancelada. No se ha guardado nada.");
    }

    @FXML
    private void onVaciarFormulario() {
        if (!hayDatos()) { lblEstado.setText("El formulario ya está vacío."); return; }
        if (confirmar("¿Vaciar el formulario?",
                "Se borrará todo lo escrito en el formulario. Los socios ya guardados no se verán afectados.",
                "Vaciar formulario")) {
            limpiarFormulario();
            lblEstado.setText("Formulario vaciado.");
        }
    }

    @FXML
    private void onEliminarSocio() {
        Socio s = tablaSocios.getSelectionModel().getSelectedItem();
        if (s == null) {
            info("Ningún socio seleccionado",
                 "Selecciona primero un socio en la lista de la derecha y vuelve a pulsar «Dar de baja».");
            return;
        }
        if (confirmar("¿Dar de baja a " + s.getNombre() + " " + s.getApellidos() + "?",
                "Su ficha dejará de aparecer en el listado de socios activos.", "Dar de baja")) {
            socios.remove(s);
            lblEstado.setText(s.getNombre() + " " + s.getApellidos() + " se ha dado de baja.");
        }
    }

    @FXML private void onBuscar() { txtBuscar.requestFocus(); }

    @FXML
    private void onVerHerramientas() {
        barraHerramientas.setVisible(chkVerHerramientas.isSelected());
        barraHerramientas.setManaged(chkVerHerramientas.isSelected());
    }

    @FXML
    private void onVerListado() {
        panelListado.setVisible(chkVerListado.isSelected());
        panelListado.setManaged(chkVerListado.isSelected());
    }

    @FXML
    private void onAyuda() {
        info("Cómo dar de alta un socio",
             "1. Rellena los campos marcados con *.\n"
           + "2. Marca las clases a las que se apunta (puedes filtrar escribiendo).\n"
           + "3. Pulsa «Guardar socio» o Ctrl+S.\n\n"
           + "Para dar de baja a un socio, haz clic derecho sobre él en la lista.");
    }

    @FXML
    private void onAcercaDe() {
        info("Acerca de GymFit Manager", "GymFit Manager 3.0 — prototipo rediseñado de la pantalla de alta de socios.");
    }

    @FXML
    private void onNoDisponible() {
        lblEstado.setText("Esta opción no está disponible en el prototipo.");
    }

    @FXML
    private void onSalir() {
        if (hayDatos() && !confirmar("¿Salir sin guardar?", "Hay un alta a medias que se perderá.", "Salir")) {
            return;
        }
        Platform.exit();
    }

    // ===================== Utilidades =====================

    private void limpiarFormulario() {
        txtNombre.clear();
        txtApellido1.clear();
        txtApellido2.clear();
        dpFechaNacimiento.setValue(null);
        dpFechaNacimiento.getEditor().clear();
        grupoSexo.selectToggle(null);
        cbProvincia.setValue(null);
        grupoCuota.selectToggle(null);
        txtFiltroClases.clear();
        claseElegida.values().forEach(p -> p.set(false));
        txtIban.clear();
        ocultarError();
        txtNombre.requestFocus();
    }

    private boolean hayDatos() {
        return !vacio(txtNombre) || !vacio(txtApellido1) || !vacio(txtApellido2)
                || !dpFechaNacimiento.getEditor().getText().isBlank()
                || grupoSexo.getSelectedToggle() != null || cbProvincia.getValue() != null
                || grupoCuota.getSelectedToggle() != null || !vacio(txtIban)
                || claseElegida.values().stream().anyMatch(BooleanProperty::get);
    }

    private void actualizarResumenClases() {
        List<String> elegidas = claseElegida.entrySet().stream()
                .filter(e -> e.getValue().get()).map(Map.Entry::getKey).collect(Collectors.toList());
        lblClasesElegidas.setText(elegidas.isEmpty() ? "Ninguna clase elegida"
                : "Elegidas (" + elegidas.size() + "): " + String.join(", ", elegidas));
    }

    private void actualizarTituloTabla() {
        lblTituloTabla.setText("Socios registrados (" + socios.size() + ")");
    }

    private void mostrarError(String titulo, String detalle) {
        lblErrorTitulo.setText(titulo);
        lblErrorDetalle.setText(detalle);
        cajaError.setVisible(true);
        cajaError.setManaged(true);
        lblEstado.setText("Revisa los campos marcados en rojo.");
    }

    private void ocultarError() {
        cajaError.setVisible(false);
        cajaError.setManaged(false);
        for (Node n : List.of(txtNombre, txtApellido1, dpFechaNacimiento, cbProvincia, txtIban)) {
            n.getStyleClass().remove("campo-error");
        }
    }

    private void marcar(Control c) {
        if (!c.getStyleClass().contains("campo-error")) c.getStyleClass().add("campo-error");
    }

    private void quitarMarca(Control c) { c.getStyleClass().remove("campo-error"); }

    private static boolean vacio(TextField t) { return t.getText() == null || t.getText().isBlank(); }

    /** Confirmación con el botón seguro (Cancelar) como predeterminado. */
    private boolean confirmar(String titulo, String texto, String textoAccion) {
        ButtonType accion = new ButtonType(textoAccion, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, texto, cancelar, accion);
        a.setTitle("Confirmar");
        a.setHeaderText(titulo);
        a.initOwner(tablaSocios.getScene().getWindow());
        ((Button) a.getDialogPane().lookupButton(accion)).setDefaultButton(false);
        ((Button) a.getDialogPane().lookupButton(cancelar)).setDefaultButton(true);
        return a.showAndWait().orElse(cancelar) == accion;
    }

    private void info(String titulo, String texto) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, texto, ButtonType.OK);
        a.setTitle("GymFit Manager");
        a.setHeaderText(titulo);
        a.initOwner(tablaSocios.getScene().getWindow());
        a.showAndWait();
    }
}
