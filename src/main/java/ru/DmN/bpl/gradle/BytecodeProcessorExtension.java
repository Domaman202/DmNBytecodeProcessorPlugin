package ru.DmN.bpl.gradle;

import org.gradle.api.Project;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.ProjectLayout;

import javax.inject.Inject;
import java.util.Arrays;

/**
 * Расширение для настройки плагина bytecode-processor.
 */
public class BytecodeProcessorExtension {

    private final DirectoryProperty source;
    private final DirectoryProperty output;
    private final ListProperty<String> includePatterns;
    private final ListProperty<String> excludePatterns;

    @Inject
    public BytecodeProcessorExtension(Project project) {
        ProjectLayout layout = project.getLayout();
        this.source = project.getObjects().directoryProperty();
        this.output = project.getObjects().directoryProperty();
        this.includePatterns = project.getObjects().listProperty(String.class);
        this.excludePatterns = project.getObjects().listProperty(String.class);

        // Значения по умолчанию (базовые настройки)
        this.source.convention(layout.getBuildDirectory().dir("classes/java/main"));
        this.output.convention(layout.getBuildDirectory().dir("classes/java/main"));
        this.includePatterns.convention(project.provider(() -> Arrays.asList("**/*.class")));
        this.excludePatterns.convention(project.provider(() -> Arrays.asList(
                "**/module-info.class",
                "**/package-info.class"
        )));
    }

    /** Директория с исходными .class файлами */
    public DirectoryProperty getSource() {
        return source;
    }

    /** Куда записывать обработанные .class файлы */
    public DirectoryProperty getOutput() {
        return output;
    }

    /** Шаблоны включения (Ant-паттерны) */
    public ListProperty<String> getIncludePatterns() {
        return includePatterns;
    }

    /** Шаблоны исключения */
    public ListProperty<String> getExcludePatterns() {
        return excludePatterns;
    }
}
