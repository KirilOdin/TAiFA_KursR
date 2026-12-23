package ru.kafpin.pin124.taifa_kursr.core.pipeline;

import ru.kafpin.pin124.taifa_kursr.core.codegen.CodeGenerator;
import ru.kafpin.pin124.taifa_kursr.core.lexer.Lexer;
import ru.kafpin.pin124.taifa_kursr.core.lexer.Token;
import ru.kafpin.pin124.taifa_kursr.core.lexer.Tokenizer;
import ru.kafpin.pin124.taifa_kursr.core.parser.LLParser;
import ru.kafpin.pin124.taifa_kursr.core.parser.LRParser;
import ru.kafpin.pin124.taifa_kursr.core.parser.ParseException;
import ru.kafpin.pin124.taifa_kursr.core.semantic.SemanticAnalyzer;
import ru.kafpin.pin124.taifa_kursr.core.semantic.Triad;
import ru.kafpin.pin124.taifa_kursr.core.semantic.VariableInfo;

import java.util.List;

//TODO: Отладить сохранение при успешном сценарии работы синтаксиса/семантики?

public class TranslatorService {

    public static class Result {
        public List<Lexer.Lexeme> lexemes = List.of();
        public List<Token> tokens = List.of();
        public List<String> lexErrors = List.of();
        public List<String> syntaxErrors = List.of();
        public List<String> semanticErrors = List.of();
        public List<String> warnings = List.of();
        public List<Triad> triads = List.of();
        public List<String> asmCode = List.of();
        public List<VariableInfo> symbols = List.of();

        /** True, если нет ни лексических, ни синтаксических, ни семантических ошибок. */
        public boolean fullyOk() {
            return lexErrors.isEmpty()
                    && syntaxErrors.isEmpty()
                    && semanticErrors.isEmpty();
        }
    }

    public Result translate(String source, boolean runLR) {
        Result r = new Result();

        // 1. Лексический анализ
        Lexer lexer = new Lexer(source);
        List<Lexer.Lexeme> lexemes = lexer.scan();
        r.lexemes = lexemes;
        r.lexErrors = List.copyOf(lexer.getErrors());
        if (!r.lexErrors.isEmpty()) {
            return r; // синтаксис не запускаем
        }

        // 2. Токенизация
        Tokenizer tokenizer = new Tokenizer();
        List<Token> tokens = tokenizer.tokenize(lexemes);
        r.tokens = tokens;

        // 3. LL-парсер
        LLParser llParser = new LLParser(tokens);
        try {
            llParser.parse();
        } catch (ParseException e) {
            r.syntaxErrors = List.of(safeMsg(e));
            return r; // семантику и генерацию не запускаем
        }

//        // 3. Опционально LR
//        if (runLR) {
//            try {
//                new LRParser(tokens).parse();
//            } catch (ParseException e) {
//                r.syntaxErrors = List.of("LR: " + safeMsg(e));
//            } catch (Exception e) {
//                r.syntaxErrors = List.of("LR internal: " + safeMsg(e));
//            }
//        }

        // 4. Семантика
        SemanticAnalyzer sem = llParser.getSemanticAnalyzer();
        r.semanticErrors = List.copyOf(sem.getErrors());
        r.warnings = List.copyOf(sem.getWarnings());
        r.triads = List.copyOf(sem.getMatrix());
        r.symbols = List.copyOf(sem.getPeremsTable());

        // 5. Генерация кода — только если семантика без ошибок
        if (r.semanticErrors.isEmpty()) {
            CodeGenerator cg = new CodeGenerator();
            cg.generate(sem.getMatrix(), sem);
            r.asmCode = List.copyOf(cg.getCode());
        }

        return r;
    }

    private static String safeMsg(Throwable e) {
        return e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
    }

    public Result lexOnly(String source) {
        Result r = new Result();

        Lexer lexer = new Lexer(source);
        List<Lexer.Lexeme> lexemes = lexer.scan();
        r.lexemes = lexemes;
        r.lexErrors = List.copyOf(lexer.getErrors());
        if (!r.lexErrors.isEmpty()) {
            return r;
        }

        Tokenizer tokenizer = new Tokenizer();
        r.tokens = tokenizer.tokenize(lexemes);
        return r;
    }
}