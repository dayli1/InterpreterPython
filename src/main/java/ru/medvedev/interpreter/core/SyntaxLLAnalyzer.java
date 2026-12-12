package ru.medvedev.interpreter.core;

import Enums.SpecialSymbols;
import Enums.SpecialWords;
import Enums.TokenType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Stack;

/*
* Enums.TokenType - Errors code starts with: 1x {
*     TAB - 10,
*     LITERAL - 11,
      IDENTIFIER - 12,
      DIVIDER - 13,
* }
* Enums.SpecialWords - Errors code starts with: 2x {
*     FOR - 20,
      IN - 21,
      RANGE - 22,
* }
* Enums.SpecialSymbols - Errors code starts with: 3x {
*     COLON - 30,
      COMMA - 31,
      PLUS - 32,
      MINUS - 33,
      DEL - 34,
      MULT - 35,
      EQUAL - 36,
      L_BRACE - 37,
      R_BRACE - 38,
* }
* Ошибка 97 - неизвестное имя в выражении
* Ошибка 98 - че то с циклом
* Ошибка 99 - не помню
*/

public class SyntaxLLAnalyzer {
    private List<TokenResult> tokens;
    private int index = 0;

    private List<String> list = new ArrayList<>();
    private Stack<Long> ready = new Stack<>();
    private int fail = -1;
    private Stack<TokenResult> ids = new Stack<>();
    private List<Variable> variables = new ArrayList<>();
    private CoreProvider coreProvider;

    public SyntaxLLAnalyzer(List<TokenResult> tokens, CoreProvider coreProvider) {
        this.tokens = tokens;
        this.coreProvider = coreProvider;
    }

    private int getTabLevel(TokenResult token){
        if(token == null || token.tokenType != TokenType.TAB) return 99;
        String cont = token.content;
        if(cont != null && cont.startsWith("TAB ")){
            try{
                return Integer.parseInt(cont.substring(4).trim());
            }
            catch (NumberFormatException _) {}
        }
        return -1;
    }

    private int consumeTab(int p){
        if(index >= tokens.size()) return 10;
        if(getTabLevel(tokens.get(index)) != p) return 10;
        index++;
        return -1;
    }

    // <прог> ::= P<спис_опер>$ | id for
    public int prog(){
        int code = spisOper(0);
        if(code >= 0) return code;
        return -1;
    }

    // <спис_опер> ::= <опер><X> | id for
    private int spisOper(int p){
        int code = consumeTab(p);
        if(code >= 0) return code;

        code = oper(p);
        if(code >= 0) return code;

        return funX(p);
    }

    //<опер> ::= <присв> | id
    //<опер> ::= <for>   | for
    private int oper(int p){
        if(index >= tokens.size()) return 99;
        if(tokens.get(index).tokenType == TokenType.IDENTIFIER) return prisv();
        return funFor(p);
    }

    // <for> ::= for id in range (<for_эл>):P<спис_опер>
    private int funFor(int p) {
        int code;
        if(index >= tokens.size() || tokens.get(index).tokenType != SpecialWords.FOR) return 20;

        index++;
        if(index >= tokens.size() || tokens.get(index).tokenType != TokenType.IDENTIFIER) return 12;
        ids.push(tokens.get(index));

        index++;
        if(index >= tokens.size() || tokens.get(index).tokenType != SpecialWords.IN) return 21;

        index++;
        if(index >= tokens.size() || tokens.get(index).tokenType != SpecialWords.RANGE) return 22;

        index++;
        if(index >= tokens.size() || tokens.get(index).tokenType != SpecialSymbols.L_BRACE) return 37;

        index++;
        code = for_el();
        if(code >= 0) return code;

        if(index >= tokens.size() || tokens.get(index).tokenType != SpecialSymbols.R_BRACE) return 38;

        index++;
        if(index >= tokens.size() || tokens.get(index).tokenType != SpecialSymbols.COLON) return 30;

        index++;
        code = doCycle(p);
        if(code >= 0) return code;
        return -1;
    }

    // <for_эл> ::= <знач> | <знач>, <знач>, <знач>
    // | <знач>, <знач>, <E>
    // | <знач>, <E>, <знач>
    // | <знач>, <E>, <E>
    // | <E>, <знач>, <знач>
    // | <E>, <знач>, <E>
    // | <E>, <E>, <знач>
    // | <E>, <E>, <E>
    private int for_el() {
        if(index >= tokens.size()) return 11;

        int code;
        TokenResult token = tokens.get(index);
        boolean oneValue = false;

        if(token.tokenType == SpecialSymbols.L_BRACE){
            code = funE();
            if(code >= 0) return code;
        }
        else{
            code = znach();
            if(code >= 0) return code;

            int mark = index;
            code = funT_();
            if(code >= 0) return code;
            code = funE_();
            if(code >= 0) return code;
            oneValue = index == mark;
        }

        if(index >= tokens.size()) return 38;
        token = tokens.get(index);

        if(token.tokenType == SpecialSymbols.R_BRACE){
            if(!oneValue) return 31;
            return -1;
        }
        if(token.tokenType != SpecialSymbols.COMMA) return 38;

        long first = calc();
        if(fail >= 0) return fail;

        index++;
        code = funE();
        if(code >= 0) return code;
        long second = calc();
        if(fail >= 0) return fail;

        if(index >= tokens.size() || tokens.get(index).tokenType != SpecialSymbols.COMMA) return 31;
        index++;
        code = funE();
        if(code >= 0) return code;
        long third = calc();
        if(fail >= 0) return fail;

        list.add(String.valueOf(first));
        list.add(String.valueOf(second));
        list.add(String.valueOf(third));
        return -1;
    }

    private int doCycle(int p) {
        if(list.size() == 3){
            long from = Long.parseLong(list.get(0));
            long border = Long.parseLong(list.get(1));
            long step = Long.parseLong(list.get(2));
            list.clear();

            // Имя после for, например i в «for i in range(...)».
            Variable iterator = null;
            String varName = ids.pop().content;
            for (Variable var : variables){
                if (var.name.equals(varName)) {
                    iterator = var;
                    iterator.value = from;
                }
            }

            if(iterator == null){
                iterator = new Variable(varName, from);
                variables.add(iterator);
            }

            // скипаем табуляторы и путсые строки
            while (index < tokens.size() && tokens.get(index).tokenType == TokenType.TAB && (index + 1 >= tokens.size() || tokens.get(index + 1).tokenType == TokenType.TAB)) {
                index++;
            }

            // проверка смысла делать цикл
            boolean empty = false;
            if(step == 0) empty = true;
            else if(step > 0 && from >= border) empty = true;
            else if(step < 0 && from <= border) empty = true;

            // цикл бесполезен, скипаем его, смотрим на табулятор
            if(empty){
                while (index < tokens.size()) {
                    TokenResult token = tokens.get(index);
                    if(token.tokenType == TokenType.TAB){
                        int level = getTabLevel(token);
                        boolean blank = index + 1 >= tokens.size() || tokens.get(index + 1).tokenType == TokenType.TAB;
                        if(level > p || blank){
                            index++;
                            continue;
                        }
                        break;
                    }
                    index++;
                }
                return -1;
            }

            int start = index;
            int code;
            if(step > 0){
                while (((long)iterator.value) < border) {
                    index = start;
                    code = spisOper(p + 1);
                    if(code >= 0) return code;
                    coreProvider.addToOutput(iterator);
                    iterator.value = ((long)iterator.value) + step;
                }
            }
            else{
                // отрицательный цикл
                while (((long)iterator.value) > border) {
                    index = start;
                    code = spisOper(p + 1);
                    if(code >= 0) return code;
                    coreProvider.addToOutput(iterator);
                    iterator.value = ((long)iterator.value) + step;
                }
            }
            return -1;
        }

        // цикл с одним аргументом
        String edge = list.getLast();
        list.clear();

        long border;
        if(Character.isDigit(edge.charAt(0))){
            border = Long.parseLong(edge);
        }
        else{
            Variable edgeVar = null;
            for(Variable var : variables)
                if(var.name.equals(edge))
                    edgeVar = var;

            if(edgeVar == null)
                return 98;
            border = (long) edgeVar.value;
        }

        Variable iterator = null;
        String varName = ids.pop().content;
        for (Variable var : variables){
            if (var.name.equals(varName)) {
                iterator = var;
                iterator.value = 0L;
            }
        }

        if(iterator == null){
            iterator = new Variable(varName, 0L);
            variables.add(iterator);
        }

        while (index < tokens.size() && tokens.get(index).tokenType == TokenType.TAB && (index + 1 >= tokens.size() || tokens.get(index + 1).tokenType == TokenType.TAB)) {
            index++;
        }

        if(border == 0){
            while (index < tokens.size()) {
                TokenResult token = tokens.get(index);
                if(token.tokenType == TokenType.TAB){
                    int level = getTabLevel(token);
                    boolean blank = index + 1 >= tokens.size() || tokens.get(index + 1).tokenType == TokenType.TAB;
                    if(level > p || blank){
                        index++;
                        continue;
                    }
                    break;
                }
                index++;
            }
            return -1;
        }

        int start = index;
        int code;
        while (((long)iterator.value) < border) {
            index = start;
            code = spisOper(p + 1);
            if(code >= 0) return code;
            coreProvider.addToOutput(iterator);
            iterator.value = ((long)iterator.value) + 1L;
        }

        return -1;
    }

    // <присв> ::= <спис_id> = <спис_выр>
    private int prisv() {
        int code;
        code = spisId();
        if(code >= 0) return code;

        if (index >= tokens.size() || tokens.get(index).tokenType != SpecialSymbols.EQUAL) return 36;

        index++;
        code = spisVir();
        if(code >= 0) return code;

        code = doAssignment();
        if(code >= 0) return code;

        return -1;
    }

    private long calc() {
        Stack<Long> output = new Stack<>();
        for (String current : list) {
            try {
                long value = Long.parseLong(current);
                output.push(value);
            }
            catch (NumberFormatException e) {
                doOperation(current, output);
                if(fail >= 0) break;
            }
        }
        list.clear();
        if(fail >= 0 || output.isEmpty()) return 0;
        return output.pop();
    }

    private void put(String name, long value) {
        Variable<Long> target = null;
        for (Variable var : variables) {
            if (var.name.equals(name))
                target = var;
        }
        if (target == null) {
            target = new Variable<Long>(name, value);
            variables.add(target);
        }
        else
            target.value = value;

        coreProvider.addToOutput(target);
    }

    private int doAssignment() {
        ready.push(calc());
        if(fail >= 0) return fail;

        while (!ready.isEmpty()) {
            long value = ready.pop();
            String name = ids.pop().content;
            put(name, value);
        }
        return -1;
    }

    private void doOperation(String oper, Stack<Long> output){
        long left, right;
        switch (oper) {
            case "+": {
                right = output.pop();
                left = output.pop();
                output.add(left + right);
                break;
            }
            case "-": {
                right = output.pop();
                left = output.pop();
                output.add(left - right);
                break;
            }
            case "*": {
                right = output.pop();
                left = output.pop();
                output.add(left * right);
                break;
            }
            case "/": {
                right = output.pop();
                left = output.pop();
                if(right == 0){
                    fail = 34;
                    return;
                }
                output.add(left / right);
                break;
            }
            default:{
                Long founded = null;
                for(Variable v : variables){
                    if(v.name.equals(oper))
                        founded = (long) v.value;
                }
                if(founded == null){
                    fail = 97;
                    return;
                }
                output.push(founded);
            }
        }
    }

    // <спис_выр> ::= <E><A>
    private int spisVir() {
        int code;
        code = funE();
        if(code >= 0) return code;
        return funA();
    }

    // <A> ::= , <E><A> | ,
    // <A> ::= Eps
    private int funA() {
        if (index >= tokens.size()) return -1;

        int code;
        TokenResult token = tokens.get(index);
        if(token.tokenType == SpecialSymbols.COMMA){
            ready.push(calc());
            if(fail >= 0) return fail;
            index++;
            code = funE();
            if(code >= 0) return code;
            return funA();
        }
        return -1;
    }
    
    // <E> ::= <T><E_>
    private int funE() {
        int code = funT();
        if(code >= 0) return code;
        return funE_();
    }

    //<E_> ::= +<T><E_> | +
    //<E_> ::= -<T><E_> | -
    //<E_> ::= Eps
    private int funE_(){
        if (index >= tokens.size()) return -1;

        TokenResult token = tokens.get(index);
        int code;
        if(token.tokenType == SpecialSymbols.PLUS){
            index++;
            code = funT();
            if(code >= 0) return code;
            list.add("+");
            return funE_();
        }
        else if(token.tokenType == SpecialSymbols.MINUS){
            index++;
            code = funT();
            if(code >= 0) return code;
            list.add("-");
            return funE_();
        }
        return -1;
    }

    // <T> ::= <F><T_>
    private int funT() {
        int code = funF();
        if(code >= 0) return code;
        return funT_();
    }

    // <T_> ::= *<F><T_>
    // <T_> ::= /<F><T_>
    // <T_> ::= Eps
    private int funT_() {
        if (index >= tokens.size()) return -1;

        int code;
        TokenResult token = tokens.get(index);
        if(token.tokenType == SpecialSymbols.MULT){
            index++;
            code = funF();
            if(code >= 0) return code;
            list.add("*");
            return funT_();
        }
        else if(token.tokenType == SpecialSymbols.DEL){
            index++;
            code = funF();
            if(code >= 0) return code;
            list.add("/");
            return funT_();
        }
        return -1;
    }

    // <F> ::= (<E>)
    // <F> ::= <знач>
    private int funF() {
        if (index >= tokens.size()) return 11;

        int code;
        TokenResult token = tokens.get(index);
        if(token.tokenType == SpecialSymbols.L_BRACE){
            index++;
            code = funE();
            if(code >= 0) return code;

            if(index >= tokens.size()) return 38;
            token = tokens.get(index);
            if(token.tokenType == SpecialSymbols.R_BRACE) {
                index++;
                return -1;
            }
            else return 38;
        }
        return znach();
    }

    // <знач> ::= id
    // <знач> ::= literal
    private int znach() {
        if (index >= tokens.size()) return 11;
        TokenResult token = tokens.get(index);
        if (token.tokenType == TokenType.IDENTIFIER || token.tokenType == TokenType.LITERAL) {
            list.add(token.content);
            index++;
            return -1;
        }
        return 11;
    }

    // <спис_id> ::= id<Y>
    private int spisId() {
        if(tokens.get(index).tokenType == TokenType.IDENTIFIER){
            ids.push(tokens.get(index));
            index++;
            return funY();
        }
        return -1;
    }

    // <Y> ::= , id<Y> | ,
    // <Y> ::= Eps     | =
    private int funY() {
        if (index >= tokens.size()) return -1;

        TokenResult token = tokens.get(index);
        if(token.tokenType == SpecialSymbols.COMMA){
            index++;
            if(index >= tokens.size()) return 12;
            token = tokens.get(index);
            if(token.tokenType == TokenType.IDENTIFIER){
                ids.push(token);
                index++;
                return funY();
            }
            else return 12;
        }

        return -1;
    }

    //<X> ::= P<опер><X> | P
    //<X> ::= Eps        | $
    private int funX(int p) {
        if (index >= tokens.size()) return -1;

        TokenResult token = tokens.get(index);
        if (token.tokenType != TokenType.TAB)
            return 10;

        if (index + 1 >= tokens.size() || tokens.get(index + 1).tokenType == TokenType.TAB) {
            index++;
            return funX(p);
        }

        int level = getTabLevel(token);
        if (level > p) return 10;
        if (level != p) return -1;

        index++;
        int code = oper(p);
        if (code >= 0) return code;
        return funX(p);
    }
}