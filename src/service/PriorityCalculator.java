
package service;

import model.PriorityLevel;
import model.RescueIncident;

public class PriorityCalculator {


    public int calculateScore(RescueIncident incident) {

        int score = 0;

        String condition = incident.getAnimal()
                .getCondition().toLowerCase();

        if (condition.equals("critical")) {
            score += 40;
        } else if (condition.equals("severely injured")) {
            score += 35;
        } else if (condition.equals("injured")) {
            score += 25;
        } else if (condition.equals("trapped")) {
            score += 20;
        } else if (condition.equals("displaced")) {
            score += 15;
        } else if (condition.equals("abandoned")) {
            score += 10;
        }


        if (incident.isImmediateDanger()) {
            score += 25;
        }


        if (incident.getNumberOfAnimals() >= 5) {
            score += 20;
        } else if (incident.getNumberOfAnimals() >= 3) {
            score += 15;
        } else if (incident.getNumberOfAnimals() >= 2) {
            score += 10;
        } else {
            score += 5;
        }


        String risk = incident.getEnvironmentalRisk()
                .toLowerCase();

        if (risk.equals("high")) {
            score += 15;
        } else if (risk.equals("medium")) {
            score += 10;
        } else if (risk.equals("low")) {
            score += 5;
        }

        return score;
    }

    public PriorityLevel calculatePriority(
            RescueIncident incident) {

        int score = calculateScore(incident);

        if (score >= 75) {
            return PriorityLevel.CRITICAL;
        } else if (score >= 55) {
            return PriorityLevel.HIGH;
        } else if (score >= 35) {
            return PriorityLevel.MEDIUM;
        } else {
            return PriorityLevel.LOW;
        }
    }

    public void updateIncidentPriority(
            RescueIncident incident) {

        PriorityLevel priority = calculatePriority(incident);

        incident.setPriority(priority);
    }
}
