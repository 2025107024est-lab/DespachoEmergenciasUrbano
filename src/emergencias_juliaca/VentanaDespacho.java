package emergencias_juliaca;

import java.awt.*;
import javax.swing.*;

/* Clase que arma la ventana principal y conecta los controles con el algoritmo de Dijkstra */
public class VentanaDespacho extends JFrame {

    private final RedVialJuliaca redVial = new RedVialJuliaca();
    private final MapaJuliacaPanel panelMapa = new MapaJuliacaPanel(redVial);

    private final JComboBox<Zona> cmbZonasAlerta = new JComboBox<>();
    private final JComboBox<Via> cmbAvenidas = new JComboBox<>();
    private final JTextArea areaBitacora = new JTextArea();
    private final JLabel lblEstadoVias = new JLabel();

    public VentanaDespacho() {
        setTitle("Central de Emergencias y Tráfico - Bomberos / Serenazgo Juliaca");
        setSize(1220, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Llena los desplegables usando programación funcional (forEach + lambda ->)
        redVial.getZonas().forEach(cmbZonasAlerta::addItem);
        redVial.getVias().forEach(cmbAvenidas::addItem);

        add(crearPanelControles(), BorderLayout.WEST);
        add(panelMapa, BorderLayout.CENTER);
        add(crearPanelReporte(), BorderLayout.EAST);

        actualizarPantalla();
    }

    // Función que construye el panel izquierdo de despacho y bloqueo de calles
    private JPanel crearPanelControles() {
        JPanel panel = new JPanel(new GridLayout(10, 1, 6, 6));
        panel.setPreferredSize(new Dimension(265, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Central de Operaciones"));

        panel.add(new JLabel("1. Sector de la Emergencia:"));
        panel.add(cmbZonasAlerta);

        JButton btnDespachar = new JButton("Calcular Unidad Más Cercana");
        btnDespachar.setBackground(new Color(220, 38, 38));
        btnDespachar.setForeground(Color.WHITE);

        panel.add(btnDespachar);
        panel.add(new JLabel("2. Control de Tráfico (Bloquear/Abrir):"));
        panel.add(cmbAvenidas);

        JButton btnBloquear = new JButton("Bloquear / Habilitar Avenida");
        JButton btnLimpiar = new JButton("Desbloquear Todas las Vías");

        // Programación funcional (lambdas ->): conectan eventos de clic con sus acciones
        btnDespachar.addActionListener(e -> ejecutarDespacho());
        btnBloquear.addActionListener(e -> alternarVia());
        btnLimpiar.addActionListener(e -> {
            redVial.limpiarTodosLosBloqueos();
            actualizarPantalla();
        });

        panel.add(btnBloquear);
        panel.add(btnLimpiar);
        panel.add(lblEstadoVias);
        return panel;
    }

    // Función que construye el panel derecho con el recorrido paso a paso e historial
    private JPanel crearPanelReporte() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setPreferredSize(new Dimension(295, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Resultado Dijkstra e Historial"));

        areaBitacora.setEditable(false);
        areaBitacora.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaBitacora.setLineWrap(true);
        areaBitacora.setWrapStyleWord(true);

        panel.add(new JScrollPane(areaBitacora), BorderLayout.CENTER);
        return panel;
    }

    private void ejecutarDespacho() {
        Zona seleccionada = (Zona) cmbZonasAlerta.getSelectedItem();
        if (seleccionada != null) {
            redVial.despacharUnidadMasCercana(seleccionada);
            actualizarPantalla();
        }
    }

    private void alternarVia() {
        Via viaSeleccionada = (Via) cmbAvenidas.getSelectedItem();
        if (viaSeleccionada != null) {
            redVial.alternarBloqueoVia(viaSeleccionada);
            actualizarPantalla();
        }
    }

    // Método que refresca la bitácora lateral, el contador de vías y repinta el mapa
    private void actualizarPantalla() {
        lblEstadoVias.setText("Vías operativas: " + redVial.contarViasOperativas()
                + " de " + redVial.getVias().size());

        StringBuilder sb = new StringBuilder();
        if (redVial.getZonaEmergenciaActual() == null) {
            sb.append("Seleccione un sector de Juliaca y presione 'Calcular Unidad Más Cercana'.\n\n");
        } else if (redVial.getUnidadDespachada() == null) {
            sb.append("ALERTA EN: ").append(redVial.getZonaEmergenciaActual().getNombre()).append("\n");
            sb.append("SIN ACCESO: Todas las rutas están bloqueadas.\n\n");
        } else {
            sb.append("=== DESPACHO ÓPTIMO ===\n");
            sb.append("Alerta en: ").append(redVial.getZonaEmergenciaActual().getNombre()).append("\n");
            sb.append("Unidad:    ").append(redVial.getUnidadDespachada().getNombre()).append("\n");
            sb.append("Tiempo:    ").append(redVial.getTiempoMinimoTotal()).append(" minutos\n\n");
            sb.append("Intersecciones críticas:\n");
            for (int i = 0; i < redVial.getRutaOptima().size(); i++) {
                sb.append(" ").append(i + 1).append(". ")
                        .append(redVial.getRutaOptima().get(i).getNombre()).append("\n");
            }
            sb.append("\n");
        }

        sb.append("=== ÚLTIMAS ALERTAS (LinkedHashSet) ===\n");
        if (redVial.getHistorialAlertas().isEmpty()) {
            sb.append("(Sin atenciones previas)");
        } else {
            // forEach con lambda (->) para imprimir el historial sin repetir
            redVial.getHistorialAlertas().forEach(h -> sb.append("• ").append(h).append("\n"));
        }

        areaBitacora.setText(sb.toString());
        panelMapa.repaint();
    }
}
