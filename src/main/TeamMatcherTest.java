
package main;

import model.*;
import service.TeamMatcher;
import model.TeamStatus;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class TeamMatcherTest {

    public static void main(String[] args) {

        RescueOfficer officer = new RescueOfficer(
                "OFF001",
                "David",
                "0771111111",
                "david@example.com",
                "Rescue Officer"
        );

        Equipment equipment = new Equipment(
                "EQ001",
                "Bird Rescue Net",
                "Rescue Equipment",
                "Good",
                true
        );

        RescueTeam team = new RescueTeam(
                "TEAM001",
                "Bird Rescue Team",
                Arrays.asList(officer),
                Arrays.asList("Bird"),
                Arrays.asList("Animal Handling"),
                Arrays.asList(equipment),
                TeamStatus.AVAILABLE,
                3
        );

        Animal animal = new Animal(
                "A002",
                "Bird",
                "Injured",
                "Animal Handling"
        );

        Reporter reporter = new Reporter(
                "R002",
                "Sarah",
                "0772222222",
                "sarah@example.com",
                "Public"
        );

        RescueIncident incident = new RescueIncident(
                "INC002",
                animal,
                1,
                "Negombo",
                false,
                "Low",
                reporter
        );

        TeamMatcher matcher = new TeamMatcher();

        List<RescueTeam> suitableTeams =
                matcher.findSuitableTeams(
                        incident,
                        Collections.singletonList(team)
                );

        System.out.println("Suitable teams found: " + suitableTeams.size());

        for (RescueTeam suitableTeam : suitableTeams) {
            System.out.println("Team: " + suitableTeam.getTeamName());
        }
    }
}
