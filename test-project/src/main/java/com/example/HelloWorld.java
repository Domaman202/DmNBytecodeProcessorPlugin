package com.example;

import ru.DmN.bpl.BytecodeUtils;
import ru.DmN.bpl.annotations.BytecodeProcessor;

/**
 * Hello World с вставками байткода через DmNBytecodeUtils.
 *
 * <p>Класс помечен {@link BytecodeProcessor}, поэтому плагин
 * обрабатывает его байткод через ClassProcessor. Маркеры
 * {@link BytecodeUtils} заменяются процессором на реальные инструкции ASM.</p>
 */
@BytecodeProcessor
public class HelloWorld {

    public static void main(String[] args) {
        System.out.println("Hello World!");

        // Вставка байткода: опкод 177 = RETURN (завершает метод)
        // Этот маркер заменяется процессором на реальную инструкцию ASM
        BytecodeUtils.spec$opcode(177);

        System.out.println("Это напечатается только если процессор не удалит код после spec$opcode");
    }

    public int add(int a, int b) {
        return a + b;
    }
}
