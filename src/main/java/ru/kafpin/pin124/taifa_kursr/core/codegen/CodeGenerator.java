package ru.kafpin.pin124.taifa_kursr.core.codegen;

import java.util.ArrayList;
import java.util.List;

public class CodeGenerator {
    private final List<String> code = new ArrayList<>();
    private int labelCounter = 0;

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
}