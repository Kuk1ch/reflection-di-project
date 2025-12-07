# Reflection Dependency Injection

Реализация механизма внедрения зависимостей на основе рефлексии в Java.

## Возможности

- Автоматическое внедрение зависимостей через аннотацию `@AutoInjectable`
- Конфигурация зависимостей через properties-файлы
- Поддержка интерфейсов и их реализаций
- Обработка ошибок и валидация

## Использование

```java
// Создание инжектора
Injector injector = new Injector("config.properties");

// Создание и инициализация объекта
SomeBean bean = new SomeBean();
bean = injector.inject(bean);

// Использование
bean.foo(); // Выведет результат

### Сборка проекта
```bash
mvn clean compile

### Запуск тестов
```bash
mvn clean test

### Запуск приложения
```bash
mvn exec:java -Dexec.mainClass="com.example.Main"
