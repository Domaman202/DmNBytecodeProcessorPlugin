package ru.DmN.bpl.gradle;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.tasks.*;

import java.io.File;

/**
 * Gradle плагин для постобработки Java-байткода с помощью DmNBytecodeUtils.
 * Плагин автоматически находит все задачи компиляции (Java, Kotlin и т.д.)
 * и делает processBytecode зависимой от них.
 */
public class DmNBytecodeProcessorPlugin implements Plugin<Project> {

    @Override
    public void apply(Project project) {
        // Создаём расширение (значения по умолчанию уже заданы в классе расширения)
        final BytecodeProcessorExtension extension = project.getExtensions().create(
                "bytecodeProcessor", BytecodeProcessorExtension.class, project);

        // Регистрируем задачу обработки байткода
        project.getTasks().register("processBytecode", ProcessBytecodeTask.class, task -> {
            task.setGroup("bytecode");
            task.setDescription("Постобработка Java-байткода с помощью DmNBytecodeUtils");
            task.getSource().set(extension.getSource());
            task.getIncludePatterns().set(extension.getIncludePatterns());
            task.getExcludePatterns().set(extension.getExcludePatterns());
        });

        // Автоматически зависем от ВСЕХ задач компиляции (compileJava, compileKotlin, compileScala, groovyCompile...)
        project.getTasks().matching(task -> task.getName().startsWith("compile")).configureEach(compileTask -> {
            compileTask.finalizedBy("processBytecode");
        });

        // Jar должен использовать обработанные классы
        project.getTasks().named("jar", jar -> {
            jar.dependsOn("processBytecode");
        });

        // Run должен использовать обработанные классы (если есть плагин application)
        project.getPluginManager().withPlugin("application", unused -> {
            project.getTasks().named("run", run -> {
                run.dependsOn("processBytecode");
            });
        });

        // Test тоже должен использовать обработанные классы
        project.getTasks().named("test", test -> {
            test.dependsOn("processBytecode");
        });
    }
}
