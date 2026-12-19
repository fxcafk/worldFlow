package practise;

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
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }
}
