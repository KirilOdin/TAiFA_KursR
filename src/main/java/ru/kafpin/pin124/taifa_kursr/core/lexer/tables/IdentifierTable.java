package ru.kafpin.pin124.taifa_kursr.core.lexer.tables;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class IdentifierTable {
//    TODO Поиск в массиве по индексу вместо хэша

    private final Map<String, Integer> table = new LinkedHashMap<>();
    private int nextNumber = 1;

    /** Возвращает номер идентификатора; если его нет — добавляет. */
    public int getOrAdd(String name) {
        // case-нечувствительность + 20 значащих символов
        String key = name.toLowerCase(Locale.ROOT);
        if (key.length() > 20) key = key.substring(0, 20);

        if (!table.containsKey(key)) {
            table.put(key, nextNumber++);
        }
        return table.get(key);
    }

    public Map<String, Integer> getTable() {
        return table;
    }
}