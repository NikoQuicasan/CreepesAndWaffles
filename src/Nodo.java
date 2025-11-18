package src;

public class Nodo {
    private int id;
    private String nombre;
    private String direccion;
    private double lat;
    private double lng;

    public Nodo(int id, String nombre, String direccion, double lat, double lng) {
        this.id = id;
        this.nombre = nombre;
        this.direccion = direccion;
        this.lat = lat;
        this.lng = lng;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public double getLat() {
        return lat;
    }

    public double getLng() {
        return lng;
    }

    @Override
    public String toString() {
        return id + ". " + nombre;
    }
}
