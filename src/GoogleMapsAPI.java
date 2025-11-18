package src;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

import org.json.JSONArray;
import org.json.JSONObject;

public class GoogleMapsAPI {

    // =============================
    //  METODOS GENERALES
    // =============================

    private static String httpGET(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream())
        );

        StringBuilder response = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            response.append(line);
        }

        reader.close();
        return response.toString();
    }

    // =============================
    //  GEOCODING (dirección → coords)
    // =============================

    public static double[] geocode(String address) {
        try {
            String encoded = URLEncoder.encode(address, "UTF-8");

            String urlString = Config.GEOCODING_URL +
                    "?address=" + encoded +
                    "&key=" + Config.GOOGLE_MAPS_API_KEY;

            String response = httpGET(urlString);
            JSONObject json = new JSONObject(response);

            if (!json.getString("status").equals("OK")) {
                System.err.println("Geocoding falló para: " + address);
                return null;
            }

            JSONObject location = json.getJSONArray("results")
                    .getJSONObject(0)
                    .getJSONObject("geometry")
                    .getJSONObject("location");

            return new double[]{
                    location.getDouble("lat"),
                    location.getDouble("lng")
            };

        } catch (Exception e) {
            System.err.println("Error en geocode: " + e.getMessage());
            return null;
        }
    }

    // =============================
    //  REVERSE GEOCODING (coords → dirección)
    // =============================

    public static String reverseGeocode(double lat, double lng) {
        try {
            String urlString = Config.GEOCODING_URL +
                    "?latlng=" + lat + "," + lng +
                    "&key=" + Config.GOOGLE_MAPS_API_KEY;

            String response = httpGET(urlString);
            JSONObject json = new JSONObject(response);

            if (!json.getString("status").equals("OK")) {
                return "Dirección no encontrada";
            }

            return json.getJSONArray("results")
                    .getJSONObject(0)
                    .getString("formatted_address");

        } catch (Exception e) {
            System.err.println("Error en reverseGeocode: " + e.getMessage());
            return null;
        }
    }

    // =============================
    // DISTANCIA: coordenadas → coordenadas
    // =============================

    public static double calcularDistanciaCoord(
            double lat1, double lng1,
            double lat2, double lng2
    ) {
        try {
            String origen = lat1 + "," + lng1;
            String destino = lat2 + "," + lng2;

            String urlString = Config.DISTANCE_MATRIX_URL +
                    "?origins=" + origen +
                    "&destinations=" + destino +
                    "&mode=" + Config.MODE +
                    "&language=" + Config.LANGUAGE +
                    "&key=" + Config.GOOGLE_MAPS_API_KEY;

            String response = httpGET(urlString);
            JSONObject json = new JSONObject(response);

            if (!json.getString("status").equals("OK")) return -1;

            JSONObject element = json
                    .getJSONArray("rows")
                    .getJSONObject(0)
                    .getJSONArray("elements")
                    .getJSONObject(0);

            if (!element.getString("status").equals("OK")) return -1;

            int metros = element.getJSONObject("distance").getInt("value");
            return metros / 1000.0;

        } catch (Exception e) {
            System.err.println("Error API: " + e.getMessage());
            return -1;
        }
    }

    // =============================
    // DISTANCIA: dirección → dirección
    // =============================

    public static double calcularDistancia(String origen, String destino) {
        try {
            String ori = URLEncoder.encode(origen, "UTF-8");
            String des = URLEncoder.encode(destino, "UTF-8");

            String urlString = Config.DISTANCE_MATRIX_URL +
                    "?origins=" + ori +
                    "&destinations=" + des +
                    "&mode=" + Config.MODE +
                    "&language=" + Config.LANGUAGE +
                    "&key=" + Config.GOOGLE_MAPS_API_KEY;

            String response = httpGET(urlString);
            JSONObject json = new JSONObject(response);

            if (!json.getString("status").equals("OK")) return -1;

            JSONObject element = json
                    .getJSONArray("rows")
                    .getJSONObject(0)
                    .getJSONArray("elements")
                    .getJSONObject(0);

            if (!element.getString("status").equals("OK")) return -1;

            int metros = element.getJSONObject("distance").getInt("value");
            return metros / 1000.0;

        } catch (Exception e) {
            System.err.println("Error calculando distancia: " + e.getMessage());
            return -1;
        }
    }

    // =============================
    // DISTANCIA para múltiples destinos
    // =============================

    public static double[] calcularDistanciasMultiples(String origen, String[] destinos) {
        double[] distancias = new double[destinos.length];

        for (int i = 0; i < destinos.length; i++) {
            distancias[i] = calcularDistancia(origen, destinos[i]);

            try {
                Thread.sleep(100);
            } catch (InterruptedException ignored) {}
        }

        return distancias;
    }

    // =============================
    // RUTA COMPLETA (Polyline + info)
    // =============================

    public static JSONObject obtenerRuta(String origen, String destino) {
        try {
            String ori = URLEncoder.encode(origen, "UTF-8");
            String des = URLEncoder.encode(destino, "UTF-8");

            String urlString = Config.DIRECTIONS_URL +
                    "?origin=" + ori +
                    "&destination=" + des +
                    "&mode=" + Config.MODE +
                    "&language=" + Config.LANGUAGE +
                    "&key=" + Config.GOOGLE_MAPS_API_KEY;

            String response = httpGET(urlString);
            JSONObject json = new JSONObject(response);

            if (!json.getString("status").equals("OK")) {
                System.err.println("No se pudo obtener ruta");
                return null;
            }

            return json.getJSONArray("routes").getJSONObject(0);

        } catch (Exception e) {
            System.err.println("Error en obtenerRuta: " + e.getMessage());
            return null;
        }
    }
}
