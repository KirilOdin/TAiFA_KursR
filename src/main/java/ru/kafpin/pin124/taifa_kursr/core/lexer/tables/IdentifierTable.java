package ru.kafpin.pin124.taifa_kursr.core.lexer.tables;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class IdentifierTable {
    //  TODO: Поиск в массиве по индексу вместо хэша (вместо ключа (имя переменной) и значения (номер переменной)
    //     -> String[100]/ArrayList() (где индекс соответствует номеру переменной, а значение переменной ‒ имени переменной.
    //  TODO: Динамический массив или статический?

//    private final Map<String, Integer> table = new LinkedHashMap<>();
//    private int nextNumber = 1;
    private final int BASE_LEN = 4;
    private String[] identTable = new String[BASE_LEN];
    private int size = 0;


    // Возвращает номер идентификатора; если его нет — добавляет.
    public int getOrAdd(String name) {
        String key = normalize(name);

        for (int i = 0; i < size; i++) {
            if (identTable[i].equals(key)) {
                return i + 1;
            }
        }

        if (size == identTable.length) {
            int newCapacity = Math.max(BASE_LEN, identTable.length * 2);
            identTable = Arrays.copyOf(identTable, newCapacity);
        }

        identTable[size] = key;
        size++;
        return size;
    }


    // Только 20 значащих символов для имени идентификатора
    // + case-нечувствительность
    private String normalize(String name) {
        String key = name.toLowerCase(Locale.ROOT);
        if (key.length() > 20) {
            key = key.substring(0, 20);
        }
        return key;
    }

    public int getSize() {
        return size;
    }

    public String[] getIdentTable() {
        return Arrays.copyOf(identTable, size);
    }

    public void clear() {
        Arrays.fill(identTable, 0, identTable.length, null);
        size = 0;
    }

    public void trimToSize() {
        if (size>0 && identTable.length != size) {
            identTable = Arrays.copyOf(identTable, size);
        }
    }

//    public Map<String, Integer> getTable() {
//        return table;
//    }
}