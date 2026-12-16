package task3;

import java.util.Map;

public class Translator {
    private final Map<String, String> dictionary;

    public Translator(Map<String, String> dictionary) {
        this.dictionary = dictionary;
    }

    public String translate(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return "";
        }

        String[] tokens = trimmed.split("\\s+");
        StringBuilder result = new StringBuilder();
        int index = 0;
        while (index < tokens.length) {
            int matchLength = getLongestMatchLength(tokens, index);
            if (matchLength > 0) {
                String key = DictionaryLoader.phraseKey(tokens, index, index + matchLength);
                append(result, preservePunctuation(tokens, index, matchLength, dictionary.get(key)));
                index += matchLength;
            } else {
                append(result, tokens[index]);
                index++;
            }
        }
        return result.toString();
    }

    private int getLongestMatchLength(String[] tokens, int start) {
        int best = 0;
        for (int length = 1; start + length <= tokens.length; length++) {
            if (length > 1 && hasPunctuationBetween(tokens[start + length - 2], tokens[start + length - 1])) {
                break;
            }
            String key = DictionaryLoader.phraseKey(tokens, start, start + length);
            if (key.isEmpty()) {
                break;
            }
            if (dictionary.containsKey(key)) {
                best = length;
            }
        }
        return best;
    }

    private static boolean hasPunctuationBetween(String previous, String next) {
        return !DictionaryLoader.suffix(previous).isEmpty() || !DictionaryLoader.prefix(next).isEmpty();
    }

    private static String preservePunctuation(String[] tokens, int start, int length, String translation) {
        return DictionaryLoader.prefix(tokens[start])
                + translation
                + DictionaryLoader.suffix(tokens[start + length - 1]);
    }

    private static void append(StringBuilder result, String part) {
        if (!result.isEmpty()) {
            result.append(' ');
        }
        result.append(part);
    }
}
