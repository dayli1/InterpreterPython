package ru.medvedev.interpreter.core;

import Enums.Rules;
import Enums.SpecialSymbols;
import Enums.SpecialWords;
import Enums.TokenType;

import java.util.Deque;
import java.util.List;

public class SyntaxLRAnalyzer {
    List<TokenResult> tokens;
    Deque<Integer> states;
    Deque<TokenResult> razbor;
    int index;

    TokenResult token;
    TokenResult inputToken;

    public SyntaxLRAnalyzer(List<TokenResult> tokens, Deque<Integer> states, Deque<TokenResult> razbor, int index) {
        this.tokens = tokens;
        this.states = states;
        this.razbor = razbor;
        this.index = index;

        states.push(0);
    }

    private void load() {
        if (razbor.isEmpty()) token = null;
        else token = razbor.peek();

        if (index >= tokens.size()) inputToken = null;
        else inputToken = tokens.get(index);
    }

    private void shift() {
        razbor.push(tokens.get(index));
        index++;
        load();
    }

    private void transition(int target) {
        states.push(target);
    }

    private void priv(int amount, TokenResult target) {
        for (int i = 0; i < amount; i++) {
            states.pop();
            razbor.pop();
        }
        razbor.push(target);
        load();
    }

    private int tabLevel(TokenResult current) {
        if (current == null) return -1;
        if (current.tokenType != TokenType.TAB) return -1;
        if (current.content == null) return -1;
        if (!current.content.startsWith("TAB ")) return -1;
        return Integer.parseInt(current.content.substring(4).trim());
    }

    public int syntax() {
        while (true) {
            load();
            int currentState = states.peek();
            switch (currentState) {
                case 0 -> {
                    if (token == null) {
                        if (inputToken == null) return 0;
                        shift();
                        break;
                    }
                    if (token.tokenType == TokenType.TAB && razbor.size() == 1) {
                        razbor.pop();
                        load();
                        if (inputToken == null) return 0;
                        shift();
                        break;
                    }
                    switch (token.tokenType) {
                        case Rules.PROG -> {
                            return -1;
                        }
                        case Rules.SPIS_OPER -> transition(34);
                        case Rules.OPER -> transition(1);
                        case Rules.PRISV -> transition(2);
                        case Rules.FOR -> transition(3);
                        case Rules.SPIS_ID -> transition(19);
                        case Rules.SPIS_VIR -> transition(15);
                        case Rules.E -> transition(5);
                        case Rules.T -> transition(14);
                        case Rules.F -> transition(18);
                        case SpecialWords.FOR -> transition(22);
                        case TokenType.IDENTIFIER -> transition(4);
                        case TokenType.LITERAL -> transition(8);
                        case SpecialSymbols.L_BRACE -> transition(37);
                        default -> {
                            return 0;
                        }
                    }
                    break;
                }
                case 1 -> {
                    if (token != null && token.tokenType == Rules.OPER) priv(1, new TokenResult(Rules.SPIS_OPER));
                    else return 1;
                    break;
                }
                case 2 -> {
                    if (token != null && token.tokenType == Rules.PRISV) priv(1, new TokenResult(Rules.OPER));
                    else return 2;
                    break;
                }
                case 3 -> {
                    if (token != null && token.tokenType == Rules.FOR) priv(1, new TokenResult(Rules.OPER));
                    else return 3;
                    break;
                }
                case 4 -> {
                    if (token != null && token.tokenType == TokenType.IDENTIFIER) priv(1, new TokenResult(Rules.SPIS_ID));
                    else return 4;
                    break;
                }
                case 5 -> {
                    if (token == null) return 5;
                    if (token.tokenType == Rules.E) {
                        boolean end = false;
                        if (inputToken == null) end = true;
                        else if (inputToken.tokenType == SpecialSymbols.COMMA) end = true;
                        else if (inputToken.tokenType == TokenType.TAB) end = true;
                        if (end) {
                            priv(1, new TokenResult(Rules.SPIS_VIR));
                            break;
                        }
                        if (inputToken.tokenType == SpecialSymbols.PLUS || inputToken.tokenType == SpecialSymbols.MINUS) shift();
                        else return 5;
                    }
                    switch (token.tokenType) {
                        case SpecialSymbols.PLUS -> transition(6);
                        case SpecialSymbols.MINUS -> transition(12);
                        default -> {
                            return 5;
                        }
                    }
                    break;
                }
                case 6 -> {
                    if (token != null && token.tokenType == SpecialSymbols.PLUS) {
                        if (inputToken == null) return 6;
                        shift();
                    }
                    if (token == null) return 6;
                    switch (token.tokenType) {
                        case Rules.T -> transition(9);
                        case Rules.F -> transition(18);
                        case TokenType.IDENTIFIER -> transition(46);
                        case TokenType.LITERAL -> transition(8);
                        case SpecialSymbols.L_BRACE -> transition(37);
                        default -> {
                            return 6;
                        }
                    }
                    break;
                }
                case 7 -> {
                    if (token == null) return 7;
                    if (token.tokenType == Rules.E) {
                        boolean end = false;
                        if (inputToken == null) end = true;
                        else if (inputToken.tokenType == SpecialSymbols.COMMA) end = true;
                        else if (inputToken.tokenType == TokenType.TAB) end = true;
                        if (end) {
                            priv(3, new TokenResult(Rules.SPIS_VIR));
                            break;
                        }
                        if (inputToken.tokenType == SpecialSymbols.PLUS || inputToken.tokenType == SpecialSymbols.MINUS) shift();
                        else return 7;
                    }
                    switch (token.tokenType) {
                        case SpecialSymbols.PLUS -> transition(6);
                        case SpecialSymbols.MINUS -> transition(12);
                        default -> {
                            return 7;
                        }
                    }
                    break;
                }
                case 8 -> {
                    if (token != null && token.tokenType == TokenType.LITERAL) priv(1, new TokenResult(Rules.F));
                    else return 8;
                    break;
                }
                case 9 -> {
                    if (token == null || token.tokenType != Rules.T) return 9;
                    boolean end = false;
                    if (inputToken == null) end = true;
                    else if (inputToken.tokenType == SpecialSymbols.PLUS) end = true;
                    else if (inputToken.tokenType == SpecialSymbols.MINUS) end = true;
                    else if (inputToken.tokenType == SpecialSymbols.COMMA) end = true;
                    else if (inputToken.tokenType == SpecialSymbols.R_BRACE) end = true;
                    else if (inputToken.tokenType == TokenType.TAB) end = true;
                    if (end) {
                        priv(3, new TokenResult(Rules.E));
                        break;
                    }
                    if (inputToken.tokenType == SpecialSymbols.MULT || inputToken.tokenType == SpecialSymbols.DEL) shift();
                    else return 9;
                    switch (token.tokenType) {
                        case SpecialSymbols.MULT -> transition(10);
                        case SpecialSymbols.DEL -> transition(11);
                        default -> {
                            return 9;
                        }
                    }
                    break;
                }
                case 10 -> {
                    if (token != null && token.tokenType == SpecialSymbols.MULT) {
                        if (inputToken == null) return 10;
                        shift();
                    }
                    if (token == null) return 10;
                    switch (token.tokenType) {
                        case Rules.F -> transition(40);
                        case SpecialSymbols.L_BRACE -> transition(37);
                        case TokenType.IDENTIFIER -> transition(46);
                        case TokenType.LITERAL -> transition(8);
                        default -> {
                            return 10;
                        }
                    }
                    break;
                }
                case 11 -> {
                    if (token != null && token.tokenType == SpecialSymbols.DEL) {
                        if (inputToken == null) return 11;
                        shift();
                    }
                    if (token == null) return 11;
                    switch (token.tokenType) {
                        case Rules.F -> transition(41);
                        case SpecialSymbols.L_BRACE -> transition(37);
                        case TokenType.IDENTIFIER -> transition(46);
                        case TokenType.LITERAL -> transition(8);
                        default -> {
                            return 11;
                        }
                    }
                    break;
                }
                case 12 -> {
                    if (token != null && token.tokenType == SpecialSymbols.MINUS) {
                        if (inputToken == null) return 12;
                        shift();
                    }
                    if (token == null) return 12;
                    switch (token.tokenType) {
                        case Rules.T -> transition(13);
                        case Rules.F -> transition(18);
                        case TokenType.IDENTIFIER -> transition(46);
                        case TokenType.LITERAL -> transition(8);
                        case SpecialSymbols.L_BRACE -> transition(37);
                        default -> {
                            return 12;
                        }
                    }
                    break;
                }
                case 13 -> {
                    if (token == null || token.tokenType != Rules.T) return 13;
                    boolean end = false;
                    if (inputToken == null) end = true;
                    else if (inputToken.tokenType == SpecialSymbols.PLUS) end = true;
                    else if (inputToken.tokenType == SpecialSymbols.MINUS) end = true;
                    else if (inputToken.tokenType == SpecialSymbols.COMMA) end = true;
                    else if (inputToken.tokenType == SpecialSymbols.R_BRACE) end = true;
                    else if (inputToken.tokenType == TokenType.TAB) end = true;
                    if (end) {
                        priv(3, new TokenResult(Rules.E));
                        break;
                    }
                    if (inputToken.tokenType == SpecialSymbols.MULT || inputToken.tokenType == SpecialSymbols.DEL) shift();
                    else return 13;
                    switch (token.tokenType) {
                        case SpecialSymbols.MULT -> transition(10);
                        case SpecialSymbols.DEL -> transition(11);
                        default -> {
                            return 13;
                        }
                    }
                    break;
                }
                case 14 -> {
                    if (token == null || token.tokenType != Rules.T) return 14;
                    boolean end = false;
                    if (inputToken == null) end = true;
                    else if (inputToken.tokenType == SpecialSymbols.PLUS) end = true;
                    else if (inputToken.tokenType == SpecialSymbols.MINUS) end = true;
                    else if (inputToken.tokenType == SpecialSymbols.COMMA) end = true;
                    else if (inputToken.tokenType == SpecialSymbols.R_BRACE) end = true;
                    else if (inputToken.tokenType == TokenType.TAB) end = true;
                    if (end) {
                        priv(1, new TokenResult(Rules.E));
                        break;
                    }
                    if (inputToken.tokenType == SpecialSymbols.MULT || inputToken.tokenType == SpecialSymbols.DEL) shift();
                    else return 14;
                    switch (token.tokenType) {
                        case SpecialSymbols.MULT -> transition(10);
                        case SpecialSymbols.DEL -> transition(11);
                        default -> {
                            return 14;
                        }
                    }
                    break;
                }
                case 15 -> {
                    if (token != null && token.tokenType == Rules.SPIS_VIR) transition(16);
                    else return 15;
                    break;
                }
                case 16 -> {
                    if (token != null && token.tokenType == SpecialSymbols.COMMA) {
                        if (inputToken == null) return 16;
                        shift();
                    }
                    if (token == null) return 16;
                    switch (token.tokenType) {
                        case TokenType.IDENTIFIER -> transition(46);
                        case TokenType.LITERAL -> transition(8);
                        case SpecialSymbols.L_BRACE -> transition(37);
                        case Rules.E -> transition(7);
                        case Rules.T -> transition(14);
                        case Rules.F -> transition(18);
                        default -> {
                            return 16;
                        }
                    }
                    break;
                }
                case 17 -> {
                    if (token != null && token.tokenType == TokenType.IDENTIFIER) priv(3, new TokenResult(Rules.SPIS_ID));
                    else return 17;
                    break;
                }
                case 18 -> {
                    if (token != null && token.tokenType == Rules.F) priv(1, new TokenResult(Rules.T));
                    else return 18;
                    break;
                }
                case 19 -> {
                    if (token == null || token.tokenType != Rules.SPIS_ID) return 19;
                    if (inputToken == null) return 19;
                    if (inputToken.tokenType == SpecialSymbols.EQUAL) {
                        shift();
                        transition(20);
                        break;
                    }
                    if (inputToken.tokenType == SpecialSymbols.COMMA) {
                        shift();
                        transition(21);
                        break;
                    }
                    return 19;
                }
                case 20 -> {
                    if (token != null && token.tokenType == SpecialSymbols.EQUAL) {
                        if (inputToken == null) return 20;
                        shift();
                    }
                    if (token == null) return 20;
                    switch (token.tokenType) {
                        case Rules.SPIS_VIR -> transition(43);
                        case Rules.E -> transition(5);
                        case Rules.T -> transition(14);
                        case Rules.F -> transition(18);
                        case SpecialSymbols.L_BRACE -> transition(37);
                        case TokenType.IDENTIFIER -> transition(46);
                        case TokenType.LITERAL -> transition(8);
                        default -> {
                            return 20;
                        }
                    }
                    break;
                }
                case 21 -> {
                    if (token != null && token.tokenType == SpecialSymbols.COMMA) {
                        if (inputToken == null) return 21;
                        shift();
                    }
                    if (token != null && token.tokenType == TokenType.IDENTIFIER) {
                        transition(17);
                        break;
                    }
                    return 21;
                }
                case 22 -> {
                    if (token != null && token.tokenType == SpecialWords.FOR) {
                        if (inputToken == null) return 22;
                        shift();
                    }
                    if (token != null && token.tokenType == TokenType.IDENTIFIER) {
                        transition(23);
                        break;
                    }
                    return 22;
                }
                case 23 -> {
                    if (token != null && token.tokenType == TokenType.IDENTIFIER) {
                        if (inputToken == null) return 23;
                        shift();
                    }
                    if (token != null && token.tokenType == SpecialWords.IN) {
                        transition(24);
                        break;
                    }
                    return 23;
                }
                case 24 -> {
                    if (token != null && token.tokenType == SpecialWords.IN) {
                        if (inputToken == null) return 24;
                        shift();
                    }
                    if (token != null && token.tokenType == SpecialWords.RANGE) {
                        transition(25);
                        break;
                    }
                    return 24;
                }
                case 25 -> {
                    if (token != null && token.tokenType == SpecialWords.RANGE) {
                        if (inputToken == null) return 25;
                        shift();
                    }
                    if (token != null && token.tokenType == SpecialSymbols.L_BRACE) {
                        transition(27);
                        break;
                    }
                    return 25;
                }
                case 27 -> {
                    if (token != null && token.tokenType == SpecialSymbols.L_BRACE) {
                        if (inputToken == null) return 27;
                        shift();
                    }
                    if (token == null) return 27;
                    switch (token.tokenType) {
                        case Rules.ZNACH -> transition(30);
                        case TokenType.IDENTIFIER -> transition(47);
                        case TokenType.LITERAL -> transition(48);
                        case Rules.FOR_EL -> transition(61);
                        case Rules.E -> transition(64);
                        case Rules.T -> transition(63);
                        case Rules.F -> transition(62);
                        case SpecialSymbols.L_BRACE -> transition(37);
                        default -> {
                            return 27;
                        }
                    }
                    break;
                }
                case 30 -> {
                    if (token != null && token.tokenType == Rules.ZNACH) {
                        if (inputToken == null) return 30;
                        if (inputToken.tokenType == SpecialSymbols.R_BRACE) {
                            priv(1, new TokenResult(Rules.FOR_EL));
                            break;
                        }
                        if (inputToken.tokenType == SpecialSymbols.COMMA) {
                            shift();
                        }
                        else if (inputToken.tokenType == SpecialSymbols.PLUS || inputToken.tokenType == SpecialSymbols.MINUS || inputToken.tokenType == SpecialSymbols.MULT || inputToken.tokenType == SpecialSymbols.DEL) {
                            priv(1, new TokenResult(Rules.F));
                            break;
                        }
                        else return 30;
                    }
                    if (token != null && token.tokenType == SpecialSymbols.COMMA) {
                        transition(49);
                        break;
                    }
                    return 30;
                }
                case 31 -> {
                    if (token != null && token.tokenType == SpecialSymbols.R_BRACE) {
                        if (inputToken == null) return 31;
                        shift();
                    }
                    if (token != null && token.tokenType == SpecialSymbols.COLON) {
                        transition(32);
                        break;
                    }
                    return 31;
                }
                case 32 -> {
                    if (token != null && token.tokenType == SpecialSymbols.COLON) {
                        if (inputToken == null) return 32;
                        if (inputToken.tokenType != TokenType.TAB) return 32;
                        shift();
                    }
                    if (token != null && token.tokenType == TokenType.TAB) {
                        transition(33);
                        break;
                    }
                    return 32;
                }
                case 33 -> {
                    if (token != null && token.tokenType == TokenType.TAB) {
                        if (inputToken == null) return 33;
                        shift();
                    }
                    if (token == null) return 33;
                    switch (token.tokenType) {
                        case Rules.SPIS_OPER -> transition(45);
                        case Rules.OPER -> transition(1);
                        case Rules.PRISV -> transition(2);
                        case Rules.FOR -> transition(3);
                        case Rules.SPIS_ID -> transition(19);
                        case SpecialWords.FOR -> transition(22);
                        case TokenType.IDENTIFIER -> transition(4);
                        default -> {
                            return 33;
                        }
                    }
                    break;
                }
                case 34 -> {
                    if (token == null || token.tokenType != Rules.SPIS_OPER) return 34;
                    if (inputToken == null) {
                        priv(1, new TokenResult(Rules.PROG));
                        break;
                    }
                    if (inputToken.tokenType == TokenType.TAB && tabLevel(inputToken) == 0) {
                        TokenResult after = null;
                        if (index + 1 < tokens.size()) after = tokens.get(index + 1);
                        if (after == null || after.tokenType == TokenType.TAB) {
                            index++;
                            load();
                            break;
                        }
                        shift();
                        transition(35);
                        break;
                    }
                    return 34;
                }
                case 35 -> {
                    if (token != null && token.tokenType == TokenType.TAB) {
                        if (inputToken == null) return 35;
                        shift();
                    }
                    if (token == null) return 35;
                    switch (token.tokenType) {
                        case Rules.OPER -> transition(36);
                        case Rules.PRISV -> transition(2);
                        case Rules.FOR -> transition(3);
                        case Rules.SPIS_ID -> transition(19);
                        case SpecialWords.FOR -> transition(22);
                        case TokenType.IDENTIFIER -> transition(4);
                        default -> {
                            return 35;
                        }
                    }
                    break;
                }
                case 36 -> {
                    if (token != null && token.tokenType == Rules.OPER) priv(3, new TokenResult(Rules.SPIS_OPER));
                    else return 36;
                    break;
                }
                case 37 -> {
                    if (token != null && token.tokenType == SpecialSymbols.L_BRACE) {
                        if (inputToken == null) return 37;
                        shift();
                    }
                    if (token == null) return 37;
                    switch (token.tokenType) {
                        case Rules.E -> transition(38);
                        case Rules.T -> transition(14);
                        case Rules.F -> transition(18);
                        case SpecialSymbols.L_BRACE -> transition(37);
                        case TokenType.IDENTIFIER -> transition(46);
                        case TokenType.LITERAL -> transition(8);
                        default -> {
                            return 37;
                        }
                    }
                    break;
                }
                case 38 -> {
                    if (token != null && token.tokenType == Rules.E) {
                        if (inputToken == null) return 38;
                        shift();
                    }
                    if (token == null) return 38;
                    switch (token.tokenType) {
                        case SpecialSymbols.R_BRACE -> transition(39);
                        case SpecialSymbols.PLUS -> transition(6);
                        case SpecialSymbols.MINUS -> transition(12);
                        default -> {
                            return 38;
                        }
                    }
                    break;
                }
                case 39 -> {
                    if (token != null && token.tokenType == SpecialSymbols.R_BRACE) priv(3, new TokenResult(Rules.F));
                    else return 39;
                    break;
                }
                case 40 -> {
                    if (token != null && token.tokenType == Rules.F) priv(3, new TokenResult(Rules.T));
                    else return 40;
                    break;
                }
                case 41 -> {
                    if (token != null && token.tokenType == Rules.F) priv(3, new TokenResult(Rules.T));
                    else return 41;
                    break;
                }
                case 43 -> {
                    if (token == null || token.tokenType != Rules.SPIS_VIR) return 43;
                    if (inputToken != null && inputToken.tokenType == SpecialSymbols.COMMA) {
                        shift();
                        transition(16);
                        break;
                    }
                    if (inputToken == null || inputToken.tokenType == TokenType.TAB) {
                        priv(3, new TokenResult(Rules.PRISV));
                        break;
                    }
                    return 43;
                }
                case 45 -> {
                    if (token == null || token.tokenType != Rules.SPIS_OPER) return 45;
                    if (inputToken != null && inputToken.tokenType == TokenType.TAB) {
                        int nextLevel = tabLevel(inputToken);
                        TokenResult top = razbor.pop();
                        int bodyLevel = -1;
                        if (!razbor.isEmpty()) bodyLevel = tabLevel(razbor.peek());
                        razbor.push(top);
                        token = top;
                        if (nextLevel == bodyLevel) {
                            TokenResult after = null;
                            if (index + 1 < tokens.size()) after = tokens.get(index + 1);
                            if (after == null || after.tokenType == TokenType.TAB) {
                                index++;
                                load();
                                break;
                            }
                            shift();
                            transition(35);
                            break;
                        }
                    }
                    priv(10, new TokenResult(Rules.FOR));
                    break;
                }
                case 46 -> {
                    if (token != null && token.tokenType == TokenType.IDENTIFIER) priv(1, new TokenResult(Rules.F));
                    else return 46;
                    break;
                }
                case 47 -> {
                    if (token != null && token.tokenType == TokenType.IDENTIFIER) priv(1, new TokenResult(Rules.ZNACH));
                    else return 47;
                    break;
                }
                case 48 -> {
                    if (token != null && token.tokenType == TokenType.LITERAL) priv(1, new TokenResult(Rules.ZNACH));
                    else return 48;
                    break;
                }
                case 49 -> {
                    if (token != null && token.tokenType == SpecialSymbols.COMMA) {
                        if (inputToken == null) return 49;
                        shift();
                    }
                    if (token == null) return 49;
                    switch (token.tokenType) {
                        case TokenType.IDENTIFIER -> transition(47);
                        case TokenType.LITERAL -> transition(48);
                        case SpecialSymbols.L_BRACE -> transition(37);
                        case  Rules.ZNACH -> transition(50);
                        case Rules.E -> transition(77);
                        case Rules.T -> transition(63);
                        case Rules.F -> transition(62);
                        default -> {
                            return 49;
                        }
                    }
                    break;
                }
                case 50 -> {
                    if (token != null && token.tokenType == Rules.ZNACH) {
                        if (inputToken == null) return 50;
                        if (inputToken.tokenType == SpecialSymbols.COMMA) {
                            shift();
                        }
                        else if (inputToken.tokenType == SpecialSymbols.PLUS || inputToken.tokenType == SpecialSymbols.MINUS || inputToken.tokenType == SpecialSymbols.MULT || inputToken.tokenType == SpecialSymbols.DEL) {
                            priv(1, new TokenResult(Rules.F));
                            break;
                        }
                        else return 50;
                    }
                    if (token != null && token.tokenType == SpecialSymbols.COMMA) {
                        transition(51);
                        break;
                    }
                    return 50;
                }
                case 51 -> {
                    if (token != null && token.tokenType == SpecialSymbols.COMMA) {
                        if (inputToken == null) return 51;
                        shift();
                    }
                    if (token == null) return 51;
                    switch (token.tokenType) {
                        case TokenType.IDENTIFIER -> transition(47);
                        case TokenType.LITERAL -> transition(48);
                        case SpecialSymbols.L_BRACE -> transition(37);
                        case Rules.ZNACH -> transition(52);
                        case Rules.E -> transition(84);
                        case Rules.T -> transition(63);
                        case Rules.F -> transition(62);
                        default -> {
                            return 51;
                        }
                    }
                    break;
                }
                case 52 -> {
                    if (token == null || token.tokenType != Rules.ZNACH) return 52;
                    if (inputToken != null && inputToken.tokenType == SpecialSymbols.R_BRACE) {
                        priv(5, new TokenResult(Rules.FOR_EL));
                        break;
                    }
                    if (inputToken != null && (inputToken.tokenType == SpecialSymbols.PLUS || inputToken.tokenType == SpecialSymbols.MINUS || inputToken.tokenType == SpecialSymbols.MULT || inputToken.tokenType == SpecialSymbols.DEL)) {
                        priv(1, new TokenResult(Rules.F));
                        break;
                    }
                    return 52;
                }
                case 61 -> {
                    if (token != null && token.tokenType == Rules.FOR_EL) {
                        if (inputToken == null) return 61;
                        shift();
                    }
                    if (token != null && token.tokenType == SpecialSymbols.R_BRACE) {
                        transition(31);
                        break;
                    }
                    return 61;
                }
                case 62 -> {
                    if (token == null || token.tokenType != Rules.F) return 62;
                    boolean end = false;
                    if (inputToken != null && inputToken.tokenType == SpecialSymbols.PLUS) end = true;
                    else if (inputToken != null && inputToken.tokenType == SpecialSymbols.MINUS) end = true;
                    else if (inputToken != null && inputToken.tokenType == SpecialSymbols.MULT) end = true;
                    else if (inputToken != null && inputToken.tokenType == SpecialSymbols.DEL) end = true;
                    else if (inputToken != null && inputToken.tokenType == SpecialSymbols.COMMA) end = true;
                    else if (inputToken != null && inputToken.tokenType == SpecialSymbols.R_BRACE) end = true;
                    if (end) {
                        priv(1, new TokenResult(Rules.T));
                        break;
                    }
                    return 62;
                }
                case 63 -> {
                    if (token == null || token.tokenType != Rules.T) return 63;
                    boolean end = false;
                    if (inputToken != null && inputToken.tokenType == SpecialSymbols.PLUS) end = true;
                    else if (inputToken != null && inputToken.tokenType == SpecialSymbols.MINUS) end = true;
                    else if (inputToken != null && inputToken.tokenType == SpecialSymbols.COMMA) end = true;
                    else if (inputToken != null && inputToken.tokenType == SpecialSymbols.R_BRACE) end = true;
                    if (end) {
                        priv(1, new TokenResult(Rules.E));
                        break;
                    }
                    if (inputToken != null && (inputToken.tokenType == SpecialSymbols.MULT || inputToken.tokenType == SpecialSymbols.DEL)) shift();
                    else return 63;
                    switch (token.tokenType) {
                        case SpecialSymbols.MULT -> transition(66);
                        case SpecialSymbols.DEL -> transition(67);
                        default -> {
                            return 63;
                        }
                    }
                    break;
                }
                case 64 -> {
                    if (token == null || token.tokenType != Rules.E) return 64;
                    if (inputToken == null) return 64;
                    if (inputToken.tokenType == SpecialSymbols.PLUS || inputToken.tokenType == SpecialSymbols.MINUS || inputToken.tokenType == SpecialSymbols.COMMA) shift();
                    else return 64;
                    switch (token.tokenType) {
                        case SpecialSymbols.PLUS -> transition(71);
                        case SpecialSymbols.MINUS -> transition(72);
                        case SpecialSymbols.COMMA -> transition(49);
                        default -> {
                            return 64;
                        }
                    }
                    break;
                }
                case 66 -> {
                    if (token != null && token.tokenType == SpecialSymbols.MULT) {
                        if (inputToken == null) return 66;
                        shift();
                    }
                    if (token == null) return 66;
                    switch (token.tokenType) {
                        case Rules.F -> transition(69);
                        case TokenType.IDENTIFIER -> transition(46);
                        case TokenType.LITERAL -> transition(8);
                        case SpecialSymbols.L_BRACE -> transition(37);
                        default -> {
                            return 66;
                        }
                    }
                    break;
                }
                case 67 -> {
                    if (token != null && token.tokenType == SpecialSymbols.DEL) {
                        if (inputToken == null) return 67;
                        shift();
                    }
                    if (token == null) return 67;
                    switch (token.tokenType) {
                        case Rules.F -> transition(70);
                        case TokenType.IDENTIFIER -> transition(46);
                        case TokenType.LITERAL -> transition(8);
                        case SpecialSymbols.L_BRACE -> transition(37);
                        default -> {
                            return 67;
                        }
                    }
                    break;
                }
                case 69 -> {
                    if (token != null && token.tokenType == Rules.F) priv(3, new TokenResult(Rules.T));
                    else return 69;
                    break;
                }
                case 70 -> {
                    if (token != null && token.tokenType == Rules.F) priv(3, new TokenResult(Rules.T));
                    else return 70;
                    break;
                }
                case 71 -> {
                    if (token != null && token.tokenType == SpecialSymbols.PLUS) {
                        if (inputToken == null) return 71;
                        shift();
                    }
                    if (token == null) return 71;
                    switch (token.tokenType) {
                        case Rules.T -> transition(74);
                        case Rules.F -> transition(62);
                        case TokenType.IDENTIFIER -> transition(46);
                        case TokenType.LITERAL -> transition(8);
                        case SpecialSymbols.L_BRACE -> transition(37);
                        default -> {
                            return 71;
                        }
                    }
                    break;
                }
                case 72 -> {
                    if (token != null && token.tokenType == SpecialSymbols.MINUS) {
                        if (inputToken == null) return 72;
                        shift();
                    }
                    if (token == null) return 72;
                    switch (token.tokenType) {
                        case Rules.T -> transition(75);
                        case Rules.F -> transition(62);
                        case TokenType.IDENTIFIER -> transition(46);
                        case TokenType.LITERAL -> transition(8);
                        case SpecialSymbols.L_BRACE -> transition(37);
                        default -> {
                            return 72;
                        }
                    }
                    break;
                }
                case 74 -> {
                    if (token == null || token.tokenType != Rules.T) return 74;
                    boolean end = false;
                    if (inputToken != null && inputToken.tokenType == SpecialSymbols.PLUS) end = true;
                    else if (inputToken != null && inputToken.tokenType == SpecialSymbols.MINUS) end = true;
                    else if (inputToken != null && inputToken.tokenType == SpecialSymbols.COMMA) end = true;
                    else if (inputToken != null && inputToken.tokenType == SpecialSymbols.R_BRACE) end = true;
                    if (end) {
                        priv(3, new TokenResult(Rules.E));
                        break;
                    }
                    if (inputToken != null && (inputToken.tokenType == SpecialSymbols.MULT || inputToken.tokenType == SpecialSymbols.DEL)) shift();
                    else return 74;
                    switch (token.tokenType) {
                        case SpecialSymbols.MULT -> transition(66);
                        case SpecialSymbols.DEL -> transition(67);
                        default -> {
                            return 74;
                        }
                    }
                    break;
                }
                case 75 -> {
                    if (token == null || token.tokenType != Rules.T) return 75;
                    boolean end = false;
                    if (inputToken != null && inputToken.tokenType == SpecialSymbols.PLUS) end = true;
                    else if (inputToken != null && inputToken.tokenType == SpecialSymbols.MINUS) end = true;
                    else if (inputToken != null && inputToken.tokenType == SpecialSymbols.COMMA) end = true;
                    else if (inputToken != null && inputToken.tokenType == SpecialSymbols.R_BRACE) end = true;
                    if (end) {
                        priv(3, new TokenResult(Rules.E));
                        break;
                    }
                    if (inputToken != null && (inputToken.tokenType == SpecialSymbols.MULT || inputToken.tokenType == SpecialSymbols.DEL)) shift();
                    else return 75;
                    switch (token.tokenType) {
                        case SpecialSymbols.MULT -> transition(66);
                        case SpecialSymbols.DEL -> transition(67);
                        default -> {
                            return 75;
                        }
                    }
                    break;
                }
                case 77 -> {
                    if (token == null || token.tokenType != Rules.E) return 77;
                    if (inputToken == null) return 77;
                    if (inputToken.tokenType == SpecialSymbols.PLUS || inputToken.tokenType == SpecialSymbols.MINUS || inputToken.tokenType == SpecialSymbols.COMMA) shift();
                    else return 77;
                    switch (token.tokenType) {
                        case SpecialSymbols.PLUS -> transition(71);
                        case SpecialSymbols.MINUS -> transition(72);
                        case SpecialSymbols.COMMA -> transition(51);
                        default -> {
                            return 77;
                        }
                    }
                    break;
                }
                case 84 -> {
                    if (token == null || token.tokenType != Rules.E) return 84;
                    if (inputToken != null && inputToken.tokenType == SpecialSymbols.R_BRACE) {
                        priv(5, new TokenResult(Rules.FOR_EL));
                        break;
                    }
                    if (inputToken != null && (inputToken.tokenType == SpecialSymbols.PLUS || inputToken.tokenType == SpecialSymbols.MINUS)) shift();
                    else return 84;
                    switch (token.tokenType) {
                        case SpecialSymbols.PLUS -> transition(71);
                        case SpecialSymbols.MINUS -> transition(72);
                        default -> {
                            return 84;
                        }
                    }
                    break;
                }
                default -> {
                    return currentState;
                }
            }
        }
    }
}
