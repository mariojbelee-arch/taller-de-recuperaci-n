import java.io.*;

public class ListaRuta {
    private Parada cabeza;

    public ListaRuta() {
        this.cabeza = null;
    }

    public Parada getCabeza() {
        return cabeza;
    }

    public void agregarParada(Parada nuevaParada) {
        if (cabeza == null) {
            cabeza = nuevaParada;
        } else {
            Parada actual = cabeza;
            while (actual.siguiente != null) {
                actual = actual.siguiente;
            }
            actual.siguiente = nuevaParada;
        }
    }

    public Parada buscarParada(String nombre) {
        Parada actual = cabeza;
        while (actual != null) {
            if (actual.getNombre().equalsIgnoreCase(nombre)) {
                return actual;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    public boolean modificarParada(String nombreOriginal, String nuevoNombre, double lat, double lon, int tiempo, String desc) {
        Parada parada = buscarParada(nombreOriginal);
        if (parada != null) {
            parada.setNombre(nuevoNombre);
            parada.setLatitud(lat);
            parada.setLongitud(lon);
            parada.setTiempoEstimado(tiempo);
            parada.setDescripcion(desc);
            return true;
        }
        return false;
    }

    public boolean eliminarParada(String nombre) {
        if (cabeza == null) return false;

        if (cabeza.getNombre().equalsIgnoreCase(nombre)) {
            cabeza = cabeza.siguiente;
            return true;
        }

        Parada actual = cabeza;
        while (actual.siguiente != null) {
            if (actual.siguiente.getNombre().equalsIgnoreCase(nombre)) {
                actual.siguiente = actual.siguiente.siguiente;
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    public double calcularDistanciaTotal() {
        if (cabeza == null || cabeza.siguiente == null) return 0.0;

        double distanciaTotal = 0.0;
        Parada actual = cabeza;

        while (actual.siguiente != null) {
            distanciaTotal += haversine(actual.getLatitud(), actual.getLongitud(),
                                        actual.siguiente.getLatitud(), actual.siguiente.getLongitud());
            actual = actual.siguiente;
        }
        return distanciaTotal;
    }

    public int calcularTiempoTotal() {
        if (cabeza == null) return 0;

        int tiempoTotal = 0;
        Parada actual = cabeza;

        while (actual != null) {
            tiempoTotal += actual.getTiempoEstimado();
            actual = actual.siguiente; // Avanza al siguiente nodo
        }
        return tiempoTotal;
    }

    public static double haversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Radio de la Tierra en km
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    public void guardarEnJson(String nombreArchivo) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        Parada actual = cabeza;
        while (actual != null) {
            sb.append(actual.toJsonString());
            if (actual.siguiente != null) {
                sb.append(",\n");
            }
            actual = actual.siguiente;
        }
        sb.append("\n]");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(nombreArchivo))) {
            writer.write(sb.toString());
        }
    }

    public void cargarDesdeJson(String nombreArchivo) throws IOException {
        cabeza = null;
        File archivo = new File(nombreArchivo);
        if (!archivo.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            StringBuilder sb = new StringBuilder();
            String linea;
            while ((linea = reader.readLine()) != null) {
                sb.append(linea);
            }

            String contenido = sb.toString().trim();
            if (contenido.startsWith("[")) contenido = contenido.substring(1);
            if (contenido.endsWith("]")) contenido = contenido.substring(0, contenido.length() - 1);

            if (contenido.isEmpty()) return;

            String[] objetos = contenido.split("\\},\\s*\\{");
            for (int i = 0; i < objetos.length; i++) {
                String obj = objetos[i];
                if (!obj.startsWith("{")) obj = "{" + obj;
                if (!obj.endsWith("}")) obj = obj + "}";

                String nombre = extraerValorString(obj, "nombre");
                double lat = extraerValorDouble(obj, "latitud");
                double lon = extraerValorDouble(obj, "longitud");
                int tiempo = extraerValorInt(obj, "tiempoEstimado");
                String desc = extraerValorString(obj, "descripcion");

                agregarParada(new Parada(nombre, lat, lon, tiempo, desc));
            }
        }
    }

    private String extraerValorString(String json, String llave) {
        int index = json.indexOf("\"" + llave + "\"");
        if (index == -1) return "";
        int start = json.indexOf(":", index) + 1;
        int startQuote = json.indexOf("\"", start) + 1;
        int endQuote = json.indexOf("\"", startQuote);
        return json.substring(startQuote, endQuote);
    }

    private double extraerValorDouble(String json, String llave) {
        int index = json.indexOf("\"" + llave + "\"");
        if (index == -1) return 0.0;
        int start = json.indexOf(":", index) + 1;
        int end = json.indexOf(",", start);
        if (end == -1) end = json.indexOf("}", start);
        return Double.parseDouble(json.substring(start, end).trim());
    }

    private int extraerValorInt(String json, String llave) {
        int index = json.indexOf("\"" + llave + "\"");
        if (index == -1) return 0;
        int start = json.indexOf(":", index) + 1;
        int end = json.indexOf(",", start);
        if (end == -1) end = json.indexOf("}", start);
        return Integer.parseInt(json.substring(start, end).trim());
    }
}