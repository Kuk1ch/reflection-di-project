package com.example.implementations;

import com.example.interfaces.SomeInterface;

/**
 * Вторая реализация интерфейса SomeInterface.
 */
public class OtherImpl implements SomeInterface {

    /**
     * Реализация метода doSomething.
     * Выводит символ "B".
     */
    @Override
    public void doSomething() {
        System.out.print("B");
    }
}