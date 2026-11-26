package ru.kafpin.pin124.taifa_kursr.cli;

import ru.kafpin.pin124.taifa_kursr.core.lexer.Lexer;
import ru.kafpin.pin124.taifa_kursr.core.lexer.Token;
import ru.kafpin.pin124.taifa_kursr.core.lexer.Tokenizer;
import ru.kafpin.pin124.taifa_kursr.core.lexer.tables.ServiceWords;
import ru.kafpin.pin124.taifa_kursr.core.parser.LLParser;
import ru.kafpin.pin124.taifa_kursr.core.parser.LRParser;
import ru.kafpin.pin124.taifa_kursr.core.parser.ParseException;

import java.io.IOException;
import java.util.List;

public class MainCLI {
    public static void main(String[] args) {
        String filePath = args.length > 0 ? args[0] : "testdata/input.txt";

        try {
            String source = Lexer.readFile(filePath);

            System.out.println("=== Исходный текст ===");
            System.out.println(source);


            // Шаг 1: бабочка
            Lexer lexer = new Lexer(source);
            List<Lexer.Lexeme> lexemes = lexer.scan();

            System.out.println();
            System.out.println("=== Шаг 1. Таблица лексем ===");
            int i = 1;
            for (Lexer.Lexeme lex : lexemes) {
                System.out.printf("%-4d %s%n", i++, lex);
            }


            // Шаг 2: токенизация
            Tokenizer tokenizer = new Tokenizer();
            List<Token> tokens = tokenizer.tokenize(lexemes);

            System.out.println();
            System.out.println("=== Шаг 2. Токены ===");
            for (Token t : tokens) {
                System.out.println(t);
            }

            System.out.println("Справка! (или отладка)");
            System.out.println("=== Таблица служебных слов (T) ===");
            ServiceWords.specialWords.forEach((word, type) ->
                    System.out.printf("%-10s %s%n", type, word));

            System.out.println();
            System.out.println("=== Таблица разделителей (D) ===");
            ServiceWords.specialSymbols.forEach((sym, num) ->
                    System.out.printf("%-10s %s%n", num, sym));

            System.out.println();
            System.out.println("=== Таблица идентификаторов (I) ===");
            tokenizer.getIdentifierTable().getTable()
                    .forEach((name, n) -> System.out.printf("i%-4d %s%n", n, name));



            if (!lexer.getErrors().isEmpty()) {
                System.out.println();
                System.out.println("=== Ошибки ===");
                lexer.getErrors().forEach(System.out::println);
            }

            System.out.println();
            System.out.println("=== Шаг 3. Синтаксический анализ (LL) ===");
            LLParser llParser = new LLParser(tokens);
            try {
                llParser.parse();
            } catch (ParseException e) {
                System.err.println("Синтаксическая ошибка: " + e.getMessage());
            }


            System.out.println();
            System.out.println("=== Шаг 3. Синтаксический анализ (LR) ===");
            LRParser lrParser = new LRParser(tokens);
            try {
                lrParser.parse();
                System.out.println("LR-анализ завершён успешно!");
            } catch (ParseException e) {
                System.err.println("Синтаксическая ошибка (LR): " + e.getMessage());
            } catch (Exception e) {
                System.err.println("Внутренняя ошибка LR-парсера: " + e.getMessage());
            }

        } catch (IOException e) {
            System.err.println("Ошибка чтения файла: " + e.getMessage());
        }
    }
}
