package ru.DmN.bpl.gradle;

import org.gradle.api.DefaultTask;
import org.gradle.api.Project;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.FileTree;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.tasks.*;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import ru.DmN.bpl.ClassProcessor;

import javax.inject.Inject;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Set;

/**
 * Задача постобработки Java-байткода.
 * <p>Проходит по указанным .class файлам и перезаписывает их после обработки
 * через {@link ClassProcessor} из библиотеки DmNBytecodeUtils.</p>
 */
public class ProcessBytecodeTask extends DefaultTask {

    @InputDirectory
    public DirectoryProperty getSource() {
        return source;
    }

    @Input
    public ListProperty<String> getIncludePatterns() {
        return includePatterns;
    }

    @Input
    public ListProperty<String> getExcludePatterns() {
        return excludePatterns;
    }

    @Classpath
    public ConfigurableFileCollection getClasspath() {
        return classpath;
    }

    private final DirectoryProperty source;
    private final ListProperty<String> includePatterns;
    private final ListProperty<String> excludePatterns;
    private final ConfigurableFileCollection classpath;

    @Inject
    public ProcessBytecodeTask() {
        this.source = getProject().getObjects().directoryProperty();
        this.includePatterns = getProject().getObjects().listProperty(String.class);
        this.excludePatterns = project().getObjects().listProperty(String.class);
        this.classpath = getProject().getObjects().fileCollection();
    }

    @TaskAction
    public void process() {
        File srcDir = source.get().getAsFile();

        if (!srcDir.exists()) {
            getLogger().lifecycle("Исходная директория не найдена: " + srcDir);
            return;
        }

        FileTree tree = getProject().fileTree(srcDir, fileTree -> {
            fileTree.include(includePatterns.get());
            fileTree.exclude(excludePatterns.get());
        });

        Set<File> files = tree.getFiles();
        getLogger().lifecycle("Найдено классов для обработки: " + files.size());

        int processed = 0;
        int failed = 0;

        for (File classFile : files) {
            try {
                processClassInPlace(classFile);
                processed++;
            } catch (Exception e) {
                getLogger().error("Ошибка обработки класса " + classFile.getName(), e);
                failed++;
            }
        }

        getLogger().lifecycle("Обработано: " + processed + ", ошибок: " + failed);
    }

    private void processClassInPlace(File classFile) throws IOException {
        byte[] original;
        try (FileInputStream fis = new FileInputStream(classFile)) {
            original = fis.readAllBytes();
        }

        ClassReader reader = new ClassReader(original);
        ClassProcessor processor = new ClassProcessor();
        reader.accept(processor, 0);

        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_FRAMES);
        processor.accept(writer);
        byte[] modified = writer.toByteArray();

        // Перезаписываем исходный файл на месте
        try (FileOutputStream fos = new FileOutputStream(classFile)) {
            fos.write(modified);
        }
    }

    // Вспомогательный метод для доступа к project() без импорта
    private Project project() {
        return getProject();
    }
}
