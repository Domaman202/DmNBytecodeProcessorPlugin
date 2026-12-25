# Тестовый проект для плагина DmNBytecodeProcessor

## Как запустить

### 1. Убедитесь, что библиотека доступна в Maven Central
Библиотека `io.github.domaman202:DmNBytecodeUtils:13.0` уже опубликована в Maven Central.

### 2. Запустите тестовый проект
```bash
cd test-project
JAVA_HOME=/usr/lib/jvm/java-21-temurin ../gradlew clean run
```

## Что происходит

1. `compileJava` компилирует `HelloWorld.java` в `.class`
2. Плагин `processBytecode` (из пакета `ru.DmN.bpl.gradle`) пропускает класс через `ClassProcessor` из `DmNBytecodeUtils`
3. Аннотация `@BytecodeProcessor` обрабатывается процессором
4. Маркер `BytecodeUtils.spec$opcode(177)` заменяется на реальную инструкцию ASM `RETURN`
5. Обработанный класс перезаписывает исходный в `build/classes/java/main/`
6. `run` запускает Hello World

## Ожидаемый вывод

```
> Task :processBytecode
Найдено классов для обработки: 2
DEBUG set classBytecodeProcessor=true for class=com/example/HelloWorld
Обработано: 2, ошибок: 0

> Task :run
Hello World!
```

Если процессор не сработал, вместо `Hello World!` вы увидели бы исключение `NotProcessedInsertionException`.

## Hello World с вставками байткода

Класс `com.example.HelloWorld` использует:
- `@BytecodeProcessor` — помечает класс для обработки
- `BytecodeUtils.spec$opcode(177)` — маркер для вставки опкода RETURN (177)

## Подключение плагина

```groovy
plugins {
    id 'java'
    id 'io.github.domaman202.bytecode-processor'
}
```

Пакет плагина: `ru.DmN.bpl.gradle`

## Лицензия

Распространяется под лицензией [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0.txt).
