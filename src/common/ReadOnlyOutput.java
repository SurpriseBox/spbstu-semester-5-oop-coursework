package common;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Insets;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public final class ReadOnlyOutput extends JPanel implements Appendable {
    private final JTextArea area = new JTextArea();

    public ReadOnlyOutput() {
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setMargin(new Insets(8, 8, 8, 8));

        setLayout(new BorderLayout());
        setBorder(new TitledBorder("Вывод (только для чтения)"));
        add(new JScrollPane(area), BorderLayout.CENTER);
    }

    @Override
    public ReadOnlyOutput append(CharSequence sequence) {
        appendText(sequence == null ? "" : sequence.toString());
        return this;
    }

    @Override
    public ReadOnlyOutput append(CharSequence sequence, int start, int end) {
        CharSequence text = sequence == null ? "" : sequence;
        appendText(text.subSequence(start, end).toString());
        return this;
    }

    @Override
    public ReadOnlyOutput append(char c) {
        appendText(String.valueOf(c));
        return this;
    }

    public void println(String text) {
        append(text).append(System.lineSeparator());
    }

    public void printf(String format, Object... args) {
        append(String.format(format, args));
    }

    private void appendText(String text) {
        Runnable append = () -> {
            area.append(text);
            area.setCaretPosition(area.getDocument().getLength());
        };
        if (SwingUtilities.isEventDispatchThread()) {
            append.run();
        } else {
            SwingUtilities.invokeLater(append);
        }
    }

    public void clear() {
        area.setText("");
    }

    public boolean isEmpty() {
        return area.getText().isEmpty();
    }

    public void capture(Runnable action) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        OutputStream stream = new OutputStream() {
            @Override
            public void write(int b) {
                buffer.write(b);
            }

            @Override
            public void write(byte[] bytes, int off, int len) {
                buffer.write(bytes, off, len);
            }

            @Override
            public void flush() {
                if (buffer.size() == 0) {
                    return;
                }
                append(buffer.toString(StandardCharsets.UTF_8));
                buffer.reset();
            }
        };
        PrintStream previous = System.out;
        PrintStream captured = new PrintStream(stream, true, StandardCharsets.UTF_8);
        System.setOut(captured);
        try {
            action.run();
        } finally {
            System.setOut(previous);
            captured.flush();
        }
    }
}
