package ru.kafpin.pin124.taifa_kursr.core.lexer;

import java.util.Locale;
import ru.kafpin.pin124.taifa_kursr.core.lexer.tables.IdentifierTable;
import ru.kafpin.pin124.taifa_kursr.core.lexer.tables.ServiceWords;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Tokenizer {

    public enum Category {
        T,  // служебное слово (терминал)
        I,  // идентификатор
        L,  // литерал (число)
        D,   // разделитель
        NL, // конец строки
        EOF // конец файла
    }

    private final IdentifierTable ids = new IdentifierTable();


    public List<Token> tokenize(List<Lexer.Lexeme> lexemes) {
        List<Token> tokens = new ArrayList<>();
//        int literalCounter = 0;

        for (Lexer.Lexeme lex : lexemes) {
            switch (lex.kind) {
                case IDENT -> {
                    String lower = lex.value.toLowerCase(Locale.ROOT);
                    if (ServiceWords.isWord(lower)) {
                        // Если это ключевое слово - берем его тип из таблицы
                        tokens.add(new Token(ServiceWords.getWordType(lower), lower, lex.line));
                    } else {
                        String normalizedIdent = lower.length() > 20 ? lower.substring(0, 20) : lower;

                        // Если это идентификатор - добавляем в таблицу и создаем токен
                        ids.getOrAdd(lex.value);
                        tokens.add(new Token(TokenType.IDENTIFIER, normalizedIdent, lex.line));
                    }
                    }

                case LITERAL -> {
//                    literalCounter++;
                    tokens.add(new Token(TokenType.NUMBER, lex.value, lex.line));
                }
                case DELIM -> {
                    TokenType type = ServiceWords.specialSymbols.get(lex.value);
                    if (type != null) {
                        tokens.add(new Token(type, lex.value, lex.line));  // неизвестный разделитель
                    }
                    else {
                        //TODO: Ошибка неизвестного разделителя в токенизаторе! Передать в сборщик ошибок?
                    }

                }
                case NEWLINE -> {
                    tokens.add(new Token(TokenType.END_STR, "\\n", lex.line));

                }
                case EOF -> {
                    tokens.add(new Token(TokenType.END_FILE, "<EOF>", lex.line));
                }
            }
        }
        return tokens;
    }

    public IdentifierTable getIdentifierTable() { return ids; }
}