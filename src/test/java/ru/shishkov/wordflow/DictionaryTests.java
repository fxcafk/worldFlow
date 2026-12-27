package ru.shishkov.wordflow;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import practise.DictionaryService;

import java.util.*;

public class DictionaryTests {
    @Test
    void checkAdd(){
        DictionaryService dictionaryService = new DictionaryService();
        assertThrows(NullPointerException.class,() -> dictionaryService.addWord(null,"дом"));
        assertThrows(IllegalArgumentException.class,() -> dictionaryService.addWord("","дом"));
        DictionaryService.Result addNewWord = dictionaryService.addWord("apple","яблоко");
        assertEquals(DictionaryService.Result.ADD_NEW_WORD,addNewWord);
        DictionaryService.Result addNewTranslation = dictionaryService.addWord("apple","яблочко");
        assertEquals(DictionaryService.Result.ADD_NEW_TRANSLATION,addNewTranslation);
        DictionaryService.Result duplicate = dictionaryService.addWord("apple","яблоко");
        assertEquals(DictionaryService.Result.DUPLICATE,duplicate);
    }
    @Test
    void checkAdditionallyWords(){ //Одно слово может иметь несколько переводов
        DictionaryService dictionaryService = new DictionaryService();
        dictionaryService.addWord("run","бежать");
        dictionaryService.addWord("run","запускать");
        Set<String> check = dictionaryService.searchTranslation("run    ");
        assertEquals(2,check.size());
        assertEquals(1,dictionaryService.getUniqueWordCount());
        assertTrue(check.containsAll(List.of("бежать", "запускать")));
    }
    @Test
    void checkIgnoreDuplicate(){ //игнор одиннаковых
        DictionaryService dictionaryService = new DictionaryService();
        dictionaryService.addWord("apple","яблоко");
        dictionaryService.addWord("apple","яблоко");
        Set<String>copy = dictionaryService.searchTranslation("apple");
        assertEquals(1,copy.size());
    }
    @Test
    void checkIgnoreRegistr(){ // проверка регистра
        DictionaryService dictionaryService = new DictionaryService();
        dictionaryService.addWord("Journey","путешествие");
        dictionaryService.addWord("JOURNEY","ПУТЕШЕСТВИЕ");
        assertEquals(1,dictionaryService.getUniqueWordCount());
        assertEquals(1, dictionaryService.searchTranslation("journey").size());

    }
    @Test
    void checkIgnoreSpaces(){ // проверка пробелов в начале и конце
        DictionaryService dictionaryService = new DictionaryService();
        dictionaryService.addWord("      cat    ","   кот   ");
        dictionaryService.addWord("cat","кот");
        assertEquals(1,dictionaryService.getUniqueWordCount());
        assertEquals(Set.of("кот"),dictionaryService.searchTranslation("      cat     "));
    }
    @Test
    void checkOrderWords(){ //проверка порядка слов
        DictionaryService service = new DictionaryService();
        service.addWord("zebra", "зебра");
        service.addWord("apple", "яблоко");
        service.addWord("apple", "яблоня");
        service.addWord("banana", "банан");
        Map<String,Set<String>> map = service.getDictionary();
        assertEquals(List.of("zebra", "apple", "banana"), new ArrayList<>(map.keySet()));
        assertEquals(List.of("яблоко", "яблоня"), new ArrayList<>(service.searchTranslation("apple")));
        assertEquals(List.of("яблоко", "яблоня"), new ArrayList<>(map.get("apple")));
    }
    @Test
    void checkProtection(){ //проверка защиты мэпа
        DictionaryService dictionaryService = new DictionaryService();
        dictionaryService.addWord("dog","собака");
        Map<String,Set<String>>copy = dictionaryService.getDictionary();
        assertThrows(UnsupportedOperationException.class,()->copy.put("journey",Set.of("путешествие")));
        assertThrows(UnsupportedOperationException.class,()->copy.get("dog").add("пес"));
        Set<String>copyList = dictionaryService.searchTranslation("dog");
        assertThrows(UnsupportedOperationException.class,()->copyList.add("щенок"));

        assertEquals(Set.of("собака"),dictionaryService.searchTranslation("dog"));
        dictionaryService.addWord("dog", "щенок");
        dictionaryService.addWord("cat", "кот");

        assertEquals(1, copy.size());
        assertEquals(Set.of("собака"), copy.get("dog"));
        assertEquals(Set.of("собака"), copyList);
    }
    @Test
    void checkRemove(){
        DictionaryService dictionaryService = new DictionaryService();
        dictionaryService.addWord("apple","Яблоко");
        assertTrue(dictionaryService.removeWord("apple"));
        assertEquals(0,dictionaryService.getUniqueWordCount());
        assertFalse(dictionaryService.removeWord("apple"));
        assertEquals(0,dictionaryService.getUniqueWordCount());
    }
    @Test
    void checkSearchMissingWord() {
        DictionaryService dictionaryService = new DictionaryService();
        dictionaryService.addWord("dog", "собака");

        Set<String> result = dictionaryService.searchTranslation("unknown");
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> result.add("тест"));
    }

}
