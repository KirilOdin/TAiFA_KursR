package ru.kafpin.pin124.taifa_kursr.gui.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import ru.kafpin.pin124.taifa_kursr.core.lexer.Lexer;
import ru.kafpin.pin124.taifa_kursr.core.lexer.Token;
import ru.kafpin.pin124.taifa_kursr.core.pipeline.TranslatorService;
import ru.kafpin.pin124.taifa_kursr.core.semantic.Triad;
import ru.kafpin.pin124.taifa_kursr.core.semantic.VariableInfo;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class MainController {

    @FXML private TextArea codeArea;
    @FXML private TextArea logArea;
    @FXML private TextField statusField;
    @FXML private Label logText;
    @FXML private Label codeText;

    @FXML private ComboBox<Integer> fontSizeBox;
    private static final double MIN_FONT = 10;
    private static final double MAX_FONT = 28;
    private double fontSize = 14;

    private File currentFile;
    private final TranslatorService service = new TranslatorService();
    private TranslatorService.Result lastResult;


    @FXML
    private void initialize() {
        fontSizeBox.getItems().addAll(12, 14, 16, 18, 20, 24, 26, 28, 30);
        fontSizeBox.setValue(14);
        applyFontSize();
    }



    // --- ↓ : открыть файл ---
    @FXML
    private void onOpen() {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("VB files", "*.vb", "*.txt"));
        if (currentFile != null && currentFile.getParentFile() != null) {
            fc.setInitialDirectory(currentFile.getParentFile());
        }
        File f = fc.showOpenDialog(codeArea.getScene().getWindow());
        if (f == null) return;

        try {
            currentFile = f;
            codeArea.setText(Files.readString(f.toPath(), StandardCharsets.UTF_8));
            logArea.clear();
            lastResult = null;
            statusField.setText("Открыт: " + f.getAbsolutePath());
        } catch (IOException e) {
            statusField.setText("Ошибка чтения: " + e.getMessage());
        }
    }

    // --- ЛА : только лексер + токенизатор ---
    @FXML
    private void onLex() {
        String source = preparedSource();
        if (source == null) return;

        TranslatorService.Result r = service.lexOnly(source);
        lastResult = r;
        logArea.setText(renderLex(r));
        statusField.setText(r.lexErrors.isEmpty()
                ? "Лексический анализ: успешно"
                : "Лексических ошибок: " + r.lexErrors.size());
    }

    // --- СА : полный конвейер ---
    @FXML
    private void onParse() {
        String source = preparedSource();
        if (source == null) return;

        TranslatorService.Result r = service.translate(source, false);
        lastResult = r;
        logArea.setText(renderAll(r));
        statusField.setText(statusOf(r));
    }

    // --- ↑ : сохранить листинг или отчёт ---
    @FXML
    private void onExport() {
        if (lastResult == null) {
            statusField.setText("Сначала выполните анализ");
            return;
        }

        boolean hasAsm = !lastResult.asmCode.isEmpty();
        boolean ok = lastResult.fullyOk();

        FileChooser fc = new FileChooser();
        if (hasAsm && ok) {
            fc.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Листинг JVM (*.jasm)", "*.jasm"));
        }
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Отчёт (*.txt)", "*.txt"));

        String base = currentFile != null ? stripExt(currentFile.getName()) : "output";
        fc.setInitialFileName(ok && hasAsm ? base + ".jasm" : base + ".txt");

        File f = fc.showSaveDialog(codeArea.getScene().getWindow());
        if (f == null) return;

        boolean wantAsm = f.getName().toLowerCase().endsWith(".jasm");

        if (wantAsm && !ok) {
            statusField.setText("Код не сгенерирован из-за ошибок — сохраняю отчёт (.txt)");
            // принудительно меняем расширение на .txt
            String name = stripExt(f.getName()) + ".txt";
            f = new File(f.getParentFile(), name);
        }

        try {
            String content;
            if (wantAsm && hasAsm && ok) {
                content = String.join(System.lineSeparator(), lastResult.asmCode)
                        + System.lineSeparator();
            } else {
                content = logArea.getText();
            }
            Files.writeString(f.toPath(), content, StandardCharsets.UTF_8);
            statusField.setText("Сохранено: " + f.getAbsolutePath());
        } catch (IOException e) {
            statusField.setText("Ошибка записи: " + e.getMessage());
        }
    }

    // --- X : очистить ---
    @FXML
    private void onClear() {
        codeArea.clear();
        logArea.clear();
        statusField.setText("Готово");
        currentFile = null;
        lastResult = null;
    }

    // --- helpers ---

    private String preparedSource() {
        String src = codeArea.getText();
        if (src == null || src.isBlank()) {
            statusField.setText("Нет исходного кода");
            return null;
        }
        // важно: гарантировать перевод строки в конце,
        // иначе парсер не увидит END_STR перед END_FILE
        if (!src.endsWith("\n")) src = src + "\n";
        return src;
    }

    private static String stripExt(String name) {
        int i = name.lastIndexOf('.');
        return i > 0 ? name.substring(0, i) : name;
    }

    private String renderLex(TranslatorService.Result r) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Лексемы ===\n");
        int i = 1;
        for (Lexer.Lexeme l : r.lexemes) {
            sb.append(String.format("%-4d %s%n", i++, l));
        }
        if (!r.tokens.isEmpty()) {
            sb.append("\n=== Токены ===\n");
            for (Token t : r.tokens) sb.append(t).append('\n');
        }
        if (!r.lexErrors.isEmpty()) {
            sb.append("\n=== Лексические ошибки ===\n");
            for (String e : r.lexErrors) sb.append(e).append('\n');
        }
        return sb.toString();
    }

    private String renderAll(TranslatorService.Result r) {
        StringBuilder sb = new StringBuilder();
        sb.append(renderLex(r));

        sb.append("\n=== Синтаксический анализ ===\n");
        if (!r.syntaxErrors.isEmpty()) {
            for (String e : r.syntaxErrors) sb.append(e).append('\n');
            return sb.toString(); // дальше этапов не было
        }
        sb.append("LL-анализ завершён успешно\n");

        if (!r.semanticErrors.isEmpty()) {
            sb.append("\n=== Семантические ошибки ===\n");
            for (String e : r.semanticErrors) sb.append(e).append('\n');
        }
        if (!r.warnings.isEmpty()) {
            sb.append("\n=== Предупреждения ===\n");
            for (String w : r.warnings) sb.append(w).append('\n');
        }
        if (!r.triads.isEmpty()) {
            sb.append("\n=== Матрица триад ===\n");
            for (Triad t : r.triads) sb.append(t).append('\n');
        }
        if (!r.symbols.isEmpty()) {
            sb.append("\n=== Таблица символов ===\n");
            for (VariableInfo v : r.symbols) {
                sb.append(String.format("%-10s %-8s строка %-3d слот %-3d %s%n",
                        v.name, v.type, v.lineDeclared, v.slotIndex,
                        v.isUsed ? "использована" : "не использована"));
            }
        }
        if (!r.asmCode.isEmpty()) {
            sb.append("\n=== Сгенерированный код ===\n");
            for (String s : r.asmCode) sb.append(s).append('\n');
        }
        return sb.toString();
    }

    private String statusOf(TranslatorService.Result r) {
        if (!r.lexErrors.isEmpty())      return "Лексических ошибок: " + r.lexErrors.size();
        if (!r.syntaxErrors.isEmpty())   return "Синтаксическая ошибка";
        if (!r.semanticErrors.isEmpty()) return "Семантических ошибок: " + r.semanticErrors.size();
        return "Трансляция завершена успешно";
    }


    @FXML
    private void onFontSizeChanged() {
        Integer v = fontSizeBox.getValue();
        if (v != null) {
            fontSize = v;
            applyFontSize();
        }
    }

    private void applyFontSize() {
        Font f = Font.font("Monospaced", fontSize);
        codeArea.setFont(f);
        logArea.setFont(f);
        statusField.setFont(f);
        logText.setFont(f);
        codeText.setFont(f);
    }


}









/*
package ru.kafpin.pin124.taifa_kursr.gui.controller;
import ru.kafpin.pin124.taifa_kursr.core.lexer.Lexer;
import ru.kafpin.pin124.taifa_kursr.core.lexer.Tokenizer;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import ru.kafpin.pin124.taifa_kursr.core.pipeline.TranslatorService;
import ru.kafpin.pin124.taifa_kursr.core.pipeline.TranslatorService.Result;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;


public class MainController {
    @FXML private TextArea codeArea;
    @FXML private TextArea logArea;
    @FXML private TextField statusField;

    private File currentFile;
    private TranslatorService service = new TranslatorService();

    @FXML
    private void onOpen() {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("VB files", "*.vb", "*.txt"));
        File f = fc.showOpenDialog(codeArea.getScene().getWindow());
        if (f == null) return;
        currentFile = f;
        try {
            codeArea.setText(Files.readString(f.toPath()));
            statusField.setText("Открыт: " + f.getAbsolutePath());
        } catch (IOException e) {
            statusField.setText("Ошибка чтения: " + e.getMessage());
        }
    }


    public Result lexOnly(String source) {
        Result r = new Result();

        Lexer lexer = new Lexer(source);
        List<Lexer.Lexeme> lexemes = lexer.scan();
        r.lexemes = lexemes;
        r.lexErrors = List.copyOf(lexer.getErrors());
        if (!r.lexErrors.isEmpty()) {
            return r;
        }

        Tokenizer tokenizer = new Tokenizer();
        r.tokens = tokenizer.tokenize(lexemes);
        return r;
    }


//    @FXML
//    private void onLex() {
//        TranslatorService.Result r = service.lexOnly(codeArea.getText());
//        logArea.setText(renderLex(r));
//        statusField.setText(r.lexErrors.isEmpty() ? "Лексика: ок" : "Лексические ошибки");
//    }
//
//    @FXML
//    private void onParse() {
//        TranslatorService.Result r = service.translate(codeArea.getText(), false);
//        logArea.setText(renderAll(r));
//        statusField.setText(statusFor(r));
//    }

    @FXML
    private void onExport() {
        // сохранить logArea.getText() или r.asmCode в файл через FileChooser
    }

    @FXML
    private void onClear() {
        codeArea.clear();
        logArea.clear();
        statusField.setText("Готово");
    }
}*/
