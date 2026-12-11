package by.it.group510902.Tarnogurskaya.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    /**
     * Классический DSU на обычных примитивных массивах (int[]).
     * По условию задачи пользоваться коллекциями (ArrayList, HashMap и т.д.) ЗАПРЕЩЕНО,
     * поэтому работаем только с чистыми массивами — это быстрее и экономит память.
     */
    static class DSU {
        int[] parent; // хранит индекс родителя для каждого шага
        int[] size;   // хранит размер кластера (актуально для корня)

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i; // изначально каждый шаг — отдельный кластер
                size[i] = 1;
            }
        }

        /**
         * Итеративный поиск корня (без рекурсии).
         * Эвристика №2: Сжатие пути (метод деления пути пополам / path halving).
         * Вместо рекурсии используем цикл while: на каждом шаге перепривязываем узел
         * через одного предка (к "дедушке"). При большом N это спасает от StackOverflowError.
         */
        int find(int x) {
            while (parent[x] != x) {
                parent[x] = parent[parent[x]]; // перепрыгиваем через родителя сразу к дедушке
                x = parent[x];
            }
            return x;
        }

        /**
         * Объединяет два кластера шагов.
         * Эвристика №1: Объединение по размеру поддерева (Union by Size).
         */
        void union(int a, int b) {
            int ra = find(a); // корень первого кластера
            int rb = find(b); // корень второго кластера
            if (ra == rb) return; // уже в одном кластере

            // Меньшее дерево подвешиваем к большему
            if (size[ra] < size[rb]) {
                int tmp = ra;
                ra = rb;
                rb = tmp;
            }
            parent[rb] = ra;
            size[ra] += size[rb];
        }
    }

    // Моделируем 3 стержня: towers[0] — стержень A, towers[1] — B, towers[2] — C.
    // Каждый стержень работает как стек (LIFO — последним пришел, первым ушел).
    static int[][] towers;
    // Текущее количество колец (высота) на каждом из 3 стержней
    static int[] heights;

    /**
     * Перекладывает одно верхнее кольцо со стержня from на стержень to.
     */
    static void move(int from, int to) {
        int disk = towers[from][heights[from] - 1]; // снимаем верхнее кольцо со стержня from
        heights[from]--;                            // уменьшаем высоту стержня from
        towers[to][heights[to]] = disk;             // кладем кольцо на вершину стержня to
        heights[to]++;                              // увеличиваем высоту стержня to
    }

    /**
     * Классический рекурсивный алгоритм решения Ханойских башен.
     * Переносит n колец со стержня from на стержень to, используя aux как вспомогательный.
     * Возвращает индекс следующего свободного шага в массиве stepKeys.
     */
    static int solve(int n, int from, int to, int aux, int stepIndex, int[] stepKeys) {
        if (n == 0) return stepIndex; // базовый случай: переносить нечего

        // Шаг 1: переносим верхнюю пирамидку из (n - 1) колец на вспомогательный стержень aux
        stepIndex = solve(n - 1, from, aux, to, stepIndex, stepKeys);

        // Шаг 2: переносим самое большое (n-е) кольцо с from на целевой стержень to
        move(from, to);
        // Сразу после хода находим максимальную высоту среди всех трех башен (A, B, C)
        // и записываем её как "ключ" текущего шага
        stepKeys[stepIndex] = Math.max(heights[0], Math.max(heights[1], heights[2]));
        stepIndex++;

        // Шаг 3: переносим пирамидку из (n - 1) колец со вспомогательного стержня aux на целевой to
        stepIndex = solve(n - 1, aux, to, from, stepIndex, stepKeys);

        return stepIndex;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int N = scanner.nextInt(); // читаем высоту стартовой пирамиды
        scanner.close();

        if (N <= 0) {
            System.out.println();
            return;
        }

        // Минимальное число ходов для N колец всегда равно 2^N - 1.
        // Битовый сдвиг (1L << N) быстро и без погрешностей вычисляет 2 в степени N.
        long stepsLong = (1L << N) - 1;
        if (stepsLong > Integer.MAX_VALUE - 8) {
            System.out.println("N слишком велико");
            return;
        }
        int steps = (int) stepsLong;

        // Инициализируем стержни: на стержень A (индекс 0) кладем N колец от N (снизу) до 1 (сверху)
        towers = new int[3][N];
        heights = new int[3];
        for (int i = 0; i < N; i++) {
            towers[0][i] = N - i;
        }
        heights[0] = N; // высота A = N
        heights[1] = 0; // высота B = 0
        heights[2] = 0; // высота C = 0

        // Массив stepKeys[i] будет хранить максимальную высоту башни на i-м шаге (стартовое состояние не пишем)
        int[] stepKeys = new int[steps];
        // Запускаем решение: переносим N колец с A (0) на B (1), используя C (2) как буфер
        solve(N, 0, 1, 2, 0, stepKeys);

        // Создаем DSU, где каждый элемент — это номер шага от 0 до (2^N - 2)
        DSU dsu = new DSU(steps);

        // Трюк для быстрой группировки без HashMap:
        // Индекс массива — это максимальная высота k (от 1 до N),
        // значение — номер САМОГО ПЕРВОГО шага, на котором встретилась такая высота.
        int[] firstStepOfKey = new int[N + 2];
        for (int k = 0; k <= N + 1; k++) firstStepOfKey[k] = -1;

        for (int i = 0; i < steps; i++) {
            int key = stepKeys[i]; // максимальная высота на шаге i
            if (firstStepOfKey[key] == -1) {
                firstStepOfKey[key] = i; // эта высота встретилась впервые — запоминаем шаг как эталон
            } else {
                // Такая высота уже была! Объединяем текущий шаг в один кластер с первым таким же шагом
                dsu.union(i, firstStepOfKey[key]);
            }
        }

        // Собираем размеры всех получившихся уникальных кластеров в обычный массив
        int[] rootSizes = new int[steps];
        int countRoots = 0;

        // Отмечаем индексы всех корней в булевом массиве, чтобы не посчитать один кластер дважды
        boolean[] isRoot = new boolean[steps];
        for (int i = 0; i < steps; i++) {
            isRoot[dsu.find(i)] = true;
        }
        for (int i = 0; i < steps; i++) {
            if (isRoot[i]) {
                rootSizes[countRoots++] = dsu.size[i];
            }
        }

        // Так как Collections.sort запрещен, сортируем массив размеров вручную (сортировка вставками).
        // Уникальных высот максимум N штук (очень мало), поэтому сортировка вставками сработает мгновенно.
        for (int i = 1; i < countRoots; i++) {
            int key = rootSizes[i];
            int j = i - 1;
            while (j >= 0 && rootSizes[j] > key) {
                rootSizes[j + 1] = rootSizes[j];
                j--;
            }
            rootSizes[j + 1] = key;
        }

        // Формируем строку ответа через пробел
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < countRoots; i++) {
            if (i > 0) sb.append(' ');
            sb.append(rootSizes[i]);
        }
        System.out.println(sb);
    }
}