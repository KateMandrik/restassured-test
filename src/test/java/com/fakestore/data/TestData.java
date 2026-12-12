package com.fakestore.data;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Подставляет в параметр теста объект, десериализованный из JSON-файла в classpath (каталог testdata/).
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface TestData {

    /**
     * Путь к файлу относительно {@code src/test/resources}, например {@code testdata/products/create.json}.
     */
    String value();
}