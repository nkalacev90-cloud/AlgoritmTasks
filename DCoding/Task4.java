package AlgoritmTask.DCoding;

import java.util.*;

public class Task4 {
    static int R = 5, C = 6;
    static Map<Long, Long> memo = new HashMap<>();

    // покрываем верхнюю левую свободную клетку (r,c)
    // board — какие клетки уже заняты
    static long F(long board) {
        if (board == -1L >>> (64 - R * C)) return 1; // все заняты  (упрощённо, см. ниже)
        if (memo.containsKey(board)) return memo.get(board);

        // найдём верхнюю левую свободную клетку
        int idx = 0;
        while (idx < R * C && ((board >>> idx) & 1) == 1) idx++;
        int r = idx / C, c = idx % C;

        long res = 0;
        // 1) горизонтальная домино 1x2
        if (c + 1 < C && ((board >>> (idx + 1)) & 1) == 0)
            res += F(board | (1L << idx) | (1L << (idx + 1)));
        // 2) горизонтальная тримино 1x3
        if (c + 2 < C && ((board >>> (idx + 1)) & 1) == 0 && ((board >>> (idx + 2)) & 1) == 0)
            res += F(board | (1L << idx) | (1L << (idx + 1)) | (1L << (idx + 2)));
        // 3) вертикальная домино 2x1
        if (r + 1 < R && ((board >>> (idx + C)) & 1) == 0)
            res += F(board | (1L << idx) | (1L << (idx + C)));
        // 4) вертикальная тримино 3x1
        if (r + 2 < R && ((board >>> (idx + C)) & 1) == 0 && ((board >>> (idx + 2*C)) & 1) == 0)
            res += F(board | (1L << idx) | (1L << (idx + C)) | (1L << (idx + 2*C)));

        memo.put(board, res);
        return res;
    }

    public static void main(String[] args) {
        long board = 0;
        long total = F(board);
        System.out.println("Способов замостить " + R + "*" + C + ": " + total);
    }
}