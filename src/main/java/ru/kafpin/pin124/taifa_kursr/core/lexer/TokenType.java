package ru.kafpin.pin124.taifa_kursr.core.lexer;

public enum TokenType {
    // --- служебные слова (T) ---
    DIM     ,
    AS      ,
    INTEGER ,
    BYTE    ,
    DO      ,
    WHILE   ,
    LOOP    ,
    AND     ,
    OR      ,
    XOR     ,
    NOT     ,
    MOD     ,
    TRUE    ,
    FALSE   ,

    // --- идентификатор (I) ---
    IDENTIFIER ,

    // --- литералы (L) ---
    NUMBER   ,
//    LITERAL  ,

    // --- разделители (D) ---
    PLUS        ,
    MINUS       ,
    MULTIPLICATION ,
    INTEGER_DIVISION ,
    LEFT_PAR    ,
    RIGHT_PAR   ,
    EQUAL       ,
    COMMA       ,
    LESS_THAN   ,
    GREATER_THAN,
    LESS_THAN_OR_EQUAL,
    GREATER_THAN_OR_EQUAL,
    NOT_EQUAL   ,

    // --- маркеры ---
    END_STR  ,
    END_FILE ,
    COMMENT

    //TODO: Добавить ТипТокена для нетерминалов?
}
