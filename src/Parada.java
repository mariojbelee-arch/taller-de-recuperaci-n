public class Parada {
    private String nombre;
    private double latitud;
    private double longitud;
    private int tiempoEstimado; 
    private String descripcion;

    public Parada siguiente;

    public Parada(String nombre, double latitud, double longitud, int tiempoEstimado, String descripcion) {
        this.nombre = nombre;
        this.latitud = latitud;
        this.longitud = longitud;
        this.tiempoEstimado = tiempoEstimado;
        this.descripcion = descripcion;
        this.siguiente = null;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }

    public double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }

    public int getTiempoEstimado() { return tiempoEstimado; }
    public void setTiempoEstimado(int tiempoEstimado) { this.tiempoEstimado = tiempoEstimado; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String toJsonString() {
        return "{\n" +
                "  \"nombre\": \"" + nombre + "\",\n" +
                "  \"latitud\": " + latitud + ",\n" +
                "  \"longitud\": " + longitud + ",\n" +
                "  \"tiempoEstimado\": " + tiempoEstimado + ",\n" +
                "  \"descripcion\": \"" + descripcion + "\"\n" +
                "}";
    }
}