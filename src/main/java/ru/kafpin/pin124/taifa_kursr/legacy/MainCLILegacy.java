package ru.kafpin.pin124.taifa_kursr.legacy;

import ru.kafpin.pin124.taifa_kursr.core.codegen.CodeGenerator;
import ru.kafpin.pin124.taifa_kursr.core.lexer.Lexer;
import ru.kafpin.pin124.taifa_kursr.core.lexer.Token;
import ru.kafpin.pin124.taifa_kursr.core.lexer.TokenType;
import ru.kafpin.pin124.taifa_kursr.core.lexer.Tokenizer;
import ru.kafpin.pin124.taifa_kursr.core.lexer.tables.ServiceWords;
import ru.kafpin.pin124.taifa_kursr.core.parser.LLParser;
import ru.kafpin.pin124.taifa_kursr.core.parser.LRParser;
import ru.kafpin.pin124.taifa_kursr.core.parser.ParseException;
import ru.kafpin.pin124.taifa_kursr.core.semantic.SemanticAnalyzer;

import java.io.IOException;
import java.util.List;

public class MainCLILegacy {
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
            String[] kWs = ServiceWords.getKeywords();
            TokenType[] kWsType = ServiceWords.getKeywordTypes();
            int lenKWs = kWs.length;
            for (int j = 0; j < lenKWs; j++) {
                System.out.printf("%-10s %s%n", kWsType[j], kWs[j]);
            }
            System.out.println();


            System.out.println("=== Таблица разделителей (D) ===");
            String[] bSs = ServiceWords.getSymbols();
            TokenType[] bSsType = ServiceWords.getSymbolTypes();
            int lenBSs = bSs.length;
            for (int j = 0; j < lenBSs; j++) {
                System.out.printf("%-10s %s%n", bSsType[j], bSs[j]);
            }
//            ServiceWords.specialWords.forEach((word, type) ->
//                    System.out.printf("%-10s %s%n", type, word));
//
//            System.out.println();
//            ServiceWords.specialSymbols.forEach((sym, num) ->
//                    System.out.printf("%-10s %s%n", num, sym));

            System.out.println();
            System.out.println("=== Таблица идентификаторов (I) ===");
//            tokenizer.getIdentifierTable().getTable()
//                    .forEach((name, n) -> System.out.printf("i%-4d %s%n", n, name));

            String[] idTable = tokenizer.getIdentifierTable().getIdentTable();
            if (idTable.length == 0) {
                System.out.println("(Таблица идентификаторов пуста!)");
            } else {
                for (int j = 0; j < idTable.length; j++) {
                    System.out.printf("i%-4d %s%n", j + 1, idTable[j]);
                }
            }



            if (!lexer.getErrors().isEmpty()) {
                System.out.println();
                System.out.println("=== Ошибки ===");
                lexer.getErrors().forEach(System.out::println);

                System.err.println("Трансляция прервана из-за лексических ошибок.");
                //TODO: что-нибудь придумать для интерфейса
                return;
            }

            System.out.println();
            System.out.println("=== Шаг 3. Синтаксический анализ (LL) ===");
            LLParser llParser = new LLParser(tokens);
            boolean syntaxOk = true;
            try {
                llParser.parse();
            } catch (ParseException e) {
                System.err.println("Синтаксическая ошибка: " + e.getMessage());
                syntaxOk = false;
            }



            System.out.println();
            System.out.println("=== Шаг 3. Синтаксический анализ (LR) ===");
            LRParser lrParser = new LRParser(tokens);
            try {
                lrParser.parse();
                System.out.println("LR-анализ завершён успешно!");
            } catch (ParseException e) {
                System.err.println("Синтаксическая ошибка (LR): " + e.getMessage());
                syntaxOk = false;
            } catch (Exception e) {
                System.err.println("Внутренняя ошибка LR-парсера: " + e.getMessage());
            }


            if (!syntaxOk) {
                System.err.println("Трансляция прервана из-за синтаксической ошибки.");
                return;
            }


            System.out.println();
            System.out.println("=== Шаг 4. Семантический анализ (LL) ===");

            SemanticAnalyzer sem = llParser.getSemanticAnalyzer();

            if (!sem.getErrors().isEmpty()) {
                System.out.println("=== Семантические ошибки ===");
                sem.getErrors().forEach(System.out::println);
            }

            if (!sem.getWarnings().isEmpty()) {
                System.out.println("=== Предупреждения ===");
                sem.getWarnings().forEach(System.out::println);
            }

            System.out.println("=== Матрица триад ===");
            if (sem.getMatrix().isEmpty()) {
                System.out.println("(пусто)");
            } else {
                sem.getMatrix().forEach(System.out::println);
            }


            System.out.println();
            System.out.println("=== Шаг 5. Генерация кода ===");
//            SemanticAnalyzer sem = llParser.getSemanticAnalyzer();

            if (sem.getErrors().isEmpty()) {
                CodeGenerator codeGen = new CodeGenerator();
                codeGen.generate(sem.getMatrix(), sem);
                codeGen.getCode().forEach(System.out::println);
            } else {
                System.out.println("Генерация кода пропущена из-за семантических ошибок.");
            }

        } catch (IOException e) {
            System.err.println("Ошибка чтения файла: " + e.getMessage());
        }
    }
}
