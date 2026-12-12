package ru.medvedev.interpreter.core;

public class TokenResult<T> {
    public char type;
    public int index;
    public String content;
    public T tokenType;

    public TokenResult(char type, int index, String content, T tokenType) {
        this.type = type;
        this.index = index;
        this.content = content;
        this.tokenType = tokenType;
    }

    public TokenResult(T tokenType) {
        this.tokenType = tokenType;
    }
}
