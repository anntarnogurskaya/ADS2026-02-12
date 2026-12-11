package by.it.group510902.Tarnogurskaya.lesson14;

import java.util.*;

public class SitesB {

    /**
     * DSU (система непересекающихся множеств) на основе HashMap.
     * В отличие от прошлой задачи (где были индексы точек 0..N-1 и обычные массивы),
     * здесь названия сайтов — это строки, и мы заранее не знаем, сколько их будет.
     * Поэтому используем словари (HashMap), чтобы динамически добавлять новые сайты.
     */
    static class DSU {
        // Ключ — сайт, значение — его "родитель" в дереве кластера.
        // Если parent.get(x).equals(x), значит сайт x — главный (корень) своего кластера.
        private final Map<String, String> parent;

        // Ключ — главный сайт (корень), значение — количество сайтов в этом кластере.
        private final Map<String, Integer> size;

        public DSU() {
            parent = new HashMap<>();
            size = new HashMap<>();
        }

        /**
         * Регистрирует новый сайт в структуре, если мы встретили его впервые.
         * Изначально каждый сайт сам себе отдельный кластер размером 1.
         */
        public void add(String x) {
            if (!parent.containsKey(x)) {
                parent.put(x, x); // сам себе начальник
                size.put(x, 1);   // в группе пока только он один
            }
        }

        /**
         * Находит главный сайт (корень кластера), к которому относится сайт x.
         * Эвристика №2: Сжатие путей (Path Compression).
         * Пока рекурсия поднимается вверх до корня, мы перепривязываем все пройденные сайты
         * напрямую к главному корню. Дерево становится плоским.
         */
        public String find(String x) {
            String p = parent.get(x);
            if (!p.equals(x)) {
                String root = find(p); // рекурсивно ищем самого главного начальника
                parent.put(x, root);   // запоминаем его напрямую, минуя посредников
                return root;
            }
            return x;
        }

        /**
         * Объединяет два кластера сайтов в один.
         * Эвристика №1: Объединение по размеру (Union by Size).
         * Меньшую группу всегда подчиняем большей, чтобы глубина дерева росла минимально.
         */
        public void union(String a, String b) {
            add(a); // на всякий случай регистрируем сайты, если их еще нет
            add(b);

            String ra = find(a); // главный сайт в кластере первого сайта
            String rb = find(b); // главный сайт в кластере второго сайта

            // Если лидеры совпадают, сайты уже в одном кластере (между ними уже есть путь по ссылкам)
            if (ra.equals(rb)) return;

            int sa = size.get(ra);
            int sb = size.get(rb);

            // Гарантируем, что ra — это корень БОЛЬШЕГО кластера, а rb — МЕНЬШЕГО
            if (sa < sb) {
                String tmp = ra;
                ra = rb;
                rb = tmp;
            }

            parent.put(rb, ra);                        // подчиняем меньший кластер большему
            size.put(ra, size.get(ra) + size.get(rb)); // прибавляем размер меньшего кластера к большему
        }

        /**
         * Собирает размеры всех уникальных кластеров в одну мапу:
         * ключ — корень кластера, значение — его размер.
         */
        public Map<String, Integer> getClusterSizes() {
            Map<String, Integer> rootSizes = new HashMap<>();
            // Проходим по всем известным сайтам
            for (String x : parent.keySet()) {
                String root = find(x); // находим корень для каждого сайта
                // Если этот корень мы еще не учли, берем его готовый размер из мапы size
                if (!rootSizes.containsKey(root)) {
                    rootSizes.put(root, size.get(root));
                }
            }
            return rootSizes;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DSU dsu = new DSU();

        // Читаем ввод построчно, пока не встретим строку "end"
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim(); // убираем случайные пробелы по краям
            if (line.isEmpty()) continue;            // пропускаем пустые строки
            if (line.equals("end")) break;           // условие остановки чтения

            int plusIdx = line.indexOf('+');         // ищем индекс символа '+'
            if (plusIdx < 0) continue;               // защита от кривых строк без '+'

            // Вырезаем названия двух сайтов до '+' и после '+'
            String a = line.substring(0, plusIdx).trim();
            String b = line.substring(plusIdx + 1).trim();

            // Важно вызвать add для обоих: если ввели ссылку сайта на самого себя ("site.ru+site.ru"),
            // сайт должен попасть в структуру как отдельный кластер размером 1.
            dsu.add(a);
            dsu.add(b);

            // Если это два разных сайта — объединяем их кластеры
            if (!a.equals(b)) {
                dsu.union(a, b);
            }
        }
        scanner.close();

        // Получаем коллекцию размеров всех кластеров, перекладываем в список и сортируем по возрастанию
        Collection<Integer> sizes = dsu.getClusterSizes().values();
        List<Integer> sorted = new ArrayList<>(sizes);
        Collections.sort(sorted);

        // Собираем итоговую строку чисел через пробел
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sorted.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(sorted.get(i));
        }
        System.out.println(sb);
    }
}