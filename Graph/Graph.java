package AlgoritmTask.Graph;

import java.util.*;

public class Graph {

    /** «Бесконечность» для расстояний — половина максимума long, чтобы не было переполнения при сложении. */
    public static final long INF = Long.MAX_VALUE / 2;

    /** Ребро взвешенного графа. */
    private record Edge(String from, String to, int w) {}

    public static void bfs(Map<String, List<String>> graph, String start) {
        Set<String> visited = new HashSet<>();
        Queue queue = new Queue();

        visited.add(start);
        queue.put(start);

        while (!queue.isEmpty()) {
            String vertex = queue.poll();
            System.out.print(vertex + " ");

            for (String neighbor : graph.getOrDefault(vertex, Collections.emptyList())) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.put(neighbor);
                }
            }
        }
    }

    public static void dfsIterative(Map<String, List<String>> graph, String start) {
        Set<String> visited = new HashSet<>();
        Stack stack = new Stack();

        stack.push(start);

        while (!stack.isEmpty()) {
            String vertex = stack.pop();
            if (!visited.contains(vertex)) {
                visited.add(vertex);
                System.out.print(vertex + " ");

                List<String> neighbors = graph.getOrDefault(vertex, Collections.emptyList());
                for (int i = neighbors.size() - 1; i >= 0; i--) {
                    String neighbor = neighbors.get(i);
                    if (!visited.contains(neighbor)) {
                        stack.push(neighbor);
                    }
                }
            }
        }
    }

    public static Map<String, Integer> dijkstraDistances(
            Map<String, Map<String, Integer>> graph, String start) {

        Map<String, Integer> dist = new HashMap<>();
        PriorityQueue<Map.Entry<String, Integer>> pq = new PriorityQueue<>(Map.Entry.comparingByValue());

        dist.put(start, 0);
        pq.add(Map.entry(start, 0));

        while (!pq.isEmpty()) {
            Map.Entry<String, Integer> current = pq.poll();
            String vertex = current.getKey();
            int currentDist = current.getValue();

            // устаревшая запись — пропускаем
            if (currentDist > dist.getOrDefault(vertex, Integer.MAX_VALUE)) continue;

            for (Map.Entry<String, Integer> edge :
                    graph.getOrDefault(vertex, Collections.emptyMap()).entrySet()) {
                String neighbor = edge.getKey();
                int weight = edge.getValue();
                int newDist = currentDist + weight;

                if (newDist < dist.getOrDefault(neighbor, Integer.MAX_VALUE)) {
                    dist.put(neighbor, newDist);
                    pq.add(Map.entry(neighbor, newDist));
                }
            }
        }
        return dist;
    }


    public static void tsg(Map<String, List<String>> originalGraph) {
        // 1. Копия графа
        Map<String, List<String>> graph = new TreeMap<>();
        for (var e : originalGraph.entrySet()) {
            graph.put(e.getKey(), new ArrayList<>(e.getValue()));
        }

        // 2. Входящие степени
        Map<String, Integer> inDegree = new TreeMap<>();
        for (String v : graph.keySet()) inDegree.put(v, 0);
        for (List<String> neighbors : graph.values()) {
            for (String n : neighbors) {
                inDegree.merge(n, 1, Integer::sum);
            }
        }

        // 3. Очередь с приоритетом по алфавиту
        PriorityQueue<String> queue = new PriorityQueue<>();
        for (var e : inDegree.entrySet()) {
            if (e.getValue() == 0) queue.add(e.getKey());
        }

        List<String> result = new ArrayList<>();

        // 4. Основной цикл
        while (!queue.isEmpty()) {
            String v = queue.poll();
            result.add(v);
            for (String neighbor : graph.getOrDefault(v, List.of())) {
                int deg = inDegree.merge(neighbor, -1, Integer::sum);
                if (deg == 0) queue.add(neighbor);
            }
        }

        if (result.size() != inDegree.size()) {
            throw new IllegalStateException("Граф содержит цикл");
        }
        Collections.reverse(result);
        System.out.println("Подсортировка: " + result);
    }

    public static Map<String, Map<String, Integer>> PMST(
            Map<String, Map<String, Integer>> graph, String start) {

        Map<String, Map<String, Integer>> result = new HashMap<>();

        if (!graph.containsKey(start)) {
            throw new IllegalArgumentException("Стартовая вершина отсутствует в графе: " + start);
        }

        Set<String> visited = new HashSet<>();
        visited.add(start);

        Map<String, Map<String, Integer>> heap = new HashMap<>();
        heap.put(start, new HashMap<>(graph.getOrDefault(start, Map.of())));

        while (visited.size() <= graph.size()) {
            String bestFrom = null;
            String bestTo = null;
            int bestWeight = Integer.MAX_VALUE;

            // линейно ищем минимальное ребро из фронтира
            for (Map.Entry<String, Map<String, Integer>> entry : heap.entrySet()) {
                String from = entry.getKey();
                for (Map.Entry<String, Integer> edge : entry.getValue().entrySet()) {
                    String to = edge.getKey();
                    int w = edge.getValue();

                    if (visited.contains(to)) continue;   // уже в MST
                    if (w < bestWeight) {
                        bestWeight = w;
                        bestFrom = from;
                        bestTo = to;
                    }
                }
            }

            // фронтир пуст, а вершины ещё остались → граф несвязный
            if (bestTo == null) {
                throw new IllegalStateException("Граф несвязный — MST не существует");
            }

            // добавляем ребро в результат
            result.computeIfAbsent(bestFrom, k -> new HashMap<>())
                    .put(bestTo, bestWeight);

            // помечаем вершину посещённой
            visited.add(bestTo);

            // добавляем её рёбра в фронтир
            heap.computeIfAbsent(bestTo, k -> new HashMap<>())
                    .putAll(graph.getOrDefault(bestTo, Map.of()));

            // чистим heap от рёбер в уже посещённые вершины (опционально, для чистоты)
            for (Map<String, Integer> edges : heap.values()) {
                edges.keySet().removeIf(visited::contains);
            }
        }

        return result;
    }

    static Map<String, Map<String, Integer>> kruskal(Map<String, Map<String, Integer>> graph) {
        // 1) собрать все вершины
        Set<String> allNodes = new HashSet<>();
        for (var e : graph.entrySet()) {
            allNodes.add(e.getKey());
            allNodes.addAll(e.getValue().keySet());
        }

        // 2) собрать рёбра (по одному на неориентированную пару)
        List<Edge> edges = new ArrayList<>();
        for (var e : graph.entrySet()) {
            String from = e.getKey();
            for (var ed : e.getValue().entrySet()) {
                String to = ed.getKey();
                if (from.equals(to)) continue;                    // петли не нужны
                if (from.compareTo(to) >= 0) continue;            // избегаем дублей from→to / to→from
                edges.add(new Edge(from, to, ed.getValue()));
            }
        }

        // 3) отсортировать по весу
        edges.sort(Comparator.comparingInt(Edge::w));

        // 4) DSU
        Map<String, String> parent = new HashMap<>();
        Map<String, Integer> rank = new HashMap<>();
        for (String v : allNodes) { parent.put(v, v); rank.put(v, 0); }

        // find с path compression
        java.util.function.Function<String, String> find = v -> {
            String root = v;
            while (!parent.get(root).equals(root)) root = parent.get(root);
            // сжатие
            String cur = v;
            while (!parent.get(cur).equals(root)) {
                String next = parent.get(cur);
                parent.put(cur, root);
                cur = next;
            }
            return root;
        };

        // union by rank
        java.util.function.BiFunction<String, String, Boolean> union = (a, b) -> {
            String ra = find.apply(a), rb = find.apply(b);
            if (ra.equals(rb)) return false;
            int raRank = rank.get(ra), rbRank = rank.get(rb);
            if (raRank < rbRank) { String t = ra; ra = rb; rb = t; }
            parent.put(rb, ra);
            if (raRank == rbRank) rank.put(ra, raRank + 1);
            return true;
        };

        Map<String, Map<String, Integer>> result = new HashMap<>();
        int used = 0;
        for (Edge e : edges) {
            if (union.apply(e.from(), e.to())) {
                result.computeIfAbsent(e.from(), k -> new HashMap<>()).put(e.to(), e.w());
                if (++used == allNodes.size() - 1) break;
            }
        }

        // 6) проверка связности
        if (used != allNodes.size() - 1)
            throw new IllegalStateException("Граф несвязный — MST не существует");

        return result;
    }

    public static Map<String, Long> bellmanFord(
            Map<String, Map<String, Integer>> graph, String start) {

        // 1. Собрать все вершины (включая те, что есть только как цели рёбер)
        Set<String> vertices = new TreeSet<>();
        vertices.addAll(graph.keySet());
        for (Map<String, Integer> neighbors : graph.values()) {
            vertices.addAll(neighbors.keySet());
        }
        if (!vertices.contains(start)) {
            throw new IllegalArgumentException("Стартовая вершина отсутствует в графе: " + start);
        }

        // 2. Собрать все рёбра в список
        List<Edge> edges = new ArrayList<>();
        for (var e : graph.entrySet()) {
            for (var ed : e.getValue().entrySet()) {
                edges.add(new Edge(e.getKey(), ed.getKey(), ed.getValue()));
            }
        }

        // 3. Инициализация расстояний
        Map<String, Long> dist = new HashMap<>();
        for (String v : vertices) dist.put(v, INF);
        dist.put(start, 0L);

        // 4. Основной цикл: |V| - 1 итераций
        for (int i = 0; i < vertices.size() - 1; i++) {
            boolean updated = false;
            for (Edge e : edges) {
                long du = dist.get(e.from());
                if (du == INF) continue;
                long nd = du + e.w();
                if (nd < dist.get(e.to())) {
                    dist.put(e.to(), nd);
                    updated = true;
                }
            }
            if (!updated) break; // ранний выход
        }

        // 5. Проверка на цикл отрицательного веса
        for (Edge e : edges) {
            long du = dist.get(e.from());
            if (du != INF && du + e.w() < dist.get(e.to())) {
                throw new IllegalStateException(
                        "Граф содержит цикл отрицательного веса, достижимый из " + start);
            }
        }
        return dist;
    }
    
    public static Map<String, Map<String, Long>> floydWarshall(
            Map<String, Map<String, Integer>> graph) {

        // 1. Собрать все вершины (включая те, что встречаются только как цели)
        Set<String> vertices = new TreeSet<>();
        vertices.addAll(graph.keySet());
        for (Map<String, Integer> neighbors : graph.values()) {
            vertices.addAll(neighbors.keySet());
        }

        List<String> vList = new ArrayList<>(vertices);
        int n = vList.size();
        Map<String, Integer> index = new HashMap<>();
        for (int i = 0; i < n; i++) index.put(vList.get(i), i);

        // 2. Инициализация матрицы расстояний
        long[][] dist = new long[n][n];
        for (int i = 0; i < n; i++) {
            Arrays.fill(dist[i], INF);
            dist[i][i] = 0;                       // расстояние до себя = 0
        }
        for (var e : graph.entrySet()) {
            int from = index.get(e.getKey());
            for (var ed : e.getValue().entrySet()) {
                int to = index.get(ed.getKey());
                dist[from][to] = Math.min(dist[from][to], ed.getValue());
            }
        }

        // 3. Основной тройной цикл
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                if (dist[i][k] == INF) continue;      // оптимизация: нет пути i→k
                for (int j = 0; j < n; j++) {
                    if (dist[k][j] == INF) continue;  // оптимизация: нет пути k→j
                    long nd = dist[i][k] + dist[k][j];
                    if (nd < dist[i][j]) {
                        dist[i][j] = nd;
                    }
                }
            }
        }

        // 4. Проверка на отрицательный цикл
        for (int i = 0; i < n; i++) {
            if (dist[i][i] < 0) {
                throw new IllegalStateException(
                        "Граф содержит цикл отрицательного веса (вершина "
                                + vList.get(i) + ")");
            }
        }

        // 5. Упаковка обратно в Map<String, Map<String, Long>>
        Map<String, Map<String, Long>> result = new TreeMap<>();
        for (int i = 0; i < n; i++) {
            Map<String, Long> row = new TreeMap<>();
            for (int j = 0; j < n; j++) {
                row.put(vList.get(j), dist[i][j]);
            }
            result.put(vList.get(i), row);
        }
        return result;
    }

    static void main() {
        // Входные данные — ваш граф
        Map<String, List<String>> graph = Map.of(
                "A", List.of("B", "D", "E"),
                "B", List.of("A", "C", "D", "E"),
                "C", List.of("B", "F"),
                "D", List.of("A", "B"),
                "E", List.of("A", "B", "F"),
                "F", List.of("C", "E", "G", "H"),
                "G", List.of("F", "H"),
                "H", List.of("F", "G")
        );

        Map<String, List<String>> graph1 = Map.of(
                "A", List.of(),
                "B", List.of("A"),
                "C", List.of("D", "B"),
                "D", List.of(),
                "F", List.of("C", "D")
        );

        Map<String, Map<String, Integer>> graph2 = Map.of(
                "A", Map.of("B", 4, "C", 2),
                "B", Map.of("C", 5, "D", 10),
                "C", Map.of("E", 3),
                "D", Map.of("F", 11),
                "E", Map.of("D", 4)
        );

        Map<String, Map<String, Integer>> graph3 = Map.of(
                "A", Map.of("B", 4, "C", 2),
                "B", Map.of("C", 5, "D", 10),
                "C", Map.of("E", 3),
                "D", Map.of("F", 11),
                "E", Map.of("D", 4)
        );

        String start = "A";

        System.out.print("BFS от " + start + ": ");
        bfs(graph, start);
        System.out.println();

        System.out.print("DFS от " + start + ": ");
        dfsIterative(graph, start);
        System.out.println();

        Map<String, Integer> result = dijkstraDistances(graph2, "A");

        System.out.println("Кратчайшие расстояния от A:");
        result.forEach((v, d) -> System.out.println("  A -> " + v + " = " + d));


        System.out.println(PMST(graph3, "A"));


        tsg(graph1);

        System.out.println(kruskal(graph3));

        Map<String, Map<String, Integer>> graph4 = Map.of(
                "A", Map.of("B", 4, "C", 2),
                "B", Map.of("C", 5, "D", 10),
                "C", Map.of("E", 3),
                "D", Map.of("F", 11),
                "E", Map.of("D", -4)
        );

        System.out.println("Беллман-Форд от A:");
        Map<String, Long> bf = bellmanFord(graph4, "A");
        bf.forEach((v, d) -> System.out.println("  A -> " + v + " = "
                + (d == INF ? "∞" : d)));

        // ---- Флойд–Уоршелл ----
        System.out.println("Флойд–Уоршелл (все пары):");
        Map<String, Map<String, Long>> fw = floydWarshall(graph4);
        fw.forEach((from, row) -> row.forEach((to, d) ->
                System.out.printf("  %s -> %s = %s%n",
                        from, to, d == INF ? "∞" : d)));
    }
}
