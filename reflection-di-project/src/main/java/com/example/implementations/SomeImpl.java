package com.example.implementations;

import com.example.interfaces.SomeInterface;

/**
 * Первая реализация интерфейса SomeInterface.
 */
public class SomeImpl implements SomeInterface {

    /**
     * Реализация метода doSomething.
     * Выводит символ "A".
     */
    @Override
    public void doSomething() {
        System.out.print("A");
    }
}