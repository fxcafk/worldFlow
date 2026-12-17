package practise;

import java.util.*;

public class DictionaryService {
    private final Map<String, List<String>> dictionary = new LinkedHashMap<>();
    public void addWord(String englishWord,String russianWord) {
        if(englishWord == null || russianWord == null){
            throw new NullPointerException("Both words must be non-null.");
        }
        if (englishWord.isBlank() || russianWord.isBlank()){
            throw new IllegalArgumentException("Both words must be non-empty.");
        }
        englishWord = englishWord.trim().toLowerCase(Locale.ROOT);
        russianWord = russianWord.trim().toLowerCase(Locale.ROOT);
        if (dictionary.containsKey(englishWord)){
            List<String> existingRussianWords = dictionary.get(englishWord);
            for (String word : existingRussianWords) {
                if (word.equals(russianWord)) {
                    return;
                }
            }
            existingRussianWords.add(russianWord);
        } else {
            List<String> russianWords = new ArrayList<>();
            russianWords.add(russianWord);
            dictionary.put(englishWord, russianWords);
        }
    }
    public List<String> searchTranslation(String englishWord){
        if (englishWord == null){
            throw new NullPointerException("Word must be non-null");
        }
        if (englishWord.isBlank()){
            throw new IllegalArgumentException("Word must be non-empty");
        }
        englishWord = englishWord.trim().toLowerCase(Locale.ROOT);
        List<String>copy =  dictionary.getOrDefault(englishWord, Collections.emptyList());
        return Collections.unmodifiableList(copy);
    }
    public boolean removeWord(String englishWord){
        if (englishWord == null){
            throw new NullPointerException("Word must be non-null");
        }
        if (englishWord.isBlank()){
            throw new IllegalArgumentException("Word must be nom-empty");
        }
        englishWord = englishWord.trim().toLowerCase(Locale.ROOT);
        return dictionary.remove(englishWord) != null;
    }
    public Map<String,List<String>> getDictionary(){
        Map<String,List<String>>copy = new LinkedHashMap<>();
        for (Map.Entry<String,List<String>>entry : dictionary.entrySet()){
            copy.put(entry.getKey(),List.copyOf(entry.getValue()));
        }
        return Collections.unmodifiableMap(copy);
    }
    public int getUniqueWordCount(){
        return dictionary.size();
    }
}
