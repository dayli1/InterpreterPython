package ru.medvedev.interpreter.core;

public class Variable<T>{
    public String name;
    public T value;

    public Variable(String name, T value) {
        this.name = name;
        this.value = value;
    }
}
