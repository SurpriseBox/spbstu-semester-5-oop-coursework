package task3;

import common.Form;
import common.ReadOnlyOutput;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class Lab3Panel extends JPanel {
    private final JTextField dictionaryField = new JTextField(32);
    private final JTextField textFileField = new JTextField(32);
    private final JTextArea manualArea = new JTextArea("dog look to the window, dog look forward");
    private final ReadOnlyOutput output = new ReadOnlyOutput();
    private final JSplitPane split;

    public Lab3Panel() {
        manualArea.setLineWrap(true);
        manualArea.setWrapStyleWord(true);
        manualArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        manualArea.setMargin(new Insets(8, 8, 8, 8));
        prefillSamplePaths();

        JButton dictionaryButton = new JButton("Обзор...");
        JButton textButton = new JButton("Обзор...");
        dictionaryButton.addActionListener(event -> chooseFile(dictionaryField, "Файл словаря"));
        textButton.addActionListener(event -> chooseFile(textFileField, "Файл текста"));

        JButton translateButton = new JButton("Перевести");
        JButton clearButton = new JButton("Очистить вывод");
        translateButton.addActionListener(event -> translate());
        clearButton.addActionListener(event -> output.clear());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(translateButton);
        buttons.add(clearButton);

        JPanel form = new JPanel(new GridBagLayout());
        form.add(new JLabel("Словарь"), Form.place(0, 0, 1, 0));
        form.add(dictionaryField, Form.place(1, 0, 1, 1));
        form.add(dictionaryButton, Form.place(2, 0, 1, 0));
        form.add(new JLabel("Файл текста"), Form.place(0, 1, 1, 0));
        form.add(textFileField, Form.place(1, 1, 1, 1));
        form.add(textButton, Form.place(2, 1, 1, 0));
        form.add(buttons, Form.place(0, 2, 3, 1));

        JScrollPane manualScroll = new JScrollPane(manualArea);
        manualScroll.setBorder(new TitledBorder("Текст для перевода (ручной ввод)"));

        manualScroll.setMinimumSize(new java.awt.Dimension(200, 90));
        manualScroll.setPreferredSize(new java.awt.Dimension(400, 150));
        output.setMinimumSize(new java.awt.Dimension(200, 140));
        split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, manualScroll, output);
        split.setResizeWeight(0.35);
        split.setBorder(null);

        setLayout(new BorderLayout(0, 8));
        add(form, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        SwingUtilities.invokeLater(() -> split.setDividerLocation(0.38));
    }

    private void prefillSamplePaths() {
        Path data = dataDir();
        Path dictionary = data.resolve("dictionary.txt");
        Path text = data.resolve("text.txt");
        if (Files.isRegularFile(dictionary)) {
            dictionaryField.setText(dictionary.toAbsolutePath().toString());
        }
        if (Files.isRegularFile(text)) {
            textFileField.setText(text.toAbsolutePath().toString());
        }
    }

    private void chooseFile(JTextField target, String title) {
        JFileChooser chooser = new JFileChooser(initialDirectory(target));
        chooser.setDialogTitle(title);
        chooser.setFileFilter(new FileNameExtensionFilter("Текстовые файлы (*.txt)", "txt"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            target.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private java.io.File initialDirectory(JTextField target) {
        String text = target.getText().trim();
        if (!text.isEmpty()) {
            Path path = Path.of(text);
            Path parent = Files.isDirectory(path) ? path : path.getParent();
            if (parent != null && Files.isDirectory(parent)) {
                return parent.toFile();
            }
        }
        return dataDir().toFile();
    }

    private void translate() {
        separate();
        String dictionaryPath = dictionaryField.getText().trim();
        if (dictionaryPath.isEmpty()) {
            output.println("Выберите файл словаря.");
            return;
        }

        Map<String, String> dictionary;
        try {
            dictionary = DictionaryLoader.load(dictionaryPath);
        } catch (FileReadException | InvalidFileFormatException exception) {
            output.println(exception.getMessage());
            return;
        }

        output.println("Словарь: " + dictionaryPath);
        output.println("Записей в словаре: " + dictionary.size());
        Translator translator = new Translator(dictionary);

        String textPath = textFileField.getText().trim();
        String manual = manualArea.getText();
        boolean hasFile = !textPath.isEmpty();
        boolean hasManual = !manual.isBlank();
        if (!hasFile && !hasManual) {
            output.println("Укажите файл текста или введите текст вручную.");
            return;
        }

        if (hasFile) {
            output.println("");
            output.println("Файл " + Path.of(textPath).getFileName() + ":");
            try {
                output.println(translateLines(translator, readText(textPath)));
            } catch (FileReadException exception) {
                output.println(exception.getMessage());
            }
        }
        if (hasManual) {
            output.println("");
            output.println("Ручной ввод:");
            output.println(translateLines(translator, manual));
        }
    }

    private static String readText(String path) throws FileReadException {
        try {
            return Files.readString(Path.of(path), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new FileReadException("Не удалось прочитать файл текста: " + path, exception);
        }
    }

    private static String translateLines(Translator translator, String text) {
        String normalized = text.replace("\r\n", "\n").replace('\r', '\n');
        if (normalized.endsWith("\n")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        if (normalized.isEmpty()) {
            return "";
        }
        String[] lines = normalized.split("\n", -1);
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) {
                result.append('\n');
            }
            result.append(translator.translate(lines[i]));
        }
        return result.toString();
    }

    private void separate() {
        if (!output.isEmpty()) {
            output.println("");
        }
    }

    private static Path dataDir() {
        Path dir = Path.of(System.getProperty("user.dir"), "data");
        if (Files.isDirectory(dir)) {
            return dir;
        }
        return Path.of(System.getProperty("user.dir"));
    }
}
