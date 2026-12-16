package task4;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class StreamMethods {

    public static double average(List<Integer> numbers) {
        return numbers.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);
    }

    public static List<String> prefixUpperCase(List<String> strings) {
        return strings.stream()
                .map(s -> "new" + s.toUpperCase())
                .collect(Collectors.toList());
    }

    public static List<Integer> squaresOfUnique(List<Integer> numbers) {
        Map<Integer, Boolean> unique_map = numbers.stream()
                .collect(Collectors.groupingBy(
                        Function.identity(),
                        Collectors.collectingAndThen(Collectors.counting(), count -> count == 1)
                ));
        return numbers.stream()
                .filter(unique_map::get)
                .map(n -> n * n)
                .collect(Collectors.toList());
    }

    public static <T> T lastElement(Collection<T> collection) {
        return collection.stream()
                .reduce((a, b) -> b)
                .orElseThrow(() -> new NoSuchElementException("Коллекция пуста"));
    }

    public static int sumOfEvens(int[] numbers) {
        return IntStream.of(numbers)
                .filter(n -> n % 2 == 0)
                .sum();
    }

    public static Map<Character, String> mapByFirstCharacter(List<String> strings) {
        return strings.stream()
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toMap(
                        s -> s.charAt(0),
                        s -> s.substring(1),
                        (a, b) -> b
                ));
    }
}
