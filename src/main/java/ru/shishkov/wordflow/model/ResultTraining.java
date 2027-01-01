package ru.shishkov.wordflow.model;

import java.util.List;

public record ResultTraining(int total,
                             int accepted,
                             int correct,
                             int incorrect,
                             double accuracy,
                             List<Mistakes> mistakes
              ){
    public ResultTraining {
        mistakes = List.copyOf(mistakes);
    }
}
