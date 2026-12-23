package ru.kafpin.pin124.taifa_kursr.core.parser;

import ru.kafpin.pin124.taifa_kursr.core.lexer.Token;
import ru.kafpin.pin124.taifa_kursr.core.lexer.TokenType;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class LRParser {
    private final List<Token> tokens;
    private int currentIndex = 0;
    private Token currentToken;

    private final Deque<Integer> stackSost = new ArrayDeque<>();
    private final Deque<Object> stackRazbora = new ArrayDeque<>();

    private boolean isAccepted = false;


    public LRParser(List<Token> tokens) {
        this.tokens = tokens;
        if (!tokens.isEmpty()) {
            this.currentToken = tokens.get(0);
        }
    }

    private static final int MAX_STEPS = 10_000;

    private final List<String> trace = new ArrayList<>();
    private int steps = 0;
    private boolean traceEnabled = false;

    public void setTraceEnabled(boolean enabled) { this.traceEnabled = enabled; }
    public List<String> getTrace() { return trace; }
    public int getSteps() { return steps; }

    private void trace(String action) {
        if (!traceEnabled) return;
        Object top = stackRazbora.isEmpty() ? "ε" : stackRazbora.peek();
        trace.add(String.format("шаг %d: state=%s, top=%s, token=%s → %s",
                steps, stackSost.peek(), top, currentToken == null ? "?" : currentToken.value, action));
    }

    private void sdvig() {
        trace("SHIFT '" + currentToken.value + "'");
        stackRazbora.push(currentToken);
        nextToken();
    }

    private void perehod(int sost) {
        trace("GOTO " + sost);
        stackSost.push(sost);
    }

    private void prived(int count, String nonTerminalName) {
        trace("REDUCE(" + count + ") → " + nonTerminalName);
        for (int i = 0; i < count; i++) {
            stackSost.pop();
            stackRazbora.pop();
        }
        stackRazbora.push(new NonTerminalWrapper(nonTerminalName));
    }

//    private Token peek(int offset) {
//        int index = currentIndex + offset;
//        if (index < tokens.size()) {
//            return tokens.get(index);
//        }
//        return tokens.get(tokens.size() - 1);
//    }

    private void nextToken() {
        currentIndex++;
        if (currentIndex < tokens.size()) {
            currentToken = tokens.get(currentIndex);
        } else {
            currentToken = tokens.get(tokens.size() - 1);
        }
    }

    public void parse() {
        stackSost.push(0);

        while (!isAccepted) {
            if (++steps > MAX_STEPS) {
                throw new ParseException("LR: превышено максимальное число шагов (" + MAX_STEPS +
                        "), возможное зацикливание. state=" + stackSost.peek());
            }
            int currentState = stackSost.peek();
            switch (currentState) {
                case 0 -> state0();
                case 1 -> state1();
                case 2 -> state2();
                case 3 -> state3();
                case 4 -> state4();
                case 5 -> state5();
                case 6 -> state6();
                case 7 -> state7();
                case 8 -> state8();
                case 9 -> state9();
                case 10 -> state10();
                case 11 -> state11();
                case 12 -> state12();
                case 13 -> state13();
                case 14 -> state14();
                case 15 -> state15();
                case 16 -> state16();
                case 17 -> state17();
                case 18 -> state18();
                case 19 -> state19();
                case 20 -> state20();
                case 21 -> state21();
                case 22 -> state22();
                case 23 -> state23();
                case 24 -> state24();
                case 25 -> state25();
                case 26 -> state26();
                case 27 -> state27();
                case 28 -> state28();
                case 29 -> state29();
                case 30 -> state30();
                case 31 -> state31();
                case 32 -> state32();
                case 33 -> state33();
                case 34 -> state34();
                case 35 -> state35();
                case 36 -> state36();
                case 37 -> state37();
                case 38 -> state38();
                case 39 -> state39();
                case 40 -> state40();
                case 41 -> state41();
                case 42 -> state42();
                case 43 -> state43();
                case 44 -> state44();
                case 45 -> state45();
                case 46 -> state46();
                case 47 -> state47();
                case 48 -> state48();
                case 49 -> state49();
                case 50 -> state50();
                case 51 -> state51();
                case 52 -> state52();
                case 53 -> state53();
                case 54 -> state54();
                case 55 -> state55();
                case 56 -> state56();
                case 57 -> state57();
                case 58 -> state58();
                case 59 -> state59();
                case 60 -> state60();
                case 61 -> state61();
                case 62 -> state62();
                case 63 -> state63();
                case 64 -> state64();
                case 65 -> state65();
                case 66 -> state66();
                case 67 -> state67();
                case 68 -> state68();
                case 69 -> state69();
                case 70 -> state70();
                default -> throw new ParseException("Неизвестное состояние: " + currentState);
            }
        }

        System.out.println("Синтаксический анализ (LR) завершён успешно!");
    }


    //  <программа>		Конец разбора
    //  ε		        Сдвиг
    //  <спис_опис>		Переход в 1
    //  <опис>		    Переход в 2
    //  dim		        Переход в 3
    private void state0() {
        if (stackRazbora.isEmpty()) {
            sdvig();
            return;
        }
        Object top = stackRazbora.peek();
        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<программа>")) {
                isAccepted = true; // Успех
            } else if (nonTerminal.name.equals("<спис_опис>")) {
                perehod(1);
            } else if (nonTerminal.name.equals("<опис>")) {
                perehod(2);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.DIM) {
                perehod(3);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный токен " + terminal.value);
            }
        }
    }


    //  <спис_опис>		Сдвиг
    //  #		        Переход в 4
    private void state1() {
        Object top = stackRazbora.peek();
        if (top instanceof NonTerminalWrapper nonTerminal){
            if (nonTerminal.name.equals("<спис_опис>")) {
                sdvig();
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в состоянии 1");
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.END_STR) {
                perehod(4);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ожидался END_STR, а встретился " + terminal.value);
            }
        }
    }

    //  <опис>		Приведение(-1) к <спис_опис>
    private void state2() {
        Object top = stackRazbora.peek();
        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<опис>")) {
                prived(1, "<спис_опис>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 2");
            }
        }
    }

    //  dim		        Сдвиг
    //  <спис_перем>    Переход в 5
    //  <перем>		    Переход в 6
    //  id		        Переход в 7
    private void state3() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<спис_перем>")) {
                perehod(5);
            } else if (nonTerminal.name.equals("<перем>")){
                perehod(6);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <спис_перем> или <перем>) " + nonTerminal.name);
            }

        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.DIM) {
                sdvig();
            } else if (terminal.type == TokenType.IDENTIFIER) {
                perehod(7);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался DIM или ID) " + terminal.value);
            }
        }
    }

    //  #       		Сдвиг
    //  <спис_опер>		Переход в 8
    //  <опис>		    Переход в 9
    //  dim		        Переход в 3
    //  <опер>		    Переход в 10
    //  <цикл>		    Переход в 11
    //  <присв>		    Переход в 12
    //  do		        Переход в 13
    //  id		        Переход в 14
    private void state4() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<спис_опер>")) {
                perehod(8);
            } else if (nonTerminal.name.equals("<опис>")) {
                perehod(9);
            } else if (nonTerminal.name.equals("<опер>")) {
                perehod(10);
            } else if (nonTerminal.name.equals("<цикл>")) {
                perehod(11);
            } else if (nonTerminal.name.equals("<присв>")) {
                perehod(12);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <спис_опер>, <опис>, <опер>, <цикл> или <присв>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.END_STR) {
                sdvig();
            } else if (terminal.type == TokenType.DIM) {
                perehod(3);
            } else if (terminal.type == TokenType.DO) {
                perehod(13);
            } else if (terminal.type == TokenType.IDENTIFIER) {
                perehod(14);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался END_STR, DIM, DO или ID) " + terminal.type);
            }
        }
    }

    //  <спис_перем>    	#	Приведение(-2) к <опис>
    //  <спис_перем>    	,	Сдвиг
    //  ,		        Переход в 15

    private void state5() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<спис_перем>")) {
                if (currentToken.type == TokenType.END_STR) {
                    prived(2, "<опис>");
                } else if (currentToken.type == TokenType.COMMA){
                    sdvig();
                } else {
                    throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал во входном стеке (ожидался END_STR или COMMA) " + currentToken.value);
                }
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <спис_перем>) " + nonTerminal.name);
            }
        }
        else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.COMMA) {
                perehod(15);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался COMMA) " + terminal.value);
            }
        }
    }

    //  <перем>		            Приведение(-1) к <спис_перем>
    private void state6() {
        Object top = stackRazbora.peek();
        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<перем>")) {
                prived(1, "<спис_перем>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 6");

            }
        }
    }
    //  id		Сдвиг
    //  as		Переход в 16
    private void state7() {
        Object top = stackRazbora.peek();
        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.IDENTIFIER) {
                sdvig();
            } else if (terminal.type == TokenType.AS) {
                perehod(16);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался ID или AS) " + terminal.type);
            }
        }
    }


    //  <спис_опер>		Сдвиг
    //  #	        	Переход в 17
    private void state8() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<спис_опер>")) {
                sdvig();
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <спис_опер>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.END_STR) {
                perehod(17);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался END_STR) " + terminal.type);
            }
        }
    }

    //  <опис>		Приведение(-3) к <спис_опис>
    private void state9() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<опис>")) {
                prived(3, "<спис_опис>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 9");
            }
        }
    }

    //  <опер>		Приведение(-1) к <спис_опер>
    private void state10() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<опер>")) {
                prived(1, "<спис_опер>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 10");
            }
        }
    }

    //  <цикл>		Приведение(-1) к <опер>
    private void state11() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<цикл>")) {
                prived(1, "<опер>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 11");
            }
        }
    }

    //  <присв>		Приведение(-1) к <опер>
    private void state12() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<присв>")) {
                prived(1,"<опер>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 12");
            }
        }
    }

    //  do	    	Сдвиг
    //  while		Переход в 18
    private void state13() {
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.DO) {
                sdvig();
            } else if (terminal.type == TokenType.WHILE) {
                perehod(18);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался DO или WHILE) " + terminal.type);
            }
        }
    }

    //  id		Сдвиг
    //  =		Переход в 19
    private void state14() {
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.IDENTIFIER) {
                sdvig();
            } else if (terminal.type == TokenType.EQUAL) {
                perehod(19);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался ID или EQUAL) " + terminal.type);
            }
        }
    }


    //  ,		    Сдвиг
    //  <перем>		Переход в 20
    //  id		    Переход в 7
    private void state15() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<перем>")) {
                perehod(20);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <перем>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.COMMA) {
                sdvig();
            } else if (terminal.type == TokenType.IDENTIFIER) {
                perehod(7);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался COMMA или ID) " + terminal.type);
            }
        }
    }


    //  as  		Сдвиг
    //  <тип>		Переход в 21
    //  integer		Переход в 22
    //  byte		Переход в 23
    private void state16() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<тип>")) {
                perehod(21);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <тип>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.AS) {
                sdvig();
            } else if (terminal.type == TokenType.INTEGER) {
                perehod(22);
            } else if (terminal.type == TokenType.BYTE) {
                perehod(23);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался AS, INTEGER или BYTE) " + terminal.type);
            }
        }
    }

    //  #		    Сдвиг
    //  $		    Переход в 24
    //  <опер>		Переход в 25
    //  <цикл>		Переход в 11
    //  <присв>		Переход в 12
    //  do	    	Переход в 13
    //  id		    Переход в 14
    private void state17() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<опер>")) {
                perehod(25);
            } else if (nonTerminal.name.equals("<цикл>")) {
                perehod(11);
            } else if (nonTerminal.name.equals("<присв>")) {
                perehod(12);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <опер>, <цикл> или <присв>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.END_STR) {
                sdvig();
            } else if (terminal.type == TokenType.END_FILE) {
                perehod(24);
            } else if (terminal.type == TokenType.DO) {
                perehod(13);
            } else if (terminal.type == TokenType.IDENTIFIER) {
                perehod(14);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался END_STR, END_FILE, DO или ID) " + terminal.type);
            }
        }
    }

    //  while   		Сдвиг
    //  <лог_выр>		Переход в 26
    //  <лог_терм>		Переход в 27
    //  <лог_факт>		Переход в 28
    //  <лог_оп>		Переход в 29
    //  not		        Переход в 30
    //  <лог_кон>		Переход в 31
    //  (		        Переход в 32
    //  id		        Переход в 33
    //  lit		        Переход в 34
    //  true		    Переход в 35
    //  false		    Переход в 36
    private void state18() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<лог_выр>")) {
                perehod(26);
            } else if (nonTerminal.name.equals("<лог_терм>")) {
                perehod(27);
            } else if (nonTerminal.name.equals("<лог_факт>")) {
                perehod(28);
            } else if (nonTerminal.name.equals("<лог_оп>")) {
                perehod(29);
            } else if (nonTerminal.name.equals("<лог_кон>")) {
                perehod(31);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <лог_выр>, <лог_терм>, <лог_факт>, <лог_оп> или <лог_кон>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.WHILE) {
                sdvig();
            } else if (terminal.type == TokenType.NOT) {
                perehod(30);
            } else if (terminal.type == TokenType.LEFT_PAR) {
                perehod(32);
            } else if (terminal.type == TokenType.IDENTIFIER) {
                perehod(33);
            } else if (terminal.type == TokenType.NUMBER) {
                perehod(34);
            } else if (terminal.type == TokenType.TRUE) {
                perehod(35);
            } else if (terminal.type == TokenType.FALSE) {
                perehod(36);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался WHILE, NOT, LEFT_PAR, IDENTIFIER, NUMBER, TRUE, FALSE) " + terminal.type);
            }
        }
    }

    //  =   		Сдвиг
    //  <выраж>		Переход в 37
    //  <знач>		Переход в 38
    //  -	    	Переход в 39
    //  id		    Переход в 40
    //  lit		    Переход в 41
    private void state19() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<выраж>")) {
                perehod(37);
            } else if (nonTerminal.name.equals("<знач>")) {
                perehod(38);
            } else  {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <выраж> или <знач>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.EQUAL) {
                sdvig();
            } else if (terminal.type == TokenType.MINUS) {
                perehod(39);
            } else if (terminal.type == TokenType.IDENTIFIER) {
                perehod(40);
            } else if (terminal.type == TokenType.NUMBER) {
                perehod(41);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался EQUAL, MINUS, ID или NUMBER) " + terminal.type);
            }
        }
    }

    //  <перем>		Приведение(-3) к <спис_перем>
    private void state20() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<перем>")) {
                prived(3, "<спис_перем>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 20");
            }
        }
    }

    //  <тип>		Приведение(-3) к <перем>
    private void state21() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<тип>")) {
                prived(3, "<перем>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 21");
            }
        }
    }

    //  integer		Приведение(-1) к <тип>
    private void state22() {
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.INTEGER) {
                prived(1, "<тип>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 22");
            }
        }
    }

    //  byte		Приведение(-1) к <тип>
    private void state23() {
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.BYTE) {
                prived(1, "<тип>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 23");
            }
        }
    }

    //  $		Приведение(-5) к <программа>
    private void state24() {
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.END_FILE) {
                prived(5, "<программа>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 24");
            }
        }
    }

    //  <опер>		Приведение(-3) к <спис_опер>
    private void state25() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<опер>")) {
                prived(3, "<спис_опер>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 25");
            }
        }
    }


    //  <лог_выр>		Сдвиг
    //  #		        Переход в 42
    //  xor		        Переход в 43
    //  or		        Переход в 44
    private void state26() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<лог_выр>")) {
                sdvig();
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <лог_выр>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.END_STR) {
                perehod(42);
            } else if (terminal.type == TokenType.XOR) {
                perehod(43);
            } else if (terminal.type == TokenType.OR) {
                perehod(44);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался END_STR, OR или XOR) " + terminal.type);
            }
        }
    }

    //  <лог_терм>	xor or # )	Приведение(-1) к <лог_выр>
    //  <лог_терм>	and	        Сдвиг
    //  and		                Переход в 45
    private void state27() {
        Object top = stackRazbora.peek();
        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<лог_терм>")) {
                if (currentToken.type == TokenType.XOR || currentToken.type == TokenType.OR || currentToken.type == TokenType.END_STR || currentToken.type == TokenType.RIGHT_PAR) {
                    prived(1, "<лог_выр>");
                } else if (currentToken.type == TokenType.AND) {
                    sdvig();
                } else {
                    throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 27");
                }
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <лог_терм>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.AND) {
                perehod(45);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался AND) " + terminal.type);
            }
        }
    }

    //  <лог_факт>		Приведение(-1) к <лог_терм>
    private void state28() {
        Object top = stackRazbora.peek();
        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<лог_факт>")) {
                prived(1, "<лог_терм>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 28");
            }
        }
    }

    //  <лог_оп>	and xor or # )	Приведение(-1) к <лог_факт>
    //  <лог_оп>	<> = > < >= <=	Сдвиг
    //  <оп_ср>	                	Переход в 46
    //  =		                    Переход в 47
    //  <>		                   Переход в 48
    //  >		                   Переход в 49
    //  <		                   Переход в 50
    //  >=		                   Переход в 51
    //  <=		                   Переход в 52
    private void state29() {
        Object top = stackRazbora.peek();
        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<лог_оп>")) {
                if (currentToken.type == TokenType.AND || currentToken.type == TokenType.XOR || currentToken.type == TokenType.OR || currentToken.type == TokenType.END_STR || currentToken.type == TokenType.RIGHT_PAR) {
                    prived(1, "<лог_факт>");
                } else if (currentToken.type == TokenType.NOT_EQUAL || currentToken.type == TokenType.EQUAL || currentToken.type == TokenType.GREATER_THAN || currentToken.type == TokenType.GREATER_THAN_OR_EQUAL || currentToken.type == TokenType.LESS_THAN || currentToken.type == TokenType.LESS_THAN_OR_EQUAL) {
                    sdvig();
                } else {
                    throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 29");
                }
            } else if (nonTerminal.name.equals("<оп_ср>")) {
                perehod(46);

            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <лог_факт> или <оп_ср>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.EQUAL) {
                perehod(47);
            } else if (terminal.type == TokenType.NOT_EQUAL) {
                perehod(48);
            } else if (terminal.type == TokenType.GREATER_THAN) {
                perehod(49);
            } else if (terminal.type == TokenType.LESS_THAN) {
                perehod(50);
            } else if (terminal.type == TokenType.GREATER_THAN_OR_EQUAL) {
                perehod(51);
            } else if (terminal.type == TokenType.LESS_THAN_OR_EQUAL) {
                perehod(52);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался AND) " + terminal.type);
            }
        }
    }

    //  not		        Сдвиг
    //  <лог_кон>		Переход в 53
    //  (		        Переход в 32
    //  id		        Переход в 33
    //  lit		        Переход в 34
    //  true		    Переход в 35
    //  false		    Переход в 36
    private void state30() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<лог_кон>")) {
                perehod(53);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <лог_кон>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.NOT) {
                sdvig();
            } else if (terminal.type == TokenType.LEFT_PAR) {
                perehod(32);
            } else if (terminal.type == TokenType.IDENTIFIER) {
                perehod(33);
            } else if (terminal.type == TokenType.NUMBER) {
                perehod(34);
            } else if (terminal.type == TokenType.TRUE) {
                perehod(35);
            } else if (terminal.type == TokenType.FALSE) {
                perehod(36);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался NOT, LEFT_PAR, ID, NUMBER, TRUE или FALSE) " + terminal.type);
            }
        }
    }

    //  <лог_кон>		Приведение(-1) к <лог_оп>
    private void state31() {
        Object top = stackRazbora.peek();
        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<лог_кон>")) {
                prived(1, "<лог_оп>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 31");
            }
        }
    }


    //  (		        Сдвиг
    //  <лог_выр>		Переход в 54
    //  <лог_терм>		Переход в 27
    //  <лог_факт>		Переход в 28
    //  <лог_оп>		Переход в 29
    //  not		        Переход в 30
    //  <лог_кон>		Переход в 31
    //  (   	    	Переход в 32
    //  id	        	Переход в 33
    //  lit		        Переход в 34
    //  true		    Переход в 35
    //  false		    Переход в 36
    private void state32() {
        Object top = stackRazbora.peek();
        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<лог_выр>")) {
                perehod(54);
            } else if (nonTerminal.name.equals("<лог_терм>")) {
                perehod(27);
            } else if (nonTerminal.name.equals("<лог_факт>")) {
                perehod(28);
            }else if (nonTerminal.name.equals("<лог_оп>")) {
                perehod(29);
            }else if (nonTerminal.name.equals("<лог_кон>")) {
                perehod(31);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <лог_выр>, <лог_терм>, <лог_факт>, <лог_оп>, <лог_кон>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.LEFT_PAR) {
                sdvig();
            } else if (terminal.type == TokenType.NOT) {
                perehod(30);
//            } else if (currentToken.type == TokenType.LEFT_PAR) {
//                perehod(32);
            } else if (terminal.type == TokenType.IDENTIFIER) {
                perehod(33);
            } else if (terminal.type == TokenType.NUMBER) {
                perehod(34);
            } else if (terminal.type == TokenType.TRUE) {
                perehod(35);
            } else if (terminal.type == TokenType.FALSE) {
                perehod(36);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался NOT, LEFT_PAR, ID, NUMBER, TRUE или FALSE) " + terminal.type);
            }
        }

    }

    //  id		Приведение(-1) к <лог_кон>
    private void state33(){
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.IDENTIFIER) {
                prived(1, "<лог_кон>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 33");
            }
        }
    }

    //  lit		Приведение(-1) к <лог_кон>
    private void state34(){
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.NUMBER) {
                prived(1, "<лог_кон>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 34");
            }
        }
    }

    //  true		Приведение(-1) к <лог_кон>
    private void state35(){
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.TRUE) {
                prived(1, "<лог_кон>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 35");
            }
        }
    }

    //  false		Приведение(-1) к <лог_кон>
    private void state36(){
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.FALSE) {
                prived(1, "<лог_кон>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 36");
            }
        }
    }

    //  <выраж>		Приведение(-3) к <присв>
    private void state37(){
        Object top = stackRazbora.peek();
        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<выраж>")) {
                prived(3, "<присв>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 37");
            }
        }
    }

    //  <знач>	#	            Приведение(-1) к <выраж>
    //  <знач>	+ - * \ mod	    Сдвиг
    //  +		                Переход в 56
    //  -		                Переход в 57
    //  *	                	Переход в 58
    //  \		                Переход в 59
    //  mod	                	Переход в 60
    private void state38() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<знач>")) {
                if (currentToken.type == TokenType.END_STR) {
                    prived(1, "<выраж>");
                } else if (currentToken.type == TokenType.PLUS || currentToken.type == TokenType.MINUS
                        || currentToken.type == TokenType.MULTIPLICATION || currentToken.type == TokenType.INTEGER_DIVISION ||
                        currentToken.type == TokenType.MOD) {
                    sdvig();
                } else {
                    throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 38");
                }
            } else if (nonTerminal.name.equals("<арифм_оп>")) {
                perehod(55);
            } else  {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <знач>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.PLUS) {
                perehod(56);
            } else if (terminal.type == TokenType.MINUS) {
                perehod(57);
            } else if (terminal.type == TokenType.MULTIPLICATION) {
                perehod(58);
            } else if (terminal.type == TokenType.INTEGER_DIVISION) {
                perehod(59);
            } else if (terminal.type == TokenType.MOD) {
                perehod(60);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался EQUAL, MINUS, ID или NUMBER) " + terminal.type);
            }
        }

    }

    //  -		    Сдвиг
    //  <знач>		Переход в 61
    //  id		    Переход в 40
    //  lit		    Переход в 41
    private void state39() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<знач>")) {
                perehod(61);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <знач>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.MINUS) {
                sdvig();
            } else if (terminal.type == TokenType.IDENTIFIER) {
                perehod(40);
            } else if (terminal.type == TokenType.NUMBER) {
                perehod(41);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался MINUS, ID или NUMBER) " + terminal.type);
            }
        }
    }

    //  id		Приведение(-1) к <знач>
    private void state40(){
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.IDENTIFIER) {
                prived(1, "<знач>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 40");
            }
        }
    }

    //  lit 		Приведение(-1) к <знач>
    private void state41(){
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.NUMBER) {
                prived(1, "<знач>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 41");
            }
        }
    }


    //  #		        Сдвиг
    //  <спис_опер>		Переход в 62
    //  <опер>		    Переход в 10
    //  <цикл>		    Переход в 11
    //  <присв>		    Переход в 12
    //  do		        Переход в 13
    //  id	    	    Переход в 14
    private void state42() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<спис_опер>")) {
                perehod(62);
            } else if (nonTerminal.name.equals("<опер>")) {
                perehod(10);
            } else if (nonTerminal.name.equals("<цикл>")) {
                perehod(11);
            } else if (nonTerminal.name.equals("<присв>")) {
                perehod(12);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <спис_опер>, <опер>, <цикл>, <присв>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.END_STR) {
                sdvig();
            } else if (terminal.type == TokenType.DO) {
                perehod(13);
            } else if (terminal.type == TokenType.IDENTIFIER) {
                perehod(14);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался END_STR, DO или IDENTIFIER) " + terminal.type);
            }
        }
    }

    //  xor		        Сдвиг
    //  <лог_терм>		Переход в 63
    //  <лог_факт>		Переход в 28
    //  <лог_оп>		Переход в 29
    //  not		        Переход в 30
    //  <лог_кон>		Переход в 31
    //  (		        Переход в 32
    //  id	    	    Переход в 33
    //  lit     		Переход в 34
    //  true	    	Переход в 35
    //  false	    	Переход в 36
    private void state43() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<лог_терм>")) {
                perehod(63);
            } else if (nonTerminal.name.equals("<лог_факт>")) {
                perehod(28);
            } else if (nonTerminal.name.equals("<лог_оп>")) {
                perehod(29);
            } else if (nonTerminal.name.equals("<лог_кон>")) {
                perehod(31);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <лог_терм>, <лог_факт>, <лог_оп> или <лог_кон>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.XOR) {
                sdvig();
            } else if (terminal.type == TokenType.NOT) {
                perehod(30);
            } else if (terminal.type == TokenType.LEFT_PAR) {
                perehod(32);
            } else if (terminal.type == TokenType.IDENTIFIER) {
                perehod(33);
            } else if (terminal.type == TokenType.NUMBER) {
                perehod(34);
            } else if (terminal.type == TokenType.TRUE) {
                perehod(35);
            } else if (terminal.type == TokenType.FALSE) {
                perehod(36);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался XOR, NOT, LEFT_PAR, IDENTIFIER, NUMBER, TRUE или FALSE) " + terminal.type);
            }
        }
    }

    //  or		        Сдвиг
    //  <лог_терм>		Переход в 64
    //  <лог_факт>		Переход в 28
    //  <лог_оп>		Переход в 29
    //  not		        Переход в 30
    //  <лог_кон>		Переход в 31
    //  (	        	Переход в 32
    //  id	        	Переход в 33
    //  lit     		Переход в 34
    //  true	    	Переход в 35
    //  false	    	Переход в 36
    private void state44() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<лог_терм>")) {
                perehod(64);
            } else if (nonTerminal.name.equals("<лог_факт>")) {
                perehod(28);
            } else if (nonTerminal.name.equals("<лог_оп>")) {
                perehod(29);
            } else if (nonTerminal.name.equals("<лог_кон>")) {
                perehod(31);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <лог_терм>, <лог_факт>, <лог_оп> или <лог_кон>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.OR) {
                sdvig();
            } else if (terminal.type == TokenType.NOT) {
                perehod(30);
            } else if (terminal.type == TokenType.LEFT_PAR) {
                perehod(32);
            } else if (terminal.type == TokenType.IDENTIFIER) {
                perehod(33);
            } else if (terminal.type == TokenType.NUMBER) {
                perehod(34);
            } else if (terminal.type == TokenType.TRUE) {
                perehod(35);
            } else if (terminal.type == TokenType.FALSE) {
                perehod(36);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался OR, NOT, LEFT_PAR, IDENTIFIER, NUMBER, TRUE или FALSE) " + terminal.type);
            }
        }
    }



    //  and		        Сдвиг
    //  <лог_факт>		Переход в 65
    //  <лог_оп>		Переход в 29
    //  not		        Переход в 30
    //  <лог_кон>		Переход в 31
    //  (		        Переход в 32
    //  id		        Переход в 33
    //  lit		        Переход в 34
    //  true		    Переход в 35
    //  false		    Переход в 36
    private void state45() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<лог_факт>")) {
                perehod(65);
            } else if (nonTerminal.name.equals("<лог_оп>")) {
                perehod(29);
            } else if (nonTerminal.name.equals("<лог_кон>")) {
                perehod(31);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <лог_факт>, <лог_оп> или <лог_кон>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.AND) {
                sdvig();
            } else if (terminal.type == TokenType.NOT) {
                perehod(30);
            } else if (terminal.type == TokenType.LEFT_PAR) {
                perehod(32);
            } else if (terminal.type == TokenType.IDENTIFIER) {
                perehod(33);
            } else if (terminal.type == TokenType.NUMBER) {
                perehod(34);
            } else if (terminal.type == TokenType.TRUE) {
                perehod(35);
            } else if (terminal.type == TokenType.FALSE) {
                perehod(36);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался AND, NOT, LEFT_PAR, IDENTIFIER, NUMBER, TRUE или FALSE) " + terminal.type);
            }
        }
    }

    //  <оп_ср>		    Сдвиг
    //  <лог_оп>		Переход в 66
    //  not		        Переход в 30
    //  <лог_кон>		Переход в 31
    //  (		        Переход в 32
    //  id	        	Переход в 33
    //  lit 	    	Переход в 34
    //  true	    	Переход в 35
    //  false	    	Переход в 36
    private void state46() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<оп_ср>")) {
                sdvig();
            } else if (nonTerminal.name.equals("<лог_оп>")) {
                perehod(66);
            } else if (nonTerminal.name.equals("<лог_кон>")) {
                perehod(31);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <оп_ср>, <лог_оп> или <лог_кон>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.NOT) {
                perehod(30);
            } else if (terminal.type == TokenType.LEFT_PAR) {
                perehod(32);
            } else if (terminal.type == TokenType.IDENTIFIER) {
                perehod(33);
            } else if (terminal.type == TokenType.NUMBER) {
                perehod(34);
            } else if (terminal.type == TokenType.TRUE) {
                perehod(35);
            } else if (terminal.type == TokenType.FALSE) {
                perehod(36);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался NOT, LEFT_PAR, IDENTIFIER, NUMBER, TRUE или FALSE) " + terminal.type);
            }
        }
    }

    //  =		Приведение(-1) к <оп_ср>
    private void state47(){
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.EQUAL) {
                prived(1, "<оп_ср>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 47");
            }
        }
    }

    //  <>		Приведение(-1) к <оп_ср>
    private void state48(){
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.NOT_EQUAL) {
                prived(1, "<оп_ср>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 48");
            }
        }
    }


    //  >		Приведение(-1) к <оп_ср>
    private void state49(){
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.GREATER_THAN) {
                prived(1, "<оп_ср>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 49");
            }
        }
    }


    //  <		Приведение(-1) к <оп_ср>
    private void state50(){
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.LESS_THAN) {
                prived(1, "<оп_ср>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 50");
            }
        }
    }


    //  >=		Приведение(-1) к <оп_ср>
    private void state51(){
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.GREATER_THAN_OR_EQUAL) {
                prived(1, "<оп_ср>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 51");
            }
        }
    }



    //  <=		Приведение(-1) к <оп_ср>
    private void state52(){
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.LESS_THAN_OR_EQUAL) {
                prived(1, "<оп_ср>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 52");
            }
        }
    }



    //  <лог_кон>		Приведение(-2) к <лог_оп>
    private void state53(){
        Object top = stackRazbora.peek();
        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<лог_кон>")) {
                prived(2, "<лог_оп>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 53");
            }
        }
    }

    //  <лог_выр>		Сдвиг
    //  )		        Переход в 67
    //  xor	        	Переход в 43
    //  or		        Переход в 44
    private void state54() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<лог_выр>")) {
                sdvig();
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <лог_выр>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.RIGHT_PAR) {
                perehod(67);
            } else if (terminal.type == TokenType.XOR) {
                perehod(43);
            } else if (terminal.type == TokenType.OR) {
                perehod(44);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался RIGHT_PAR, XOR или OR) " + terminal.type);
            }
        }
    }

    //  <арифм_оп>		Сдвиг
    //  <знач>		    Переход в 68
    //  id		       Переход в 40
    //  lit 	    	Переход в 41
    private void state55() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<арифм_оп>")) {
                sdvig();
            } else if (nonTerminal.name.equals("<знач>")) {
                perehod(68);
            }else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <арифм_оп> или <знач>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.IDENTIFIER) {
                perehod(40);
            } else if (terminal.type == TokenType.NUMBER) {
                perehod(41);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался ID, или NUMBER) " + terminal.type);
            }
        }
    }


    //  +	    	Приведение(-1) к <арифм_оп>
    private void state56(){
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.PLUS) {
                prived(1, "<арифм_оп>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 56");
            }
        }
    }



    //  -		    Приведение(-1) к <арифм_оп>
    private void state57(){
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.MINUS) {
                prived(1, "<арифм_оп>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 57");
            }
        }
    }


    //  *		    Приведение(-1) к <арифм_оп>
    private void state58(){
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.MULTIPLICATION) {
                prived(1, "<арифм_оп>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 58");
            }
        }
    }




    //  \		    Приведение(-1) к <арифм_оп>
    private void state59(){
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.INTEGER_DIVISION) {
                prived(1, "<арифм_оп>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 59");
            }
        }
    }


    //  mod		    Приведение(-1) к <арифм_оп>
    private void state60(){
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.MOD) {
                prived(1, "<арифм_оп>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 60");
            }
        }
    }


    //  <знач>		Приведение(-2) к <выраж>
    private void state61(){
        Object top = stackRazbora.peek();
        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<знач>")) {
                prived(2, "<выраж>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 61");
            }
        }
    }

    //  <спис_опер>		Сдвиг
    //  #	        	Переход в 69
    private void state62() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<спис_опер>")) {
                sdvig();
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <спис_опер>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.END_STR) {
                perehod(69);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался END_STR) " + terminal.type);
            }
        }
    }

    //  <лог_терм>	or xor # )	Приведение(-3) к <лог_выр>
    //  <лог_терм>	and	Сдвиг
    //  and		    Переход в 45
    private void state63() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<лог_терм>")) {
                if (currentToken.type == TokenType.OR || currentToken.type == TokenType.XOR || currentToken.type == TokenType.END_STR || currentToken.type == TokenType.RIGHT_PAR) {
                    prived(3,"<лог_выр>");
                } else if (currentToken.type == TokenType.AND) {
                    sdvig();
                } else {
                    throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 63");
                }
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <лог_терм>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.AND) {
                perehod(45);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался AND) " + terminal.type);
            }
        }
    }


    //  <лог_терм>	or xor # )	Приведение(-3) к <лог_выр>
    //  <лог_терм>	and	        Сдвиг
    //  and		                Переход в 45
    private void state64() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<лог_терм>")) {
                if (currentToken.type == TokenType.OR || currentToken.type == TokenType.XOR || currentToken.type == TokenType.END_STR || currentToken.type == TokenType.RIGHT_PAR) {
                    prived(3,"<лог_выр>");
                } else if (currentToken.type == TokenType.AND) {
                    sdvig();
                } else {
                    throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 64");
                }
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <лог_терм>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.AND) {
                perehod(45);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался AND) " + terminal.type);
            }
        }
    }
    //  <лог_факт>		Приведение(-3) к <лог_терм>
    private void state65() {
        Object top = stackRazbora.peek();
        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<лог_факт>")) {
                prived(3, "<лог_терм>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 65");
            }
        }
    }

    //  <лог_оп>		Приведение(-3) к <лог_факт>
    private void state66() {
        Object top = stackRazbora.peek();
        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<лог_оп>")) {
                prived(3, "<лог_факт>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 66");
            }
        }
    }

    //  )		        Приведение(-3) к <лог_кон>
    private void state67() {
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.RIGHT_PAR) {
                prived(3, "<лог_кон>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 67");
            }
        }
    }

    //  <знач>		    Приведение(-3) к <выраж>
    private void state68() {
        Object top = stackRazbora.peek();
        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<знач>")) {
                prived(3, "<выраж>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 68");
            }
        }
    }

    //  #		    Сдвиг
    //  loop		Переход в 70
    //  <опер>		Переход в 25
    //  <цикл>		Переход в 11
    //  <присв>		Переход в 12
    //  do		    Переход в 13
    //  id		    Переход в 14
    private void state69() {
        Object top = stackRazbora.peek();

        if (top instanceof NonTerminalWrapper nonTerminal) {
            if (nonTerminal.name.equals("<опер>")) {
                perehod(25);
            } else if (nonTerminal.name.equals("<цикл>")) {
                perehod(11);
            } else if (nonTerminal.name.equals("<присв>")) {
                perehod(12);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный нетерминал (ожидался <опер>, <цикл> или <присв>) " + nonTerminal.name);
            }
        } else if (top instanceof Token terminal) {
            if (terminal.type == TokenType.END_STR) {
                sdvig();
            } else if (terminal.type == TokenType.LOOP) {
                perehod(70);
            } else if (terminal.type == TokenType.DO) {
                perehod(13);
            } else if (terminal.type == TokenType.IDENTIFIER) {
                perehod(14);
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Неожиданный терминал (ожидался END_STR, LOOP, DO, или IDENTIFIER) " + terminal.type);
            }
        }
    }

    //  loop		Приведение(-7) к <цикл>
    private void state70() {
        Object top = stackRazbora.peek();

        if (top instanceof Token terminal) {
            if (terminal.type == TokenType.LOOP) {
                prived(7, "<цикл>");
            } else {
                throw new ParseException("Строка " + currentToken.line + ": Ошибка в свёртке в состоянии 70");
            }
        }
    }
}
