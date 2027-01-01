package ru.shishkov.wordflow.model;

import java.util.Set;

public record WordEntry(String englishWord, Set<String> translations){
    public WordEntry{
        translations = Set.copyOf(translations);
    }
}
