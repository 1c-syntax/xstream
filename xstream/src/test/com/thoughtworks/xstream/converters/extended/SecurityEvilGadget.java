/*
 * Copyright (C) 2026 XStream committers.
 * All rights reserved.
 *
 * The software in this package is published under the terms of the BSD
 * style license a copy of which has been included with this distribution in
 * the LICENSE.txt file.
 */

package com.thoughtworks.xstream.converters.extended;

/**
 * Gadget для security-тестов: фиксирует, что static-инициализатор был выполнен.
 * Класс намеренно не входит в allow-list по умолчанию и не проходит по
 * regexp-разрешениям тестов {@link RecordConverterTest}.
 */
public class SecurityEvilGadget {

    public static boolean initialized = false;

    static {
        initialized = true;
    }
}
