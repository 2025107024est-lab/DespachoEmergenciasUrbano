package emergencias_juliaca;

import javax.swing.SwingUtilities;

/* Clase principal que sirve como punto de entrada de la aplicación */
public class Main {

    public static void main(String[] args) {
        // Lambda (->) que inicia la interfaz gráfica en el hilo de eventos de Swing
        SwingUtilities.invokeLater(() -> new VentanaDespacho().setVisible(true));
    }
}