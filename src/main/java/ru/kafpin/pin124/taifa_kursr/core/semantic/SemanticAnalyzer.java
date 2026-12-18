package ru.kafpin.pin124.taifa_kursr.core.semantic;

import java.util.*;

public class SemanticAnalyzer {
    // Матрица триад: Операция, Операнд №1, Операнд №2
    // TODO: Потом переделать на массивах?
    //  Дополнительный стек для генерации
    private final List<Triad> matrix = new ArrayList<>();
    private int triadCounter = 0;

    // Стеки для метода Дейкстры
    private final Deque<String> stackOperands = new ArrayDeque<>();
    private final Deque<String> stackOperators = new ArrayDeque<>();

    // Таблица символов
    private final Map<String, VariableInfo> peremsTable = new HashMap<>();

    // Ошибки
    private final List<String> errors = new ArrayList<>();



    //  [Д5], ..., ...
    public void obyavPereps(String name, String type, int line) {
        if (peremsTable.containsKey(name)) {
            errors.add("Строка " + line + ": Переменная '" + name + "' уже объявлена");
        } else {
            peremsTable.put(name, new VariableInfo(name, type, line));
        }
    }

    // [Д8], [Д12]
    public void proverkaObyavPerem(String name, int line) {
        if (!peremsTable.containsKey(name)) {
            errors.add("Строка " + line + ": Использование необъявленной переменной '" + name + "'");
        } else {
            peremsTable.get(name).isUsed = true;
        }
    }

    // [Д9]
    public void obrabOperand(String operand) {
        stackOperands.push(operand);
    }

    // [Д9] ‒ Сгенерировать триаду присваивания (:=, Результат, id)
    public void obrabOperator(String operator) {
        while (!stackOperators.isEmpty() && getPriority(stackOperators.peek()) >= getPriority(operator)) {
            String topOp = stackOperators.pop();
            generateTriad(topOp);
        }
        stackOperators.push(operator);
    }


    public void finishExpression() {
        while (!stackOperators.isEmpty()) {
            String topOp = stackOperators.pop();
            if (!topOp.equals("(") && !topOp.equals(")")) {
                generateTriad(topOp);
            }
        }
    }


    public String getLastResult() {
        return stackOperands.isEmpty() ? "0" : stackOperands.peek();
    }
    
    
    private void generateTriad(String op) {
        if (op.equals("not")) {
            String arg = stackOperands.pop();
            matrix.add(new Triad(triadCounter, op, arg, "_"));
        } else {
            String arg2 = stackOperands.pop();
            String arg1 = stackOperands.pop();
            matrix.add(new Triad(triadCounter, op, arg1, arg2));
        }
        stackOperands.push(String.valueOf(triadCounter++));
    }

    private int getPriority(String op) {
        return switch (op) {
            case "or", "xor" -> 2;
            case "and" -> 3;
            case "not" -> 4;
            case "=", "<>", ">", "<", ">=", "<=" -> 5;
            case "+", "-" -> 6;
            case "*", "/", "mod" -> 7;
            default -> 0;
        };
    }

//    private int getPriority(TokenType type) {
//        return switch (type) {
//            case OR, XOR -> 2;
//            case AND -> 3;
//            case NOT -> 4;
//            case EQUAL, NOT_EQUAL, GREATER_THAN,
//                 LESS_THAN, GREATER_THAN_OR_EQUAL,
//                 LESS_THAN_OR_EQUAL -> 5;
//            case PLUS, MINUS -> 6;
//            case MULTIPLICATION, INTEGER_DIVISION, MOD -> 7;
//            default -> 0;
//        };
//    }

    public void printUnusedVariables() {
        for (VariableInfo info : peremsTable.values()) {
            if (!info.isUsed) {
                System.out.println("Предупреждение: Переменная '" + info.name + "' (строка " + info.lineDeclared + ") объявлена, но не используется.");
            }
        }
    }

    public List<Triad> getMatrix() { return matrix; }
    public List<String> getErrors() { return errors; }
    public Map<String, VariableInfo> getPeremsTable() { return peremsTable; }
}