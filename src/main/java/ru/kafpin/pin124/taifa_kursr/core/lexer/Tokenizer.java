package ru.kafpin.pin124.taifa_kursr.core.lexer;

import java.util.Locale;
import ru.kafpin.pin124.taifa_kursr.core.lexer.tables.IdentifierTable;
import ru.kafpin.pin124.taifa_kursr.core.lexer.tables.ServiceWords;

import java.util.ArrayList;
import java.util.List;

public class Tokenizer {
    private final IdentifierTable ids = new IdentifierTable();

    private final List<String> errors = new ArrayList<>();

    public List<Token> tokenize(List<Lexer.Lexeme> lexemes) {
        List<Token> tokens = new ArrayList<>();

        for (Lexer.Lexeme lex : lexemes) {
            switch (lex.kind) {
                case IDENT -> {
                    String lower = lex.value.toLowerCase(Locale.ROOT);
                    if (ServiceWords.isKeyWord(lower)) {
                        // Если это ключевое слово - берем его тип из таблицы
                        tokens.add(new Token(ServiceWords.getKeyWordType(lower), lower, lex.line));
                    } else {
                        String normalizedIdent = lower.length() > 20 ? lower.substring(0, 20) : lower;

                        // Если это идентификатор - добавляем в таблицу и создаем токен
                        ids.getOrAdd(normalizedIdent);
                        tokens.add(new Token(TokenType.IDENTIFIER, normalizedIdent, lex.line));
                    }
                    }

                case LITERAL -> {
//                    literalCounter++;
                    tokens.add(new Token(TokenType.NUMBER, lex.value, lex.line));
                }
                case DELIM -> {
                    TokenType type = ServiceWords.getBasicSymbolType(lex.value);
                    if (type != null) {
                        tokens.add(new Token(type, lex.value, lex.line));
                    }
                    else {
                        // неизвестный разделитель
                        //TODO: Ошибка неизвестного разделителя в токенизаторе! Передать в сборщик ошибок?

                        errors.add("Строка " + lex.line + ": неизвестный разделитель '" + lex.value + "'");
//                        throw new IllegalStateException(
//                                "Строка " + lex.line + ": разделитель '" + lex.value + "' отсутствует в ServiceWords"
//                        );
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

    public IdentifierTable getIdentifierTable() {
        return ids;
    }

    public List<String> getErrors() {
        return errors;
    }


    public void reset() {
        ids.clear();
        errors.clear();
    }
}