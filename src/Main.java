package src;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        // Banner inicial
        System.out.println("\n╔════════════════════════════════════════════════╗");
        System.out.println("║  SISTEMA DE RUTAS - BOGOTÁ D.C.               ║");
        System.out.println("║  Crepes & Waffles + Google Maps API           ║");
        System.out.println("╚════════════════════════════════════════════════╝\n");
        
        // Verificar API Key
        if (Config.GOOGLE_MAPS_API_KEY.equals("AIzaSyCC2eptoIWPZ1jlnNvRjf_Y_d8MNw4tIIw")) {
            System.err.println("⚠️  ERROR: Debes configurar tu API Key de Google Maps");
            System.err.println("   Edita Config.java y reemplaza 'AIzaSyCC2eptoIWPZ1jlnNvRjf_Y_d8MNw4tIIw' con tu API Key");
            System.err.println("   Obtén tu API Key en: https://console.cloud.google.com/\n");
            return;
        }
        
        // Crear el grafo
        Grafo grafo = new Grafo();
        
        // Construir el grafo con Google Maps API
        grafo.construirGrafo();
        
        // Mostrar matriz de adyacencias
        grafo.mostrarMatrizAdyacencias();
        
        // Menú interactivo
        boolean continuar = true;
        
        while (continuar) {
            System.out.println("\n===========================================");
            System.out.println("MENÚ PRINCIPAL");
            System.out.println("===========================================");
            System.out.println("1. Calcular ruta más corta (Dijkstra)");
            System.out.println("2. Mostrar matriz de adyacencias");
            System.out.println("3. Mostrar lista de nodos");
            System.out.println("4. Salir");
            System.out.print("\nSeleccione una opción: ");
            
            int opcion = scanner.nextInt();
            
            switch (opcion) {
                case 1:
                    System.out.println("\n=== NODOS DISPONIBLES ===");
                    for (Nodo nodo : grafo.getNodos()) {
                        System.out.println(nodo.toString());
                    }
                    
                    System.out.print("\nIngrese el ID del nodo de inicio (0-" + (grafo.getNumNodos()-1) + "): ");
                    int nodoInicio = scanner.nextInt();
                    
                    if (nodoInicio >= 0 && nodoInicio < grafo.getNumNodos()) {
                        grafo.dijkstra(nodoInicio);
                    } else {
                        System.out.println("❌ ID de nodo inválido");
                    }
                    break;
                    
                case 2:
                    grafo.mostrarMatrizAdyacencias();
                    break;
                    
                case 3:
                    System.out.println("\n=== LISTA DE NODOS ===");
                    for (Nodo nodo : grafo.getNodos()) {
                        System.out.println(nodo.toString());
                        System.out.println("   📍 " + nodo.getDireccion());
                    }
                    break;
                    
                case 4:
                    continuar = false;
                    System.out.println("\n¡Hasta pronto! 👋");
                    break;
                    
                default:
                    System.out.println("❌ Opción inválida");
            }
        }
        
        scanner.close();
    }
}