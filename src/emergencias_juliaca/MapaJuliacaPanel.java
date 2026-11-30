package emergencias_juliaca;

import java.awt.*;
import java.util.List;
import javax.swing.JPanel;

/* Clase gráfica que dibuja el mapa de zonas de Juliaca, avenidas y la ruta óptima de Dijkstra */
public class MapaJuliacaPanel extends JPanel {

    private final RedVialJuliaca redVial; // Atributo que conecta el mapa con el motor de Dijkstra

    public MapaJuliacaPanel(RedVialJuliaca redVial) {
        this.redVial = redVial;
        setBackground(new Color(238, 242, 248));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Título superior del mapa
        g2.setColor(new Color(23, 32, 51));
        g2.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2.drawString("MAPA DE RESPUESTA RÁPIDA - JULIACA (Algoritmo de Dijkstra + PriorityQueue)", 20, 28);

        List<Zona> ruta = redVial.getRutaOptima();

        // 1. DIBUJO DE TODAS LAS AVENIDAS (ARISTAS)
        for (Via via : redVial.getVias()) {
            int x1 = via.getOrigen().getX();
            int y1 = via.getOrigen().getY();
            int x2 = via.getDestino().getX();
            int y2 = via.getDestino().getY();

            boolean perteneceARuta = esTramoDeRutaOptima(via, ruta);

            if (via.isBloqueada()) {
                g2.setColor(new Color(180, 40, 40)); // Rojo punteado si la avenida está cerrada
                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{6}, 0));
            } else if (perteneceARuta) {
                g2.setColor(new Color(13, 148, 88)); // Verde brillante si es la ruta elegida por Dijkstra
                g2.setStroke(new BasicStroke(5.0f));
            } else {
                g2.setColor(new Color(165, 175, 195)); // Gris normal para calles disponibles
                g2.setStroke(new BasicStroke(2.2f));
            }
            g2.drawLine(x1, y1, x2, y2);

            // Etiqueta del tiempo en minutos en el punto medio de la calle
            int mx = (x1 + x2) / 2;
            int my = (y1 + y2) / 2;
            g2.setFont(new Font("Monospaced", Font.BOLD, 11));
            g2.setColor(via.isBloqueada() ? Color.RED : new Color(40, 50, 70));
            String etiqueta = via.isBloqueada() ? "CERRADA" : via.getMinutos() + "m";
            g2.drawString(etiqueta, mx - 12, my - 4);
        }

        // 2. DIBUJO DE TODAS LAS ZONAS Y BASES (VÉRTICES)
        for (Zona z : redVial.getZonas()) {
            int r = 18;
            Color colorNodo;
            if (z.equals(redVial.getZonaEmergenciaActual())) {
                colorNodo = new Color(220, 38, 38);   // Rojo intenso: punto de emergencia
            } else if (z.getTipoUnidad().equals("BOMBEROS")) {
                colorNodo = new Color(217, 119, 6);   // Naranja: Compañía de Bomberos
            } else if (z.getTipoUnidad().equals("SERENAZGO")) {
                colorNodo = new Color(29, 78, 216);   // Azul: Base de Serenazgo
            } else if (ruta.contains(z)) {
                colorNodo = new Color(13, 148, 88);   // Verde: intersección crítica del recorrido
            } else {
                colorNodo = new Color(71, 85, 105);   // Gris oscuro: intersección normal
            }

            g2.setColor(colorNodo);
            g2.fillOval(z.getX() - r, z.getY() - r, r * 2, r * 2);

            // Halo dorado alrededor de la unidad que ganó el despacho
            if (z.equals(redVial.getUnidadDespachada())) {
                g2.setColor(new Color(250, 204, 21));
                g2.setStroke(new BasicStroke(3.5f));
                g2.drawOval(z.getX() - r - 4, z.getY() - r - 4, (r + 4) * 2, (r + 4) * 2);
            }

            // Sigla dentro del círculo
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            String sigla = z.getTipoUnidad().equals("BOMBEROS") ? "BOM"
                    : z.getTipoUnidad().equals("SERENAZGO") ? "SER" : z.getId();
            g2.drawString(sigla, z.getX() - 12, z.getY() + 4);

            // Nombre de la zona debajo del círculo
            g2.setColor(new Color(15, 23, 42));
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.drawString(z.getNombre(), z.getX() - 45, z.getY() + 31);
        }

        // 3. LEYENDA INFERIOR DEL MAPA
        dibujarLeyenda(g2);
    }

    // Función que verifica si una vía une dos nodos consecutivos de la ruta óptima
    private boolean esTramoDeRutaOptima(Via via, List<Zona> ruta) {
        for (int i = 0; i < ruta.size() - 1; i++) {
            Zona a = ruta.get(i);
            Zona b = ruta.get(i + 1);
            if ((via.getOrigen().equals(a) && via.getDestino().equals(b)) ||
                    (via.getOrigen().equals(b) && via.getDestino().equals(a))) {
                return true;
            }
        }
        return false;
    }

    private void dibujarLeyenda(Graphics2D g2) {
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.setColor(new Color(217, 119, 6));  g2.fillOval(20, 475, 12, 12);
        g2.setColor(Color.DARK_GRAY);         g2.drawString("Bomberos", 38, 486);

        g2.setColor(new Color(29, 78, 216));  g2.fillOval(115, 475, 12, 12);
        g2.setColor(Color.DARK_GRAY);         g2.drawString("Serenazgo", 133, 486);

        g2.setColor(new Color(220, 38, 38));  g2.fillOval(215, 475, 12, 12);
        g2.setColor(Color.DARK_GRAY);         g2.drawString("Alerta Activa", 233, 486);

        g2.setColor(new Color(13, 148, 88));  g2.fillRect(325, 479, 20, 5);
        g2.setColor(Color.DARK_GRAY);         g2.drawString("Ruta Óptima (Dijkstra)", 352, 486);
    }
}