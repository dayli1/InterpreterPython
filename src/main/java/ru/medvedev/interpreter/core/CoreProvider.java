package ru.medvedev.interpreter.core;

import ru.medvedev.interpreter.AnalyzerResult;
import ru.medvedev.interpreter.MainController;

import java.util.*;

public class CoreProvider {
    List<TokenResult> tokens = new ArrayList<>();

    private final MainController mainController;

    public CoreProvider(MainController mainController) {
        this.mainController = mainController;
    }

    public AnalyzerResult startLexicalAnalyzer(List<String> input){
        LexicalAnalyzer lexicalAnalyzer = new LexicalAnalyzer();
        lexicalAnalyzer.analyze(input);
        List<String> errors = lexicalAnalyzer.getErrors();

        if(lexicalAnalyzer.hasError()) return new AnalyzerResult(1, null, errors);

        tokens = lexicalAnalyzer.getTokenTable();
        List<String> result = new ArrayList<>();

        for(TokenResult token : tokens){
            result.add(token.type + "-" + token.index + " (" + token.content + ")");
        }

        return new AnalyzerResult(0, result, errors);
    }

    public int startLLAnalyzer(List<String> input) {
        SyntaxLLAnalyzer syntaxLLAnalyzer = new SyntaxLLAnalyzer(tokens, this);
        return syntaxLLAnalyzer.prog();
    }

    public void addToOutput(Variable<Long> data){
        mainController.addToOutput(new String[]{data.name, String.valueOf(data.value)});
    }
}
