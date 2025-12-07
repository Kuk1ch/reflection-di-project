package com.example.annotation;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Аннотация для пометки полей, которые должны быть автоматически
 * инициализированы с помощью механизма внедрения зависимостей.
 * Поля, помеченные этой аннотацией, будут заполнены реализациями,
 * указанными в файле конфигурации.
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface AutoInjectable {
}