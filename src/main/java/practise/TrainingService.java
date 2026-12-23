package practise;

import java.util.*;

public class TrainingService {
   private final List<WordEntry>wordEntries;
   private int currentIndex =0;
   private int countIndex = 0;
   private final List<String>mistakes = new ArrayList<>();
   public TrainingService(List<WordEntry>entries){
       this.wordEntries = new ArrayList<>(entries);
       Collections.shuffle(wordEntries);
   }
    public boolean hasNext(){
       return currentIndex < wordEntries.size();
    }
    public String getEnglishWord(){
       if (!hasNext()){
           throw new IllegalArgumentException("No more words in training!");
       }
       if (wordEntries.isEmpty()){
           throw new IllegalArgumentException("Dictionary can not be empty!");
       }
       return wordEntries.get(currentIndex).englishWord();
    }
    public boolean checkAnswer(String answer){
        if (!hasNext()){
           throw new IllegalArgumentException("The training finished!");
        }
        if (wordEntries.isEmpty()){
            throw new IllegalArgumentException("Dictionary can not be empty!");
        }
        if (answer == null){
            throw new NullPointerException("Answer can not be null!");
        }
        String cleanAnswer = answer.trim().toLowerCase(Locale.ROOT);
        if (cleanAnswer.isEmpty()){
            throw new IllegalArgumentException("Answer can not be empty!");
        }
        Set<String>translations = wordEntries.get(currentIndex).translations();
        boolean check = translations.contains(cleanAnswer);
        if (check){
            countIndex++;
            return true;
        }
        mistakes.add(wordEntries.get(currentIndex).englishWord());
        mistakes.add(cleanAnswer);
        currentIndex++;
        return false;
    }
    public int getCountIndex(){
       return countIndex;
    }
    public int getSize(){
       return wordEntries.size();
    }
    public List<String>getMistakes(){
       return Collections.unmodifiableList(new ArrayList<>(mistakes));
    }
}
record WordEntry(String englishWord, Set<String> translations){
    WordEntry{
        translations = Set.copyOf(translations);
    }
}