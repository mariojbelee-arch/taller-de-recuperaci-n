import javax.swing.*;
import java.awt.*;

public class VentanaRuta extends JFrame {
    private ListaRuta listaRuta;
    private JTextArea txtAreaMostrar;
    private JTextField txtNombre, txtLatitud, txtLongitud, txtTiempo, txtDescripcion;

    public VentanaRuta() {
        listaRuta = new ListaRuta();

        setTitle("Gestión de Rutas de Transporte - Lista Ligada");
        setSize(750, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelInputs = new JPanel(new GridLayout(3, 4, 5, 5));
        panelInputs.setBorder(BorderFactory.createTitledBorder("Datos de la Parada"));

        panelInputs.add(new JLabel("Nombre Parada:"));
        txtNombre = new JTextField();
        panelInputs.add(txtNombre);

        panelInputs.add(new JLabel("Latitud:"));
        txtLatitud = new JTextField();
        panelInputs.add(txtLatitud);

        panelInputs.add(new JLabel("Longitud:"));
        txtLongitud = new JTextField();
        panelInputs.add(txtLongitud);

        panelInputs.add(new JLabel("Tiempo Est. (min):"));
        txtTiempo = new JTextField();
        txtTiempo.setEditable(false); 
        txtTiempo.setText("Automático");
        panelInputs.add(txtTiempo);

        panelInputs.add(new JLabel("Descripción:"));
        txtDescripcion = new JTextField();
        panelInputs.add(txtDescripcion);

        add(panelInputs, BorderLayout.NORTH);

        txtAreaMostrar = new JTextArea();
        txtAreaMostrar.setEditable(false);
        txtAreaMostrar.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(txtAreaMostrar);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Paradas en la Ruta Actual"));
        add(scrollPane, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new GridLayout(2, 4, 5, 5));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        JButton btnAgregar = new JButton("Agregar Parada");
        JButton btnSeleccionar = new JButton("Seleccionar Parada");
        JButton btnModificar = new JButton("Modificar Parada");
        JButton btnEliminar = new JButton("Eliminar Parada");
        JButton btnMostrar = new JButton("Mostrar Ruta");
        JButton btnGuardar = new JButton("Guardar Ruta");
        JButton btnCargar = new JButton("Cargar Ruta");
        JButton btnCalcular = new JButton("Calcular Distancia");

        panelBotones.add(btnAgregar);
        panelBotones.add(btnSeleccionar);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnMostrar);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnCargar);
        panelBotones.add(btnCalcular);

        add(panelBotones, BorderLayout.SOUTH);


        btnAgregar.addActionListener(e -> {
            try {
                String nombre = txtNombre.getText().trim();
                double lat = Double.parseDouble(txtLatitud.getText().trim());
                double lon = Double.parseDouble(txtLongitud.getText().trim());
                String desc = txtDescripcion.getText().trim();

                if(nombre.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "El nombre no puede estar vacío.");
                    return;
                }

                int tiempoCalculado = obtenerTiempoEstimado(lat, lon);

                listaRuta.agregarParada(new Parada(nombre, lat, lon, tiempoCalculado, desc));
                limpiarCampos();
                actualizarPantalla();
                JOptionPane.showMessageDialog(this, "Parada agregada. Tiempo calculado: " + tiempoCalculado + " min.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Verifica los valores numéricos de Latitud y Longitud.");
            }
        });

        btnSeleccionar.addActionListener(e -> {
            String nombreBuscar = JOptionPane.showInputDialog(this, "Ingrese el nombre de la parada a buscar:");
            if (nombreBuscar != null) {
                Parada p = listaRuta.buscarParada(nombreBuscar.trim());
                if (p != null) {
                    txtNombre.setText(p.getNombre());
                    txtLatitud.setText(String.valueOf(p.getLatitud()));
                    txtLongitud.setText(String.valueOf(p.getLongitud()));
                    txtTiempo.setText(String.valueOf(p.getTiempoEstimado()));
                    txtDescripcion.setText(p.getDescripcion());
                    JOptionPane.showMessageDialog(this, "Parada cargada en los campos superiores.");
                } else {
                    JOptionPane.showMessageDialog(this, "Parada no encontrada.");
                }
            }
        });

        btnModificar.addActionListener(e -> {
            String nombreOriginal = JOptionPane.showInputDialog(this, "Ingrese el nombre EXACTO de la parada a modificar:");
            if (nombreOriginal != null) {
                try {
                    String nuevoNombre = txtNombre.getText().trim();
                    double lat = Double.parseDouble(txtLatitud.getText().trim());
                    double lon = Double.parseDouble(txtLongitud.getText().trim());
                    String desc = txtDescripcion.getText().trim();

                    int nuevoTiempo = obtenerTiempoEstimado(lat, lon);

                    boolean exito = listaRuta.modificarParada(nombreOriginal.trim(), nuevoNombre, lat, lon, nuevoTiempo, desc);
                    if (exito) {
                        actualizarPantalla();
                        JOptionPane.showMessageDialog(this, "Parada modificada exitosamente.");
                    } else {
                        JOptionPane.showMessageDialog(this, "No se encontró la parada original.");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Error en los campos numéricos.");
                }
            }
        });

        btnEliminar.addActionListener(e -> {
            String nombreEliminar = JOptionPane.showInputDialog(this, "Ingrese el nombre de la parada a eliminar:");
            if (nombreEliminar != null) {
                boolean eliminado = listaRuta.eliminarParada(nombreEliminar.trim());
                if (eliminado) {
                    actualizarPantalla();
                    JOptionPane.showMessageDialog(this, "Parada eliminada.");
                } else {
                    JOptionPane.showMessageDialog(this, "Parada no encontrada.");
                }
            }
        });

        btnMostrar.addActionListener(e -> actualizarPantalla());

        btnGuardar.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Guardar Ruta Como...");
            fileChooser.setSelectedFile(new java.io.File("mi_ruta.json"));
            
            int seleccion = fileChooser.showSaveDialog(this);
            if (seleccion == JFileChooser.APPROVE_OPTION) {
                java.io.File archivoSeleccionado = fileChooser.getSelectedFile();
                try {
                    listaRuta.guardarEnJson(archivoSeleccionado.getAbsolutePath());
                    JOptionPane.showMessageDialog(this, "Ruta guardada con éxito en:\n" + archivoSeleccionado.getName());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error al guardar el archivo: " + ex.getMessage());
                }
            }
        });

        btnCargar.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Seleccione la Ruta a Cargar");
            
            int seleccion = fileChooser.showOpenDialog(this);
            if (seleccion == JFileChooser.APPROVE_OPTION) {
                java.io.File archivoSeleccionado = fileChooser.getSelectedFile();
                try {
                    listaRuta.cargarDesdeJson(archivoSeleccionado.getAbsolutePath());
                    actualizarPantalla();
                    JOptionPane.showMessageDialog(this, "Ruta cargada correctamente desde:\n" + archivoSeleccionado.getName());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error al cargar el archivo: " + ex.getMessage());
                }
            }
        });

        btnCalcular.addActionListener(e -> {
            double distancia = listaRuta.calcularDistanciaTotal();
            int tiempoTotal = listaRuta.calcularTiempoTotal(); 
            
            String informe = String.format(
                "Resumen General de la Ruta:\n\n" +
                "• Distancia total acumulada: %.2f Km\n" +
                "• Tiempo total de viaje: %d min", 
                distancia, tiempoTotal
            );
            
            JOptionPane.showMessageDialog(this, informe, "Cálculo del Trayecto", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private int obtenerTiempoEstimado(double nuevaLat, double nuevaLon) {
        Parada actual = listaRuta.getCabeza();
        if (actual == null) {
            return 0; 
        }
        while (actual.siguiente != null) {
            actual = actual.siguiente;
        }
        double dist = ListaRuta.haversine(actual.getLatitud(), actual.getLongitud(), nuevaLat, nuevaLon);
        double minutos = (dist / 30.0) * 60.0;
        
        if (minutos < 1.0 && dist > 0.0) return 1; 
        return (int) Math.round(minutos);
    }

    private void actualizarPantalla() {
        txtAreaMostrar.setText("");
        Parada actual = listaRuta.getCabeza();
        if (actual == null) {
            txtAreaMostrar.setText("La ruta no contiene paradas actualmente.");
            return;
        }

        int contador = 1;
        while (actual != null) {
            txtAreaMostrar.append(String.format("[%d] %s (Lat: %s, Lon: %s) - T. Tramo: %d min\n    Obs: %s\n",
                    contador++, actual.getNombre(), actual.getLatitud(), actual.getLongitud(),
                    actual.getTiempoEstimado(), actual.getDescripcion()));
            if (actual.siguiente != null) {
                txtAreaMostrar.append("        ↓\n");
            }
            actual = actual.siguiente;
        }
    }

    private void limpiarCampos() {
        txtNombre.setText("");
        txtLatitud.setText("");
        txtLongitud.setText("");
        txtTiempo.setText("Automático");
        txtDescripcion.setText("");
    }
    
}