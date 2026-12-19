package ru.kafpin.pin124.taifa_kursr.core.semantic;

public class Triad {
    // Поля для матрицы арифм-го + лог-го оператора: Операция, Операнд №1, Операнд №2
    // TODO: хранение оставить таким?
    public int index;
    public String operation;
    public String op1;
    public String op2;

    public Triad(int index, String operation, String op1, String op2) {
        this.index = index;
        this.operation = operation;
        this.op1 = op1;
        this.op2 = op2;
    }

    @Override
    public String toString() {
        return String.format("%d: (%s, %s, %s)", index, operation, op1, op2);
    }
}