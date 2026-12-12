package ru.medvedev.interpreter;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class CaseLoader {
    public List<File> load(){
        List<File> outputFiles = new ArrayList<>();
        File dir = new File("src/main/java/ru/medvedev/interpreter/cases");
        File[] files = dir.listFiles();
        if (files == null) {
            System.out.println("Нет папки cases");
            return null;
        }

        Arrays.sort(files);
        for (File file : files) {
            if (!file.getName().endsWith(".txt")) continue;
            outputFiles.add(file);
        }

        System.out.println("Файлы успешно загружены");
        return outputFiles;
    }

    public List<String> getCode(String fileName){
        try {
            return Files.readAllLines(Path.of("src/main/java/ru/medvedev/interpreter/cases/" + fileName));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public List<String> getDefaultCase(){
        return getCode("input.txt");
    }
}
