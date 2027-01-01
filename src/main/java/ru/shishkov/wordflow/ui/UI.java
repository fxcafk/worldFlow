package ru.shishkov.wordflow.ui;


import ru.shishkov.wordflow.model.Mistakes;
import ru.shishkov.wordflow.model.ResultTraining;
import ru.shishkov.wordflow.service.DictionaryService;
import ru.shishkov.wordflow.service.TrainingService;

import java.util.*;

public class UI {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DictionaryService dictionaryService = new DictionaryService();
        UI ui = new UI(scanner, dictionaryService);
        ui.start();
    }
    private final Scanner scanner;
    private final DictionaryService dictionaryService;
    UI(Scanner scanner, DictionaryService dictionaryService){
        this.scanner = scanner;
        this.dictionaryService = dictionaryService;
    }
    private void displayDictionary(){
        Map<String, Set<String>> dictionary = dictionaryService.getDictionary();
        if(dictionary.isEmpty()){
            System.out.println("The dictionary is currently empty.");
            return;
        }
        for (Map.Entry<String, Set<String>> entry : dictionary.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
        System.out.println("Total words :" + dictionaryService.getUniqueWordCount());
    }
    private void startTraining(){
        TrainingService trainingService;
        try{
            trainingService= new TrainingService(dictionaryService.getWordEntries());
        }catch (IllegalArgumentException e){
            System.out.println(e.getMessage());
            return;
        }
        System.out.println("Training started!");
        while(trainingService.hasNext()){
            String command = scanner.nextLine().trim();

            if (command.equals("/check")) {
                showResult(trainingService.getResult());
            } else if (!command.equals("/skip")) {
                System.out.println("Unknown command. Try again!");
                continue;
            }
            String englishWord = trainingService.getEnglishWord();
            System.out.println("Question " +trainingService. getCurrenQuestion() + "/" +trainingService.getSize());
            System.out.println(englishWord);
            System.out.print("Your answer: ");
            String answer = scanner.nextLine();
            if (answer.isBlank()) {
                System.out.println("Answer cannot be empty. Try again!");
                continue;
            }
            boolean check = trainingService.checkAnswer(answer);

            System.out.println(check ? "Correct!" : "Incorrect!");
        }
        System.out.println("Training completed!");
        showResult(trainingService.getResult());
    }
    private void showResult(ResultTraining resultTraining){
        System.out.println("Total: " + resultTraining.total());
        System.out.println("Accepted: " + resultTraining.accepted());
        System.out.println("Correct: " + resultTraining.correct());
        System.out.println("Incorrect: " + resultTraining.incorrect());
        System.out.println("Accuracy: " + resultTraining.accuracy());

        if (!resultTraining.mistakes().isEmpty()){
            System.out.println("Mistakes:");
            for (Mistakes mistake : resultTraining.mistakes()){
                System.out.println(mistake.englishWord() + "-" + mistake.mistake());
                System.out.println("Correct answer: " + mistake.translations());
            }
        }
    }
    private void handleAddWord(){
        while(true){
            System.out.println("Enter English word (/back to return to menu)");
            String englishWord = scanner.nextLine().strip();
            if (englishWord.equals("/back")){
                break;
            }
            System.out.println("Enter Russian word");
            String russianWord = scanner.nextLine().strip();
            try{
                DictionaryService.Result status = dictionaryService.addWord(englishWord,russianWord);
                switch (status){
                    case ADD_NEW_WORD -> System.out.println("Word added successfully!");
                    case ADD_NEW_TRANSLATION -> System.out.println("Translation added successfully!");
                    case DUPLICATE -> System.out.println("Duplicate!");
                }
            }catch(IllegalArgumentException | NullPointerException e){
                System.out.println("Error" + e.getMessage());
            }
        }
    }
    private void handleSearch(){
        System.out.println("Choose English word to translate");
        try{
            String englishWord = scanner.nextLine();
            Set<String> translate = dictionaryService.searchTranslation(englishWord);
            if (translate.isEmpty()){
                System.out.println("Word not found in dictionary");
            }else{
                System.out.println(translate);
            }
        }catch (NullPointerException e){
            System.out.println("Error " + e.getMessage());
        }catch (IllegalArgumentException e ){
            System.out.println("Error" + e.getMessage());
        }
    }
    private void handleRemove() {
        System.out.print("Enter the English word to remove: ");
        try{
            String wordToRemove = scanner.nextLine();
            boolean check = dictionaryService.removeWord(wordToRemove);
            if (check){
                System.out.println("Would removed successfully.");
            }else{
                System.out.println("Not found in dictionary.");
            }
        }catch (NullPointerException e){
            System.out.println("Error " + e.getMessage());
        }catch (IllegalArgumentException e){
            System.out.println("Error" + e.getMessage());
        }
    }
    private void printMenu(){
        System.out.println("Choose an option:");
        System.out.println("1. Add a word");
        System.out.println("2. Search for a translation");
        System.out.println("3. Remove a word");
        System.out.println("4. Display the dictionary");
        System.out.println("5. Show count unique words");
        System.out.println("6. Exit");
        System.out.println("7. Training");
    }
    private void start(){
        boolean check = true;
        while(check){
            printMenu();
            int choice = scanner.nextInt();
            scanner.nextLine();
            switch (choice){
                case 1 -> handleAddWord();
                case 2 -> handleSearch();
                case 3 -> handleRemove();
                case 4 -> displayDictionary();
                case 5 -> System.out.println(dictionaryService.getUniqueWordCount());
                case 6 -> {
                    System.out.println("Exiting");
                    check = false;
                }
                case 7-> startTraining();
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }
}
