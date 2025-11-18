package src;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainUI extends Application {

    private Grafo grafo;
    private TextArea outputArea;
    private ComboBox<Nodo> comboOrigen;
    private ComboBox<Nodo> comboDestino;
    private ImageView mapImageView;
    private Canvas canvas;
    private Nodo seleccionOrigen = null;
    private Nodo seleccionDestino = null;
    private Label lblDistancia;
    private Label lblRuta;
    private TextArea matrizArea;
    private Button btnPrim;
    private Button btnKruskal;
    private Button btnFloydWarshall;
    private Button btnBellmanFord;

    @Override
    public void start(Stage primaryStage) {
        // --- Inicializamos componentes principales primero ---
        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setPrefHeight(620);
        outputArea.setStyle("-fx-font-family: 'Consolas', 'Monaco', monospace; -fx-font-size: 11px;");
        appendOutput("🚀 Inicializando sistema...");

        grafo = new Grafo();
        appendOutput("📊 Construyendo grafo (consultando Google Maps para distancias)...");
        grafo.construirGrafo();

        // --- ImageView para el mapa estático ---
        mapImageView = new ImageView();
        mapImageView.setFitWidth(900);
        mapImageView.setFitHeight(500);
        mapImageView.setPreserveRatio(true);
        
        // Cargar mapa inicial con todos los restaurantes
        cargarMapaConTodosLosRestaurantes();

        // --- Labels para mostrar información ---
        lblDistancia = new Label("Selecciona origen y destino para ver la distancia");
        lblDistancia.setFont(Font.font("System", FontWeight.BOLD, 14));
        lblDistancia.setTextFill(Color.web("#2C3E50"));
        lblDistancia.setStyle("-fx-background-color: #ECF0F1; -fx-padding: 10px; -fx-background-radius: 5px;");
        lblDistancia.setMaxWidth(Double.MAX_VALUE);
        lblDistancia.setAlignment(Pos.CENTER);
        
        lblRuta = new Label("");
        lblRuta.setFont(Font.font("System", FontWeight.NORMAL, 12));
        lblRuta.setTextFill(Color.web("#34495E"));
        lblRuta.setStyle("-fx-background-color: #E8F6F3; -fx-padding: 8px; -fx-background-radius: 5px;");
        lblRuta.setWrapText(true);
        lblRuta.setMaxWidth(Double.MAX_VALUE);

        // --- Controles de selección ---
        Label lblOrigen = new Label("🟢 Origen:");
        lblOrigen.setFont(Font.font("System", FontWeight.BOLD, 12));
        
        Label lblDestino = new Label("🔴 Destino:");
        lblDestino.setFont(Font.font("System", FontWeight.BOLD, 12));
        
        comboOrigen = new ComboBox<>();
        comboDestino = new ComboBox<>();
        List<Nodo> nodos = grafo.getNodos();
        comboOrigen.getItems().addAll(nodos);
        comboDestino.getItems().addAll(nodos);
        comboOrigen.setPromptText("Selecciona origen");
        comboDestino.setPromptText("Selecciona destino");
        comboOrigen.setPrefWidth(250);
        comboDestino.setPrefWidth(250);
        
        // Listener para calcular automáticamente cuando se seleccionan ambos
        comboOrigen.setOnAction(e -> calcularDistanciaAutomatica());
        comboDestino.setOnAction(e -> calcularDistanciaAutomatica());

        Button btnMostrarRuta = new Button("📍 Mostrar Ruta en Mapa");
        btnMostrarRuta.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px;");
        btnMostrarRuta.setOnMouseEntered(e -> btnMostrarRuta.setStyle("-fx-background-color: #2980B9; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px; -fx-cursor: hand;"));
        btnMostrarRuta.setOnMouseExited(e -> btnMostrarRuta.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px;"));
        btnMostrarRuta.setOnAction(e -> mostrarRutaEnMapa());

        Button btnCalcularDijkstra = new Button("🔍 Ver Detalles Dijkstra");
        btnCalcularDijkstra.setStyle("-fx-background-color: #9B59B6; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px;");
        btnCalcularDijkstra.setOnMouseEntered(e -> btnCalcularDijkstra.setStyle("-fx-background-color: #8E44AD; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px; -fx-cursor: hand;"));
        btnCalcularDijkstra.setOnMouseExited(e -> btnCalcularDijkstra.setStyle("-fx-background-color: #9B59B6; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px;"));
        btnCalcularDijkstra.setOnAction(e -> calcularDijkstraDesdeCombo());
        
        btnPrim = new Button("🌳 Árbol Prim");
        btnPrim.setStyle("-fx-background-color: #16A085; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px;");
        btnPrim.setOnMouseEntered(e -> btnPrim.setStyle("-fx-background-color: #138D75; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px; -fx-cursor: hand;"));
        btnPrim.setOnMouseExited(e -> btnPrim.setStyle("-fx-background-color: #16A085; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px;"));
        btnPrim.setOnAction(e -> calcularPrim());
        
        btnKruskal = new Button("🌲 Árbol Kruskal");
        btnKruskal.setStyle("-fx-background-color: #D68910; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px;");
        btnKruskal.setOnMouseEntered(e -> btnKruskal.setStyle("-fx-background-color: #B9770E; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px; -fx-cursor: hand;"));
        btnKruskal.setOnMouseExited(e -> btnKruskal.setStyle("-fx-background-color: #D68910; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px;"));
        btnKruskal.setOnAction(e -> calcularKruskal());
        
        btnFloydWarshall = new Button("🔄 Floyd-Warshall");
        btnFloydWarshall.setStyle("-fx-background-color: #C0392B; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px;");
        btnFloydWarshall.setOnMouseEntered(e -> btnFloydWarshall.setStyle("-fx-background-color: #A93226; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px; -fx-cursor: hand;"));
        btnFloydWarshall.setOnMouseExited(e -> btnFloydWarshall.setStyle("-fx-background-color: #C0392B; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px;"));
        btnFloydWarshall.setOnAction(e -> calcularFloydWarshall());
        
        btnBellmanFord = new Button("⚡ Bellman-Ford");
        btnBellmanFord.setStyle("-fx-background-color: #7D3C98; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px;");
        btnBellmanFord.setOnMouseEntered(e -> btnBellmanFord.setStyle("-fx-background-color: #6C3483; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px; -fx-cursor: hand;"));
        btnBellmanFord.setOnMouseExited(e -> btnBellmanFord.setStyle("-fx-background-color: #7D3C98; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px;"));
        btnBellmanFord.setOnAction(e -> calcularBellmanFord());
        
        Button btnMostrarTodos = new Button("🗺️ Todos los Restaurantes");
        btnMostrarTodos.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px;");
        btnMostrarTodos.setOnMouseEntered(e -> btnMostrarTodos.setStyle("-fx-background-color: #229954; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px; -fx-cursor: hand;"));
        btnMostrarTodos.setOnMouseExited(e -> btnMostrarTodos.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8px 15px; -fx-background-radius: 5px;"));
        btnMostrarTodos.setOnAction(e -> cargarMapaConTodosLosRestaurantes());

        // Layout de controles mejorado
        HBox origenBox = new HBox(10, lblOrigen, comboOrigen);
        origenBox.setAlignment(Pos.CENTER_LEFT);
        
        HBox destinoBox = new HBox(10, lblDestino, comboDestino);
        destinoBox.setAlignment(Pos.CENTER_LEFT);
        
        HBox botonesBox = new HBox(10, btnMostrarRuta, btnCalcularDijkstra, btnMostrarTodos);
        botonesBox.setAlignment(Pos.CENTER);
        
        HBox botonesAlgoritmosBox = new HBox(10, btnPrim, btnKruskal, btnFloydWarshall, btnBellmanFord);
        botonesAlgoritmosBox.setAlignment(Pos.CENTER);
        
        Label lblAlgoritmos = new Label("🧮 Algoritmos de Grafos:");
        lblAlgoritmos.setFont(Font.font("System", FontWeight.BOLD, 12));
        lblAlgoritmos.setTextFill(Color.web("#2C3E50"));
        
        VBox controlsBox = new VBox(10, origenBox, destinoBox, botonesBox, lblAlgoritmos, botonesAlgoritmosBox);
        controlsBox.setPadding(new Insets(15));
        controlsBox.setStyle("-fx-background-color: #F8F9FA; -fx-border-color: #DEE2E6; -fx-border-width: 1px; -fx-background-radius: 5px; -fx-border-radius: 5px;");

        // --- Pestaña Mapa ---
        ScrollPane mapScroll = new ScrollPane(mapImageView);
        mapScroll.setFitToWidth(true);
        mapScroll.setPrefHeight(580);
        mapScroll.setStyle("-fx-background-color: white; -fx-border-color: #DEE2E6; -fx-border-width: 1px;");
        
        Label lblLog = new Label("📋 Registro de Operaciones:");
        lblLog.setFont(Font.font("System", FontWeight.BOLD, 12));
        lblLog.setTextFill(Color.web("#2C3E50"));
        
        VBox infoBox = new VBox(8, lblDistancia, lblRuta);
        infoBox.setPadding(new Insets(10, 0, 10, 0));
        
        // Área de log a la derecha
        VBox logBox = new VBox(5, lblLog, outputArea);
        logBox.setPrefWidth(320);
        logBox.setMaxWidth(320);
        logBox.setMinWidth(320);
        
        // Layout con mapa a la izquierda y log a la derecha
        VBox leftBox = new VBox(10, infoBox, mapScroll);
        HBox mapaConLog = new HBox(10, leftBox, logBox);
        HBox.setHgrow(leftBox, Priority.ALWAYS);
        
        VBox mapaBox = new VBox(10, controlsBox, mapaConLog);
        mapaBox.setPadding(new Insets(15));
        mapaBox.setStyle("-fx-background-color: white;");

        // --- Pestaña Grafo (Canvas) ---
        canvas = new Canvas(850, 450);
        drawGrafo();

        // Selección de nodos en canvas
        canvas.setOnMouseClicked(evt -> {
            double x = evt.getX();
            double y = evt.getY();
            Nodo cercano = encontrarNodoCercano(x, y);
            if (cercano != null) {
                if (evt.getButton() == MouseButton.PRIMARY) {
                    seleccionOrigen = cercano;
                    comboOrigen.setValue(cercano);
                    appendOutput("🟢 Origen seleccionado: " + cercano.getNombre());
                } else if (evt.getButton() == MouseButton.SECONDARY) {
                    seleccionDestino = cercano;
                    comboDestino.setValue(cercano);
                    appendOutput("🔴 Destino seleccionado: " + cercano.getNombre());
                }
                drawGrafo();
                calcularDistanciaAutomatica();
            }
        });

        Label lblInstrucciones = new Label("🖱️ Clic izquierdo = Origen  |  Clic derecho = Destino");
        lblInstrucciones.setFont(Font.font("System", FontWeight.BOLD, 13));
        lblInstrucciones.setTextFill(Color.web("#2C3E50"));
        lblInstrucciones.setStyle("-fx-background-color: #FEF9E7; -fx-padding: 10px; -fx-background-radius: 5px;");
        lblInstrucciones.setMaxWidth(Double.MAX_VALUE);
        lblInstrucciones.setAlignment(Pos.CENTER);
        
        // Labels para info en pestaña grafo
        Label lblDistanciaGrafo = new Label("Selecciona origen y destino para ver la distancia");
        lblDistanciaGrafo.setFont(Font.font("System", FontWeight.BOLD, 14));
        lblDistanciaGrafo.setTextFill(Color.web("#2C3E50"));
        lblDistanciaGrafo.setStyle("-fx-background-color: #ECF0F1; -fx-padding: 10px; -fx-background-radius: 5px;");
        lblDistanciaGrafo.setMaxWidth(Double.MAX_VALUE);
        lblDistanciaGrafo.setAlignment(Pos.CENTER);
        
        Label lblRutaGrafo = new Label("");
        lblRutaGrafo.setFont(Font.font("System", FontWeight.NORMAL, 12));
        lblRutaGrafo.setTextFill(Color.web("#34495E"));
        lblRutaGrafo.setStyle("-fx-background-color: #E8F6F3; -fx-padding: 8px; -fx-background-radius: 5px;");
        lblRutaGrafo.setWrapText(true);
        lblRutaGrafo.setMaxWidth(Double.MAX_VALUE);
        
        // Hacer que los labels del grafo se actualicen con los principales
        lblDistancia.textProperty().addListener((obs, oldVal, newVal) -> lblDistanciaGrafo.setText(newVal));
        lblDistancia.styleProperty().addListener((obs, oldVal, newVal) -> lblDistanciaGrafo.setStyle(newVal));
        lblRuta.textProperty().addListener((obs, oldVal, newVal) -> lblRutaGrafo.setText(newVal));
        
        VBox infoGrafoBox = new VBox(8, lblDistanciaGrafo, lblRutaGrafo);

        VBox grafoBox = new VBox(10, lblInstrucciones, infoGrafoBox, canvas);
        grafoBox.setPadding(new Insets(15));
        grafoBox.setStyle("-fx-background-color: white;");
        grafoBox.setAlignment(Pos.TOP_CENTER);

        // --- Tabs ---
        TabPane tabs = new TabPane();
        Tab tabMapa = new Tab("🗺️  Mapa Interactivo", mapaBox);
        Tab tabGrafo = new Tab("🔵  Visualización del Grafo", grafoBox);
        Tab tabMatriz = new Tab("📊  Matriz de Adyacencias", crearPestanaMatriz());
        tabMapa.setClosable(false);
        tabGrafo.setClosable(false);
        tabMatriz.setClosable(false);
        tabs.getTabs().addAll(tabMapa, tabGrafo, tabMatriz);
        tabs.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");

        Scene scene = new Scene(tabs, 1220, 850);
        primaryStage.setTitle("🍴 Sistema de Rutas - Crepes & Waffles");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // ---------- Crear pestaña de matriz de adyacencias ----------
    private VBox crearPestanaMatriz() {
        Label lblTitulo = new Label("📊 Matriz de Adyacencias del Grafo");
        lblTitulo.setFont(Font.font("System", FontWeight.BOLD, 16));
        lblTitulo.setTextFill(Color.web("#2C3E50"));
        lblTitulo.setStyle("-fx-background-color: #D6EAF8; -fx-padding: 12px; -fx-background-radius: 5px;");
        lblTitulo.setMaxWidth(Double.MAX_VALUE);
        lblTitulo.setAlignment(Pos.CENTER);
        
        matrizArea = new TextArea();
        matrizArea.setEditable(false);
        matrizArea.setStyle("-fx-font-family: 'Courier New', monospace; -fx-font-size: 11px;");
        matrizArea.setPrefHeight(600);
        
        Button btnActualizar = new Button("🔄 Actualizar Matriz");
        btnActualizar.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10px 20px; -fx-background-radius: 5px;");
        btnActualizar.setOnAction(e -> mostrarMatrizAdyacencias());
        
        Label lblInfo = new Label("ℹ️ La matriz muestra las distancias en kilómetros entre cada par de restaurantes. ∞ indica que no hay conexión directa.");
        lblInfo.setWrapText(true);
        lblInfo.setStyle("-fx-padding: 10px; -fx-background-color: #FEF9E7; -fx-background-radius: 5px;");
        
        VBox matrizBox = new VBox(15, lblTitulo, lblInfo, btnActualizar, matrizArea);
        matrizBox.setPadding(new Insets(15));
        matrizBox.setStyle("-fx-background-color: white;");
        
        // Cargar matriz inicial
        mostrarMatrizAdyacencias();
        
        return matrizBox;
    }
    
    // ---------- Mostrar matriz de adyacencias ----------
    private void mostrarMatrizAdyacencias() {
        StringBuilder sb = new StringBuilder();
        List<Nodo> nodos = grafo.getNodos();
        double[][] matriz = grafo.getMatrizAdyacencia();
        int n = nodos.size();
        
        sb.append("MATRIZ DE ADYACENCIAS - Distancias entre Restaurantes Crepes & Waffles\n");
        sb.append("=".repeat(100)).append("\n\n");
        
        // Encabezado
        sb.append(String.format("%-5s", ""));
        for (int i = 0; i < n; i++) {
            sb.append(String.format("%-8s", "N" + i));
        }
        sb.append("\n");
        sb.append("-".repeat(100)).append("\n");
        
        // Filas de la matriz
        for (int i = 0; i < n; i++) {
            sb.append(String.format("%-5s", "N" + i));
            for (int j = 0; j < n; j++) {
                if (Double.isInfinite(matriz[i][j])) {
                    sb.append(String.format("%-8s", "∞"));
                } else if (matriz[i][j] == 0) {
                    sb.append(String.format("%-8s", "0"));
                } else {
                    sb.append(String.format("%-8.2f", matriz[i][j]));
                }
            }
            sb.append("  ").append(nodos.get(i).getNombre()).append("\n");
        }
        
        sb.append("\n").append("=".repeat(100)).append("\n");
        sb.append("\nLEYENDA DE NODOS:\n");
        sb.append("-".repeat(100)).append("\n");
        for (int i = 0; i < n; i++) {
            sb.append(String.format("N%-2d = %s\n", i, nodos.get(i).getNombre()));
        }
        
        // Estadísticas
        int numAristas = 0;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (!Double.isInfinite(matriz[i][j])) {
                    numAristas++;
                }
            }
        }
        
        sb.append("\n").append("=".repeat(100)).append("\n");
        sb.append(String.format("ESTADÍSTICAS DEL GRAFO:\n"));
        sb.append(String.format("• Número de nodos (restaurantes): %d\n", n));
        sb.append(String.format("• Número de aristas (conexiones): %d\n", numAristas));
        sb.append(String.format("• Grafo: %s\n", (numAristas > 0 ? "Conexo" : "No conexo")));
        
        matrizArea.setText(sb.toString());
        appendOutput("✅ Matriz de adyacencias actualizada - " + n + " nodos, " + numAristas + " aristas");
    }

    // ---------- Calcular distancia automáticamente ----------
    private void calcularDistanciaAutomatica() {
        Nodo origen = comboOrigen.getValue();
        Nodo destino = comboDestino.getValue();
        
        if (origen == null || destino == null) {
            lblDistancia.setText("Selecciona origen y destino para ver la distancia");
            lblDistancia.setStyle("-fx-background-color: #ECF0F1; -fx-padding: 10px; -fx-background-radius: 5px;");
            lblRuta.setText("");
            return;
        }
        
        if (origen.getId() == destino.getId()) {
            lblDistancia.setText("⚠️ El origen y destino son el mismo punto");
            lblDistancia.setStyle("-fx-background-color: #FFF3CD; -fx-padding: 10px; -fx-background-radius: 5px;");
            lblRuta.setText("");
            return;
        }
        
        // Calcular la ruta con Dijkstra
        List<Nodo> camino = calcularCaminoDijkstra(origen.getId(), destino.getId());
        
        if (camino == null || camino.isEmpty()) {
            lblDistancia.setText("❌ No existe una ruta disponible entre estos puntos");
            lblDistancia.setStyle("-fx-background-color: #F8D7DA; -fx-padding: 10px; -fx-background-radius: 5px;");
            lblRuta.setText("");
            return;
        }
        
        // Calcular distancia total
        double distanciaTotal = 0;
        for (int i = 0; i < camino.size() - 1; i++) {
            int idOrigen = camino.get(i).getId();
            int idDestino = camino.get(i + 1).getId();
            distanciaTotal += grafo.getMatrizAdyacencia()[idOrigen][idDestino];
        }
        
        // Mostrar información
        lblDistancia.setText(String.format("📏 Distancia total: %.2f km", distanciaTotal));
        lblDistancia.setStyle("-fx-background-color: #D4EDDA; -fx-padding: 10px; -fx-background-radius: 5px;");
        
        String rutaStr = "🛣️ Ruta: " + caminoToString(camino);
        lblRuta.setText(rutaStr);
        
        appendOutput(String.format("✅ Ruta calculada: %.2f km - %s", distanciaTotal, caminoToString(camino)));
    }

    // ---------- Cargar mapa con todos los restaurantes ----------
    private void cargarMapaConTodosLosRestaurantes() {
        new Thread(() -> {
            try {
                appendOutput("🔄 Cargando mapa con todos los restaurantes...");
                
                List<Nodo> nodos = grafo.getNodos();
                StringBuilder markers = new StringBuilder();
                
                // Agregar marcador rojo para cada restaurante
                for (Nodo nodo : nodos) {
                    markers.append("&markers=color:red%7Clabel:")
                           .append(nodo.getId())
                           .append("%7C")
                           .append(nodo.getLat())
                           .append(",")
                           .append(nodo.getLng());
                }
                
                String urlString = "https://maps.googleapis.com/maps/api/staticmap?" +
                    "center=4.6533,-74.0836" +
                    "&zoom=12" +
                    "&size=900x500" +
                    "&maptype=roadmap" +
                    markers.toString() +
                    "&key=" + Config.GOOGLE_MAPS_API_KEY;
                
                Image image = cargarImagenDesdeURL(urlString);
                
                javafx.application.Platform.runLater(() -> {
                    mapImageView.setImage(image);
                    appendOutput("✅ Mapa cargado con " + nodos.size() + " restaurantes");
                    lblDistancia.setText("🗺️ Mostrando todos los restaurantes de Crepes & Waffles");
                    lblDistancia.setStyle("-fx-background-color: #D1ECF1; -fx-padding: 10px; -fx-background-radius: 5px;");
                    lblRuta.setText("");
                });
                
            } catch (Exception ex) {
                javafx.application.Platform.runLater(() -> 
                    appendOutput("❌ Error cargando mapa: " + ex.getMessage())
                );
                ex.printStackTrace();
            }
        }).start();
    }

    // ---------- Mostrar ruta en mapa ----------
    private void mostrarRutaEnMapa() {
        Nodo origen = comboOrigen.getValue();
        Nodo destino = comboDestino.getValue();
        
        if (origen == null || destino == null) {
            appendOutput("❌ Selecciona origen y destino.");
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Atención");
            alert.setHeaderText("Faltan datos");
            alert.setContentText("Por favor selecciona tanto el origen como el destino.");
            alert.showAndWait();
            return;
        }
        
        new Thread(() -> {
            try {
                appendOutput("🔄 Generando mapa de ruta: " + origen.getNombre() + " → " + destino.getNombre());
                
                // Calcular la ruta con Dijkstra para obtener el camino
                List<Nodo> camino = calcularCaminoDijkstra(origen.getId(), destino.getId());
                
                if (camino == null || camino.isEmpty()) {
                    javafx.application.Platform.runLater(() -> {
                        appendOutput("❌ No hay ruta disponible");
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("Error");
                        alert.setHeaderText("Ruta no encontrada");
                        alert.setContentText("No existe una ruta entre estos dos puntos.");
                        alert.showAndWait();
                    });
                    return;
                }
                
                // Obtener el polyline encodeado de Google Directions API
                String encodedPath = obtenerRutaGoogleDirections(camino);
                
                if (encodedPath == null) {
                    javafx.application.Platform.runLater(() -> 
                        appendOutput("❌ No se pudo obtener la ruta de Google")
                    );
                    return;
                }
                
                // Calcular centro
                double centerLat = (origen.getLat() + destino.getLat()) / 2;
                double centerLng = (origen.getLng() + destino.getLng()) / 2;
                
                // Construir URL con el path encodeado (ruta real de Google)
                StringBuilder urlBuilder = new StringBuilder();
                urlBuilder.append("https://maps.googleapis.com/maps/api/staticmap?");
                urlBuilder.append("center=").append(centerLat).append(",").append(centerLng);
                urlBuilder.append("&zoom=13");
                urlBuilder.append("&size=900x500");
                urlBuilder.append("&maptype=roadmap");
                urlBuilder.append("&path=color:0xFF6B35FF%7Cweight:5%7Cenc:");
                urlBuilder.append(encodedPath);
                urlBuilder.append("&markers=color:green%7Clabel:O%7C");
                urlBuilder.append(origen.getLat()).append(",").append(origen.getLng());
                urlBuilder.append("&markers=color:red%7Clabel:D%7C");
                urlBuilder.append(destino.getLat()).append(",").append(destino.getLng());
                urlBuilder.append("&key=").append(Config.GOOGLE_MAPS_API_KEY);
                
                String urlString = urlBuilder.toString();
                
                Image image = cargarImagenDesdeURL(urlString);
                
                String caminoStr = caminoToString(camino);
                
                javafx.application.Platform.runLater(() -> {
                    mapImageView.setImage(image);
                    appendOutput("✅ Ruta mostrada en el mapa (siguiendo calles reales)");
                    appendOutput("   Camino: " + caminoStr);
                });
                
            } catch (Exception ex) {
                String errorMsg = ex.getMessage();
                javafx.application.Platform.runLater(() -> 
                    appendOutput("❌ Error mostrando ruta: " + errorMsg)
                );
                ex.printStackTrace();
            }
        }).start();
    }

    // ---------- Obtener ruta real de Google Directions API ----------
    private String obtenerRutaGoogleDirections(List<Nodo> camino) {
        try {
            if (camino.size() < 2) return null;
            
            // Para rutas con múltiples paradas, concatenamos los polylines
            StringBuilder polylineTotal = new StringBuilder();
            
            for (int i = 0; i < camino.size() - 1; i++) {
                Nodo origen = camino.get(i);
                Nodo destino = camino.get(i + 1);
                
                // Construir URL de Directions API
                StringBuilder urlBuilder = new StringBuilder();
                urlBuilder.append("https://maps.googleapis.com/maps/api/directions/json?");
                urlBuilder.append("origin=").append(origen.getLat()).append(",").append(origen.getLng());
                urlBuilder.append("&destination=").append(destino.getLat()).append(",").append(destino.getLng());
                urlBuilder.append("&mode=driving");
                urlBuilder.append("&key=").append(Config.GOOGLE_MAPS_API_KEY);
                
                URL url = new URL(urlBuilder.toString());
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                
                if (conn.getResponseCode() == 200) {
                    InputStream is = conn.getInputStream();
                    String jsonResponse = new String(is.readAllBytes());
                    is.close();
                    
                    // Parse JSON para obtener el polyline
                    org.json.JSONObject json = new org.json.JSONObject(jsonResponse);
                    
                    if (json.has("routes") && json.getJSONArray("routes").length() > 0) {
                        org.json.JSONObject route = json.getJSONArray("routes").getJSONObject(0);
                        org.json.JSONObject polylineObj = route.getJSONObject("overview_polyline");
                        String encodedPolyline = polylineObj.getString("points");
                        
                        // Para múltiples segmentos, usamos solo el primer polyline completo
                        // (Static Maps API no soporta múltiples paths encodeados)
                        if (i == 0) {
                            polylineTotal.append(encodedPolyline);
                        }
                    }
                }
                
                conn.disconnect();
            }
            
            return polylineTotal.toString();
            
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ---------- Calcular camino con Dijkstra ----------
    private List<Nodo> calcularCaminoDijkstra(int origenId, int destinoId) {
        int numNodos = grafo.getNumNodos();
        double[] distancias = new double[numNodos];
        int[] predecesores = new int[numNodos];
        boolean[] visitados = new boolean[numNodos];
        
        Arrays.fill(distancias, Double.POSITIVE_INFINITY);
        Arrays.fill(predecesores, -1);
        distancias[origenId] = 0;
        
        for (int i = 0; i < numNodos; i++) {
            int nodoActual = -1;
            double menorDistancia = Double.POSITIVE_INFINITY;
            
            for (int j = 0; j < numNodos; j++) {
                if (!visitados[j] && distancias[j] < menorDistancia) {
                    menorDistancia = distancias[j];
                    nodoActual = j;
                }
            }
            
            if (nodoActual == -1) break;
            visitados[nodoActual] = true;
            
            for (int vecino = 0; vecino < numNodos; vecino++) {
                if (!visitados[vecino] && grafo.getMatrizAdyacencia()[nodoActual][vecino] != Double.POSITIVE_INFINITY) {
                    double nuevaDistancia = distancias[nodoActual] + grafo.getMatrizAdyacencia()[nodoActual][vecino];
                    if (nuevaDistancia < distancias[vecino]) {
                        distancias[vecino] = nuevaDistancia;
                        predecesores[vecino] = nodoActual;
                    }
                }
            }
        }
        
        // Reconstruir el camino
        if (distancias[destinoId] == Double.POSITIVE_INFINITY) {
            return null;
        }
        
        List<Integer> caminoIds = new ArrayList<>();
        int actual = destinoId;
        while (actual != -1) {
            caminoIds.add(0, actual);
            actual = predecesores[actual];
        }
        
        List<Nodo> camino = new ArrayList<>();
        for (int id : caminoIds) {
            camino.add(grafo.getNodos().get(id));
        }
        
        return camino;
    }

    // ---------- Cargar imagen desde URL ----------
    private Image cargarImagenDesdeURL(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);
        
        int responseCode = connection.getResponseCode();
        if (responseCode == 200) {
            InputStream inputStream = connection.getInputStream();
            byte[] imageBytes = inputStream.readAllBytes();
            inputStream.close();
            return new Image(new ByteArrayInputStream(imageBytes));
        } else {
            throw new Exception("HTTP error: " + responseCode);
        }
    }

    // ---------- Utilidades ----------
    private String caminoToString(List<Nodo> camino) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < camino.size(); i++) {
            sb.append(camino.get(i).getNombre());
            if (i < camino.size() - 1) sb.append(" → ");
        }
        return sb.toString();
    }

    // ---------- Dibujo del grafo en Canvas ----------
    private void drawGrafo() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        List<Nodo> nodos = grafo.getNodos();
        int n = nodos.size();
        double cx = canvas.getWidth() / 2;
        double cy = canvas.getHeight() / 2;
        double r = Math.min(cx, cy) - 70;

        double[] px = new double[n];
        double[] py = new double[n];
        for (int i = 0; i < n; i++) {
            double angle = 2 * Math.PI * i / n - Math.PI / 2;
            px[i] = cx + r * Math.cos(angle);
            py[i] = cy + r * Math.sin(angle);
        }

        // Aristas
        gc.setStroke(Color.web("#BDC3C7"));
        gc.setLineWidth(1.5);
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    double dist = grafo.getMatrizAdyacencia()[i][j];
                    if (!Double.isInfinite(dist)) {
                        gc.strokeLine(px[i], py[i], px[j], py[j]);
                    }
                }
            }
        }

        // Nodos
        for (int i = 0; i < n; i++) {
            Nodo node = nodos.get(i);
            double x = px[i];
            double y = py[i];
            
            // Sombra
            gc.setFill(Color.color(0, 0, 0, 0.2));
            gc.fillOval(x - 9, y - 7, 20, 20);
            
            if (seleccionOrigen != null && node.getId() == seleccionOrigen.getId()) {
                gc.setFill(Color.web("#27AE60"));
            } else if (seleccionDestino != null && node.getId() == seleccionDestino.getId()) {
                gc.setFill(Color.web("#E74C3C"));
            } else {
                gc.setFill(Color.web("#3498DB"));
            }
            gc.fillOval(x - 10, y - 10, 20, 20);
            
            // Borde blanco
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(2);
            gc.strokeOval(x - 10, y - 10, 20, 20);
            
            // Texto
            gc.setFill(Color.web("#2C3E50"));
            gc.setFont(Font.font("System", FontWeight.BOLD, 11));
            gc.fillText(node.getId() + "", x + 15, y - 5);
            gc.setFont(Font.font("System", FontWeight.NORMAL, 10));
            gc.fillText(node.getNombre(), x + 15, y + 8);
        }
    }

    // ---------- Buscar nodo cercano ----------
    private Nodo encontrarNodoCercano(double x, double y) {
        List<Nodo> nodos = grafo.getNodos();
        int n = nodos.size();
        double cx = canvas.getWidth() / 2;
        double cy = canvas.getHeight() / 2;
        double r = Math.min(cx, cy) - 70;
        Nodo mejor = null;
        double mejorD = Double.POSITIVE_INFINITY;
        for (int i = 0; i < n; i++) {
            double angle = 2 * Math.PI * i / n - Math.PI / 2;
            double px = cx + r * Math.cos(angle);
            double py = cy + r * Math.sin(angle);
            double d = Math.hypot(px - x, py - y);
            if (d < mejorD) {
                mejorD = d;
                mejor = nodos.get(i);
            }
        }
        return (mejorD <= 25) ? mejor : null;
    }

    // ---------- Calcular Dijkstra desde combo ----------
    private void calcularDijkstraDesdeCombo() {
        Nodo o = comboOrigen.getValue();
        if (o == null) {
            appendOutput("❌ Selecciona un nodo de origen para Dijkstra.");
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Atención");
            alert.setHeaderText("Falta el origen");
            alert.setContentText("Por favor selecciona un nodo de origen para calcular Dijkstra.");
            alert.showAndWait();
            return;
        }

        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        java.io.PrintStream ps = new java.io.PrintStream(buffer);
        java.io.PrintStream oldOut = System.out;
        System.setOut(ps);

        grafo.dijkstra(o.getId());

        System.out.flush();
        System.setOut(oldOut);
        appendOutput("🔍 Resultado detallado de Dijkstra desde " + o.getNombre() + ":");
        appendOutput(buffer.toString());
    }

    private void appendOutput(String text) {
        if (outputArea != null) {
            javafx.application.Platform.runLater(() -> outputArea.appendText(text + "\n"));
        } else {
            System.out.println(text);
        }
    }
    
    // ========== ALGORITMO DE PRIM ==========
    private void calcularPrim() {
        appendOutput("\n" + "=".repeat(80));
        appendOutput("🌳 ALGORITMO DE PRIM - Árbol de Expansión Mínima");
        appendOutput("=".repeat(80));
        
        int n = grafo.getNumNodos();
        boolean[] incluido = new boolean[n];
        double[] distanciaMinima = new double[n];
        int[] padre = new int[n];
        
        Arrays.fill(distanciaMinima, Double.POSITIVE_INFINITY);
        Arrays.fill(padre, -1);
        
        distanciaMinima[0] = 0;
        List<String> aristasAEM = new ArrayList<>();
        double pesoTotal = 0;
        
        for (int i = 0; i < n; i++) {
            int u = -1;
            double minDist = Double.POSITIVE_INFINITY;
            
            for (int j = 0; j < n; j++) {
                if (!incluido[j] && distanciaMinima[j] < minDist) {
                    minDist = distanciaMinima[j];
                    u = j;
                }
            }
            
            if (u == -1) break;
            
            incluido[u] = true;
            
            if (padre[u] != -1) {
                String arista = String.format("(%s → %s): %.2f km",
                    grafo.getNodos().get(padre[u]).getNombre(),
                    grafo.getNodos().get(u).getNombre(),
                    grafo.getMatrizAdyacencia()[padre[u]][u]);
                aristasAEM.add(arista);
                pesoTotal += grafo.getMatrizAdyacencia()[padre[u]][u];
                appendOutput("  ✓ " + arista);
            }
            
            for (int v = 0; v < n; v++) {
                double peso = grafo.getMatrizAdyacencia()[u][v];
                if (!incluido[v] && !Double.isInfinite(peso) && peso < distanciaMinima[v]) {
                    distanciaMinima[v] = peso;
                    padre[v] = u;
                }
            }
        }
        
        appendOutput("\n📊 RESULTADO:");
        appendOutput(String.format("  • Total de aristas en el AEM: %d", aristasAEM.size()));
        appendOutput(String.format("  • Peso total del AEM: %.2f km", pesoTotal));
        appendOutput("=".repeat(80) + "\n");
    }
    
    // ========== ALGORITMO DE KRUSKAL ==========
    private void calcularKruskal() {
        appendOutput("\n" + "=".repeat(80));
        appendOutput("🌲 ALGORITMO DE KRUSKAL - Árbol de Expansión Mínima");
        appendOutput("=".repeat(80));
        
        int n = grafo.getNumNodos();
        List<Arista> aristas = new ArrayList<>();
        
        // Recopilar todas las aristas
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double peso = grafo.getMatrizAdyacencia()[i][j];
                if (!Double.isInfinite(peso)) {
                    aristas.add(new Arista(i, j, peso));
                }
            }
        }
        
        // Ordenar aristas por peso
        aristas.sort((a, b) -> Double.compare(a.peso, b.peso));
        
        // Union-Find
        int[] padre = new int[n];
        for (int i = 0; i < n; i++) padre[i] = i;
        
        List<Arista> aem = new ArrayList<>();
        double pesoTotal = 0;
        
        for (Arista arista : aristas) {
            int raizU = encontrarRaiz(padre, arista.u);
            int raizV = encontrarRaiz(padre, arista.v);
            
            if (raizU != raizV) {
                aem.add(arista);
                pesoTotal += arista.peso;
                padre[raizU] = raizV;
                
                String info = String.format("(%s → %s): %.2f km",
                    grafo.getNodos().get(arista.u).getNombre(),
                    grafo.getNodos().get(arista.v).getNombre(),
                    arista.peso);
                appendOutput("  ✓ " + info);
            }
        }
        
        appendOutput("\n📊 RESULTADO:");
        appendOutput(String.format("  • Total de aristas en el AEM: %d", aem.size()));
        appendOutput(String.format("  • Peso total del AEM: %.2f km", pesoTotal));
        appendOutput("=".repeat(80) + "\n");
    }
    
    private int encontrarRaiz(int[] padre, int nodo) {
        if (padre[nodo] != nodo) {
            padre[nodo] = encontrarRaiz(padre, padre[nodo]);
        }
        return padre[nodo];
    }
    
    // Clase auxiliar para Kruskal
    private static class Arista {
        int u, v;
        double peso;
        
        Arista(int u, int v, double peso) {
            this.u = u;
            this.v = v;
            this.peso = peso;
        }
    }
    
    // ========== ALGORITMO DE FLOYD-WARSHALL ==========
    private void calcularFloydWarshall() {
        appendOutput("\n" + "=".repeat(80));
        appendOutput("🔄 ALGORITMO DE FLOYD-WARSHALL - Todas las rutas más cortas");
        appendOutput("=".repeat(80));
        
        int n = grafo.getNumNodos();
        double[][] dist = new double[n][n];
        int[][] siguiente = new int[n][n];
        
        // Inicializar matrices
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                dist[i][j] = grafo.getMatrizAdyacencia()[i][j];
                if (i == j) {
                    dist[i][j] = 0;
                    siguiente[i][j] = -1;
                } else if (!Double.isInfinite(dist[i][j])) {
                    siguiente[i][j] = j;
                } else {
                    siguiente[i][j] = -1;
                }
            }
        }
        
        // Algoritmo de Floyd-Warshall
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                        siguiente[i][j] = siguiente[i][k];
                    }
                }
            }
        }
        
        // Mostrar matriz de distancias mínimas
        appendOutput("\n📊 MATRIZ DE DISTANCIAS MÍNIMAS (km):\n");
        appendOutput(String.format("%-5s", ""));
        for (int i = 0; i < n; i++) {
            appendOutput(String.format("%-8s", "N" + i));
        }
        appendOutput("\n" + "-".repeat(80));
        
        for (int i = 0; i < n; i++) {
            StringBuilder linea = new StringBuilder(String.format("%-5s", "N" + i));
            for (int j = 0; j < n; j++) {
                if (Double.isInfinite(dist[i][j])) {
                    linea.append(String.format("%-8s", "∞"));
                } else {
                    linea.append(String.format("%-8.2f", dist[i][j]));
                }
            }
            appendOutput(linea.toString());
        }
        
        // Ejemplo: ruta más larga
        double maxDist = 0;
        int maxI = 0, maxJ = 0;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i != j && !Double.isInfinite(dist[i][j]) && dist[i][j] > maxDist) {
                    maxDist = dist[i][j];
                    maxI = i;
                    maxJ = j;
                }
            }
        }
        
        appendOutput(String.format("\n📏 Ruta más larga: %s → %s = %.2f km",
            grafo.getNodos().get(maxI).getNombre(),
            grafo.getNodos().get(maxJ).getNombre(),
            maxDist));
        appendOutput("=".repeat(80) + "\n");
    }
    
    // ========== ALGORITMO DE BELLMAN-FORD ==========
    private void calcularBellmanFord() {
        Nodo origen = comboOrigen.getValue();
        if (origen == null) {
            appendOutput("❌ Selecciona un nodo de origen para Bellman-Ford.");
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Atención");
            alert.setHeaderText("Falta el origen");
            alert.setContentText("Por favor selecciona un nodo de origen.");
            alert.showAndWait();
            return;
        }
        
        appendOutput("\n" + "=".repeat(80));
        appendOutput("⚡ ALGORITMO DE BELLMAN-FORD desde: " + origen.getNombre());
        appendOutput("=".repeat(80));
        
        int n = grafo.getNumNodos();
        double[] distancia = new double[n];
        int[] predecesor = new int[n];
        
        Arrays.fill(distancia, Double.POSITIVE_INFINITY);
        Arrays.fill(predecesor, -1);
        distancia[origen.getId()] = 0;
        
        // Relajación de aristas (n-1 iteraciones)
        for (int i = 0; i < n - 1; i++) {
            boolean cambio = false;
            for (int u = 0; u < n; u++) {
                for (int v = 0; v < n; v++) {
                    double peso = grafo.getMatrizAdyacencia()[u][v];
                    if (!Double.isInfinite(peso) && !Double.isInfinite(distancia[u])) {
                        if (distancia[u] + peso < distancia[v]) {
                            distancia[v] = distancia[u] + peso;
                            predecesor[v] = u;
                            cambio = true;
                        }
                    }
                }
            }
            if (!cambio) break;
        }
        
        // Detectar ciclos negativos
        boolean cicloNegativo = false;
        for (int u = 0; u < n; u++) {
            for (int v = 0; v < n; v++) {
                double peso = grafo.getMatrizAdyacencia()[u][v];
                if (!Double.isInfinite(peso) && !Double.isInfinite(distancia[u])) {
                    if (distancia[u] + peso < distancia[v]) {
                        cicloNegativo = true;
                        break;
                    }
                }
            }
            if (cicloNegativo) break;
        }
        
        if (cicloNegativo) {
            appendOutput("❌ ¡ADVERTENCIA! Se detectó un ciclo negativo en el grafo.");
        } else {
            appendOutput("✅ No se detectaron ciclos negativos.\n");
            appendOutput("📊 DISTANCIAS MÍNIMAS DESDE " + origen.getNombre() + ":\n");
            
            for (int i = 0; i < n; i++) {
                if (i != origen.getId()) {
                    if (Double.isInfinite(distancia[i])) {
                        appendOutput(String.format("  → %-40s: No alcanzable", 
                            grafo.getNodos().get(i).getNombre()));
                    } else {
                        appendOutput(String.format("  → %-40s: %.2f km", 
                            grafo.getNodos().get(i).getNombre(), distancia[i]));
                    }
                }
            }
        }
        
        appendOutput("=".repeat(80) + "\n");
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}