package ru.shishkov.wordflow.model;

import java.util.Set;

public record Mistakes(String englishWord, String mistake, Set<String> translations){
    public Mistakes{
        translations = Set.copyOf(translations);
    }
}
