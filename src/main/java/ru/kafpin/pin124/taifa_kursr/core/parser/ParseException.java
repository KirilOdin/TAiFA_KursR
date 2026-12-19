package ru.kafpin.pin124.taifa_kursr.core.parser;

public class ParseException extends RuntimeException {
    public ParseException(String message) {
        super(message);
    }
}
/*public class ParseException extends RuntimeException {
    public final int line;
    public final String expected;
    public final String actual;

    public ParseException(int line, String expected, String actual) {
        super(String.format("Строка %d: Ожидался %s, а встретился %s", line, expected, actual));
        this.line = line;
        this.expected = expected;
        this.actual = actual;
    }
}*/