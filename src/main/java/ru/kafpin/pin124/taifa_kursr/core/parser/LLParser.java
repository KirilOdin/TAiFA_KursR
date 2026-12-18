package ru.kafpin.pin124.taifa_kursr.core.parser;

import ru.kafpin.pin124.taifa_kursr.core.codegen.CodeGenerator;
import ru.kafpin.pin124.taifa_kursr.core.lexer.Token;
import ru.kafpin.pin124.taifa_kursr.core.lexer.TokenType;
import ru.kafpin.pin124.taifa_kursr.core.semantic.SemanticAnalyzer;

import java.util.List;


public class LLParser {
    private final List<Token> tokens;
    private int currentIndex = 0;
    private Token currentToken;
    private final SemanticAnalyzer semantic = new SemanticAnalyzer();
    private final CodeGenerator codeGen = new CodeGenerator();
    public LLParser(List<Token> tokens){
        this.tokens = tokens;
        if (tokens.isEmpty()){
            //TODO: Передавать ли ошибку в сборщик ошибок?
            throw new IllegalArgumentException("Список токенов пуст");
        }
        this.currentToken = tokens.get(0);
    }


    private void advance() {
        currentIndex++;
        if (currentIndex < tokens.size()) {
            currentToken = tokens.get(currentIndex);
        }
    }

    private void match(TokenType expectedType) {
        if (currentToken.type == expectedType){
            advance();
        } else {
            throw new ParseException(String.format("Строка %d: Ожидался токен %s, а встретился %s ('%s')", currentToken.line, expectedType, currentToken.type, currentToken.value));
        }
    }

    private Token peek(int offset) {
        int index = currentIndex + offset;
        if (index < tokens.size()) {
            return tokens.get(index);
        }
        return tokens.get(tokens.size() - 1);
    }

    // Пропускает пустые строки (лишние END_STR)
    private void skipNewlines() {
        while (currentToken.type == TokenType.END_STR) {
            advance();
        }
    }
    public void parse() {
        skipNewlines();
        programPr();
        skipNewlines();
        if (currentToken.type != TokenType.END_FILE) {
            throw new ParseException("Строка " + currentToken.line + ": Ожидался символ конца файла.");
        }
        System.out.println("Синтаксический анализ (LL) завершён успешно!");

    }

// -------------------
    //  1.
    //  <программа> 	::= <спис_опис> [Д1] # <спис_опер> # $ [Д2]
    private void programPr() {
        spisOpisPr();
        match(TokenType.END_STR);
        spisOperPr();
        match(TokenType.END_STR);
//        match(TokenType.END_FILE); <- в parse()

    }


// -------------------
    //  2.
    //  <спис_опис> ::= <опис> <спис_опис_хв>
    private void spisOpisPr() {
        skipNewlines();
        opisPr();
        spisOpisHvostPr();
    }

    //     <спис_опис_хв> ::= # <опис> <спис_опис_хв>
    //     <спис_опис_хв> ::= ε
    private void spisOpisHvostPr(){

        int lookahead = 1;
        while (peek(lookahead).type == TokenType.END_STR) {
            lookahead++;
        }

        if (peek(lookahead).type == TokenType.DIM) {
            skipNewlines();

//            match(TokenType.END_STR);
            opisPr();
            spisOpisHvostPr();
        }
    }


// -------------------
    //  3.
    //  <опис> ::= Dim <спис_перем>
    private void opisPr() {
        match(TokenType.DIM);
        spisPeremPr();
    }


// -------------------
    //  4.
    //  <спис_перем>	::= [Д3] <перем><спис_перем_хв>
    private void spisPeremPr(){
        peremPr();
        spisPeremHvostPr();
    }

    //     <спис_перем_хв>	::= , [Д3] <перем> <спис_перем_хв>
    //     <спис_перем_хв>	::= ε
    private void spisPeremHvostPr(){
        if (currentToken.type == TokenType.COMMA) {
            match(TokenType.COMMA);
            peremPr();
            spisPeremHvostPr();
        }
    }


// -------------------
    //  5.
    //  <перем> 	::= id [Д4] as <тип> [Д5]
    private void peremPr() {

        Token idToken = currentToken;
        match(TokenType.IDENTIFIER);
        match(TokenType.AS);

//        String type = (currentToken.type == TokenType.INTEGER) ? "integer" : "byte";
//        match(currentToken.type);
        typePr();

        // [Д5] ‒ Добавить переменную в таблицу символов с полученным типом (integer/byte).
//        semantic.obyavPereps(idToken.value, type, idToken.line);
    }

// -------------------
    //  6.
    //  <тип>	::= integer [Д6]
    //  <тип>	::= byte    [Д7]
    private void typePr(){
        if (currentToken.type == TokenType.INTEGER) {
            advance();
        } else if (currentToken.type == TokenType.BYTE) {
            advance();
        } else {
            throw new ParseException(String.format(
                    "Строка %d: Ожидался тип integer или byte, а встретился %s",
                    currentToken.line, currentToken.type
            ));
        }
    }

// -------------------
    //  7.
    //  <спис_опер>	::=<опер> <спис_опер_хв>
    private void spisOperPr(){
        skipNewlines();
        operPr();
        spisOperHvostPr();
    }

    //  <спис_опер_хв>	::=# <опер> <спис_опер_хв> <- # | do, ID
    //  <спис_опер_хв>	::=ε
    private void spisOperHvostPr() {

        int lookahead = 1;
        while (peek(lookahead).type == TokenType.END_STR) {
            lookahead++;
        }

        Token nextMeaningful = peek(lookahead);

        if (nextMeaningful.type == TokenType.IDENTIFIER || nextMeaningful.type == TokenType.DO) {
//            match(TokenType.END_STR);
            skipNewlines();
            operPr();
            spisOperHvostPr();
        }
    }

// -------------------
    //  8.
    //  <опер>	::= <цикл>
    //  <опер>	::= <присв>
    private void operPr(){
        if (currentToken.type == TokenType.DO) {
            cyclePr();
        } else if (currentToken.type == TokenType.IDENTIFIER) {
            prisvaivaniePr();
        } else {
            throw new ParseException(String.format(
                    "Строка %d: Ожидался оператор (do или id), а встретился %s ('%s')",
                    currentToken.line, currentToken.type, currentToken.value
            ));
        }
    }

// -------------------
    //  9.
    //  <присв>	::= id [Д8] = <выраж> [Д9]
    private void prisvaivaniePr() {

        Token idToken = currentToken;
        match(TokenType.IDENTIFIER);

        // [Д8] ‒ Проверка: объявлена ли переменная?
//        semantic.proverkaObyavPerem(idToken.value, idToken.line);
        match(TokenType.EQUAL);
        vyrazhPr();

        // [Д9] ‒ Сгенерировать триаду присваивания (:=, Результат, id)
//        String exprResult = semantic.getLastResult();
//        semantic.obrabOperand(idToken.value);
//        semantic.obrabOperator("=");
//        semantic.finishExpression();
    }

// -------------------
     // 10.
    //  <выраж>	::=- <знач> <- -
    //  <выраж>	::= <знач> [Д10] <выр_хвост>	<- id lit
    private void vyrazhPr() {
        if (currentToken.type == TokenType.MINUS) {
            match(TokenType.MINUS);
            znachPr();
        } else if (currentToken.type == TokenType.IDENTIFIER || currentToken.type == TokenType.NUMBER) {
            znachPr();
            vyrazhHvostPr();
        } else {
            throw new ParseException(String.format(
                    "Строка %d: Ожидалось начало выражения (минус, идентификатор или число), а встретился %s ('%s')",
                    currentToken.line, currentToken.type, currentToken.value
            ));
        }

    }

    //  <выр_хвост>	::= <арифм_оп> <знач> [Д11]  <+ - * \ mod>
    //  <выр_хвост>	::= ε	#
    private void vyrazhHvostPr(){
        if (currentToken.type == TokenType.PLUS ||
                currentToken.type == TokenType.MINUS ||
                currentToken.type == TokenType.MULTIPLICATION ||
                currentToken.type == TokenType.INTEGER_DIVISION ||
                currentToken.type == TokenType.MOD) {

            arifmOpPr();
            znachPr();
        }
    }

// -------------------
    //  11. 
    //  <арифм_оп>	::= +
    //  <арифм_оп> 	::= -
    //  <арифм_оп> 	::= *
    //  <арифм_оп> 	::= \
    //  <арифм_оп> 	::= mod
    private void arifmOpPr(){
        // [Д10] Положить в стек оператор.
//        semantic.obrabOperator(currentToken.value);
        if (currentToken.type == TokenType.PLUS){
            match(TokenType.PLUS);
        } else if (currentToken.type == TokenType.MINUS) {
            match(TokenType.MINUS);
        } else if (currentToken.type == TokenType.MULTIPLICATION) {
            match(TokenType.MULTIPLICATION);
        } else if (currentToken.type == TokenType.INTEGER_DIVISION) {
            match(TokenType.INTEGER_DIVISION);
        } else if (currentToken.type == TokenType.MOD) {
            match(TokenType.MOD);
        } else {
            throw new ParseException(String.format(
                    "Строка %d: Ожидался арифметический оператор (+, -, *, \\, mod), а встретился %s ('%s')",
                    currentToken.line, currentToken.type, currentToken.value
            ));
        }
    }

// -------------------
    //  12.
    //  <знач>	::= id [Д12]
    //  <знач>	::= lit [Д13]
    private void znachPr() {
        if (currentToken.type == TokenType.IDENTIFIER) {
            // [Д12] Проверка: объявлена ли? + Положить в стек.
//            semantic.proverkaObyavPerem(currentToken.value, currentToken.line);
//            semantic.obrabOperand(currentToken.value);
            match(TokenType.IDENTIFIER);
        } else if (currentToken.type == TokenType.NUMBER) {
            // [Д13] Положить число в стек операндов.
//            semantic.obrabOperand(currentToken.value);
            match(TokenType.NUMBER);
        } else {
            throw new ParseException(String.format(
                    "Строка %d: Ожидался идентификатор или число, а встретился %s ('%s')",
                    currentToken.line, currentToken.type, currentToken.value
            ));
        }
    }


// -------------------
    //  13.
    //  <цикл>	::= do while [Д14] <лог_выр> # [Д15] <спис_опер> [Д16] # loop [Д17]
    private void cyclePr(){
            match(TokenType.DO);
            match(TokenType.WHILE);

            logVyrPr();

            match(TokenType.END_STR);

            spisOperPr();

//            match(TokenType.END_STR);
            skipNewlines();
            match(TokenType.LOOP);
//            match(TokenType.END_STR);


//            throw new ParseException(String.format(
//                    "Строка %d: Ожидалось ключевое слово do, а встретился %s ('%s')",
//                    currentToken.line, currentToken.type, currentToken.value
//            ));
    }


// -------------------
    //  14.
    //  <лог_выр>	::= <лог_терм> [Д18] <лог_выр_хв>
    private void logVyrPr(){
        logTermPr();
        logVyrHvostPr();
    }

    //  <лог_выр_хв>	::= xor <лог_терм> [Д18] <лог_выр_хв>
    //  <лог_выр_хв>	::= or <лог_терм> [Д18] <лог_выр_хв>
    //  <лог_выр_хв>	::= ε
    private void logVyrHvostPr(){
        if (currentToken.type == TokenType.XOR) {
            match(TokenType.XOR);
            logTermPr();
            logVyrHvostPr();
        } else if (currentToken.type == TokenType.OR) {
            match(TokenType.OR);
            logTermPr();
            logVyrHvostPr();
        }

//        else {
//            throw new ParseException(String.format(
//                    "Строка %d: Ожидался логический оператор (or, xor), а встретился %s ('%s')",
//                    currentToken.line, currentToken.type, currentToken.value
//            ));
//
//        }
    }


// -------------------
    //  15.
    //  <лог_терм>	::= <лог_факт> [Д19] <лог_терм_хвост>

    private void logTermPr(){
        logFactPr();
        logTermHvostPr();
    }


    //  <лог_терм_хвост>	::= and <лог_факт> [Д19] <лог_терм_хвост>
    //  <лог_терм_хвост>	::= ε
    private void logTermHvostPr(){
        if (currentToken.type == TokenType.AND) {
            match(TokenType.AND);
            logFactPr();
            logTermHvostPr();
        }
    }

// -------------------
    //  16.
    //  <лог_факт>	::= <лог_оп> [Д20] <лог_факт_хвост>
    private void logFactPr(){
        logOpPr();
        logFactHvostPr();
    }

    //  <лог_факт_хвост>	::= <оп_ср> <лог_оп> [Д20]   < <> = > < >= <= >
    //  <лог_факт_хвост>	::= ε
    private void logFactHvostPr(){
        if (currentToken.type == TokenType.EQUAL
                || currentToken.type == TokenType.NOT_EQUAL
                || currentToken.type == TokenType.GREATER_THAN
                || currentToken.type == TokenType.LESS_THAN
                || currentToken.type == TokenType.GREATER_THAN_OR_EQUAL
                || currentToken.type == TokenType.LESS_THAN_OR_EQUAL) {
            opSrPr();
            logOpPr();
        }
    }


// -------------------
    //  17.
    //  <лог_оп>	::= not <лог_кон> [Д21]
    //  <лог_оп>	::= <лог_кон>
    private void logOpPr(){
        if (currentToken.type == TokenType.NOT) {
            match(TokenType.NOT);
        }
        logKonPr();
    }


// -------------------
    //  18.
    //  <лог_кон>	::= ( <лог_выр> )
    //  <лог_кон>	::= id [Д12]
    //  <лог_кон>	::= lit [Д13]
    //  <лог_кон>	::= true [Д22]
    //  <лог_кон>	::= false [Д22]
    private void logKonPr(){
        if (currentToken.type == TokenType.LEFT_PAR){
            match(TokenType.LEFT_PAR);
            logVyrPr();
            match(TokenType.RIGHT_PAR);
        } else if (currentToken.type == TokenType.IDENTIFIER) {
            match(TokenType.IDENTIFIER);
        } else if (currentToken.type == TokenType.NUMBER) {
            match(TokenType.NUMBER);
        } else if (currentToken.type == TokenType.TRUE) {
            match(TokenType.TRUE);
        } else if (currentToken.type == TokenType.FALSE) {
            match(TokenType.FALSE);
        } else {
            throw new ParseException(String.format(
                    "Строка %d: Ожидался логический операнд " +
                            "('(', идентификатор, число, true или false), а встретился %s ('%s')",
                    currentToken.line, currentToken.type, currentToken.value
            ));
        }
    }

// -------------------
    //  19.
    //  <оп_ср>	::= =
    //  <оп_ср>	::= <>
    //  <оп_ср>	::= >
    //  <оп_ср>	::= <
    //  <оп_ср>	::= >=
    //  <оп_ср>	::= <=
    private void opSrPr(){
        if (currentToken.type == TokenType.EQUAL){
            match(TokenType.EQUAL);
        } else if (currentToken.type == TokenType.NOT_EQUAL) {
            match(TokenType.NOT_EQUAL);
        } else if (currentToken.type == TokenType.GREATER_THAN) {
            match(TokenType.GREATER_THAN);
        } else if (currentToken.type == TokenType.LESS_THAN) {
            match(TokenType.LESS_THAN);
        } else if (currentToken.type == TokenType.GREATER_THAN_OR_EQUAL) {
            match(TokenType.GREATER_THAN_OR_EQUAL);
        } else if (currentToken.type == TokenType.LESS_THAN_OR_EQUAL) {
            match(TokenType.LESS_THAN_OR_EQUAL);
        } else {
            throw new ParseException(String.format(
                    "Строка %d: Ожидался оператор сравнения " +
                            "(<> = > < >= <=), а встретился %s ('%s')",
                    currentToken.line, currentToken.type, currentToken.value
            ));
        }
    }
}
