import java.io.*;
import java.util.*;

public class LibraryManager {
    private static class Book {
        private int id;
        private String t;
        private String a;
        private int y;
        private String n;

        public Book(int id, String t, String a, int y, String n) {
            this.id = id;
            setTitle(t);
            setAuthor(a);
            setYear(y);
            setIsbn(n);
        }

        public int getId() { return id; }
        public String getTitle() { return t; }
        public String getAuthor() { return a; }
        public int getYear() { return y; }
        public String getIsbn() { return n; }

        public void setTitle(String t) {
            if (t == null || t.trim().isEmpty()) throw new IllegalArgumentException("Название пустое");
            this.t = t.trim();
        }
        public void setAuthor(String a) {
            if (a == null || a.trim().isEmpty()) throw new IllegalArgumentException("Автор пустой");
            this.a = a.trim();
        }
        public void setYear(int y) {
            if (y < 1400 || y > 2100) throw new IllegalArgumentException("Год вне диапазона");
            this.y = y;
        }
        public void setIsbn(String n) {
            if (n == null || n.trim().isEmpty()) this.n = "";
            else this.n = n.trim().replace(";", ",");
        }

        public String toCsv() {
            return id + ";" + esc(t) + ";" + esc(a) + ";" + y + ";" + esc(n);
        }
        public static Book fromCsv(String ln) throws Exception {
            String[] p = ln.split(";", -1);
            if (p.length < 5) throw new Exception("CSV");
            int id = Integer.parseInt(p[0]);
            String t = p[1];
            String a = p[2];
            int y = Integer.parseInt(p[3]);
            String n = p[4];
            return new Book(id, t, a, y, n);
        }
        private static String esc(String s) {
            if (s == null) return "";
            return s.replace("\n", " ").replace("\r", " ").replace(";", ",");
        }
        @Override
        public String toString() {
            return String.format("%-3d | %-30s | %-20s | %4d | %s",
                    id, t, a, y, (n.isEmpty() ? "-" : n));
        }
    }

    private static final ArrayList<Book> bs = new ArrayList<>();
    private static int nx = 1;
    private static final String FN = "library.csv";
    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            m();
            int c = ri("Выбор: ");
            try {
                switch (c) {
                    case 1 -> add();
                    case 2 -> edit();
                    case 3 -> list();
                    case 4 -> find();
                    case 5 -> save();
                    case 6 -> load();
                    case 7 -> del();
                    case 0 -> { System.out.println("Пока"); return; }
                    default -> System.out.println("Нет такой команды");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static void m() {
        System.out.println("\n=== Менеджер библиотеки ===\n");
        System.out.println("1. Добавить книгу");
        System.out.println("2. Редактировать книгу");
        System.out.println("3. Вывести список");
        System.out.println("4. Найти (название/автор/год/ISBN)");
        System.out.println("5. Сохранить в файл (" + FN + ")");
        System.out.println("6. Загрузить из файла (" + FN + ")");
        System.out.println("7. Удалить книгу");
        System.out.println("0. Выход");
    }

    private static void add() {
        System.out.println("--- Добавление ---");
        String t = rn("Название: ");
        String a = rn("Автор: ");
        int y = ry("Год издания: ");
        String n = ro("ISBN (Enter — пропуск): ");
        Book b = new Book(nx++, t, a, y, n);
        bs.add(b);
        System.out.println("Добавлено: " + b);
    }

    private static void edit() {
        System.out.println("--- Редактирование ---");
        if (bs.isEmpty()) { System.out.println("Список пуст"); return; }
        list();
        int id = ri("ID книги: ");
        Book b = byId(id);
        if (b == null) { System.out.println("Не найдено"); return; }
        System.out.println("Enter — оставить без изменений");
        String t = re("Новое название: ");
        if (t != null) b.setTitle(t);
        String a = re("Новый автор: ");
        if (a != null) b.setAuthor(a);
        Integer y = rei("Новый год: ");
        if (y != null) b.setYear(y);
        String n = re("Новый ISBN: ");
        if (n != null) b.setIsbn(n);
        System.out.println("Сохранено: " + b);
    }

    private static void del() {
        System.out.println("--- Удаление ---");
        if (bs.isEmpty()) { System.out.println("Список пуст"); return; }
        list();
        int id = ri("ID книги: ");
        Book b = byId(id);
        if (b == null) { System.out.println("Не найдено"); return; }
        bs.remove(b);
        System.out.println("Удалено");
    }

    private static void list() {
        System.out.println("--- Список ---");
        if (bs.isEmpty()) { System.out.println("Список пуст"); return; }
        System.out.printf("%-3s | %-30s | %-20s | %-4s | %s%n", "ID", "Название", "Автор", "Год", "ISBN");
        for (int i = 0; i < bs.size(); i++) System.out.println(bs.get(i));
    }

    private static void find() {
        System.out.println("--- Поиск ---");
        String t = ro("Название содержит: ");
        String a = ro("Автор содержит: ");
        String ys = ro("Год (точно): ");
        String n = ro("ISBN (точно): ");
        boolean f = false;
        for (int i = 0; i < bs.size(); i++) {
            Book b = bs.get(i);
            if (mt(b, t, a, ys, n)) {
                if (!f) System.out.printf("%-3s | %-30s | %-20s | %-4s | %s%n", "ID", "Название", "Автор", "Год", "ISBN");
                System.out.println(b);
                f = true;
            }
        }
        if (!f) System.out.println("Ничего не найдено");
    }

    private static boolean mt(Book b, String t, String a, String ys, String n) {
        if (t != null && !b.getTitle().toLowerCase().contains(t.toLowerCase())) return false;
        if (a != null && !b.getAuthor().toLowerCase().contains(a.toLowerCase())) return false;
        if (ys != null) {
            try { if (b.getYear() != Integer.parseInt(ys.trim())) return false; }
            catch (Exception ignored) {}
        }
        if (n != null && !n.trim().isEmpty()) {
            if (b.getIsbn() == null || b.getIsbn().isEmpty()) return false;
            if (!b.getIsbn().equalsIgnoreCase(n.trim())) return false;
        }
        return true;
    }

    private static void save() {
        System.out.println("--- Сохранение ---");
        try (PrintWriter out = new PrintWriter(new FileWriter(FN))) {
            out.println("id;title;author;year;isbn");
            for (int i = 0; i < bs.size(); i++) out.println(bs.get(i).toCsv());
            System.out.println("Сохранено");
        } catch (IOException e) {
            System.out.println("Ошибка записи: " + e.getMessage());
        }
    }

    private static void load() {
        System.out.println("--- Загрузка ---");
        File f = new File(FN);
        if (!f.exists()) { System.out.println("Файл не найден"); return; }
        ArrayList<Book> ld = new ArrayList<>();
        int mx = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(FN))) {
            String fr = br.readLine();
            if (fr != null && !fr.startsWith("id;")) {
                Book b = Book.fromCsv(fr);
                ld.add(b);
                if (b.getId() > mx) mx = b.getId();
            }
            String ln;
            while ((ln = br.readLine()) != null) {
                if (ln.trim().isEmpty()) continue;
                Book b = Book.fromCsv(ln);
                ld.add(b);
                if (b.getId() > mx) mx = b.getId();
            }
        } catch (Exception e) {
            System.out.println("Ошибка чтения: " + e.getMessage());
            return;
        }
        bs.clear();
        bs.addAll(ld);
        nx = Math.max(mx + 1, 1);
        System.out.println("Загружено: " + bs.size());
    }

    private static Book byId(int id) {
        for (int i = 0; i < bs.size(); i++) if (bs.get(i).getId() == id) return bs.get(i);
        return null;
    }

    private static String rl(String p) {
        System.out.print(p);
        return in.nextLine();
    }
    private static String rn(String p) {
        while (true) {
            String s = rl(p);
            if (s != null && !s.trim().isEmpty()) return s.trim();
            System.out.println("Поле не может быть пустым");
        }
    }
    private static String ro(String p) {
        String s = rl(p);
        if (s == null || s.trim().isEmpty()) return null;
        return s.trim();
    }
    private static String re(String p) {
        String s = rl(p);
        if (s == null || s.trim().isEmpty()) return null;
        return s.trim();
    }
    private static int ri(String p) {
        while (true) {
            String s = rl(p);
            try { return Integer.parseInt(s.trim()); }
            catch (Exception e) { System.out.println("Введите целое число"); }
        }
    }
    private static Integer rei(String p) {
        String s = rl(p);
        if (s == null || s.trim().isEmpty()) return null;
        try { return Integer.parseInt(s.trim()); }
        catch (Exception e) { System.out.println("Некорректное число"); return null; }
    }
    private static int ry(String p) {
        while (true) {
            int y = ri(p);
            if (y >= 1400 && y <= 2100) return y;
            System.out.println("Год должен быть в диапазоне [1400..2100]");
        }
    }
}
