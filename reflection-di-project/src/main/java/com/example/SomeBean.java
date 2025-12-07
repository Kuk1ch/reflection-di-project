package com.example;

import com.example.annotation.AutoInjectable;
import com.example.interfaces.SomeInterface;
import com.example.interfaces.SomeOtherInterface;

/**
 * Класс для тестирования внедрения зависимостей.
 * Содержит два поля, помеченные аннотацией @AutoInjectable.
 */
public class SomeBean {

    @AutoInjectable
    private SomeInterface field1;

    @AutoInjectable
    private SomeOtherInterface field2;

    /**
     * Метод, использующий внедренные зависимости.
     * Вызывает методы внедренных объектов.
     */
    public void foo() {
        field1.doSomething();
        field2.doSomeOther();
    }

    /**
     * Получает значение первого поля.
     * @return поле field1
     */
    public SomeInterface getField1() {
        return field1;
    }

    /**
     * Получает значение второго поля.
     * @return поле field2
     */
    public SomeOtherInterface getField2() {
        return field2;
    }
}