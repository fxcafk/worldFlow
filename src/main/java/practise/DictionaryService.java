package practise;

import java.util.*;


public class DictionaryService {
    private final Map<String, LinkedHashSet<String>> dictionary = new LinkedHashMap<>();
    public enum Result{
        ADD_NEW_WORD,
        ADD_NEW_TRANSLATION,
        DUPLICATE
    }
    public Result addWord(String englishWord,String russianWord) {
        if(englishWord == null || russianWord == null){
            throw new NullPointerException("Both words must be non-null.");
        }
        if (englishWord.isBlank() || russianWord.isBlank()){
            throw new IllegalArgumentException("Both words must be non-empty.");
        }
        englishWord = normalized(englishWord);
        russianWord = normalized(russianWord);
        if (dictionary.containsKey(englishWord)){
            if(dictionary.get(englishWord).add(russianWord)){
                return Result.ADD_NEW_TRANSLATION;
            }else{
                return Result.DUPLICATE;
            }

        } else {
            LinkedHashSet<String> russianWords = new LinkedHashSet<>();
            russianWords.add(russianWord);
            dictionary.put(englishWord, russianWords);
            return Result.ADD_NEW_WORD;
        }
    }
    public Set<String> searchTranslation(String englishWord){
        if (englishWord == null){
            throw new NullPointerException("Word must be non-null");
        }
        if (englishWord.isBlank()){
            throw new IllegalArgumentException("Word must be non-empty");
        }
        englishWord =normalized(englishWord);
        Set<String>original = dictionary.get(englishWord);
        if (original == null){
            return Collections.emptySet();
        }
        return Collections.unmodifiableSet(new LinkedHashSet<>(original));
    }
    public boolean removeWord(String englishWord){
        if (englishWord == null){
            throw new NullPointerException("Word must be non-null");
        }
        if (englishWord.isBlank()){
            throw new IllegalArgumentException("Word must be nom-empty");
        }
        englishWord = normalized(englishWord);
        return dictionary.remove(englishWord) != null;
    }
    public Map<String,Set<String>> getDictionary(){
        Map<String,Set<String>>copy = new LinkedHashMap<>();
        for (Map.Entry<String,LinkedHashSet<String>>entry : dictionary.entrySet()){
            copy.put(entry.getKey(),Collections.unmodifiableSet(new LinkedHashSet<>(entry.getValue())));
        }
        return Collections.unmodifiableMap(copy);
    }
    public int getUniqueWordCount(){
        return dictionary.size();
    }
    public List<WordEntry>getWordEntries(){
        List<WordEntry>wordEntries = new ArrayList<>();
        for (Map.Entry<String,LinkedHashSet<String>>entry : dictionary.entrySet()){
            wordEntries.add(new WordEntry(entry.getKey(),entry.getValue()));
        }
        return Collections.unmodifiableList(wordEntries);
    }
    private String normalized(String rowString){
        return rowString.trim().toLowerCase(Locale.ROOT);
    }
}
