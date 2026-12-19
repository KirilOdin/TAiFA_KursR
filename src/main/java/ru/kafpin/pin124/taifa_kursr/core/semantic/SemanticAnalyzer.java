package ru.kafpin.pin124.taifa_kursr.core.semantic;

import java.util.*;

public class SemanticAnalyzer {

    // TODO: Потом переделать на массивах?
    //  Дополнительный стек для генерации?

    // Матрица триад: Операция, Операнд №1, Операнд №2
    private final List<Triad> matrix = new ArrayList<>();
    private int triadCounter = 0;

    // Таблица символов
    private VariableInfo[] peremsTable = new VariableInfo[16];

    private int peremsCount = 0;
    private int nextSlot = 1;

    // Стеки для метода Дейкстры
    private final Deque<String> stackOperands = new ArrayDeque<>();
    private final Deque<String> stackOperators = new ArrayDeque<>();

    // Таблица символов
//    private final Map<String, VariableInfo> peremsTable = new HashMap<>();

    // Ошибки
    private final List<String> errors = new ArrayList<>();

    // Предупреждения
    private final List<String> warnings = new ArrayList<>();


    /*
    [Д1] -> startProgram()
    [Д2] -> finishProgram()
    [Д3] -> пустая метка
    [Д4] -> реализация в парсере - peremPr()
    [Д5] -> obyavPerem()
    [Д6] -> реализация в парсере - typePr()
    [Д7] -> реализация в парсере - typePr()
    [Д8] -> proverkaObyavPerem()
    [Д9] ->
    [Д10] -> obrabOperator()
    [Д11] ->
    [Д12] -> proverkaObyavPerem() +
    [Д13] ->
    [Д14] ->
    [Д15] ->
    [Д16] ->
    [Д17] ->
    [Д18] ->
    [Д19] ->
    [Д20] ->
    [Д21] ->
    [Д22] ->
    */


    // [Д1] - начало <программа>
    // Инициализация таблицы символов (SymbolTable), стеков и списка триад.
    public void startProgram() {
        matrix.clear();
        triadCounter = 0;
        stackOperands.clear();
        stackOperators.clear();
//        peremsTable.clear();
        clearPerems();
        errors.clear();
        warnings.clear();
    }

    // [Д2] - конец <программа>
    // Конец работы программы, выгрузка из стеков значений, очистка структур?
    public void finishProgram() {
        if (!stackOperands.isEmpty() || !stackOperators.isEmpty()) {
            errors.add("Внутренняя ошибка: стеки выражений не пусты в конце программы");
        }

        warnings.clear();
        for (int i = 0; i < peremsCount; i++) {
            VariableInfo info = peremsTable[i];
            if (!info.isUsed) {
                warnings.add(String.format(
                        "Предупреждение: переменная '%s' (строка %d) объявлена, но не используется",
                        info.name, info.lineDeclared));
            }
        }
    }


//    public void finishProgram() {
//        // TODO: Отладка содержимого!
//
//        // к концу программы стеки выражений должны быть пусты
//        if (!stackOperands.isEmpty() || !stackOperators.isEmpty()) {
//            errors.add("Внутренняя ошибка: стеки выражений не пусты в конце программы");
//        }
//
//        warnings.clear();
//        for (VariableInfo info : peremsTable.values()) {
//            if (!info.isUsed) {
//                warnings.add(String.format(
//                        "Предупреждение: переменная '%s' (строка %d) объявлена, но не используется",
//                        info.name, info.lineDeclared));
//            }
//        }

//    }



    public List<String> getWarnings() {
        return warnings;
    }




    //  [Д5], ..., ...
//    public void obyavPerem(String name, String type, int line) {
//        if (peremsTable.containsKey(name)) {
//            errors.add("Строка " + line + ": Переменная '" + name + "' уже объявлена");
//        } else {
//            peremsTable.put(name, new VariableInfo(name, type, line));
//        }
//    }

    // [Д5] - начало <программа>
    public void obyavPerem(String name, String type, int line) {
        if (findByName(name) != null) {
            errors.add("Строка " + line + ": Переменная '" + name + "' уже объявлена");
            return;
        }
        if (peremsCount == peremsTable.length) {
            peremsTable = Arrays.copyOf(peremsTable, peremsTable.length * 2);
        }
        VariableInfo info = new VariableInfo(name, type, line);
        info.slotIndex = nextSlot++;
        peremsTable[peremsCount++] = info;
    }


//    public void proverkaObyavPerem(String name, int line) {
//        if (!peremsTable.containsKey(name)) {
//            errors.add("Строка " + line + ": Использование необъявленной переменной '" + name + "'");
//        } else {
//            peremsTable.get(name).isUsed = true;
//        }
//    }

    // [Д8], [Д12]
    public void proverkaObyavPerem(String name, int line) {
        VariableInfo info = findByName(name);
        if (info == null) {
            errors.add("Строка " + line + ": Использование необъявленной переменной '" + name + "'");
        } else {
            info.isUsed = true;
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
        if (op.equals("not") || op.equals("uminus")) {
            String arg = stackOperands.pop();
            matrix.add(new Triad(triadCounter, op, arg, "_"));
        } else {
            String arg2 = stackOperands.pop();
            String arg1 = stackOperands.pop();
            matrix.add(new Triad(triadCounter, op, arg1, arg2));
        }
        stackOperands.push(String.valueOf(triadCounter++));
    }

//    private int getPriority(String op) {
//        return switch (op) {
//            case "or", "xor" -> 2;
//            case "and" -> 3;
//            case "not" -> 4;
//            case "=", "<>", ">", "<", ">=", "<=" -> 5;
//            case "+", "-" -> 6;
//            case "*", "\\", "mod" -> 7;
//            default -> 0;
//        };
//    }


    private int getPriority(String op) {
        return switch (op) {
            case "or", "xor" -> 2;
            case "and" -> 3;
            case "not" -> 4;
            case "=", "<>", ">", "<", ">=", "<=" -> 5;
            case "+", "-" -> 6;
            case "mod" -> 7;
            case "\\" -> 8;
            case "*" -> 9;
            case "uminus" -> 10;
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

//    public void printUnusedVariables() {
//        for (VariableInfo info : peremsTable.values()) {
//            if (!info.isUsed) {
//                System.out.println("Предупреждение: Переменная '" + info.name + "' (строка " + info.lineDeclared + ") объявлена, но не используется.");
//            }
//        }
//    }

    public void printUnusedVariables() {
        for (int i = 0; i < peremsCount; i++) {
            VariableInfo info = peremsTable[i];
            if (!info.isUsed) {
                System.out.println("Предупреждение: Переменная '" + info.name
                        + "' (строка " + info.lineDeclared + ") объявлена, но не используется.");
            }
        }
    }

    public List<Triad> getMatrix() { return matrix; }
    public List<String> getErrors() { return errors; }
//    public Map<String, VariableInfo> getPeremsTable() { return peremsTable; }

    public List<VariableInfo> getPeremsTable() {
        return getAll();
    }


    public VariableInfo findByName(String name) {
        for (int i = 0; i < peremsCount; i++) {
            if (peremsTable[i].name.equals(name)) {
                return peremsTable[i];
            }
        }
        return null;
    }


    public VariableInfo getBySlot(int slot) {
        if (slot >= 1 && slot <= peremsCount) {
            return peremsTable[slot - 1];
        }
        return null;
    }


    public List<VariableInfo> getAll() {
        return Arrays.asList(Arrays.copyOf(peremsTable, peremsCount));
    }

    public void clearPerems() {
        Arrays.fill(peremsTable, 0, peremsCount, null);
        peremsCount = 0;
        nextSlot = 1;
    }


    public String popLastResult() {
        return stackOperands.isEmpty() ? "0" : stackOperands.pop();
    }

    public void prisvZnach(String id, int line) {
        finishExpression();
        String result = popLastResult();
        matrix.add(new Triad(triadCounter++, "=", id, result));
    }


}