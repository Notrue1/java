package compression;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LineCompression {
    private static final String HEADER = "LINE-DICT-1";
    private static final Pattern LINE = Pattern.compile("([^\\r\\n]*)(\\r\\n|\\r|\\n|\\z)");
    private static final List<String> ENDINGS = List.of("", "\n", "\r\n", "\r");

    private record LineRef(int id, int ending) {
    }

    static void compress(Path source, Path target) throws IOException {
        Map<String, Integer> dictionary = new LinkedHashMap<>();
        List<LineRef> rows = new ArrayList<>();
        Matcher matcher = LINE.matcher(Files.readString(source));
        while (matcher.find() && matcher.start() < matcher.end()) {
            int id = dictionary.computeIfAbsent(matcher.group(1), line -> dictionary.size());
            int ending = ENDINGS.indexOf(matcher.group(2));
            rows.add(new LineRef(id, ending));
        }

        try (BufferedWriter writer = Files.newBufferedWriter(target)) {
            writer.write(HEADER);
            writer.newLine();
            writer.write(Integer.toString(rows.size() - dictionary.size()));
            writer.newLine();
            writer.write(Integer.toString(dictionary.size()));
            writer.newLine();
            for (String line : dictionary.keySet()) {
                writer.write(line);
                writer.newLine();
            }
            for (LineRef row : rows) {
                writer.write(row.id() + " " + row.ending());
                writer.newLine();
            }
        }
    }

    static void restore(Path source, Path target) throws IOException {
        StringBuilder restored = new StringBuilder();
        try (BufferedReader reader = Files.newBufferedReader(source)) {
            if (!HEADER.equals(reader.readLine())) {
                throw new IOException("Неизвестный формат файла.");
            }
            int duplicates = readCount(reader.readLine());
            int unique = readCount(reader.readLine());

            List<String> dictionary = new ArrayList<>();
            for (int i = 0; i < unique; i++) {
                String line = reader.readLine();
                if (line == null) {
                    throw new IOException("В файле не хватает строк словаря.");
                }
                dictionary.add(line);
            }

            long rowCount = (long) unique + duplicates;
            for (long i = 0; i < rowCount; i++) {
                String row = reader.readLine();
                String[] parts = row == null ? new String[0] : row.split(" ", -1);
                if (parts.length != 2) {
                    throw new IOException("Некорректная ссылка на строку.");
                }
                int id = readCount(parts[0]);
                int ending = readCount(parts[1]);
                if (id >= unique || ending >= ENDINGS.size() || (ending == 0 && i + 1 < rowCount)) {
                    throw new IOException("Некорректная ссылка на строку или перевод строки.");
                }
                restored.append(dictionary.get(id)).append(ENDINGS.get(ending));
            }
            if (reader.readLine() != null) {
                throw new IOException("В файле есть лишние строки.");
            }
        }
        Files.writeString(target, restored);
    }

    private static int readCount(String text) throws IOException {
        try {
            int number = Integer.parseInt(text);
            if (number < 0) {
                throw new NumberFormatException();
            }
            return number;
        } catch (NumberFormatException ex) {
            throw new IOException("Ожидалось целое неотрицательное число.", ex);
        }
    }

    public static void main(String[] args) {
        if (args.length != 3 || (!args[0].equals("compress") && !args[0].equals("restore"))) {
            System.out.println("Укажите режим compress или restore, исходный и выходной файлы.");
            return;
        }
        try {
            Path source = Path.of(args[1]);
            Path target = Path.of(args[2]);
            if (Files.exists(target) && Files.isSameFile(source, target)) {
                throw new IOException("Выберите другой выходной файл.");
            }
            if (args[0].equals("compress")) {
                compress(source, target);
            } else {
                restore(source, target);
            }
            System.out.println("Записан файл " + target);
        } catch (IOException | IllegalArgumentException ex) {
            System.out.println("Ошибка: " + ex.getMessage());
        }
    }
}
