package controlador;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;

import javafx.scene.layout.GridPane;

import javafx.scene.layout.VBox;

import javafx.util.Duration;
import modelo.Bloque;
import modelo.EstadoPartida;
import modelo.Nivel;
import modelo.Partida;
import modelo.ResultadoJugada;
import persistencia.PartidaException;
import persistencia.RepositorioPartida;
// Imports para los iconos de los bloques
import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ControladorJuego {
    private static final String NOMBRE_ARCHIVO = "partida.dat";
    private static final double PAUSA_SEGUNDOS = 1.0;
    private static final double TAMANO_BLOQUE = 100;
    private static final String BASE = "-fx-font-size: 26px; -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-width: 1.5;";
    private static final String ESTILO_OCULTO    = BASE + "-fx-background-color: #f3eef3; -fx-border-color: #d9cfd9; -fx-text-fill: #6b6270;";
    private static final String ESTILO_VOLTEADO  = BASE + "-fx-background-color: #fbe4ec; -fx-border-color: #a01d48; -fx-text-fill: #a01d48;";
    private static final String ESTILO_EMPAREJADO = BASE + "-fx-background-color: #e1f2ea; -fx-border-color: #7bbf9d; -fx-text-fill: #222222;";

    private static final String CARPETA_IMAGENES = "src/recursos/imagenes/";
    private static final String CARPETA_FONDOS = "src/recursos/fondos/";
    private static final double TAMANO_IMAGEN = 56;
    private final Map<String, Image> imagenes = new HashMap<>();
    private final Map<Nivel, Image> fondos = new HashMap<>();

    private Partida partida;
    private RepositorioPartida repositorio;
    private final List<Button> botones = new ArrayList<>();

    @FXML private VBox raiz;
    @FXML private ComboBox<Nivel> cmbNivel;
    @FXML private GridPane gridTablero;
    @FXML private Label lblNivel;
    @FXML private Label lblIntentos;
    @FXML private Label lblParejas;
    @FXML private Label lblMensaje;
    @FXML private Button btnNueva;
    @FXML private Button btnGuardar;
    @FXML private Button btnContinuar;

    @FXML
    public void initialize() {
        repositorio = new RepositorioPartida(Path.of(NOMBRE_ARCHIVO));
        cmbNivel.getItems().setAll(Nivel.values());
        // El fondo cambia apenas se elige un nivel
        cmbNivel.valueProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo != null) {
                cambiarFondo(nuevo);
            }
        });
        cmbNivel.setValue(Nivel.FACIL);
        iniciarPartidaNueva(Nivel.FACIL);
    }

    @FXML
    private void onNuevaPartida() {
        iniciarPartidaNueva(cmbNivel.getValue());
    }

    @FXML
    private void onGuardarPartida() {
        if (!partida.puedeGuardar()) {
            return;
        }
        try {
            repositorio.guardar(partida.generarEstado());
            lblMensaje.setText("Partida guardada correctamente.");
        } catch (PartidaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onContinuarPartida() {
        try {
            EstadoPartida estado = repositorio.cargar();
            partida = new Partida(estado);
            cmbNivel.setValue(partida.getNivel());
            cambiarFondo(partida.getNivel());
            construirTablero();
            actualizarVista();
            lblMensaje.setText("Partida recuperada. Selecciona un bloque.");
        } catch (PartidaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void onClickBloque(int posicion) {
        ResultadoJugada resultado = partida.voltearBloque(posicion);
        if (resultado == ResultadoJugada.IGNORADA) {
            return;
        }
        if (resultado == ResultadoJugada.NO_COINCIDE) {
            iniciarPausa();
        }
        actualizarVista();
        switch (resultado) {
            case PRIMER_BLOQUE -> lblMensaje.setText("Selecciona el segundo bloque.");
            case PAREJA_ENCONTRADA -> lblMensaje.setText("Pareja encontrada! Elige otro bloque.");
            case NO_COINCIDE -> lblMensaje.setText("No coinciden...");
            case PARTIDA_TERMINADA -> mostrarVictoria();
            default -> { }
        }
    }

    private void iniciarPartidaNueva(Nivel nivel) {
        partida = new Partida(nivel);
        cambiarFondo(nivel);
        construirTablero();
        actualizarVista();
        lblMensaje.setText("Selecciona un bloque.");
    }

     // Coloca como fondo del juego la imagen del nivel elegido
    private void cambiarFondo(Nivel nivel) {
        Image imagen = fondos.get(nivel);
        if (imagen == null) {
            URL url = ControladorJuego.class.getResource("/recursos/fondos/" + nivel.getFondo() + ".jpg");
            if (url == null) {
                File archivo = new File(CARPETA_FONDOS + nivel.getFondo() + ".jpg");
                if (archivo.exists()) {
                    try {
                        url = archivo.toURI().toURL();
                    } catch (Exception e) {
                        url = null;
                    }
                }
            }
            if (url == null) {
                System.err.println("Falta el fondo: " + nivel.getFondo());
                return;
            }
            imagen = new Image(url.toExternalForm());
            if (imagen.isError()) {
                return;
            }
            fondos.put(nivel, imagen);
        }
        // La imagen cubre toda la ventana manteniendo su proporcion
        BackgroundSize tamano = new BackgroundSize(1, 1, true, true, false, true);
        raiz.setBackground(new Background(new BackgroundImage(imagen,
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER, tamano)));
    }

    //crea un boton por cada bloque dentro del GridPane
    private void construirTablero() {
        gridTablero.getChildren().clear();
        botones.clear();
        int columnas = partida.getNivel().getColumnas();
        for (int i = 0; i < partida.getTablero().getTamano(); i++) {
            Button boton = new Button("?");
            boton.setPrefSize(TAMANO_BLOQUE, TAMANO_BLOQUE);
            final int posicion = i;
            boton.setOnAction(e -> onClickBloque(posicion));
            gridTablero.add(boton, i % columnas, i / columnas);
            botones.add(boton);
        }
    }

    // Dibuja en pantalla lo que dice la partida
    private void actualizarVista() {
        for (int i = 0; i < botones.size(); i++) {
            Bloque bloque = partida.getTablero().getBloque(i);
            Button boton = botones.get(i);
            switch (bloque.getEstado()) {
                case OCULTO -> {
                    boton.setGraphic(null);
                    boton.setText("?");
                    boton.setStyle(ESTILO_OCULTO);
                }
                case VOLTEADO -> {
                    mostrarSimbolo(boton, bloque.getSimbolo());
                    boton.setStyle(ESTILO_VOLTEADO);
                }
                case EMPAREJADO -> {
                    mostrarSimbolo(boton, bloque.getSimbolo());
                    boton.setStyle(ESTILO_EMPAREJADO);
                }
            }
        }
        lblNivel.setText("Nivel actual " + partida.getNivel().getEtiqueta());
        lblIntentos.setText("Intentos " + partida.getIntentos());
        lblParejas.setText("Parejas " + partida.getParejasEncontradas() + " de " + partida.getTotalParejas());
        btnGuardar.setDisable(!partida.puedeGuardar());
    }

    //Timeing de 1 segundo y luego oculta los bloques y la partida ignora clicks
    private void iniciarPausa() {
        Partida partidaEnPausa = partida;
        PauseTransition pausa = new PauseTransition(Duration.seconds(PAUSA_SEGUNDOS));
        pausa.setOnFinished(e -> {
            if (partidaEnPausa != partida) {
                return;
            }
            partida.ocultarNoCoincidentes();
            actualizarVista();
            lblMensaje.setText("Selecciona un bloque.");
        });
        pausa.play();
    }

    private void mostrarVictoria() {
        String texto = "Felicitaciones! Encontraste todas las parejas en " + partida.getIntentos() + " intentos.";
        lblMensaje.setText(texto);
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Logro!");
        alerta.setHeaderText(null);
        alerta.setContentText(texto);
        alerta.showAndWait();
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setText(mensaje);
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Aviso");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje + "\nPuedes iniciar una nueva partida.");
        alerta.showAndWait();
    }

    // Busca la imagen del simbolo; la carga una sola vez y la guarda para reutilizarla
    private Image obtenerImagen(String simbolo) {
        if (!imagenes.containsKey(simbolo)) {
            File archivo = new File(CARPETA_IMAGENES + simbolo + ".png");
            Image imagen = null;
            if (archivo.exists()) {
                imagen = new Image(archivo.toURI().toString(), 128, 128, true, true);
                if (imagen.isError()) {
                    imagen = null;
                }
            } else {
                System.err.println("Falta la imagen: " + archivo.getPath());
            }
            imagenes.put(simbolo, imagen);
        }
        return imagenes.get(simbolo);
    }

    //coloca la imagen en el boton y si no existe va a mostrar el nombre como texto
    private void mostrarSimbolo(Button boton, String simbolo) {
        Image imagen = obtenerImagen(simbolo);
        if (imagen == null) {
            boton.setGraphic(null);
            boton.setText(simbolo);
            return;
        }
        ImageView vista = new ImageView(imagen);
        vista.setFitWidth(TAMANO_IMAGEN);
        vista.setFitHeight(TAMANO_IMAGEN);
        vista.setPreserveRatio(true);
        boton.setText("");
        boton.setGraphic(vista);
    }
}