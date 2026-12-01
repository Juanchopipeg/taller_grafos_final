import java.util.*;
import java.util.function.Function;

/** DFS, BFS y Dijkstra, segun la guia EjercicioRecorridos.md */
public class Recorridos {

    // Vecinos en lista de adyacencia (orden de insercion de las aristas)
    public static <E> Function<Nodo<E>, List<Nodo<E>>> vecinos(Grafo_LA<E> g) {
        return n -> {
            List<Nodo<E>> r = new ArrayList<>();
            for (Grafo_LA.Arista<E> a : g.obtenerVecinos(n)) r.add(a.getDestino());
            return r;
        };
    }

    // Vecinos en matriz de adyacencia (orden de las columnas)
    public static <E> Function<Nodo<E>, List<Nodo<E>>> vecinos(Grafo_MA<E> g) {
        return n -> {
            List<Nodo<E>> r = new ArrayList<>();
            for (Nodo<E> m : g.obtenerNodos())
                if (g.existeArista(n, m)) r.add(m);
            return r;
        };
    }

    public static <E> List<E> dfs(Nodo<E> inicio, Function<Nodo<E>, List<Nodo<E>>> vecinos) {
        List<E> orden = new ArrayList<>();
        dfs(inicio, vecinos, new HashSet<>(), orden);
        return orden;
    }

    private static <E> void dfs(Nodo<E> actual, Function<Nodo<E>, List<Nodo<E>>> vecinos,
                                Set<Nodo<E>> visitados, List<E> orden) {
        visitados.add(actual);
        orden.add(actual.getDato());
        for (Nodo<E> v : vecinos.apply(actual))
            if (!visitados.contains(v)) dfs(v, vecinos, visitados, orden);
    }

    public static <E> List<E> bfs(Nodo<E> inicio, Function<Nodo<E>, List<Nodo<E>>> vecinos) {
        List<E> orden = new ArrayList<>();
        Queue<Nodo<E>> cola = new ArrayDeque<>();
        Set<Nodo<E>> visitados = new HashSet<>();
        visitados.add(inicio);
        cola.add(inicio);
        while (!cola.isEmpty()) {
            Nodo<E> actual = cola.poll();
            orden.add(actual.getDato());
            for (Nodo<E> v : vecinos.apply(actual))
                if (visitados.add(v)) cola.add(v); // se marca al encolar
        }
        return orden;
    }

    private record NodoDistancia<E>(Nodo<E> nodo, double distancia) {}

    public record Resultado<E>(Map<Nodo<E>, Double> distancias,
                               Map<Nodo<E>, Nodo<E>> predecesores) {}

    public static <E> Resultado<E> dijkstra(Grafo_LA<E> g, Nodo<E> origen) {
        Map<Nodo<E>, Double> dist = new LinkedHashMap<>();
        Map<Nodo<E>, Nodo<E>> pred = new HashMap<>();

        // Validar nodos y pesos antes de empezar
        for (Nodo<E> n : g.obtenerNodos()) {
            dist.put(n, Double.POSITIVE_INFINITY);
            for (Grafo_LA.Arista<E> a : g.obtenerVecinos(n))
                if (a.getPeso() < 0)
                    throw new IllegalArgumentException("Dijkstra no admite pesos negativos");
        }
        if (!dist.containsKey(origen))
            throw new IllegalArgumentException("Origen inexistente");

        PriorityQueue<NodoDistancia<E>> cola = new PriorityQueue<>(
            Comparator.comparingDouble((NodoDistancia<E> nd) -> nd.distancia()));
        dist.put(origen, 0.0);
        cola.add(new NodoDistancia<>(origen, 0.0));

        while (!cola.isEmpty()) {
            NodoDistancia<E> actual = cola.poll();
            Nodo<E> u = actual.nodo();
            if (actual.distancia() > dist.get(u)) continue; // entrada obsoleta
            for (Grafo_LA.Arista<E> a : g.obtenerVecinos(u)) {
                Nodo<E> v = a.getDestino();
                double nueva = dist.get(u) + a.getPeso();
                if (nueva < dist.get(v)) {
                    dist.put(v, nueva);
                    pred.put(v, u);
                    cola.add(new NodoDistancia<>(v, nueva));
                }
            }
            StringBuilder s = new StringBuilder("  Procesado " + u.getDato() + ":");
            dist.forEach((n, d) -> s.append(" ").append(n.getDato()).append("=")
                .append(d.isInfinite() ? "INF" : String.valueOf(d.intValue())));
            System.out.println(s);
        }
        return new Resultado<>(dist, pred);
    }

    public static <E> List<E> camino(Nodo<E> origen, Nodo<E> destino,
                                     Map<Nodo<E>, Nodo<E>> pred) {
        LinkedList<E> camino = new LinkedList<>();
        for (Nodo<E> n = destino; n != null; n = pred.get(n)) {
            camino.addFirst(n.getDato());
            if (n.equals(origen)) return camino;
        }
        return Collections.emptyList();
    }
}
