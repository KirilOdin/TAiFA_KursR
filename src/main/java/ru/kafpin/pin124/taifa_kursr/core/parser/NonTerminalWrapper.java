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


// TODO: сделать enum для отладки LR (в будущем)
/*
package ru.kafpin.pin124.taifa_kursr.core.parser;

public enum NonTerminal {
    PROGRAM("<программа>"),
    SPIS_OPIS("<спис_опис>"),
    SPIS_OPIS_HVOST("<спис_опис_хв>"),
    OPIS("<опис>"),
    SPIS_PEREM("<спис_перем>"),
    SPIS_PEREM_HVOST("<спис_перем_хв>"),
    PEREM("<перем>"),
    TIP("<тип>"),
    SPIS_OPER("<спис_опер>"),
    SPIS_OPER_HVOST("<спис_опер_хв>"),
    OPER("<опер>"),
    PRISV("<присв>"),
    VYRAZH("<выраж>"),
    VYRAZH_HVOST("<выр_хвост>"),
    ARIFM_OP("<арифм_оп>"),
    ZNACH("<знач>"),
    CYCLE("<цикл>"),
    LOG_VYR("<лог_выр>"),
    LOG_VYR_HVOST("<лог_выр_хв>"),
    LOG_TERM("<лог_терм>"),
    LOG_TERM_HVOST("<лог_терм_хв>"),
    LOG_FAKT("<лог_факт>"),
    LOG_FAKT_HVOST("<лог_факт_хв>"),
    LOG_OP("<лог_оп>"),
    LOG_KON("<лог_кон>"),
    OP_SR("<оп_ср>");

    private final String displayName;

    NonTerminal(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}*/

// Примерный вид после изменений:
// if (nt.name.equals("<опис>")) -> if (nt == NonTerminal.OPIS)