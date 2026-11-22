package ru.kafpin.pin124.taifa_kursr.core.lexer;

public class Token {
    public TokenType type;
    public String value;     // исходная лексема
    public int line;

    public Token(TokenType type, String value, int line) {
        this.type = type;
        this.value = value;
        this.line = line;
    }

    @Override public String toString() {
        return String.format("%s (%-10s) строка %d", type, value, line);
    }
}
