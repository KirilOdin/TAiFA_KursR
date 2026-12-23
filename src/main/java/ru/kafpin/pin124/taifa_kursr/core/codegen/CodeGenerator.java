package ru.kafpin.pin124.taifa_kursr.core.codegen;

import ru.kafpin.pin124.taifa_kursr.core.semantic.SemanticAnalyzer;
import ru.kafpin.pin124.taifa_kursr.core.semantic.Triad;
import ru.kafpin.pin124.taifa_kursr.core.semantic.VariableInfo;

import java.util.ArrayList;
import java.util.List;

public class CodeGenerator {
    private final List<String> code = new ArrayList<>();
    private int labelCounter = 0;
    private int[] triadTemp;

    // Добавить строку кода
    public void addStr(String instruction) {
        code.add(instruction);
    }

    // Добавить метку (например, L_body1:)
    public void addLabel(String label) {
        code.add(label + ":");
    }

    // Сгенерировать уникальное имя метки
    public String genLabel(String prefix) {
        return prefix + "_" + (labelCounter++);
    }

    public List<String> getCode() {
        return code;
    }


    public void generate(List<Triad> matrix, SemanticAnalyzer semantic) {
        code.clear();
        labelCounter = 0;

        int firstTemp = semantic.getFirstFreeSlot();
        triadTemp = new int[matrix.size()];
        for (int i = 0; i < matrix.size(); i++) {
            triadTemp[i] = firstTemp + i;
        }


//        for (Triad t : matrix) {
//            switch (t.operation) {
//                case "+" -> {
//                    load(t.op1, semantic);
//                    load(t.op2, semantic);
//                    addStr("iadd");
//                }
//                case "-" -> { load(t.op1, semantic); load(t.op2, semantic); addStr("isub"); }
//                case "*" -> { load(t.op1, semantic); load(t.op2, semantic); addStr("imul"); }
//                case "\\" -> { load(t.op1, semantic); load(t.op2, semantic); addStr("idiv"); }
//                case "mod" -> { load(t.op1, semantic); load(t.op2, semantic); addStr("irem"); }
//                case "=" -> {
//                    // результат выражения уже на стеке (предыдущая триада)
//                    addStr("istore " + slotOf(t.op1, semantic));
//                }
//                case "label" -> addLabel(t.op1);
//                case "jmp" -> addStr("goto " + t.op1);
//                case "jmpf" -> {
//                    // условие — результат триады t.op1; если 0 (false) — переход
//                    loadTriadResult(t.op1); // результат уже на стеке по соглашению
//                    addStr("ifeq " + t.op2);
//                }
//                // uminus, not, and, or, xor, сравнения — по аналогии
//                default -> addStr("; TO DO: " + t.operation);
//            }
//        }



        /*
     	=  -> if_icmpeq
     	<> -> if_icmpne
     	< -> if_icmplt
     	> -> if_icmpgt
     	<= -> if_icmple
     	>= -> if_icmpge
        bipush -> если в -128..127
        sipush -> еслт в -32768..32767
    */

        for (Triad t : matrix) {
            switch (t.operation) {
                case "+", "-", "*", "\\", "mod" -> {
                    load(t.op1, semantic);
                    load(t.op2, semantic);
                    addStr(arithInstr(t.operation));
                    addStr("istore " + triadTemp[t.index]);
                }
                case "uminus" -> {
                    load(t.op1, semantic);
                    addStr("ineg");
                    addStr("istore " + triadTemp[t.index]);
                }
                case "not" -> {
                    load(t.op1, semantic);
                    addStr("iconst_1");
                    addStr("ixor");                 // not x = x xor 1
                    addStr("istore " + triadTemp[t.index]);
                }
                case ":=" -> {
                    load(t.op2, semantic);
                    VariableInfo target = semantic.findByName(t.op1);
                    if (target != null && "byte".equals(target.type)) {
                        addStr("sipush 255");
                        addStr("iand");
                    }
                    addStr("istore " + slotOf(t.op1, semantic));
                }
                case "<", ">", "=", "<>", ">=", "<=" -> generateComparison(t, semantic);
                case "and", "or", "xor" -> generateLogic(t, semantic);
                case "label" -> addLabel(t.op1);
                case "jmp" -> addStr("goto " + t.op1);
                case "jmpf" -> {
                    load(t.op1, semantic);          // t.op1 = "$N" — результат условия
                    addStr("ifeq " + t.op2);
                }
                default -> addStr("; TODO: " + t);
            }
        }
    }

    private String arithInstr(String op) {
        return switch (op) {
            case "+" -> "iadd";
            case "-" -> "isub";
            case "*" -> "imul";
            case "\\" -> "idiv";
            case "mod" -> "irem";
            default -> throw new IllegalArgumentException("Нет инструкции для " + op);
        };
    }


    private void generateComparison(Triad t, SemanticAnalyzer sem) {
        String lTrue = genLabel("L_true");
        String lEnd  = genLabel("L_end");
        load(t.op1, sem);
        load(t.op2, sem);
        addStr(cmpJump(t.operation, lTrue));    // if_icmpeq/if_icmpne/if_icmplt/if_icmpgt/if_icmple/if_icmpge
        addStr("iconst_0");
        addStr("goto " + lEnd);
        addLabel(lTrue);
        addStr("iconst_1");
        addLabel(lEnd);
        addStr("istore " + triadTemp[t.index]);
    }


    private String cmpJump(String op, String label) {
        return switch (op) {
            case "<"  -> "if_icmplt " + label;
            case ">"  -> "if_icmpgt " + label;
            case "="  -> "if_icmpeq " + label;
            case "<>" -> "if_icmpne " + label;
            case ">=" -> "if_icmpge " + label;
            case "<=" -> "if_icmple " + label;
            default -> throw new IllegalArgumentException(op);
        };
    }


    private void generateLogic(Triad t, SemanticAnalyzer sem) {
        // and/or/xor при = 0 или 1: через ветвления или iand/ior/ixor, если операнды уже 0/1.
        load(t.op1, sem);
        load(t.op2, sem);
        addStr(switch (t.operation) {
            case "and" -> "iand";
            case "or"  -> "ior";
            case "xor" -> "ixor";
            default -> throw new IllegalArgumentException(t.operation);
        });
        addStr("istore " + triadTemp[t.index]);
    }

    // Слот переменной по её имени
    private String slotOf(String name, SemanticAnalyzer sem) {
        VariableInfo v = sem.findByName(name);
        if (v == null) {
            throw new IllegalStateException("CodeGen: неизвестная переменная '" + name + "'");
        }
        return String.valueOf(v.slotIndex);
    }

//    private void load(String operand, SemanticAnalyzer sem) {
//        VariableInfo v = sem.findByName(operand);
//        if (v != null) {
//            addStr("iload " + v.slotIndex);
//        } else {
//            addStr("bipush " + operand); // литерал
//        }
//    }

    /**
     *  - "$N" — результат триады N (из временного слота);
     *  - имя переменной — iload слота переменной;
     *  - числовой литерал — bipush (если в -128..127), иначе sipush.
     */
    private void load(String operand, SemanticAnalyzer sem) {
        if (operand.startsWith("$")) {
            int idx = Integer.parseInt(operand.substring(1));
            addStr("iload " + triadTemp[idx]);
            return;
        }
        VariableInfo v = sem.findByName(operand);
        if (v != null) {
            addStr("iload " + v.slotIndex);
            return;
        }
        int val = Integer.parseInt(operand);
        if (val >= -128 && val <= 127) {
            addStr("bipush " + val); // литералы до 127
        } else {
            addStr("sipush " + val); // литералы до 32767
        }
    }

    private void loadTriadResult(String triadRef, SemanticAnalyzer sem) {
        load(triadRef, sem);
    }
}