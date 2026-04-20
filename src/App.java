import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;

class Graph {
    private final int vertices;
    private final int[][] matrix;

    public Graph(int n, Scanner sc) {
        this.vertices = n;
        this.matrix = new int[vertices][vertices];
        fillMatrix(sc);
    }

    private void fillMatrix(Scanner sc) {
        for (int n = 0; n <= vertices - 1; n++) {
            matrix[n][n] = -1;
            for (int m = n + 1; m <= vertices - 1; m++) {
                int weight = sc.nextInt();
                matrix[m][n] = matrix[n][m] = weight;
            }
        }
    }

    private boolean hasEdge(int i, int j) {
        return matrix[i][j] != -1;
    }

    // BFS from vertex 0; returns how many vertices were reached
    private int bfsCount() {
        boolean[] visited = new boolean[vertices];
        Queue<Integer> queue = new LinkedList<>();
        queue.add(0);
        visited[0] = true;
        int count = 1;
        while (!queue.isEmpty()) {
            int v = queue.poll();
            for (int i = 0; i < vertices; i++) {
                if (hasEdge(v, i) && !visited[i]) {
                    visited[i] = true;
                    count++;
                    queue.add(i);
                }
            }
        }
        return count;
    }

    // 2-color BFS across all components; returns color array or null if not bipartite
    private int[] bipartiteColors() {
        int[] color = new int[vertices]; // 0 = unvisited, 1 or -1 = partition
        for (int start = 0; start < vertices; start++) {
            if (color[start] != 0) continue;
            Queue<Integer> queue = new LinkedList<>();
            color[start] = 1;
            queue.add(start);
            while (!queue.isEmpty()) {
                int v = queue.poll();
                for (int i = 0; i < vertices; i++) {
                    if (!hasEdge(v, i)) continue;
                    if (color[i] == 0) {
                        color[i] = -color[v];
                        queue.add(i);
                    } else if (color[i] == color[v]) {
                        return null; // odd cycle found
                    }
                }
            }
        }
        return color;
    }

    // DFS helper for cycle detection in undirected graphs
    private boolean dfsCycle(int v, int parent, boolean[] visited) {
        visited[v] = true;
        for (int i = 0; i < vertices; i++) {
            if (!hasEdge(v, i)) continue;
            if (!visited[i]) {
                if (dfsCycle(i, v, visited)) return true;
            } else if (i != parent) {
                return true; // back edge -> cycle
            }
        }
        return false;
    }

    public boolean isConnected() {
        return bfsCount() == vertices;
    }

    public boolean isBipartite() {
        return bipartiteColors() != null;
    }

    public boolean hasCycle() {
        boolean[] visited = new boolean[vertices];
        for (int i = 0; i < vertices; i++) {
            if (!visited[i] && dfsCycle(i, -1, visited)) return true;
        }
        return false;
    }

    public boolean isCompleteBipartite() {
        int[] color = bipartiteColors();
        if (color == null) return false;          // not bipartite
        if (bfsCount() != vertices) return false;  // not connected

        // Confirm both partitions are non-empty
        boolean hasPos = false, hasNeg = false;
        for (int c : color) {
            if (c == 1)  hasPos = true;
            if (c == -1) hasNeg = true;
        }
        if (!hasPos || !hasNeg) return false;

        // Every vertex in partition A must connect to every vertex in partition B
        for (int i = 0; i < vertices; i++) {
            for (int j = 0; j < vertices; j++) {
                if (color[i] == 1 && color[j] == -1 && !hasEdge(i, j)) return false;
            }
        }
        return true;
    }
}

public class App {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            int n = sc.nextInt();
            while (n != 0) {
                Graph g = new Graph(n, sc);
                StringBuilder sb = new StringBuilder();
                sb.append(g.isConnected()        ? 1 : 0).append(" ");
                sb.append(g.isBipartite()         ? 1 : 0).append(" ");
                sb.append(g.hasCycle()            ? 1 : 0).append(" ");
                sb.append(g.isCompleteBipartite() ? 1 : 0);
                System.out.println(sb);
                n = sc.nextInt();
            }
        }
    }
}