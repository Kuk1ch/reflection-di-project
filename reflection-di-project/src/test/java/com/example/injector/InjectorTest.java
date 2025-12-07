package com.example.injector;

import com.example.SomeBean;
import com.example.annotation.AutoInjectable;
import com.example.interfaces.SomeInterface;
import com.example.interfaces.SomeOtherInterface;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для класса Injector.
 */
class InjectorTest {

    private ByteArrayOutputStream outputStream;
    private PrintStream originalOut;

    @BeforeEach
    void setUp() {
        originalOut = System.out;
        outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    @Test
    @DisplayName("Основной тест с SomeImpl (должен вывести AC)")
    void testBasicInjection() {
        Injector injector = new Injector("config.properties");
        SomeBean bean = new SomeBean();

        bean = injector.inject(bean);

        // Проверяем вывод
        bean.foo();
        assertEquals("AC", outputStream.toString());
    }

    @Test
    @DisplayName("Тест с OtherImpl (должен вывести BC)")
    void testInjectionWithOtherImpl() {
        Injector injector = new Injector("config-other.properties");
        SomeBean bean = new SomeBean();

        bean = injector.inject(bean);
        bean.foo();
        assertEquals("BC", outputStream.toString(),
                "Ожидалось BC. Проверьте config-other.properties");
    }

    @Test
    @DisplayName("Тест обработки отсутствующего файла конфигурации")
    void testMissingConfigFile() {
        Exception exception = assertThrows(RuntimeException.class, () -> {
            new Injector("non-existent.properties");
        });
        assertTrue(exception.getMessage().contains("не найден"));
    }

    @Test
    @DisplayName("Тест с объектом без аннотированных полей")
    void testObjectWithoutAnnotations() {
        Injector injector = new Injector("config.properties");

        class PlainObject {
            @SuppressWarnings("unused")
            private String data = "test";
        }

        PlainObject obj = new PlainObject();
        PlainObject result = injector.inject(obj);

        assertSame(obj, result);
    }

    @Test
    @DisplayName("Тест с несколькими аннотированными полями")
    void testMultipleAnnotatedFields() {
        class TestClass {
            @AutoInjectable
            private SomeInterface field1;

            @AutoInjectable
            private SomeOtherInterface field2;

            public void execute() {
                field1.doSomething();
                field2.doSomeOther();
            }
        }

        Injector injector = new Injector("config.properties");
        TestClass obj = new TestClass();

        obj = injector.inject(obj);
        obj.execute();

        assertEquals("AC", outputStream.toString());
    }

    @Test
    @DisplayName("Тест с наследованием - поля protected")
    void testInheritanceWithProtectedFields() {
        class ParentClass {
            @AutoInjectable
            protected SomeInterface parentField;

            public void callParent() {
                if (parentField != null) {
                    parentField.doSomething();
                }
            }
        }

        class ChildClass extends ParentClass {
            @AutoInjectable
            private SomeOtherInterface childField;

            public void callChild() {
                if (childField != null) {
                    childField.doSomeOther();
                }
            }
        }

        Injector injector = new Injector("config.properties");
        ChildClass child = new ChildClass();

        child = injector.inject(child);

        // Проверяем через вызов методов
        child.callParent();
        child.callChild();

        assertEquals("AC", outputStream.toString());
    }

    @Test
    @DisplayName("Тест с наследованием и доступом через геттеры")
    void testInheritanceWithGetters() {
        class Parent {
            @AutoInjectable
            private SomeInterface parentPrivateField;

            public SomeInterface getParentField() {
                return parentPrivateField;
            }
        }

        class Child extends Parent {
            @AutoInjectable
            private SomeOtherInterface childField;

            public SomeOtherInterface getChildField() {
                return childField;
            }
        }

        Injector injector = new Injector("config.properties");
        Child child = new Child();

        child = injector.inject(child);

        // Проверяем через геттеры
        assertNotNull(child.getParentField());
        assertNotNull(child.getChildField());

        // Проверяем функциональность
        child.getParentField().doSomething();
        child.getChildField().doSomeOther();

        assertEquals("AC", outputStream.toString());
    }

    @Test
    @DisplayName("Тест производительности")
    void testPerformance() {
        Injector injector = new Injector("config.properties");

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < 100; i++) {
            SomeBean bean = new SomeBean();
            bean = injector.inject(bean);
            bean.foo();
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        System.out.println("Время выполнения 100 инъекций: " + duration + "ms");

        assertTrue(duration < 5000, "Слишком медленно: " + duration + "ms");
    }

    @Test
    @DisplayName("Тест с null объектом")
    void testNullObject() {
        Injector injector = new Injector("config.properties");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            injector.inject(null);
        });

        assertTrue(exception.getMessage().contains("не может быть null"));
    }

    @Test
    @DisplayName("Тест с отсутствующей реализацией в конфигурации")
    void testMissingImplementation() {
        java.util.Properties props = new java.util.Properties();
        // Только одна реализация указана
        props.setProperty("com.example.interfaces.SomeOtherInterface", "com.example.implementations.SODoer");
        // SomeInterface не указан

        Injector injector = createInjectorWithCustomProperties(props);

        SomeBean bean = new SomeBean();

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            injector.inject(bean);
        });

        assertTrue(exception.getMessage().contains("Не найдена реализация"));
    }

    @Test
    @DisplayName("Тест повторного вызова inject")
    void testDoubleInjection() {
        Injector injector = new Injector("config.properties");
        SomeBean bean = new SomeBean();

        // Первая инъекция
        bean = injector.inject(bean);
        String firstOutput = getOutputAndReset();
        assertEquals("", firstOutput);

        // Вызываем foo
        bean.foo();
        assertEquals("AC", outputStream.toString());

        outputStream.reset();

        // Вторая инъекция
        bean = injector.inject(bean);
        bean.foo();
        assertEquals("AC", outputStream.toString());
    }

    @Test
    @DisplayName("Тест с final полем")
    void testFinalField() {
        class ClassWithFinalField {
            @AutoInjectable
            private final SomeInterface finalField = null;

            public void test() {
                if (finalField != null) {
                    finalField.doSomething();
                }
            }
        }

        Injector injector = new Injector("config.properties");
        ClassWithFinalField obj = new ClassWithFinalField();

        // Final поле может быть установлено через рефлексию
        assertDoesNotThrow(() -> {
            injector.inject(obj);
        });

        // Проверяем, что поле установлено
        obj.test();
        assertEquals("A", outputStream.toString());
    }

    @Test
    @DisplayName("Интеграционный тест - полный сценарий")
    void testFullScenario() {
        // Сценарий 1: Первая конфигурация
        {
            outputStream.reset();
            Injector injector1 = new Injector("config.properties");
            SomeBean bean1 = new SomeBean();
            bean1 = injector1.inject(bean1);
            bean1.foo();
            assertEquals("AC", outputStream.toString(), "Сценарий 1 не прошел");
        }

        // Сценарий 2: Вторая конфигурация
        {
            outputStream.reset();
            Injector injector2 = new Injector("config-other.properties");
            SomeBean bean2 = new SomeBean();
            bean2 = injector2.inject(bean2);
            bean2.foo();
            assertEquals("BC", outputStream.toString(), "Сценарий 2 не прошел");
        }

        // Сценарий 3: Возврат к первой конфигурации
        {
            outputStream.reset();
            Injector injector3 = new Injector("config.properties");
            SomeBean bean3 = new SomeBean();
            bean3 = injector3.inject(bean3);
            bean3.foo();
            assertEquals("AC", outputStream.toString(), "Сценарий 3 не прошел");
        }
    }

    @Test
    @DisplayName("Тест на передачу того же объекта")
    void testSameObjectReturned() {
        Injector injector = new Injector("config.properties");
        SomeBean original = new SomeBean();
        SomeBean injected = injector.inject(original);

        assertSame(original, injected, "Метод inject должен возвращать тот же объект");
    }

    @Test
    @DisplayName("Тест с пустой строкой в конфигурации")
    void testEmptyStringInConfig() {
        java.util.Properties props = new java.util.Properties();
        props.setProperty("com.example.interfaces.SomeInterface", "   ");

        Injector injector = createInjectorWithCustomProperties(props);

        SomeBean bean = new SomeBean();

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            injector.inject(bean);
        });

        assertTrue(exception.getMessage().contains("Не найдена реализация"));
    }

    @Test
    @DisplayName("Тест с аннотированными полями разных типов")
    void testDifferentFieldTypes() {
        class MixedFieldsClass {
            @AutoInjectable
            private SomeInterface interfaceField;

            @AutoInjectable
            private SomeOtherInterface otherInterfaceField;

            private String regularField = "regular";

            @SuppressWarnings("unused")
            private int primitiveField = 42;

            public void testAll() {
                if (interfaceField != null) interfaceField.doSomething();
                if (otherInterfaceField != null) otherInterfaceField.doSomeOther();
            }
        }

        Injector injector = new Injector("config.properties");
        MixedFieldsClass obj = new MixedFieldsClass();

        obj = injector.inject(obj);
        obj.testAll();

        assertEquals("AC", outputStream.toString());
    }


    // Вспомогательные методы

    private String getOutputAndReset() {
        String output = outputStream.toString();
        outputStream.reset();
        return output;
    }

    private Injector createInjectorWithCustomProperties(java.util.Properties customProperties) {
        return new Injector("config.properties") {
            {
                try {
                    Field propertiesField = Injector.class.getDeclaredField("properties");
                    propertiesField.setAccessible(true);
                    propertiesField.set(this, customProperties);
                } catch (Exception e) {
                    throw new RuntimeException("Не удалось установить свойства", e);
                }
            }
        };
    }
}