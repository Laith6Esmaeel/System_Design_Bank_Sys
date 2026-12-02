package model.strategy;

import java.io.Serializable;

public interface InterestStrategy extends Serializable {
    double calculateInterest(double balance);
}