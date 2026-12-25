# DmNBytecodeProcessor Gradle Plugin

Плагин для постобработки Java-байткода в Gradle-проектах.
Основан на библиотеке [DmNBytecodeUtils](https://github.com/Domaman202/DmNBytecodeProcessorLibrary) (ObjectWeb ASM).

## Подключение

```groovy
plugins {
    id 'io.github.domaman202.bytecode-processor' version '1.0.0'
}
```

## Как это работает

Плагин **автоматически** находит все задачи компиляции в проекте:
- `compileJava`
- `compileKotlin`
- `compileScala`
- `groovyCompile`
- и любые другие, чьё имя начинается с `compile`

И делает `processBytecode` зависимой от них через `finalizedBy`. Это значит:

```
compileJava → processBytecode → jar
compileKotlin → processBytecode → jar
compileJava → processBytecode → run
compileJava → processBytecode → test
```

Обработанные `.class` файлы **перезаписывают исходные** в `build/classes/java/main`, так что итоговый jar уже содержит изменённый байткод.

## Настройка (опционально)

Все настройки имеют значения по умолчанию, так что плагин работает "из коробки":

```groovy
bytecodeProcessor {
    // Директория с исходными .class файлами (по умолчанию build/classes/java/main)
    source = file('build/classes/java/main')

    // Какие файлы включать (по умолчанию все .class)
    includePatterns = ['**/*.class']

    // Какие исключить (по умолчанию module-info и package-info)
    excludePatterns = ['**/module-info.class', '**/package-info.class']
}
```

## Задачи

- `processBytecode` — проходит по `.class` файлам и пропускает их через `ClassProcessor`
- Выполняется автоматически после любой компиляции (Java, Kotlin и т.д.)

## Пакет плагина

Все классы плагина находятся в пакете **`ru.DmN.bpl.gradle`**:
- `ru.DmN.bpl.gradle.DmNBytecodeProcessorPlugin` — сам плагин
- `ru.DmN.bpl.gradle.BytecodeProcessorExtension` — расширение `bytecodeProcessor { }`
- `ru.DmN.bpl.gradle.ProcessBytecodeTask` — задача `processBytecode`

## Пример Hello World с вставками байткода

См. `test-project/` — там пример с `@BytecodeProcessor` и `BytecodeUtils.spec$opcode(177)`.

## Публикация в Maven Central

```bash
export MAVEN_USERNAME=...
export MAVEN_PASSWORD=...
export GPG_PASSPHRASE=...
./gradlew publishToMavenCentral
```

Затем на [https://central.sonatype.org/publishing](https://central.sonatype.org/publishing) нажмите **"Release"**.

## Зависимости

Плагин требует библиотеку `io.github.domaman202:DmNBytecodeUtils:13.0` (уже в Maven Central) и JVM 16+.
