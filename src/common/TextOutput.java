package common;

public interface TextOutput {
    void print(String text);

    default void println(String text) {
        print(text);
        print(System.lineSeparator());
    }

    default void printf(String format, Object... args) {
        print(String.format(format, args));
    }
}
