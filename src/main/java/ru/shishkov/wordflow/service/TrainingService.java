package ru.shishkov.wordflow.service;

import ru.shishkov.wordflow.model.Mistakes;
import ru.shishkov.wordflow.model.ResultTraining;
import ru.shishkov.wordflow.model.WordEntry;

import java.util.*;

public class TrainingService {
   private final List<WordEntry>wordEntries;
   private int currentIndex =0;
   private final List<Mistakes>mistakes = new ArrayList<>();
   public TrainingService(List<WordEntry>entries){
       if(entries == null){
           throw new NullPointerException();
       }
       if(entries.isEmpty()){
           throw new IllegalArgumentException("List can not be empty!");
       }
       this.wordEntries = new ArrayList<>(entries);
       Collections.shuffle(wordEntries);
   }
    public boolean hasNext(){
       return currentIndex < wordEntries.size();
    }
    public String getEnglishWord(){
       if (!hasNext()){
           throw new IllegalStateException("No more words in training!");
       }
       return wordEntries.get(currentIndex).englishWord();
    }
    public boolean checkAnswer(String answer){
        if (!hasNext()){
           throw new IllegalStateException("The training finished!");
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
            currentIndex++;
            return true;
        }
        mistakes.add(new Mistakes(wordEntries.get(currentIndex).englishWord(),cleanAnswer,translations));
        currentIndex++;
        return false;
    }
    public int getSize(){
       return wordEntries.size();
    }
    public int getCurrenQuestion(){return currentIndex+1;}
    public int getAccepted(){return currentIndex;}
    public ResultTraining getResult(){
       int total = getSize();
       int accepted = getAccepted();
       int incorrect = mistakes.size();
       int correct = accepted - incorrect;
       double accuracy = accepted == 0 ? 0.0 : ((double) correct / accepted) * 100;
       List<Mistakes>newMistakes = List.copyOf(mistakes);
       return new ResultTraining(total,accepted,correct,incorrect,accuracy,newMistakes);
    }
}

