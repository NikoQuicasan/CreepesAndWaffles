import java.util.*;

public class Grafo {
    private List<Nodo> nodos;
    private double[][] matrizAdyacencia;
    private int numNodos;
    
    public Grafo() {
        this.nodos = new ArrayList<>();
        inicializarNodos();
        this.numNodos = nodos.size();
        this.matrizAdyacencia = new double[numNodos][numNodos];
        inicializarMatriz();
    }
    
    /**
     * Inicializa todos los nodos (ubicaciones)
     */
    private void inicializarNodos() {
        nodos.add(new Nodo(0, "Universidad Manuela Beltrán", "Av. Circunvalar No. 60-00, Bogotá"));
        nodos.add(new Nodo(1, "Crepes & Waffles Andino", "Carrera 11 #82-71, Centro Comercial Andino, Bogotá"));
        nodos.add(new Nodo(2, "Crepes & Waffles Unicentro", "Av. 15 #123-30, Centro Comercial Unicentro, Bogotá"));
        nodos.add(new Nodo(3, "Crepes & Waffles Parque 93", "Calle 93A #13-25, Bogotá"));
        nodos.add(new Nodo(4, "Crepes & Waffles Usaquén", "Carrera 6 #119-69, Bogotá"));
        nodos.add(new Nodo(5, "Crepes & Waffles Palatino", "Carrera 23 #120-55, Bogotá"));
        nodos.add(new Nodo(6, "Crepes & Waffles Fontanar", "Ak. 116 #23-06, Centro Comercial Fontanar, Bogotá"));
        nodos.add(new Nodo(7, "Crepes & Waffles Santa Ana", "Transversal 27 #127-55, Bogotá"));
        nodos.add(new Nodo(8, "Crepes & Waffles Hacienda Santa Bárbara", "Carrera 7 #115-60, Bogotá"));
        nodos.add(new Nodo(9, "Crepes & Waffles Avenida Chile", "Carrera 9 #72-90, Bogotá"));
        nodos.add(new Nodo(10, "Crepes & Waffles Retiro", "Carrera 19 #82-33, Bogotá"));
    }
    
    /**
     * Inicializa la matriz con infinito (sin conexión)
     */
    private void inicializarMatriz() {
        for (int i = 0; i < numNodos; i++) {
            for (int j = 0; j < numNodos; j++) {
                if (i == j) {
                    matrizAdyacencia[i][j] = 0;
                } else {
                    matrizAdyacencia[i][j] = Double.POSITIVE_INFINITY;
                }
            }
        }
    }
    
    /**
     * Construye el grafo calculando distancias con Google Maps API
     */
    public void construirGrafo() {
        System.out.println("===========================================");
        System.out.println("Construyendo grafo con Google Maps API...");
        System.out.println("===========================================\n");
        
        // Definir las conexiones (aristas) del grafo
        // Formato: [nodo_origen, nodo_destino]
        int[][] conexiones = {
            // Desde Universidad Manuela Beltrán (0)
            {0, 1}, {0, 2}, {0, 9},
            
            // Desde Crepes & Waffles Andino (1)
            {1, 0}, {1, 3}, {1, 9}, {1, 10},
            
            // Desde Crepes & Waffles Unicentro (2)
            {2, 0}, {2, 4}, {2, 5}, {2, 8},
            
            // Desde Crepes & Waffles Parque 93 (3)
            {3, 1}, {3, 9}, {3, 10}, {3, 4},
            
            // Desde Crepes & Waffles Usaquén (4)
            {4, 2}, {4, 3}, {4, 5}, {4, 8},
            
            // Desde Crepes & Waffles Palatino (5)
            {5, 2}, {5, 4}, {5, 7}, {5, 6},
            
            // Desde Crepes & Waffles Fontanar (6)
            {6, 5}, {6, 7},
            
            // Desde Crepes & Waffles Santa Ana (7)
            {7, 5}, {7, 6}, {7, 8},
            
            // Desde Crepes & Waffles Hacienda Santa Bárbara (8)
            {8, 2}, {8, 4}, {8, 7}, {8, 10},
            
            // Desde Crepes & Waffles Avenida Chile (9)
            {9, 0}, {9, 1}, {9, 3}, {9, 10},
            
            // Desde Crepes & Waffles Retiro (10)
            {10, 1}, {10, 3}, {10, 8}, {10, 9}
        };
        
        System.out.println("Total de aristas a calcular: " + conexiones.length + "\n");
        
        // Calcular distancias para cada conexión
        int progreso = 0;
        for (int[] conexion : conexiones) {
            int origen = conexion[0];
            int destino = conexion[1];
            
            Nodo nodoOrigen = nodos.get(origen);
            Nodo nodoDestino = nodos.get(destino);
            
            System.out.print("Calculando distancia [" + (++progreso) + "/" + conexiones.length + "]: ");
            System.out.println(nodoOrigen.getNombre() + " -> " + nodoDestino.getNombre());
            
            double distancia = GoogleMapsAPI.calcularDistancia(
                nodoOrigen.getDireccion(), 
                nodoDestino.getDireccion()
            );
            
            if (distancia > 0) {
                matrizAdyacencia[origen][destino] = distancia;
                System.out.println("  ✓ Distancia: " + String.format("%.2f", distancia) + " km\n");
            } else {
                System.out.println("  ✗ Error al calcular distancia\n");
            }
        }
        
        System.out.println("===========================================");
        System.out.println("Grafo construido exitosamente!");
        System.out.println("===========================================\n");
    }
    
    /**
     * Implementación del algoritmo de Dijkstra
     */
    public void dijkstra(int nodoInicio) {
        double[] distancias = new double[numNodos];
        int[] predecesores = new int[numNodos];
        boolean[] visitados = new boolean[numNodos];
        
        // Inicializar
        Arrays.fill(distancias, Double.POSITIVE_INFINITY);
        Arrays.fill(predecesores, -1);
        distancias[nodoInicio] = 0;
        
        for (int i = 0; i < numNodos; i++) {
            // Encontrar el nodo no visitado con menor distancia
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
            
            // Actualizar distancias de los vecinos
            for (int vecino = 0; vecino < numNodos; vecino++) {
                if (!visitados[vecino] && matrizAdyacencia[nodoActual][vecino] != Double.POSITIVE_INFINITY) {
                    double nuevaDistancia = distancias[nodoActual] + matrizAdyacencia[nodoActual][vecino];
                    
                    if (nuevaDistancia < distancias[vecino]) {
                        distancias[vecino] = nuevaDistancia;
                        predecesores[vecino] = nodoActual;
                    }
                }
            }
        }
        
        // Mostrar resultados
        mostrarResultadosDijkstra(nodoInicio, distancias, predecesores);
    }
    
    /**
     * Muestra los resultados del algoritmo de Dijkstra
     */
    private void mostrarResultadosDijkstra(int nodoInicio, double[] distancias, int[] predecesores) {
        System.out.println("\n===========================================");
        System.out.println("RESULTADOS DEL ALGORITMO DE DIJKSTRA");
        System.out.println("===========================================");
        System.out.println("Nodo de inicio: " + nodos.get(nodoInicio).getNombre());
        System.out.println("===========================================\n");
        
        for (int i = 0; i < numNodos; i++) {
            if (i == nodoInicio) continue;
            
            System.out.println("Destino: " + nodos.get(i).getNombre());
            
            if (distancias[i] == Double.POSITIVE_INFINITY) {
                System.out.println("  ✗ No hay ruta disponible\n");
            } else {
                System.out.println("  Distancia total: " + String.format("%.2f", distancias[i]) + " km");
                System.out.print("  Ruta: ");
                
                // Reconstruir el camino
                List<Integer> camino = new ArrayList<>();
                int nodoActual = i;
                
                while (nodoActual != -1) {
                    camino.add(0, nodoActual);
                    nodoActual = predecesores[nodoActual];
                }
                
                for (int j = 0; j < camino.size(); j++) {
                    System.out.print(nodos.get(camino.get(j)).getNombre());
                    if (j < camino.size() - 1) {
                        System.out.print(" → ");
                    }
                }
                System.out.println("\n");
            }
        }
    }
    
    /**
     * Muestra la matriz de adyacencias
     */
    public void mostrarMatrizAdyacencias() {
        System.out.println("\n===========================================");
        System.out.println("MATRIZ DE ADYACENCIAS (Distancias en km)");
        System.out.println("===========================================\n");
        
        // Encabezado
        System.out.print("     ");
        for (int i = 0; i < numNodos; i++) {
            System.out.printf("%6d ", i);
        }
        System.out.println();
        
        // Matriz
        for (int i = 0; i < numNodos; i++) {
            System.out.printf("%2d | ", i);
            for (int j = 0; j < numNodos; j++) {
                if (matrizAdyacencia[i][j] == Double.POSITIVE_INFINITY) {
                    System.out.print("   ∞   ");
                } else {
                    System.out.printf("%6.2f ", matrizAdyacencia[i][j]);
                }
            }
            System.out.println();
        }
        
        // Leyenda
        System.out.println("\n=== LEYENDA DE NODOS ===");
        for (Nodo nodo : nodos) {
            System.out.println(nodo.toString());
        }
        System.out.println();
    }
    
    /**
     * Obtiene la lista de nodos
     */
    public List<Nodo> getNodos() {
        return nodos;
    }
    
    /**
     * Obtiene el número de nodos
     */
    public int getNumNodos() {
        return numNodos;
    }
}