package ru.shishkov.wordflow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import ru.shishkov.wordflow.model.ResultTraining;
import ru.shishkov.wordflow.service.DictionaryService;
import ru.shishkov.wordflow.service.TrainingService;

public class ResultTest {
    DictionaryService dictionaryService;

    @BeforeEach
    void setUp() {
        dictionaryService = new DictionaryService();
        dictionaryService.addWord("apple", "яблоко");
        dictionaryService.addWord("book", "книга");
        dictionaryService.addWord("cat", "кот");
        dictionaryService.addWord("dog", "собака");
        dictionaryService.addWord("sun", "солнце");
    }
    @Test
    void intermediateStats(){
        TrainingService trainingService = new TrainingService(dictionaryService.getWordEntries());
        ResultTraining step0 = trainingService.getResult();
        assertEquals(5,step0.total());
        assertEquals(0,step0.accepted());
        assertEquals(0,step0.correct());
        assertEquals(0,step0.incorrect());
        assertEquals(0.0,step0.accuracy(),0.01);
        trainingService.checkAnswer(getGoodString(trainingService));
        ResultTraining step1 = trainingService.getResult();
        assertEquals(1,step1.accepted());
        assertEquals(1,step1.correct());
        assertEquals(0,step1.incorrect());
        assertEquals(100.0,step1.accuracy(),0.01);
        trainingService.checkAnswer("sddsfsfd");
        ResultTraining step2 = trainingService.getResult();
        assertEquals(2,step2.accepted());
        assertEquals(1,step2.correct());
        assertEquals(1,step2.incorrect());
        assertEquals(50.0,step2.accuracy(),0.01);
        trainingService.checkAnswer(getGoodString(trainingService));
        ResultTraining step3 = trainingService.getResult();
        assertEquals(3,step3.accepted());
        assertEquals(2,step3.correct());
        assertEquals(1,step3.incorrect());
        assertEquals(66.67,step3.accuracy(),0.01);
        trainingService.checkAnswer("afsdagf");
        ResultTraining step4 = trainingService.getResult();
        assertEquals(4,step4.accepted());
        assertEquals(2,step4.correct());
        assertEquals(2,step4.incorrect());
        assertEquals(50.0,step4.accuracy(),0.01);
        trainingService.checkAnswer(getGoodString(trainingService));
        ResultTraining step5 = trainingService.getResult();
        assertEquals(5,step5.accepted());
        assertEquals(3,step5.correct());
        assertEquals(2,step5.incorrect());
        assertEquals(60.0,step5.accuracy(),0.01);
        assertEquals(step5.incorrect(), step5.mistakes().size());
    }
    @Test
    void checkSaveResult(){
        TrainingService trainingService = new TrainingService(dictionaryService.getWordEntries());
        trainingService.checkAnswer("fdsgsdfds");
        ResultTraining firstSnapshot = trainingService.getResult();
        trainingService.checkAnswer(getGoodString(trainingService));
        trainingService.checkAnswer("dfgsdf");
        ResultTraining laterResult = trainingService.getResult();
        assertEquals(1, firstSnapshot.accepted());
        assertEquals(0, firstSnapshot.correct());
        assertEquals(1, firstSnapshot.incorrect());
        assertEquals(0.0, firstSnapshot.accuracy(), 0.01);
        assertEquals(1, firstSnapshot.mistakes().size());

        assertEquals(3, laterResult.accepted());
        assertEquals(1, laterResult.correct());
        assertEquals(2, laterResult.incorrect());
        assertEquals(2, laterResult.mistakes().size());
    }
    @Test
    void shouldNotChangeStateOnEmptyOrInvalidInput() {
        TrainingService trainingService = new TrainingService(dictionaryService.getWordEntries());

        trainingService.checkAnswer(getGoodString(trainingService));
        String currentWord = trainingService.getEnglishWord();

        assertThrows(IllegalArgumentException.class, () -> trainingService.checkAnswer(""));
        assertThrows(IllegalArgumentException.class, () -> trainingService.checkAnswer("   "));
        assertThrows(NullPointerException.class, () -> trainingService.checkAnswer(null));

        assertEquals(currentWord, trainingService.getEnglishWord());
        ResultTraining result = trainingService.getResult();
        assertEquals(1, result.accepted());
        assertEquals(1, result.correct());
        assertEquals(0, result.incorrect());
        assertEquals(100.0, result.accuracy(), 0.01);
    }
    private String getGoodString(TrainingService service){
        String goodString = service.getEnglishWord();
        return dictionaryService.searchTranslation(goodString).iterator().next();
    }
}
