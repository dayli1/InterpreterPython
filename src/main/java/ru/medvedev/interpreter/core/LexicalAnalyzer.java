package ru.medvedev.interpreter.core;

import Enums.SpecialSymbols;
import Enums.SpecialWords;
import Enums.TokenType;

import java.util.*;

enum ErrorType{
    WARN, ERROR
}

public class LexicalAnalyzer {
    private final List<String> specialWords = List.of("for", "in", "range");
    private final List<Character> specialSymbols = List.of(
            ',', // 0
            ':', // 1
            '+', // 2
            '-', // 3
            '/', // 4
            '*', // 5
            '=', // 6
            '(', // 7
            ')', // 8
            'T'  // 9
    );

    private final List<String> identifiers = new ArrayList<>();
    private final List<String> numbers = new ArrayList<>();
    private final Map<ErrorType, String> errors = new HashMap<>();

    private final Queue<Map<String, TokenType>> result_step_1 = new ArrayDeque<>();

    private final int MAX_IDENTIFIER_LENGTH = 8;

    private int globalCounter;

    public void analyze(List<String> inputFile){
        for(String line: inputFile){

            globalCounter = 0;
            calcTABs(line);

            for (; globalCounter < line.length(); globalCounter++) {
                char current = line.charAt(globalCounter);

                if(isCharacter(current)){
                    String word = searchWord(line);

                    if(word.length() > MAX_IDENTIFIER_LENGTH) {
                        String str = word.substring(0, MAX_IDENTIFIER_LENGTH);
                        errors.put(ErrorType.WARN, "Имя переменной " + word + " - слишком длинное! Оно было обрезано до " + MAX_IDENTIFIER_LENGTH);
                        word = str;
                    }

                   defineToken(word);
                }

                else if(isNumber(current)){
                    String number = searchNumber(line);

                    if(globalCounter + 1 < line.length() && isCharacter(line.charAt(globalCounter + 1)))
                        errors.put(ErrorType.ERROR, "Число: " + number + " - сливается с символом!");

                    defineToken(number);
                }

                else if(specialSymbols.contains(current))
                    result_step_1.add(Map.of(String.valueOf(current), TokenType.DIVIDER));
            }
        }
    }

    private void calcTABs(String line) {
        int amount = 0;
        while (line.startsWith("    ")) {
            amount++;
            line = line.substring(4);
        }
        result_step_1.add(Map.of("TAB " + amount, TokenType.TAB));
    }

    private boolean isCharacter(char target){
        return Character.isLetter(target) || target == '_';
    }
    private boolean isNumber(char target){
        return target >= '0' && target <= '9';
    }

    private <T> int findPosition(List<T> where, T target){
        for (int i = 0; i < where.size(); i++)
            if(Objects.equals(where.get(i), target))
                return i;
        return -1;
    }

    private String searchNumber(String line) {
        StringBuilder result = new StringBuilder();
        while (globalCounter < line.length() && isNumber(line.charAt(globalCounter))) {
            result.append(line.charAt(globalCounter));
            globalCounter++;
        }
        globalCounter--;
        return result.toString();
    }
    private String searchWord(String line) {
        StringBuilder result = new StringBuilder();
        while (globalCounter < line.length() && isPartOfString(line.charAt(globalCounter))) {
            result.append(line.charAt(globalCounter));
            globalCounter++;
        }
        globalCounter--;
        return result.toString();
    }

    private boolean isPartOfString(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    private void defineToken(String token){
        if(specialWords.contains(token) || isCharacter(token.charAt(0)))
            result_step_1.add(Map.of(token, TokenType.IDENTIFIER));
        else if(isNumber(token.charAt(0)))
            result_step_1.add(Map.of(token, TokenType.LITERAL));
    }

    public List<String> getLexicalTable(){
        List<String> output = new ArrayList<>();
        for(var map: result_step_1)
            output.add(map.toString());
        return output;
    }

    public boolean hasError(){
        return errors.containsKey(ErrorType.ERROR);
    }

    public List<String> getErrors(){
        List<String> out = new ArrayList<>();
        for(var entry: errors.entrySet())
            out.add("\nТип ошибки: " + entry.getKey().name() + ". Описание: " + entry.getValue());
        return out;
    }

    public List<TokenResult> getTokenTable(){
        List<TokenResult> output = new ArrayList<>();
        for(var map: result_step_1){
            String key = map.keySet().toArray()[0].toString();
            int pos = -1;
            if(specialWords.contains(key)){
                pos = findPosition(specialWords, key);
                output.add(new TokenResult<>('T', pos, key, SpecialWords.values()[pos]));
            }
            else if(specialSymbols.contains(key.charAt(0))){
                pos = findPosition(specialSymbols, key.charAt(0));
                if(key.charAt(0) == 'T') output.add(new TokenResult<>('R', pos, key, TokenType.TAB));
                else output.add(new TokenResult<>('R', pos, key, SpecialSymbols.values()[pos]));
            }
            else if(isNumber(key.charAt(0))){
                pos = findPosition(numbers, key);

                if(pos == -1) {
                    numbers.add(key);
                    output.add(new TokenResult<>('N', numbers.size()-1, key, TokenType.LITERAL));
                }
                else output.add(new TokenResult<>('N', pos, key, TokenType.LITERAL));
            }
            else{
                pos = findPosition(identifiers, key);

                if(pos == - 1) {
                    identifiers.add(key);
                    output.add(new TokenResult<>('I', identifiers.size()-1, key, TokenType.IDENTIFIER));
                }
                else output.add(new TokenResult<>('I', pos, key, TokenType.IDENTIFIER));
            }
        }
        return output;
    }
}