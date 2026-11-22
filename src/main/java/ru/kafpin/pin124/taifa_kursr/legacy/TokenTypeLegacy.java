package ru.kafpin.pin124.taifa_kursr.legacy;

public enum TokenTypeLegacy {
    // --- служебные слова (T) ---
    DIM     (Category.T),
    AS      (Category.T),
    INTEGER (Category.T),
    BYTE    (Category.T),
    DO      (Category.T),
    WHILE   (Category.T),
    LOOP    (Category.T),
    AND     (Category.T),
    OR      (Category.T),
    XOR     (Category.T),
    NOT     (Category.T),
    MOD     (Category.T),
    TRUE    (Category.T),
    FALSE   (Category.T),

    // --- идентификатор (I) ---
    IDENTIFIER (Category.I),

    // --- литералы (L) ---
    NUMBER   (Category.L),
    LITERAL  (Category.L),

    // --- разделители (D) ---
    PLUS        (Category.D),
    MINUS       (Category.D),
    MULTIPLICATION (Category.D),
    INTEGER_DIVISION (Category.D),
    LEFT_PAR    (Category.D),
    RIGHT_PAR   (Category.D),
    EQUAL       (Category.D),
    COMMA       (Category.D),
    LESS_THAN   (Category.D),
    GREATER_THAN(Category.D),
    LESS_THAN_OR_EQUAL(Category.D),
    GREATER_THAN_OR_EQUAL(Category.D),
    NOT_EQUAL   (Category.D),

    // --- маркеры ---
    END_STR  (Category.M),
    END_FILE (Category.M),
    COMMENT  (Category.M);

    public enum Category {
        T,  // служебное слово (терминал)
        I,  // идентификатор
        L,  // литерал (число)
        D,  // разделитель
        M   // маркер
    }

    private final Category category;

    TokenTypeLegacy(Category category) {
        this.category = category;
    }

    public Category getCategory() {
        return category;
    }

}
