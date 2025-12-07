package com.example;

import com.example.injector.Injector;

/**
 * Основной класс для демонстрации работы внедрения зависимостей.
 */
public class Main {

    /**
     * Точка входа в программу.
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        System.out.println("=== Тест 1: SomeImpl ===");
        Injector injector1 = new Injector("config.properties");
        SomeBean bean1 = new SomeBean();
        bean1 = injector1.inject(bean1);
        bean1.foo(); // AC

        System.out.println("\n=== Тест 2: OtherImpl ===");
        Injector injector2 = new Injector("config-other.properties");
        SomeBean bean2 = new SomeBean();
        bean2 = injector2.inject(bean2);
        bean2.foo(); // BC

        System.out.println("\n=== Все тесты завершены ===");
    }
}