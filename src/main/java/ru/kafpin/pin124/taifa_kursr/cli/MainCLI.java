package ru.kafpin.pin124.taifa_kursr.cli;

import ru.kafpin.pin124.taifa_kursr.core.pipeline.TranslatorService;
import ru.kafpin.pin124.taifa_kursr.core.pipeline.TranslatorService.Result;
import ru.kafpin.pin124.taifa_kursr.core.semantic.VariableInfo;
import ru.kafpin.pin124.taifa_kursr.core.lexer.Lexer;
import ru.kafpin.pin124.taifa_kursr.core.lexer.Token;
import ru.kafpin.pin124.taifa_kursr.core.semantic.Triad;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class MainCLI {

    static class Options {
        boolean help, version, quiet, warnings, all, lex, triads, symbols, code, debug, gui, lr;
        String file;
        String output;
        String asmFile;

        static Options parse(String[] args) {
            Options o = new Options();
            for (int i = 0; i < args.length; i++) {
                String a = args[i];

                switch (a) {
                    case "-h", "--help" -> o.help = true;
                    case "-v", "--version" -> o.version = true;
                    case "-q", "--quiet" -> o.quiet = true;
                    case "-w", "--warnings" -> o.warnings = true;
                    case "-a", "--all" -> o.all = true;
                    case "-l", "--lex" -> o.lex = true;
                    case "-t", "--triads" -> o.triads = true;
                    case "-s", "--symbols" -> o.symbols = true;
                    case "-c", "--code" -> o.code = true;
                    case "-d", "--debug" -> o.debug = true;
                    case "--gui" -> o.gui = true;
                    case "--lr" -> o.lr = true;
                    case "--asm" -> {
                        if (++i >= args.length) throw new IllegalArgumentException("Нет файла после " + a);
                        o.asmFile = args[i];
                    }
                    case "-o", "--output" -> {
                        if (++i >= args.length) throw new IllegalArgumentException("Нет файла после " + a);
                        o.output = args[i];
                    }
                    default -> {
                        if (a.startsWith("-")) throw new IllegalArgumentException("Неизвестный флаг: " + a);
                        o.file = a;
                    }
                }
            }
            if (o.all) { o.warnings = o.lex = o.triads = o.symbols = o.code = true; }
            return o;
        }
    }

    public static void main(String[] args) {
        Options opt;
        try {
            opt = Options.parse(args);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            printHelp();
            System.exit(2);
            return;
        }

        if (opt.help) { printHelp(); return; }
        if (opt.version) { System.out.println("VB translator 1.0"); return; }

        if (opt.gui) {
            // если один jar: запустить GUI (Launcher.main(args без --gui))
            ru.kafpin.pin124.taifa_kursr.Launcher.main(new String[0]);
            return;
        }

        if (opt.file == null) {
            System.err.println("Не указан файл");
            printHelp();
            System.exit(2);
        }

        String source;
        try {
            source = ru.kafpin.pin124.taifa_kursr.core.lexer.Lexer.readFile(opt.file);
        } catch (IOException e) {
            System.err.println("Ошибка чтения: " + e.getMessage());
            System.exit(2);
            return;
        }


        TranslatorService service = new TranslatorService();
        Result r;
        try {
            r = service.translate(source, opt.lr);
        } catch (Exception e) {
            System.err.println("Внутренняя ошибка: " + e.getMessage());
            System.exit(2);
            return;
        }

        String out = render(r, opt);


        if (opt.asmFile != null) {
            if (r.asmCode.isEmpty()) {
                System.err.println("Предупреждение: листинг пуст (есть ошибки трансляции), файл не записан");
            } else {
                try {
                    Files.writeString(Path.of(opt.asmFile),
                            String.join(System.lineSeparator(), r.asmCode) + System.lineSeparator(),
                            StandardCharsets.UTF_8);
                } catch (IOException e) {
                    System.err.println("Ошибка записи asm: " + e.getMessage());
                    System.exit(2);
                    return;
                }
            }
        }

        if (opt.output != null) {
            try {
                Files.writeString(Path.of(opt.output), out, StandardCharsets.UTF_8);
            } catch (IOException e) {
                System.err.println("Ошибка записи: " + e.getMessage());
                System.exit(2);
            }
        } else {
            System.out.print(out);
        }

        System.exit(r.fullyOk() ? 0 : 1);
    }

    static String render(Result r, Options opt) {
        StringBuilder sb = new StringBuilder();

        if (!r.lexErrors.isEmpty()) {
            sb.append("=== Лексические ошибки ===\n");
            for (String e : r.lexErrors) sb.append(e).append('\n');
        }
        if (!r.syntaxErrors.isEmpty()) {
            sb.append("=== Синтаксические ошибки ===\n");
            for (String e : r.syntaxErrors) sb.append(e).append('\n');
        }
        if (!r.semanticErrors.isEmpty()) {
            sb.append("=== Семантические ошибки ===\n");
            for (String e : r.semanticErrors) sb.append(e).append('\n');
        }
        if (opt.warnings && !r.warnings.isEmpty()) {
            sb.append("=== Предупреждения ===\n");
            for (String w : r.warnings) sb.append(w).append('\n');
        }

        if (opt.lex) {
            sb.append("=== Лексемы ===\n");
            int i = 1;
            for (Lexer.Lexeme l : r.lexemes) {
                sb.append(String.format("%-4d %s%n", i++, l));
            }
            sb.append("=== Токены ===\n");
            for (Token t : r.tokens) sb.append(t).append('\n');
        }
        if (opt.triads && !r.triads.isEmpty()) {
            sb.append("=== Матрица триад ===\n");
            for (Triad t : r.triads) sb.append(t).append('\n');
        }
        if (opt.symbols && !r.symbols.isEmpty()) {
            sb.append("=== Таблица символов ===\n");
            for (VariableInfo v : r.symbols) {
                sb.append(String.format("%-10s %-8s строка %-3d слот %-3d %s%n",
                        v.name, v.type, v.lineDeclared, v.slotIndex,
                        v.isUsed ? "использована" : "не использована"));
            }
        }
        if (opt.code && !r.asmCode.isEmpty()) {
            sb.append("=== Сгенерированный код ===\n");
            for (String s : r.asmCode) sb.append(s).append('\n');
        }

        if (!opt.quiet) {
            sb.append(r.fullyOk() ? "Итог: успешно\n" : "Итог: есть ошибки\n");
        }
        return sb.toString();
    }

    static void printHelp() {
        System.out.println("""
            Использование: java -jar translator-cli.jar [флаги] <файл>
              -w, --warnings   показывать предупреждения
              -a, --all        все этапы
              -q, --quiet      только ошибки и итог
              -l, --lex        лексемы и токены
              -t, --triads     матрица триад
              -s, --symbols    таблица символов
              -c, --code       сгенерированный код
              -o, --output F   записать вывод в файл
                  --asm F      записать только листинг кода в файл F
              -h, --help       справка
            """);
    }
}
