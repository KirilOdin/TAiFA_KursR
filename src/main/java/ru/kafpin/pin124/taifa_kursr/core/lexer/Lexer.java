package ru.kafpin.pin124.taifa_kursr.core.lexer;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Lexer {

    // Предварительные типы лексем (шаг 1)
    public enum LexKind { IDENT, LITERAL, DELIM, NEWLINE, EOF }

    public static class Lexeme {
        public LexKind kind;
        public String value;
        public int line;
        public Lexeme(LexKind k, String v, int l) {
            kind = k; value = v; line = l;
        }
        @Override public String toString() {
            return String.format("%-8s %-12s строка %d", kind, value, line);
        }
    }

    private final String source;
    private int pos;
    private int line = 1;
    private boolean lastWasContinuation = false;
    private final List<String> errors = new ArrayList<>();

    public Lexer(String source) { this.source = source; }

    public static String readFile(String path) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new FileReader(path))) {
            String l; boolean first = true;
            while ((l = r.readLine()) != null) {
                if (!first) sb.append('\n');
                sb.append(l); first = false;
            }
            if (sb.length() > 0) {
                sb.append('\n');
            }
        }
        return sb.toString();
    }

    /** Шаг 1: разбить файл на лексемы. */
    // TODO: Оптимизировать чтение позиции? Обнулять после каждой строки?
    public List<Lexeme> scan() {
        List<Lexeme> out = new ArrayList<>();
        while (pos < source.length()) {
            char c = source.charAt(pos);

            // пробелы, \r, \t
            if (c == ' ' || c == '\t' || c == '\r') {
                advance();
                continue;
            }

            // конец строки
            if (c == '\n') {
                out.add(new Lexeme(LexKind.NEWLINE, "\\n", line));
                line++;
                pos++;
                continue;
            }

            // комментарий '
            if (c == '\'') { skipToEol(); continue; }
            if (c == '/' && pos + 1 < source.length() && source.charAt(pos + 1) == '/') {
                skipToEol(); continue;
            }

            // перенос длинной строки _ перед \n
            if (c == '_') {
                if (isContinuationAt(pos)) {
                    if (lastWasContinuation) {
                        errors.add("Строка " + line + ": Двойной перенос строки подряд недопустим");
                    }
                    skipContinuation();
                    lastWasContinuation = true;
                } else {
                    errors.add("Строка " + line + ": Некорректный перенос строки. Символ '_' должен быть последним на строке");
                    lastWasContinuation = false;
                    advance();
                }
                continue;
            }

            // крыло I: идентификатор
            if (Character.isLetter(c)) {
                lastWasContinuation = false;
                out.add(readIdent());
                continue;
            }

            // крыло D: число
            if (Character.isDigit(c)) {
                lastWasContinuation = false;
                out.add(readNumber());
                continue;
            }

            // крыло R: парные разделители
            if (c == '<' || c == '>') {
                lastWasContinuation = false;
                out.add(readPairedOrSingle(c));
                continue;
            }

            // одиночный разделитель
            if (isSingleDelim(c)) {
                lastWasContinuation = false;
                out.add(new Lexeme(LexKind.DELIM, String.valueOf(c), line));
                advance();
                continue;
            }

            errors.add("Строка " + line + ": неизвестный символ '" + c + "'");
            advance();
        }

        out.add(new Lexeme(LexKind.EOF, "<EOF>", line));
        return out;
    }

    // ---------- крылья бабочки ----------

    private Lexeme readIdent() {
        StringBuilder sb = new StringBuilder();
        int startLine = line;
        while (pos < source.length()) {
            char c = source.charAt(pos);

            if (c == '_' && isContinuationAt(pos)) {
                break;
            }

            if (Character.isLetterOrDigit(c) || c == '_') {
                sb.append(c);
                advance();
            } else {
                break;
            }
        }

//        String ident = sb.toString();
//        // не более 20 символов
//        if (ident.length() > 20) {
//            errors.add(String.format("Строка %d: идентификатор '%s' слишком длинный (макс. 20 символов)", startLine, ident));
//        }

        return new Lexeme(LexKind.IDENT, sb.toString(), startLine);
    }


    private Lexeme readNumber() {
        StringBuilder sb = new StringBuilder();
        int startLine = line;
        while (pos < source.length() && Character.isDigit(source.charAt(pos))) {
            sb.append(source.charAt(pos));
            advance();
        }
        String num = sb.toString();
        try {
            long value = Long.parseLong(num);
            if (value > 32767) {
                errors.add(String.format(
                        "Строка %d: константа %s не влезает в 2 байта (макс. 32767)",
                        startLine, num));
            }
        } catch (NumberFormatException e) {
            errors.add(String.format("Строка %d: слишком длинное число '%s'", startLine, num));
        }
        return new Lexeme(LexKind.LITERAL, num, startLine);
    }

    /** R-крыло: < или > могут быть одиночными или началом пары. */
    private Lexeme readPairedOrSingle(char first) {
        int startLine = line;
        if (pos + 1 < source.length()) {
            char second = source.charAt(pos + 1);
            if (second == '=' || (first == '<' && second == '>')) {
                String pair = "" + first + second;
                advance(); advance();
                return new Lexeme(LexKind.DELIM, pair, startLine);
            }
        }
        advance();
        return new Lexeme(LexKind.DELIM, String.valueOf(first), startLine);
    }

    private boolean isSingleDelim(char c) {
        return "+-*\\(),=".indexOf(c) >= 0;
    }



    private boolean isContinuationAt(int p) {
        int i = p + 1;
        while (i < source.length() &&
                (source.charAt(i) == ' ' || source.charAt(i) == '\t' || source.charAt(i) == '\r')) {
            i++;
        }
        return i < source.length() && source.charAt(i) == '\n';
    }

//    private boolean isContinuation() {
//        int i = pos + 1;
//        while (i < source.length() &&
//                (source.charAt(i) == ' ' || source.charAt(i) == '\t' || source.charAt(i) == '\r')) {
//            i++;
//        }
//        return i < source.length() && source.charAt(i) == '\n';
//    }

    private void skipContinuation() {
        // 1. Пропускаем сам символ '_'
        advance();

        // 2. Пропускаем пробелы и \r (на случай Windows)
        while (pos < source.length() &&
                (source.charAt(pos) == ' ' || source.charAt(pos) == '\t' || source.charAt(pos) == '\r')) {
            advance();
        }

        // 3. Съедаем сам перенос строки \n
        if (pos < source.length() && source.charAt(pos) == '\n') {
            advance();
        }
    }




    private void skipToEol() {
        while (pos < source.length() && source.charAt(pos) != '\n') advance();
    }

    private void advance() {
        if (pos < source.length()) {
            if (source.charAt(pos) == '\n') line++;
            pos++;
        }
    }

    public List<String> getErrors() { return errors; }
}
