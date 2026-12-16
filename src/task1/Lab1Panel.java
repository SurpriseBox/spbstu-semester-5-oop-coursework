package task1;

import common.Form;
import common.ReadOnlyOutput;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;

public class Lab1Panel extends JPanel {
    private final JTextField nameField = new JTextField("Иван", 16);
    private final JTextField startXField = new JTextField("0", 6);
    private final JTextField startYField = new JTextField("0", 6);
    private final JTextField destXField = new JTextField("3", 6);
    private final JTextField destYField = new JTextField("4", 6);
    private final JComboBox<String> strategyBox = new JComboBox<>(new String[]{
            "пешком", "на лошади", "полёт"
    });
    private final JLabel stateLabel = new JLabel("Путь не начат");
    private final ReadOnlyOutput output = new ReadOnlyOutput();

    private Hero hero;
    private Point current;

    public Lab1Panel() {
        JPanel form = new JPanel(new GridBagLayout());
        int row = 0;
        form.add(new JLabel("Имя героя"), Form.place(0, row, 1, 0));
        form.add(nameField, Form.place(1, row, 5, 1));

        row++;
        form.add(new JLabel("Начальная точка"), Form.place(0, row, 1, 0));
        form.add(new JLabel("X"), Form.place(1, row, 1, 0));
        form.add(startXField, Form.place(2, row, 1, 0));
        form.add(new JLabel("Y"), Form.place(3, row, 1, 0));
        form.add(startYField, Form.place(4, row, 1, 0));

        row++;
        form.add(new JLabel("Точка назначения"), Form.place(0, row, 1, 0));
        form.add(new JLabel("X"), Form.place(1, row, 1, 0));
        form.add(destXField, Form.place(2, row, 1, 0));
        form.add(new JLabel("Y"), Form.place(3, row, 1, 0));
        form.add(destYField, Form.place(4, row, 1, 0));

        row++;
        form.add(new JLabel("Способ перемещения"), Form.place(0, row, 1, 0));
        form.add(strategyBox, Form.place(1, row, 4, 0));

        JButton startButton = new JButton("Начать путь");
        JButton changeButton = new JButton("Сменить способ");
        JButton moveButton = new JButton("Переместиться");
        JButton clearButton = new JButton("Очистить вывод");
        startButton.addActionListener(event -> start());
        changeButton.addActionListener(event -> changeStrategy());
        moveButton.addActionListener(event -> move());
        clearButton.addActionListener(event -> output.clear());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(startButton);
        buttons.add(changeButton);
        buttons.add(moveButton);
        buttons.add(clearButton);

        row++;
        form.add(buttons, Form.place(0, row, 6, 1));
        row++;
        form.add(stateLabel, Form.place(0, row, 6, 1));

        setLayout(new BorderLayout(0, 8));
        add(form, BorderLayout.NORTH);
        add(output, BorderLayout.CENTER);
    }

    private void start() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            output.println("Имя не может быть пустым.");
            return;
        }
        Point start = readPoint(startXField, startYField);
        if (start == null) {
            return;
        }
        hero = new Hero(name, createStrategy());
        current = start;
        output.printf(
                "%s начинает путь из %s, способ перемещения: %s%n",
                hero.getName(),
                current,
                hero.getMovementStrategy().getName()
        );
        refreshState();
    }

    private void changeStrategy() {
        if (hero == null) {
            output.println("Сначала начните путь.");
            return;
        }
        MovementStrategy selected = createStrategy();
        if (hero.getMovementStrategy().getName().equals(selected.getName())) {
            output.println("Этот способ перемещения уже выбран.");
            return;
        }
        output.capture(() -> hero.setMovementStrategy(selected));
        refreshState();
    }

    private void move() {
        if (hero == null) {
            output.println("Сначала начните путь.");
            return;
        }
        Point destination = readPoint(destXField, destYField);
        if (destination == null) {
            return;
        }
        output.capture(() -> {
            applySelectedStrategy();
            hero.move(current, destination);
        });
        current = destination;
        refreshState();
    }

    private void applySelectedStrategy() {
        MovementStrategy selected = createStrategy();
        if (hero.getMovementStrategy().getName().equals(selected.getName())) {
            return;
        }
        hero.setMovementStrategy(selected);
    }

    private MovementStrategy createStrategy() {
        return switch (strategyBox.getSelectedIndex()) {
            case 1 -> new HorseStrategy();
            case 2 -> new FlyStrategy();
            default -> new WalkStrategy();
        };
    }

    private Point readPoint(JTextField xField, JTextField yField) {
        try {
            double x = Double.parseDouble(xField.getText().trim().replace(',', '.'));
            double y = Double.parseDouble(yField.getText().trim().replace(',', '.'));
            return new Point(x, y);
        } catch (NumberFormatException exception) {
            output.println("Введите два числа, например 10 и 5.");
            return null;
        }
    }

    private void refreshState() {
        stateLabel.setText("Герой: " + hero.getName()
                + "    Текущая точка: " + current
                + "    Способ: " + hero.getMovementStrategy().getName());
    }
}
