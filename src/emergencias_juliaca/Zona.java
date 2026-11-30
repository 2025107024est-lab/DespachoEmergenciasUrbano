package emergencias_juliaca;

import java.util.Objects;

/* Clase modelo que representa una zona o base de emergencia en Juliaca (vértice) */
public class Zona {

    // Atributos privados de cada zona
    private final String id;
    private final String nombre;
    private final String tipoUnidad; // "BOMBEROS", "SERENAZGO" o "INTERSECCION"
    private final int x, y;          // Coordenadas en el mapa gráfico

    // Constructor que inicializa la zona
    public Zona(String id, String nombre, String tipoUnidad, int x, int y) {
        this.id = id;
        this.nombre = nombre;
        this.tipoUnidad = tipoUnidad;
        this.x = x;
        this.y = y;
    }

    // Funciones getters para leer los atributos
    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTipoUnidad() { return tipoUnidad; }
    public int getX() { return x; }
    public int getY() { return y; }

    // Función que verifica si en esta zona hay una estación de respuesta
    public boolean esBaseEmergencia() {
        return tipoUnidad.equals("BOMBEROS") || tipoUnidad.equals("SERENAZGO");
    }

    // Funciones sobrescritas para que HashSet identifique zonas únicas por ID
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Zona)) return false;
        return id.equals(((Zona) o).id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() { return nombre; }
}
