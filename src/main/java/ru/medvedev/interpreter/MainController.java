package ru.medvedev.interpreter;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import ru.medvedev.interpreter.core.CoreProvider;
import ru.medvedev.interpreter.core.Variable;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class MainController {
    @FXML
    private TextField tfFilePath;
    @FXML
    private Button btnLLAnalyzer;

    @FXML
    private Button btnLexicalAnalyzer;

    @FXML
    private Button btnLoadFile;

    @FXML
    private TextArea taCodeArea;

    @FXML
    private TextArea taOutput;

    @FXML
    private TextArea taOutputCode;

    @FXML
    private ListView<String> lvFileList;

    @FXML
    private Label lErrors;

    private final List<String> selectedScript = new ArrayList<>();

    private final CaseLoader loader = new CaseLoader();
    private final CoreProvider coreProvider = new CoreProvider(this);

    @FXML
    protected void initialize(){
        taCodeArea.setEditable(false);
        taOutput.setEditable(false);
        taOutputCode.setEditable(false);
        lvFileList.setEditable(false);
        tfFilePath.setEditable(false);

        btnLLAnalyzer.setDisable(true);
        btnLexicalAnalyzer.setDisable(true);

        setSelectedScript(loader.getDefaultCase());
        taCodeArea.setText(String.join("\n", selectedScript));

        loadCases();
    }

    private void loadCases() {
        List<File> files = loader.load();

        for(File file : files)
            lvFileList.getItems().add(file.getName());

        lvFileList.getSelectionModel().selectedItemProperty().addListener(
                ((observableValue, s, t1) -> {
                    if(t1 != null && !t1.equals(s)){
                        List<String> lines = loader.getCode(t1);
                        setSelectedScript(lines);
                        taOutputCode.clear();
                        taOutputCode.setText(String.join("\n", selectedScript));
                    }
                })
        );
    }

    @FXML
    void onLLAnalyze(ActionEvent event) {
        taOutput.clear();
        int code = coreProvider.startLLAnalyzer(selectedScript);
        if(code >= 0)
            lErrors.setText("Ошибка " + code);
        else
            lErrors.setText("");
    }

    public void addToOutput(String[] data){
        taOutput.appendText(data[0] + ": " + data[1] + '\n');
    }

    @FXML
    void onLexicalAnalyze(ActionEvent event) {
        if(selectedScript.isEmpty()) return;
        AnalyzerResult result = coreProvider.startLexicalAnalyzer(selectedScript);

        taOutput.clear();

        if(result.statusCode() == 1){
            taOutput.setText("Ошибка лексического анализатора");
            lErrors.setText(String.join("\n", result.errors()));
            btnLLAnalyzer.setDisable(true);
            return;
        }

        taOutput.setText(String.join("\n", result.result()));
        btnLLAnalyzer.setDisable(false);
        if(result.errors().isEmpty())
            lErrors.setText("");
        else
            lErrors.setText(String.join("\n", result.errors()));
    }

    @FXML
    void onLoadScript(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Текстовые файлы", "*.txt"),
                new FileChooser.ExtensionFilter("Все файлы", "*.*")
        );

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);

        if (file == null) return;

        tfFilePath.setText(file.getAbsolutePath());

        try {
            List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
            taCodeArea.clear();
            taCodeArea.setText(String.join("\n", lines));
            setSelectedScript(lines);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    void onLoadFileScript(ActionEvent event) {
        if(selectedScript.isEmpty()) return;
        taCodeArea.clear();
        taCodeArea.setText(String.join("\n", selectedScript));
    }

    @FXML
    private void onReset(ActionEvent event){
        taOutputCode.clear();
        taOutput.clear();
        taCodeArea.clear();
        lErrors.setText("");

        setSelectedScript(loader.getDefaultCase());
        taCodeArea.setText(String.join("\n", selectedScript));
    }

    private void setSelectedScript(List<String> lines){
        selectedScript.clear();
        selectedScript.addAll(lines);
        btnLexicalAnalyzer.setDisable(false);
    }
}