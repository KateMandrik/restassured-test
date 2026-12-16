package com.fakestore.data;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Каталог с JSON для тестового метода. Имя файла по умолчанию — имя метода ({@code shouldCreateProduct.json}).
 * Один параметр — весь документ. Несколько параметров — поля JSON с теми же именами.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface TestDataDirectory {

    /**
     * Папка в classpath, например {@code testdata/cases/products}.
     */
    String value();

    /**
     * Имя файла без расширения; если пусто — используется имя тестового метода.
     */
    String file() default "";
}