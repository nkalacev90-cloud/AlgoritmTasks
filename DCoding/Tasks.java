package AlgoritmTask.DCoding;

import java.util.List;
import java.util.Map;

public class Tasks {
   public static int S(Map<String, List<String>> graph, String node_start, String node_finish){
       if (node_start.equals(node_finish)){
            return 1;
        }
        int count = 0;
       for (String next : graph.getOrDefault(node_start, List.of())) {
           count += S(graph, next, node_finish);   // рекурсия по соседям
       }
        return count;
   }

   public static int SerhatCountArr(int n, int number){
       if(n == 0){
           return 1;
       } else if (number == 1) {
           return SerhatCountArr(n-1, 0);
       }
       return SerhatCountArr(n-1, 0) + SerhatCountArr(n-1, 1);
   }

    public static int king(int down, int up) {
        if (down == 0 && up == 0) return 1;
        if (down < 0 || up < 0) return 0;
        int res = 0;
        if (down > 0)      res += king(down-1, up);       // шаг вниз
        if (up > 0)        res += king(down, up-1);       // шаг вправо
        if (down > 0 && up > 0) res += king(down-1, up-1); // шаг по диагонали
        return res;
    }

    public static int countStep(int n){
       if(n == 0 || n == 1){
           return 1;
       }
       return countStep(n-1) + countStep(n-2);
    }

    static void main(String[] args) {
        Map<String, List<String>> graph = Map.of(
                "A", List.of("B","D","C"),
                "B", List.of("E","D", "C"),
                "D", List.of("F","G"),
                "C",List.of("D", "G", "F"),
                "E", List.of(),
                "F", List.of(),
                "G", List.of()
        );

        System.out.println("Кол-во комбинации от А к G: " +S(graph, "A", "G"));
        System.out.println("Кол-во комбинации 0 и 1: " + SerhatCountArr(2,0));
        System.out.println("Кол-во путей короля: " + king(1,1));
        System.out.printf("Кол-во комбинаций на лестнице:" + countStep(3));
    }
}
