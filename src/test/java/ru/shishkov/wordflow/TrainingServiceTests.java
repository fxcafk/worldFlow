package ru.shishkov.wordflow;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import practise.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class TrainingServiceTests {
    @Test
    void checkStartTraining() {
        DictionaryService dictionaryService = new DictionaryService();
        assertThrows(IllegalArgumentException.class, () ->
                new TrainingService(dictionaryService.getWordEntries()));
    }

    @Test
    void checkEmptyAnswer() {
        DictionaryService dictionaryService = new DictionaryService();
        dictionaryService.addWord("Promise", "обещание");
        TrainingService trainingService = new TrainingService(dictionaryService.getWordEntries());
        assertThrows(IllegalArgumentException.class, () -> trainingService.checkAnswer(""));
    }

    @Test
    void checkRegister() {
        DictionaryService dictionaryService = new DictionaryService();
        dictionaryService.addWord("Promise", "обещание");
        TrainingService trainingService = new TrainingService(dictionaryService.getWordEntries());
        assertTrue(trainingService.checkAnswer("ОБЕЩАНИЕ"));
    }
    @Test
    void checkSpaces(){
        DictionaryService dictionaryService = new DictionaryService();
        dictionaryService.addWord("promise","обещание");
        TrainingService trainingService = new TrainingService(dictionaryService.getWordEntries());
        assertTrue(trainingService.checkAnswer("             обещание         "));
    }

    @Test
    void checkIndependentTrainings() {
        DictionaryService dictionaryService = new DictionaryService();
        dictionaryService.addWord("cat", "кот");
        TrainingService trainingService = new TrainingService(dictionaryService.getWordEntries());
        trainingService.checkAnswer("собака");
        assertEquals(0, trainingService.getResult().correct());
        assertEquals(1, trainingService.getResult().incorrect());
        TrainingService trainingService2 = new TrainingService(dictionaryService.getWordEntries());
        trainingService2.checkAnswer("кот");
        assertEquals(1, trainingService2.getResult().correct());
        assertEquals(0, trainingService2.getResult().incorrect());
    }

    @Test
    void chechEndTraining() {
        List<WordEntry> wordEntries = List.of(new WordEntry("cat", Set.of("кот")));
        TrainingService trainingService = new TrainingService(wordEntries);
        trainingService.checkAnswer("кот");

        assertFalse(trainingService.hasNext());

        assertThrows(IllegalArgumentException.class, () -> trainingService.getEnglishWord());
        assertThrows(IllegalArgumentException.class, () -> trainingService.checkAnswer("кот"));
    }

    @Test
    void checkMistakesList() {
        List<Mistakes> original = new ArrayList<>();
        original.add(new Mistakes("Cat", "Собака", Set.of("Кот")));
        ResultTraining resultTraining = new ResultTraining(1, 0, 1, 0.0, original);
        assertThrows(UnsupportedOperationException.class,
                () -> resultTraining.mistakes().add(
                        new Mistakes("dog", "кот", Set.of("Собака"))));
        assertThrows(UnsupportedOperationException.class, () -> resultTraining.mistakes().clear());
    }

    @Test
    void checkLink() {
        List<Mistakes> mistakes = new ArrayList<>();
        mistakes.add(new Mistakes("cat", "Собака", Set.of("Кот")));
        ResultTraining resultTraining = new ResultTraining(1, 0, 1, 0.0, mistakes);
        mistakes.clear();
        assertEquals(1, resultTraining.total());
    }

    @Test
    void checkWordEntryList() {
        WordEntry wordEntry = new WordEntry("Cat", Set.of("кот"));
        assertThrows(UnsupportedOperationException.class, () -> wordEntry.translations().add("котик"));
        assertThrows(UnsupportedOperationException.class, () -> wordEntry.translations().remove("кот"));
    }

    @Test
    void modifyingOriginalSetDoesNotAffectWordEntry() {
        Set<String> original = new HashSet<>(Set.of("кот"));
        WordEntry entry = new WordEntry("cat", original);

        original.add("собака");

        assertEquals(1, entry.translations().size());
        assertFalse(entry.translations().contains("собака"));

    }
}