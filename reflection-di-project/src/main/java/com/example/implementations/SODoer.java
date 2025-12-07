package com.example.implementations;

import com.example.interfaces.SomeOtherInterface;

/**
 * Реализация интерфейса SomeOtherInterface.
 */
public class SODoer implements SomeOtherInterface {

    /**
     * Реализация метода doSomeOther.
     * Выводит символ "C".
     */
    @Override
    public void doSomeOther() {
        System.out.print("C");
    }
}