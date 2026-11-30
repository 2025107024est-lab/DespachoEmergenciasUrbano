package emergencias_juliaca;

import java.util.List;

/* Clase modelo que representa una avenida (arista) y carga la red vial de Juliaca */
public class Via {

    // Atributos privados de cada avenida
    private final String nombreAvenida;
    private final Zona origen;
    private final Zona destino;
    private final int minutos;
    private boolean bloqueada;

    // Constructor que crea una vía abierta entre dos zonas
    public Via(String nombreAvenida, Zona origen, Zona destino, int minutos) {
        this.nombreAvenida = nombreAvenida;
        this.origen = origen;
        this.destino = destino;
        this.minutos = minutos;
        this.bloqueada = false;
    }

    // Funciones getters y método setter de bloqueo
    public String getNombreAvenida() { return nombreAvenida; }
    public Zona getOrigen() { return origen; }
    public Zona getDestino() { return destino; }
    public int getMinutos() { return minutos; }
    public boolean isBloqueada() { return bloqueada; }
    public void setBloqueada(boolean bloqueada) { this.bloqueada = bloqueada; }

    // Función fábrica que construye y devuelve la red inicial de zonas y vías de Juliaca
    public static void cargarRedJuliaca(List<Zona> zonas, List<Via> vias) {
        Zona z1 = new Zona("Z1", "Cía. Bomberos San Román", "BOMBEROS", 340, 220);
        Zona z2 = new Zona("Z2", "Base Serenazgo Zarumilla", "SERENAZGO", 430, 310);
        Zona z3 = new Zona("Z3", "Puesto Serenazgo Salida Cusco", "SERENAZGO", 250, 80);
        Zona z4 = new Zona("Z4", "Plaza de Armas", "INTERSECCION", 360, 290);
        Zona z5 = new Zona("Z5", "Aeropuerto Inca Manco Cápac", "INTERSECCION", 110, 140);
        Zona z6 = new Zona("Z6", "Óvalo Salida a Puno", "INTERSECCION", 520, 430);
        Zona z7 = new Zona("Z7", "Salida a Lampa", "INTERSECCION", 130, 280);
        Zona z8 = new Zona("Z8", "Mercado Túpac Amaru", "INTERSECCION", 540, 230);
        Zona z9 = new Zona("Z9", "Salida a Huancané", "INTERSECCION", 620, 120);

        zonas.addAll(List.of(z1, z2, z3, z4, z5, z6, z7, z8, z9));

        vias.addAll(List.of(
                new Via("Av. Independencia", z3, z5, 4),
                new Via("Av. Circunvalación Norte", z3, z1, 5),
                new Via("Av. Circunvalación Este", z3, z9, 6),
                new Via("Av. Aeropuerto", z5, z7, 5),
                new Via("Jr. Jáuregui", z5, z1, 4),
                new Via("Av. Tacna", z7, z4, 4),
                new Via("Jr. Bolívar", z1, z4, 2),
                new Via("Av. El Maestro", z1, z8, 4),
                new Via("Av. Triunfo", z8, z9, 4),
                new Via("Av. Huancané", z4, z8, 3),
                new Via("Av. Normal", z4, z2, 2),
                new Via("Av. Circunvalación Sur", z7, z6, 7),
                new Via("Av. Mártires 4 de Noviembre", z2, z6, 5),
                new Via("Av. Bajada", z8, z6, 6)
        ));
    }

    @Override
    public String toString() {
        return nombreAvenida + " (" + origen + " <-> " + destino + ")";
    }
}
