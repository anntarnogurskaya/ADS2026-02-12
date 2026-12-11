package by.it.group510902.Tarnogurskaya.lesson14;

import java.util.*;

public class PointsA {

    /**
     * DSU (Disjoint Set Union — система непересекающихся множеств).
     * Структура, которая умеет очень быстро отвечать на два вопроса:
     * 1. В какой группе (кластере) находится элемент? -> метод find()
     * 2. Объединить две группы в одну -> метод union()
     */
    static class DSU {
        // parent[i] хранит "родителя" для элемента i. Если parent[i] == i, то i — главный (корень) кластера.
        private final int[] parent;
        // size[i] хранит размер кластера (актуально только для корня этого кластера).
        private final int[] size;

        // Конструктор: изначально каждая точка сама себе отдельный кластер размером 1
        public DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i; // каждый сам себе лидер
                size[i] = 1;   // размер каждой группы = 1
            }
        }

        /**
         * Находит лидера (корень) кластера, к которому принадлежит точка x.
         * Используется эвристика "сжатие путей" (Path Compression):
         * пока мы идём вверх к корню, мы переподвешиваем все пройденные вершины напрямую к корню.
         * Это делает дерево плоским, и следующие поиски работают почти за O(1).
         */
        public int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]); // рекурсивно находим корень и запоминаем его сразу в parent[x]
            }
            return parent[x];
        }

        /**
         * Объединяет кластеры, в которых лежат точки a и b.
         * Используется эвристика по размеру (Union by Size):
         * меньшее дерево всегда подвешивается к большему, чтобы дерево не вытягивалось в длинную "колбасу".
         */
        public void union(int a, int b) {
            int ra = find(a); // находим главного в кластере точки a
            int rb = find(b); // находим главного в кластере точки b

            // Если лидеры совпадают, точки уже в одном кластере — ничего делать не нужно
            if (ra == rb) return;

            // Гарантируем, что ra — это корень БОЛЬШЕГО кластера, а rb — МЕНЬШЕГО
            if (size[ra] < size[rb]) {
                int tmp = ra;
                ra = rb;
                rb = tmp;
            }

            parent[rb] = ra;       // присоединяем меньший кластер к большему
            size[ra] += size[rb];  // обновляем размер нового объединенного кластера
        }

        // Вспомогательный метод для получения размера кластера (в main не используется, но полезен)
        public int getSize(int x) {
            return size[find(x)];
        }
    }

    /**
     * Класс для хранения координат точки в 3D.
     * Используем long вместо int, чтобы при возведении в квадрат не случилось переполнение памяти.
     */
    static class Point {
        final long x, y, z;

        Point(long x, long y, long z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        /**
         * Считает КВАДРАТ евклидова расстояния между текущей точкой и точкой other.
         * Формула обычного расстояния: sqrt((x1-x2)^2 + (y1-y2)^2 + (z1-z2)^2).
         * Мы не берем корень (sqrt), потому что:
         * 1. Операция корня медленная.
         * 2. Из-за дробных чисел (double) можно поймать ошибку округления на границе.
         */
        long distSq(Point other) {
            long dx = x - other.x;
            long dy = y - other.y;
            long dz = z - other.z;
            return dx * dx + dy * dy + dz * dz;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Защита от пустого ввода
        if (!scanner.hasNextLong()) {
            return;
        }

        long D = scanner.nextLong(); // максимально допустимое расстояние (не включительно!)
        int N = scanner.nextInt();   // количество точек

        // Считываем все N точек в массив
        Point[] points = new Point[N];
        for (int i = 0; i < N; i++) {
            long x = scanner.nextLong();
            long y = scanner.nextLong();
            long z = scanner.nextLong();
            points[i] = new Point(x, y, z);
        }

        // Возводим D в квадрат, чтобы сравнивать квадраты расстояний с квадратом D
        long Dsq = D * D;

        // Создаем систему непересекающихся множеств на N элементов (индексы от 0 до N-1)
        DSU dsu = new DSU(N);

        // Перебираем все уникальные пары точек (j начинается с i + 1, чтобы не проверять пару дважды и точку саму с собой)
        for (int i = 0; i < N; i++) {
            for (int j = i + 1; j < N; j++) {
                // По условию расстояние строго меньше D: [0, D), поэтому знак "<", а не "<="
                if (points[i].distSq(points[j]) < Dsq) {
                    dsu.union(i, j); // объединяем точки в один кластер
                }
            }
        }

        // Подсчитываем, сколько точек попало в каждый итоговый кластер.
        // Ключ Map — индекс корня (лидера) кластера, значение — количество точек в нём.
        Map<Integer, Integer> clusterSizes = new HashMap<>();
        for (int i = 0; i < N; i++) {
            int root = dsu.find(i); // узнаем, к какому кластеру относится i-я точка
            clusterSizes.put(root, clusterSizes.getOrDefault(root, 0) + 1);
        }

        // Вытаскиваем размеры всех кластеров в список и сортируем по возрастанию
        List<Integer> sizes = new ArrayList<>(clusterSizes.values());
        Collections.sort(sizes);

        // Формируем красивую строку ответа через пробел (без лишнего пробела в конце)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(sizes.get(i));
        }
        System.out.println(sb);

        scanner.close();
    }
}