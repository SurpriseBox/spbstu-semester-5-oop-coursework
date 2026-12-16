package task3;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DictionaryLoader {
    private DictionaryLoader() {}

    public static Map<String, String> load(String path) throws FileReadException, InvalidFileFormatException {
        Map<String, String> dictionary = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(path, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                addEntry(dictionary, line, lineNumber);
            }
        } catch (FileNotFoundException e) {
            throw new FileReadException("Файл словаря не найден или нет доступа: " + path, e);
        } catch (IOException e) {
            throw new FileReadException("Не удалось прочитать файл словаря: " + path, e);
        }
        return dictionary;
    }

    private static void addEntry(Map<String, String> dictionary, String line, int lineNumber)
            throws InvalidFileFormatException {
        int separator = line.indexOf('|');
        if (separator < 0) {
            throw new InvalidFileFormatException(
                    "Строка " + lineNumber + ": нет разделителя «|». Ожидается формат «слово или выражение | перевод».");
        }

        String left = line.substring(0, separator).trim();
        String right = line.substring(separator + 1).trim();

        String key = phraseKey(left);
        if (key.isEmpty()) {
            throw new InvalidFileFormatException(
                    "Строка " + lineNumber
                            + ": пустая левая часть. Ожидается формат «слово или выражение | перевод».");
        }
        dictionary.put(key, right);
    }

    static String phraseKey(String phrase) {
        String[] tokens = phrase.trim().split("\\s+");
        return phraseKey(tokens, 0, tokens.length);
    }

    static String phraseKey(String[] tokens, int from, int to) {
        StringBuilder key = new StringBuilder();
        for (int i = from; i < to; i++) {
            String word = normalizeWord(tokens[i]);
            if (word.isEmpty()) {
                return "";
            }
            if (!key.isEmpty()) {
                key.append(' ');
            }
            key.append(word);
        }
        return key.toString();
    }

    static String prefix(String token) {
        return token.substring(0, wordStart(token));
    }

    static String suffix(String token) {
        return token.substring(wordEnd(token));
    }

    private static String normalizeWord(String token) {
        return token.substring(wordStart(token), wordEnd(token)).toLowerCase(Locale.ROOT);
    }

    private static int wordStart(String token) {
        int start = 0;
        while (start < token.length() && !isWordChar(token.charAt(start))) {
            start++;
        }
        return start;
    }

    private static int wordEnd(String token) {
        int end = token.length();
        while (end > 0 && !isWordChar(token.charAt(end - 1))) {
            end--;
        }
        return Math.max(end, wordStart(token));
    }

    private static boolean isWordChar(char c) {
        return Character.isLetterOrDigit(c);
    }
}
