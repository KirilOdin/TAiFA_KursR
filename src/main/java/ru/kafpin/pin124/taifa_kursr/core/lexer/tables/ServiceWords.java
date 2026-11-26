package ru.kafpin.pin124.taifa_kursr.core.lexer.tables;

import ru.kafpin.pin124.taifa_kursr.core.lexer.TokenType;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ServiceWords {
//  TODO: реализовать на массивах

    public static final Map<String, TokenType> specialWords;
    public static final Map<String, TokenType> specialSymbols;

    static {
        Map<String, TokenType> m = new LinkedHashMap<>();
        m.put("dim", TokenType.DIM);
        m.put("as", TokenType.AS);
        m.put("integer", TokenType.INTEGER);
        m.put("byte", TokenType.BYTE);
        m.put("do", TokenType.DO);
        m.put("while", TokenType.WHILE);
        m.put("loop", TokenType.LOOP);
        m.put("and", TokenType.AND);
        m.put("or", TokenType.OR);
        m.put("xor", TokenType.XOR);
        m.put("not", TokenType.NOT);
        m.put("mod", TokenType.MOD);
        m.put("true", TokenType.TRUE);
        m.put("false", TokenType.FALSE);
        specialWords = Collections.unmodifiableMap(m);

        Map<String, TokenType> s = new LinkedHashMap<>();
        s.put("+", TokenType.PLUS);
        s.put("-", TokenType.MINUS);
        s.put("*", TokenType.MULTIPLICATION);
        s.put("\\", TokenType.INTEGER_DIVISION);
        s.put("(",  TokenType.LEFT_PAR);
        s.put(")",  TokenType.RIGHT_PAR);
        s.put("=",  TokenType.EQUAL);
        s.put(",",  TokenType.COMMA);
        s.put("<",  TokenType.LESS_THAN);
        s.put(">", TokenType.GREATER_THAN);
        s.put("<=", TokenType.LESS_THAN_OR_EQUAL);
        s.put(">=", TokenType.GREATER_THAN_OR_EQUAL);
        s.put("<>", TokenType.NOT_EQUAL);
        specialSymbols = Collections.unmodifiableMap(s);
    }

    public static boolean isWord(String s) {
        return specialWords.containsKey(s.toLowerCase());
    }

    public static TokenType getWordType(String s) {
        return specialWords.get(s.toLowerCase());
    }
    public static boolean isDelimiter(String s) {
        return specialSymbols.containsKey(s);
    }
    public static TokenType getDelimiterType(String s) {
        return specialSymbols.get(s);
    }
}