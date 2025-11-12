import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import org.json.JSONObject;
import org.json.JSONArray;

public class GoogleMapsAPI {
    
    /**
     * Calcula la distancia en kilómetros entre dos ubicaciones usando Google Maps API
     */
    public static double calcularDistancia(String origen, String destino) {
        try {
            // Codificar las direcciones para la URL
            String origenEncoded = URLEncoder.encode(origen, "UTF-8");
            String destinoEncoded = URLEncoder.encode(destino, "UTF-8");
            
            // Construir la URL de la API
            String urlString = Config.DISTANCE_MATRIX_URL + 
                "?origins=" + origenEncoded +
                "&destinations=" + destinoEncoded +
                "&mode=" + Config.MODE +
                "&language=" + Config.LANGUAGE +
                "&key=" + Config.GOOGLE_MAPS_API_KEY;
            
            // Realizar la petición HTTP
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            
            // Leer la respuesta
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            
            // Parsear el JSON
            JSONObject jsonResponse = new JSONObject(response.toString());
            
            // Verificar el estado de la respuesta
            String status = jsonResponse.getString("status");
            if (!status.equals("OK")) {
                System.err.println("Error en la API: " + status);
                return -1;
            }
            
            // Extraer la distancia
            JSONArray rows = jsonResponse.getJSONArray("rows");
            JSONObject element = rows.getJSONObject(0).getJSONArray("elements").getJSONObject(0);
            
            String elementStatus = element.getString("status");
            if (!elementStatus.equals("OK")) {
                System.err.println("No se pudo calcular la ruta entre: " + origen + " y " + destino);
                return -1;
            }
            
            // Obtener distancia en metros y convertir a kilómetros
            int distanciaMetros = element.getJSONObject("distance").getInt("value");
            double distanciaKm = distanciaMetros / 1000.0;
            
            return distanciaKm;
            
        } catch (Exception e) {
            System.err.println("Error al conectar con Google Maps API: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
    }
    
    /**
     * Calcula distancias desde un origen a múltiples destinos
     */
    public static double[] calcularDistanciasMultiples(String origen, String[] destinos) {
        double[] distancias = new double[destinos.length];
        
        for (int i = 0; i < destinos.length; i++) {
            distancias[i] = calcularDistancia(origen, destinos[i]);
            
            // Pequeña pausa para no exceder límites de la API
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        
        return distancias;
    }
}