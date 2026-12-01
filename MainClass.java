import java.util.*;

public class MainClass {

    public static void main(String[] args) {
        redSocial();
        conectividad();
        rutasDeEnvio();
    }

    // Caso 1: no dirigido, sin etiquetas -> lista de adyacencia (grafo disperso)
    static void redSocial() {
        System.out.println("=== CASO 1: Red social (no dirigido, sin etiquetas) ===");
        Grafo_LA<String> g = new Grafo_LA<>(false);
        String[] nombres = {"Ana", "Bruno", "Carla", "Diego", "Elena", "Felipe"};
        List<Nodo<String>> p = new ArrayList<>();
        for (int i = 0; i < nombres.length; i++) p.add(g.agregarNodo(i, nombres[i]));
        int[][] amistades = {{0,1},{0,2},{1,3},{2,3},{2,4},{3,5},{4,5}};
        for (int[] a : amistades) g.agregarArista(p.get(a[0]), p.get(a[1]));

        // Se imprime sin el peso 1.0 interno, porque el grafo no tiene etiquetas
        for (Nodo<String> n : g.obtenerNodos()) {
            List<String> v = new ArrayList<>();
            for (Grafo_LA.Arista<String> a : g.obtenerVecinos(n)) v.add(a.getDestino().getDato());
            System.out.println(n.getDato() + " -> " + String.join(", ", v));
        }
        System.out.println("DFS desde Ana: " + Recorridos.dfs(p.get(0), Recorridos.vecinos(g)));
        System.out.println("BFS desde Ana: " + Recorridos.bfs(p.get(0), Recorridos.vecinos(g)));
        System.out.println();
    }

    static final String[] CIUDADES = {"Cali", "Palmira", "Buga", "Tulua", "Armenia"};
    // {origen, destino, costo en miles de pesos}
    static final int[][] RUTAS = {
        {0,1,30}, {0,2,90}, {1,2,40}, {2,3,25}, {2,4,120}, {3,4,65}, {4,0,150}
    };

    // Caso 2: dirigido, sin etiquetas -> matriz de adyacencia
    static void conectividad() {
        System.out.println("=== CASO 2: Conectividad entre ciudades (dirigido, sin etiquetas) ===");
        Grafo_MA<String> g = new Grafo_MA<>(true);
        List<Nodo<String>> c = new ArrayList<>();
        for (int i = 0; i < CIUDADES.length; i++) c.add(g.agregarNodo(i, CIUDADES[i]));
        for (int[] r : RUTAS) g.agregarArista(c.get(r[0]), c.get(r[1]));

        // Se imprime como matriz 0/1, porque el grafo no tiene etiquetas
        System.out.printf("%8s", "");
        for (Nodo<String> n : c) System.out.printf("%9s", n.getDato());
        System.out.println();
        for (Nodo<String> u : c) {
            System.out.printf("%-8s", u.getDato());
            for (Nodo<String> v : c) System.out.printf("%9d", g.existeArista(u, v) ? 1 : 0);
            System.out.println();
        }
        System.out.println("DFS desde Cali: " + Recorridos.dfs(c.get(0), Recorridos.vecinos(g)));
        System.out.println("BFS desde Cali: " + Recorridos.bfs(c.get(0), Recorridos.vecinos(g)));
        System.out.println();
    }

    // Caso 3: dirigido, con etiquetas (costos) -> lista de adyacencia
    static void rutasDeEnvio() {
        System.out.println("=== CASO 3: Rutas de envio y costos (dirigido, con etiquetas) ===");
        Grafo_LA<String> g = new Grafo_LA<>(true);
        List<Nodo<String>> c = new ArrayList<>();
        for (int i = 0; i < CIUDADES.length; i++) c.add(g.agregarNodo(i, CIUDADES[i]));
        for (int[] r : RUTAS) g.agregarArista(c.get(r[0]), c.get(r[1]), r[2]);

        g.mostrarGrafo();
        System.out.println("DFS desde Cali: " + Recorridos.dfs(c.get(0), Recorridos.vecinos(g)));
        System.out.println("BFS desde Cali: " + Recorridos.bfs(c.get(0), Recorridos.vecinos(g)));
        System.out.println("Dijkstra desde Cali:");
        Recorridos.Resultado<String> r = Recorridos.dijkstra(g, c.get(0));
        for (Nodo<String> destino : c)
            System.out.println("Cali -> " + destino.getDato() + ": costo "
                + r.distancias().get(destino) + ", camino "
                + Recorridos.camino(c.get(0), destino, r.predecesores()));
    }
}
