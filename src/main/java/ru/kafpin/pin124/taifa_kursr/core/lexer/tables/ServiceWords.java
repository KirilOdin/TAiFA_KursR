package ru.kafpin.pin124.taifa_kursr.core.lexer.tables;

import ru.kafpin.pin124.taifa_kursr.core.lexer.TokenType;

import java.util.Locale;

public class ServiceWords {
    //  TODO: реализовать на массивах (MAP -> TokenType[]?)

//    public static final Map<String, TokenType> specialWords;
//    public static final Map<String, TokenType> specialSymbols;


    private static final String[] keyWords = {
            "dim", "as", "integer", "byte", "do", "while", "loop",
            "and", "or", "xor", "not", "mod", "true", "false"
    };

    private static final TokenType[] keyWordsTypes = {
            TokenType.DIM, TokenType.AS, TokenType.INTEGER, TokenType.BYTE,
            TokenType.DO, TokenType.WHILE, TokenType.LOOP,
            TokenType.AND, TokenType.OR, TokenType.XOR, TokenType.NOT,
            TokenType.MOD, TokenType.TRUE, TokenType.FALSE
    };

    private static final String[] basicSymbols = {
            "+", "-", "*", "\\", "(", ")", "=", ",", "<", ">", "<=", ">=", "<>"
    };

    private static final TokenType[] basicSymbolsTypes = {
            TokenType.PLUS, TokenType.MINUS, TokenType.MULTIPLICATION, TokenType.INTEGER_DIVISION,
            TokenType.LEFT_PAR, TokenType.RIGHT_PAR, TokenType.EQUAL, TokenType.COMMA,
            TokenType.LESS_THAN, TokenType.GREATER_THAN, TokenType.LESS_THAN_OR_EQUAL,
            TokenType.GREATER_THAN_OR_EQUAL, TokenType.NOT_EQUAL
    };



//    static {
//        Map<String, TokenType> m = new LinkedHashMap<>();
//        m.put("dim", TokenType.DIM);
//        m.put("as", TokenType.AS);
//        m.put("integer", TokenType.INTEGER);
//        m.put("byte", TokenType.BYTE);
//        m.put("do", TokenType.DO);
//        m.put("while", TokenType.WHILE);
//        m.put("loop", TokenType.LOOP);
//        m.put("and", TokenType.AND);
//        m.put("or", TokenType.OR);
//        m.put("xor", TokenType.XOR);
//        m.put("not", TokenType.NOT);
//        m.put("mod", TokenType.MOD);
//        m.put("true", TokenType.TRUE);
//        m.put("false", TokenType.FALSE);
//        specialWords = Collections.unmodifiableMap(m);
//
//        Map<String, TokenType> s = new LinkedHashMap<>();
//        s.put("+", TokenType.PLUS);
//        s.put("-", TokenType.MINUS);
//        s.put("*", TokenType.MULTIPLICATION);
//        s.put("\\", TokenType.INTEGER_DIVISION);
//        s.put("(",  TokenType.LEFT_PAR);
//        s.put(")",  TokenType.RIGHT_PAR);
//        s.put("=",  TokenType.EQUAL);
//        s.put(",",  TokenType.COMMA);
//        s.put("<",  TokenType.LESS_THAN);
//        s.put(">", TokenType.GREATER_THAN);
//        s.put("<=", TokenType.LESS_THAN_OR_EQUAL);
//        s.put(">=", TokenType.GREATER_THAN_OR_EQUAL);
//        s.put("<>", TokenType.NOT_EQUAL);
//        specialSymbols = Collections.unmodifiableMap(s);
//    }

//    public static boolean isWord(String s) {
//        return specialWords.containsKey(s.toLowerCase());
//    }
//
//    public static TokenType getWordType(String s) {
//        return specialWords.get(s.toLowerCase());
//    }
//    public static boolean isDelimiter(String s) {
//        return specialSymbols.containsKey(s);
//    }
//    public static TokenType getDelimiterType(String s) {
//        return specialSymbols.get(s);
//    }


    public static boolean isKeyWord(String s) {
        return getKeyWordType(s) != null;
    }

    public static TokenType getKeyWordType(String word) {
        String lowerWord = word.toLowerCase(Locale.ROOT);
        int len = keyWords.length;
        for (int i = 0; i < len; i++) {
            String currentWord = keyWords[i];
            if (currentWord.equals(lowerWord)) {
                return keyWordsTypes[i];
            }
        }
        return null;
    }

    public static boolean isBasicSymbol(String word) {
        return getBasicSymbolType(word) != null;
    }


    public static TokenType getBasicSymbolType(String word) {
        int len = basicSymbols.length;
        for (int i = 0; i < len; i++) {
            String currentWord = basicSymbols[i];
            if (currentWord.equals(word)) {
                return basicSymbolsTypes[i];
            }
        }
        return null;
    }


    public static String[] getKeywords() {
        return keyWords.clone();
    }

    public static TokenType[] getKeywordTypes() {
        return keyWordsTypes.clone();
    }

    public static String[] getSymbols() {
        return basicSymbols.clone();
    }

    public static TokenType[] getSymbolTypes() {
        return basicSymbolsTypes.clone();
    }
}