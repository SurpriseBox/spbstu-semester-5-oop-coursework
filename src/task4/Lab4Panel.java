package task4;

import common.Form;
import common.ReadOnlyOutput;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;

public class Lab4Panel extends JPanel {
    private final JTextField averageField = new JTextField("1, 2, 3");
    private final JTextField prefixField = new JTextField("cat, dog");
    private final JTextField uniqueField = new JTextField("1, 2, 3, 2, 4, 1");
    private final JTextField lastField = new JTextField("10, 20, 30");
    private final JTextField evensField = new JTextField("1, 2, 3, 4, -2");
    private final JTextField mapField = new JTextField("cat, dog, cup,");
    private final ReadOnlyOutput output = new ReadOnlyOutput();
    private final JSplitPane split;

    public Lab4Panel() {
        JPanel form = new JPanel(new GridBagLayout());
        addField(form, 0, "Среднее значение списка целых чисел", averageField);
        addField(form, 2, "Строки через запятую: верхний регистр и префикс new", prefixField);
        addField(form, 4, "Квадраты чисел, которые встретились один раз", uniqueField);
        addField(form, 6, "Последний элемент коллекции через запятую (пустое поле — исключение)", lastField);
        addField(form, 8, "Сумма чётных чисел", evensField);
        addField(form, 10, "Строки через запятую: первый символ — ключ, остаток — значение", mapField);

        JButton runButton = new JButton("Выполнить");
        JButton clearButton = new JButton("Очистить вывод");
        runButton.addActionListener(event -> runAll());
        clearButton.addActionListener(event -> output.clear());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(runButton);
        buttons.add(clearButton);
        form.add(buttons, Form.place(0, 12, 1, 1));

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(null);
        formScroll.setMinimumSize(new java.awt.Dimension(200, 180));
        formScroll.setPreferredSize(new java.awt.Dimension(400, 340));
        output.setMinimumSize(new java.awt.Dimension(200, 140));
        split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, formScroll, output);
        split.setResizeWeight(0.62);
        split.setBorder(null);

        setLayout(new BorderLayout());
        add(split, BorderLayout.CENTER);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        SwingUtilities.invokeLater(() -> split.setDividerLocation(0.62));
    }

    private static void addField(JPanel form, int row, String label, JTextField field) {
        form.add(new JLabel(label), Form.place(0, row, 1, 1));
        form.add(field, Form.place(0, row + 1, 1, 1));
    }

    private void runAll() {
        if (!output.isEmpty()) {
            output.println("");
        }
        runAverage();
        runPrefix();
        runUnique();
        runLast();
        runEvens();
        runMap();
    }

    private void runAverage() {
        List<Integer> numbers = readIntegers(averageField.getText(), "Среднее значение");
        if (numbers == null) {
            return;
        }
        output.println("Среднее " + numbers + " = " + StreamMethods.average(numbers));
    }

    private void runPrefix() {
        List<String> strings = readStrings(prefixField.getText());
        output.println("Префикс и верхний регистр " + strings + " = " + StreamMethods.prefixUpperCase(strings));
    }

    private void runUnique() {
        List<Integer> numbers = readIntegers(uniqueField.getText(), "Квадраты уникальных");
        if (numbers == null) {
            return;
        }
        output.println("Квадраты уникальных " + numbers + " = " + StreamMethods.squaresOfUnique(numbers));
    }

    private void runLast() {
        List<String> items = readStrings(lastField.getText());
        try {
            output.println("Последний элемент " + items + " = " + StreamMethods.lastElement(items));
        } catch (NoSuchElementException exception) {
            output.println("Пустая коллекция: " + exception.getClass().getSimpleName()
                    + ": " + exception.getMessage());
        }
    }

    private void runEvens() {
        List<Integer> numbers = readIntegers(evensField.getText(), "Сумма чётных");
        if (numbers == null) {
            return;
        }
        int[] array = numbers.stream().mapToInt(Integer::intValue).toArray();
        output.println("Сумма чётных " + Arrays.toString(array) + " = " + StreamMethods.sumOfEvens(array));
    }

    private void runMap() {
        List<String> strings = readStrings(mapField.getText());
        output.println("MAP по первому символу " + strings + " = " + StreamMethods.mapByFirstCharacter(strings));
    }

    private List<Integer> readIntegers(String raw, String title) {
        try {
            return parseIntegers(raw);
        } catch (NumberFormatException exception) {
            output.println(title + ": ожидались целые числа через запятую или пробел.");
            return null;
        }
    }

    private static List<Integer> parseIntegers(String raw) {
        if (raw.isBlank()) {
            return List.of();
        }
        String[] parts = raw.trim().split("[,;\\s]+");
        List<Integer> numbers = new ArrayList<>();
        for (String part : parts) {
            if (!part.isEmpty()) {
                numbers.add(Integer.parseInt(part));
            }
        }
        return numbers;
    }

    private static List<String> readStrings(String raw) {
        if (raw.isBlank()) {
            return List.of();
        }
        String[] parts = raw.split(",", -1);
        List<String> strings = new ArrayList<>();
        for (String part : parts) {
            strings.add(part.trim());
        }
        return strings;
    }
}
