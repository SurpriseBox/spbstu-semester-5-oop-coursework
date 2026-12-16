package task2;

import common.Form;
import common.ReadOnlyOutput;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;

public class Lab2Panel extends JPanel {
    private final JTextField titleField = new JTextField("Хоббит", 24);
    private final ReadOnlyOutput output = new ReadOnlyOutput();
    private Library library = new Library();

    public Lab2Panel() {
        JLabel hint = new JLabel("<html><body style='width: 560px'>"
                + "Название передаётся в публичные методы каталога. "
                + "Кнопка аннотаций вызывает защищённые и приватные методы с @Repeat через рефлексию: "
                + "число повторов берётся из аннотации, аргументы подбираются по типам параметров и не зависят от их количества. "
                + "Для строк подставляется «Хоббит». Сценарий лабораторной работает с отдельным каталогом."
                + "</body></html>");

        JButton addButton = new JButton("Добавить");
        JButton takeButton = new JButton("Взять");
        JButton returnButton = new JButton("Вернуть");
        addButton.addActionListener(event -> withTitle(library::addBook));
        takeButton.addActionListener(event -> withTitle(library::takeBook));
        returnButton.addActionListener(event -> withTitle(library::returnBook));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleRow.add(new JLabel("Название книги"));
        titleRow.add(titleField);
        titleRow.add(addButton);
        titleRow.add(takeButton);
        titleRow.add(returnButton);

        JButton annotatedButton = new JButton("Вызвать аннотированные методы");
        JButton scenarioButton = new JButton("Демо сценарий");
        JButton resetButton = new JButton("Сбросить каталог");
        JButton clearButton = new JButton("Очистить вывод");
        annotatedButton.setToolTipText("Повторы и аргументы определяются аннотациями и типами параметров");
        scenarioButton.setToolTipText("Два экземпляра «Хоббит», «Человек в высоком замке», затем вызовы по @Repeat");
        annotatedButton.addActionListener(event -> invokeAnnotated());
        scenarioButton.addActionListener(event -> runScenario());
        resetButton.addActionListener(event -> resetLibrary());
        clearButton.addActionListener(event -> output.clear());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.add(annotatedButton);
        actions.add(scenarioButton);
        actions.add(resetButton);
        actions.add(clearButton);

        JPanel form = new JPanel(new GridBagLayout());
        form.add(hint, Form.place(0, 0, 1, 1));
        form.add(titleRow, Form.place(0, 1, 1, 1));
        form.add(actions, Form.place(0, 2, 1, 1));

        setLayout(new BorderLayout(0, 8));
        add(form, BorderLayout.NORTH);
        add(output, BorderLayout.CENTER);
    }

    private void withTitle(java.util.function.Consumer<String> action) {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            output.println("Введите название книги.");
            return;
        }
        separate();
        output.capture(() -> action.accept(title));
    }

    private void invokeAnnotated() {
        separate();
        output.println("Вызов аннотированных методов:");
        output.capture(() -> {
            try {
                int calls = AnnotatedMethodInvoker.invokeAnnotated(library);
                System.out.printf("Всего вызовов по аннотации: %d%n", calls);
            } catch (ReflectiveOperationException | RuntimeException exception) {
                output.println(exception.getClass().getSimpleName() + ": " + exception.getMessage());
            }
        });
    }

    private void runScenario() {
        separate();
        output.println("Демо сценарий:");
        output.capture(() -> {
            try {
                AnnotatedMethodInvoker.runLaboratoryScenario();
            } catch (ReflectiveOperationException | RuntimeException exception) {
                output.println(exception.getClass().getSimpleName() + ": " + exception.getMessage());
            }
        });
    }

    private void resetLibrary() {
        library = new Library();
        separate();
        output.println("Каталог очищен.");
    }

    private void separate() {
        if (!output.isEmpty()) {
            output.println("");
        }
    }
}
