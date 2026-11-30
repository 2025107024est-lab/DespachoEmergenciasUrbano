package emergencias_juliaca;

import java.util.*;

public class RedVialJuliaca { // Clase motor: ejecuta Dijkstra y gestiona colecciones

    // Colecciones (List y Set)
    private final List<Zona> zonas = new ArrayList<>();               // Lista (ArrayList): guarda las zonas de Juliaca
    private final List<Via> vias = new ArrayList<>();                 // Lista (ArrayList): guarda las avenidas
    private final List<Zona> rutaOptima = new ArrayList<>();          // Lista (ArrayList): guarda la ruta ganadora
    private final Set<String> avenidasBloqueadas = new HashSet<>();     // Conjunto (HashSet): calles cerradas en O(1)
    private final Set<String> historialAlertas = new LinkedHashSet<>(); // Conjunto (LinkedHashSet): últimas 4 alertas

    // Atributos de estado
    private Zona zonaEmergenciaActual; // Atributo: lugar de la emergencia activa
    private Zona unidadDespachada;      // Atributo: base elegida (Bomberos/Serenazgo)
    private int tiempoMinimoTotal = -1; // Atributo: tiempo óptimo en minutos

    private record NodoDistancia(Zona zona, int distancia) {} // Clase interna: une zona y tiempo para la cola

    public RedVialJuliaca() { // Constructor: carga las zonas y vías de Juliaca
        Via.cargarRedJuliaca(zonas, vias);
    }

    public void despacharUnidadMasCercana(Zona destino) { // Método (void): calcula ruta más rápida con Dijkstra
        this.zonaEmergenciaActual = destino;
        this.rutaOptima.clear();
        this.unidadDespachada = null;
        this.tiempoMinimoTotal = Integer.MAX_VALUE;

        for (Zona base : zonas) { // Recorre zonas buscando bases de emergencia
            if (!base.esBaseEmergencia()) continue;

            Map<Zona, Integer> dist = new HashMap<>(); // Mapa: menor tiempo hacia cada zona
            Map<Zona, Zona> previo = new HashMap<>();  // Mapa: guarda la zona anterior del camino
            Set<Zona> visitados = new HashSet<>();     // Conjunto (HashSet): zonas ya evaluadas en O(1)
            Queue<NodoDistancia> cola = new PriorityQueue<>( // Cola de prioridad: saca menor tiempo en O(log n)
                    Comparator.comparingInt(NodoDistancia::distancia) // Comparador: ordena de menor a mayor minuto
            );

            zonas.forEach(z -> dist.put(z, Integer.MAX_VALUE)); // Lambda (->): inicia tiempos en infinito
            dist.put(base, 0);
            cola.offer(new NodoDistancia(base, 0)); // offer(): inserta la base inicial en la cola

            while (!cola.isEmpty()) {
                Zona u = cola.poll().zona(); // poll(): extrae la zona más cercana
                if (!visitados.add(u) || u.equals(destino)) continue; // add(): omite si ya fue visitada

                for (Via via : vias) {
                    if (avenidasBloqueadas.contains(via.getNombreAvenida())) continue; // contains(): consulta bloqueo O(1)

                    Zona vecino = via.getOrigen().equals(u) ? via.getDestino() // Obtiene zona vecina (doble sentido)
                            : via.getDestino().equals(u) ? via.getOrigen() : null;

                    if (vecino != null && !visitados.contains(vecino)) {
                        int nuevaDist = dist.get(u) + via.getMinutos();
                        if (nuevaDist < dist.get(vecino)) {
                            dist.put(vecino, nuevaDist);
                            previo.put(vecino, u);
                            cola.offer(new NodoDistancia(vecino, nuevaDist)); // offer(): actualiza prioridad en la cola
                        }
                    }
                }
            }

            if (dist.get(destino) < tiempoMinimoTotal) { // Guarda esta base si mejora el tiempo récord
                tiempoMinimoTotal = dist.get(destino);
                unidadDespachada = base;
                reconstruirRuta(previo, base, destino); // Llama al método privado para armar el recorrido
            }
        }

        if (unidadDespachada != null) {
            registrarAlerta(unidadDespachada + " -> " + destino + " (" + tiempoMinimoTotal + " min)");
        } else {
            tiempoMinimoTotal = -1; // Indica zona aislada por bloqueos
        }
    }

    private void reconstruirRuta(Map<Zona, Zona> previo, Zona origen, Zona destino) { // Método privado: invierte ruta con pila
        Deque<Zona> pila = new ArrayDeque<>(); // Pila (ArrayDeque): estructura LIFO en O(1)
        for (Zona paso = destino; paso != null; paso = previo.get(paso)) {
            pila.push(paso); // push(): apila desde el destino hacia la base
            if (paso.equals(origen)) break;
        }
        rutaOptima.clear();
        while (!pila.isEmpty()) rutaOptima.add(pila.pop()); // pop(): desapila en orden correcto
    }

    private void registrarAlerta(String alerta) { // Método privado: guarda últimas 4 alertas sin repetir
        historialAlertas.remove(alerta); // Quita si ya existía para moverla al final
        historialAlertas.add(alerta);    // add(): inserta al final manteniendo orden
        if (historialAlertas.size() > 4) {
            Iterator<String> it = historialAlertas.iterator(); // Iterator: cursor seguro para eliminar
            it.next();
            it.remove(); // Elimina la alerta más antigua
        }
    }

    public void alternarBloqueoVia(Via via) { // Método (void): abre o cierra calle y recalcula ruta
        via.setBloqueada(!via.isBloqueada());
        if (via.isBloqueada()) avenidasBloqueadas.add(via.getNombreAvenida());
        else avenidasBloqueadas.remove(via.getNombreAvenida());
        if (zonaEmergenciaActual != null) despacharUnidadMasCercana(zonaEmergenciaActual);
    }

    public void limpiarTodosLosBloqueos() { // Método (void): abre todas las calles y limpia el Set
        vias.forEach(v -> v.setBloqueada(false)); // Lambda (->): desbloquea cada vía
        avenidasBloqueadas.clear();               // clear(): vacía el conjunto de bloqueos
        if (zonaEmergenciaActual != null) despacharUnidadMasCercana(zonaEmergenciaActual);
    }

    public long contarViasOperativas() { // Función (retorna long): cuenta vías libres con Stream
        return vias.stream().filter(v -> !v.isBloqueada()).count();
    }

    // Funciones getters: devuelven atributos privados a la interfaz gráfica
    public List<Zona> getZonas() { return zonas; }
    public List<Via> getVias() { return vias; }
    public List<Zona> getRutaOptima() { return rutaOptima; }
    public Zona getZonaEmergenciaActual() { return zonaEmergenciaActual; }
    public Zona getUnidadDespachada() { return unidadDespachada; }
    public int getTiempoMinimoTotal() { return tiempoMinimoTotal; }
    public Set<String> getHistorialAlertas() { return historialAlertas; }
}