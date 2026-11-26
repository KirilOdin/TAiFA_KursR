package ru.kafpin.pin124.taifa_kursr.core.parser;

public class NonTerminalWrapper {
    public final String name;

    public NonTerminalWrapper(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}
