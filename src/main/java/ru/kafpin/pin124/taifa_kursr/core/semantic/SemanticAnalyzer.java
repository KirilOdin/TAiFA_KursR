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


    private int labelCounter = 0;


    /*
    Карта меток семантического анализа (СУ-перевод).

    [Д1]  -> startProgram() — начало <программа>: сброс matrix, triadCounter,
        labelCounter, стеков операндов/операторов, таблицы символов, errors, warnings

    [Д2]  -> finishProgram() — конец <программа>: проверка пустоты стеков
        выражений, сбор warnings о неиспользуемых переменных

    [Д3]  -> пустая метка — не используется
        (после отказа от const / Dim a,b,c as Integer (не позволяет текущая грамматика))

    [Д4]  -> реализация в парсере — peremPr(): сохранение idToken (имя + строка)

    [Д5]  -> obyavPerem() — регистрация переменной: проверка дубликата, VariableInfo, slotIndex

    [Д6]  -> реализация в парсере — typePr(): return "integer"

    [Д7]  -> реализация в парсере — typePr(): return "byte"

    [Д8]  -> proverkaObyavPerem() — проверка объявленности переменной (присваивание), isUsed = true

    [Д9]  -> prisvZnach() <= finishExpression() + popLastResult() + триада (=, id, result);
        проверка byte при необходимости

    [Д10] -> obrabOperator(op) — арифметический оператор в стек операторов (с учётом приоритетов)

    [Д11] -> obrabOperator("uminus") в vyrazhPr() — унарный минус; generateTriad() обрабатывает "uminus" как унарный

    [Д12] -> proverkaObyavPerem() + obrabOperand() — id в <знач> и <лог_кон>: проверка объявленности + операнд в стек

    [Д13] -> obrabOperand() — lit (число) в <знач> и <лог_кон>

    [Д14] -> (отложено до codegen) newLabel("L_start") + emitLabel()
    [Д15] -> (отложено до codegen) generateConditionalJump(cond, labelEnd)
    [Д16] -> (отложено до codegen) generateJump(labelStart)
    [Д17] -> (отложено до codegen) emitLabel(labelEnd)

    [Д18] -> obrabOperator("xor"/"or") в logVyrHvostPr()

    [Д19] -> obrabOperator("and") в logTermHvostPr()

    [Д20] -> obrabOperator(op) в opSrPr() — оператор сравнения

    [Д21] -> obrabOperator("not") в logOpPr() — унарный not

    [Д22] -> obrabOperand("1"/"0") в logKonPr() — true / false

    Приоритеты (getPriority):
        or, xor = 2; and = 3; not = 4; сравнения = 5;
        + - = 6; mod = 7; \ = 8; * = 9; uminus = 10.
*/


    // [Д1] - начало <программа>
    // Инициализация таблицы символов (SymbolTable), стеков и списка триад.
    public void startProgram() {
        matrix.clear();
        triadCounter = 0;
        labelCounter = 0;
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

    // [Д5]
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



    // [Д12], [Д13], [Д22]
    public void obrabOperand(String operand) {
        stackOperands.push(operand);
    }

    // [Д10], [Д11], [Д18], [Д19], [Д20], [Д21]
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
//        stackOperands.push(String.valueOf(triadCounter++));
        stackOperands.push("$" + triadCounter++);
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

    // [Д9]
    public void prisvZnach(String id, int line) {
        finishExpression();
        String result = popLastResult();

        // --- статическая проверка для byte ---
            VariableInfo target = findByName(id);
        if (target != null && "byte".equals(target.type)) {
            try {
                int v = Integer.parseInt(result);
                if (v > 255) {
                    errors.add("Строка " + line + ": значение " + v
                            + " не влезает в byte (переменная '" + id + "')");
                }
            } catch (NumberFormatException ignored) {
                // result — не литерал (переменная или $N): значение неизвестно,
                // проверка уходит в рантайм (маска в CodeGenerator)
            }
        }

        matrix.add(new Triad(triadCounter++, ":=", id, result));
    }

    public void openParen() {
        stackOperators.push("(");
    }

    public void closeParen() {
        while (!stackOperators.isEmpty() && !stackOperators.peek().equals("(")) {
            generateTriad(stackOperators.pop());
        }
        if (!stackOperators.isEmpty()) {
            stackOperators.pop(); // удалить "("
        }
    }

    public String newLabel(String prefix) {
        return prefix + "_" + (++labelCounter);
    }
    public void emitLabel(String label) {
        matrix.add(new Triad(triadCounter++, "label", label, "_"));
    }
    public void generateJump(String label) {
        matrix.add(new Triad(triadCounter++, "jmp", label, "_"));
    }
    public void generateConditionalJump(String cond, String label) {
        matrix.add(new Triad(triadCounter++, "jmpf", cond, label));
    }

    public int getFirstFreeSlot() {
        return nextSlot; // после N объявлений = N + 1
    }

}