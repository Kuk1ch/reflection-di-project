package com.example.injector;

import com.example.annotation.AutoInjectable;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.Properties;

/**
 * Класс для внедрения зависимостей на основе аннотации {@link AutoInjectable}.
 * Использует рефлексию для инициализации полей, помеченных аннотацией.
 * Конфигурация зависимостей загружается из properties-файла.
 */
public class Injector {

    private final Properties properties;

    /**
     * Конструктор с параметром.
     * @param propertiesFile имя файла конфигурации в classpath
     * @throws RuntimeException если файл не найден или не может быть загружен
     */
    public Injector(String propertiesFile) {
        properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(propertiesFile)) {
            if (input == null) {
                throw new RuntimeException("Файл конфигурации не найден: " + propertiesFile);
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка загрузки файла конфигурации: " + propertiesFile, e);
        }
    }

    /**
     * Метод для внедрения зависимостей в объект.
     * Ищет поля, помеченные аннотацией @AutoInjectable,
     * и инициализирует их экземплярами классов, указанных в конфигурации.
     *
     * @param <T> тип объекта
     * @param object объект для внедрения зависимостей
     * @return тот же объект с проинициализированными полями
     * @throws RuntimeException если не найдена реализация интерфейса
     *         или произошла ошибка при создании экземпляра
     */
    public <T> T inject(T object) {
        if (object == null) {
            throw new IllegalArgumentException("Объект не может быть null");
        }

        Class<?> clazz = object.getClass();

        // Проходим по всем полям класса, включая унаследованные
        while (clazz != null) {
            for (Field field : clazz.getDeclaredFields()) {
                if (field.isAnnotationPresent(AutoInjectable.class)) {
                    injectField(object, field);
                }
            }
            clazz = clazz.getSuperclass();
        }

        return object;
    }

    /**
     * Внедряет зависимость в конкретное поле.
     *
     * @param object объект, содержащий поле
     * @param field поле для внедрения
     */
    private void injectField(Object object, Field field) {
        Class<?> fieldType = field.getType();
        String implementationClassName = properties.getProperty(fieldType.getName());

        if (implementationClassName == null || implementationClassName.trim().isEmpty()) {
            throw new RuntimeException("Не найдена реализация для интерфейса: " + fieldType.getName());
        }

        implementationClassName = implementationClassName.trim();

        try {
            Class<?> implementationClass = Class.forName(implementationClassName);
            Object implementationInstance = implementationClass.getDeclaredConstructor().newInstance();
            field.setAccessible(true);
            field.set(object, implementationInstance);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Класс реализации не найден: " + implementationClassName, e);
        } catch (NoSuchMethodException e) {
            throw new RuntimeException("Класс " + implementationClassName + " не имеет конструктора по умолчанию", e);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка внедрения зависимости для поля: " + field.getName(), e);
        }
    }
}