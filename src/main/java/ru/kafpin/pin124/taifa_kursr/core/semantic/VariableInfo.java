package ru.kafpin.pin124.taifa_kursr.core.semantic;

public class VariableInfo {
    public String name;
    public String type; // "integer" или "byte"
    public int lineDeclared;
    public boolean isUsed = false; // Ситуация, при которой переменная объявлена, но ни разу не использована
    public int slotIndex;
    public VariableInfo(String name, String type, int line) {
        this.name = name;
        this.type = type;
        this.lineDeclared = line;
    }
}
