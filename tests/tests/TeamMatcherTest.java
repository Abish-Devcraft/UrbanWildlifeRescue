
package tests;

import model.*;
import org.junit.jupiter.api.Test;
import service.TeamMatcher;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TeamMatcherTest {

    private TeamMatcher matcher() {
        return new TeamMatcher();
    }

    private RescueIncident createIncident(
            String category, String requirements) {
        return createIncident("INC001", category, requirements);
    }

    private RescueIncident createIncident(
            String id, String category, String requirements) {

        Animal animal = new Animal(
                "A001", category, "Injured", requirements
        );

        Reporter reporter = new Reporter(
                "R001", "John Smith", "0771234567",
                "john@example.com", "Public"
        );

        return new RescueIncident(
                id, animal, 1, "Negombo",
                false, "Low", reporter
        );
    }

    private RescueTeam createTeam(
            TeamStatus status,
            int workload,
            int capacity,
            List<String> categories,
            List<String> skills,
            List<Equipment> equipment) {

        RescueTeam team = new RescueTeam(
                "T001",
                "Bird Rescue Team",
                new ArrayList<>(),
                categories,
                skills,
                equipment,
                status,
                capacity
        );

        for (int i = 0; i < workload; i++) {
            team.addAssignedIncident(
                    createIncident("WORK" + i, "Bird", "")
            );
        }

        return team;
    }

    private Equipment createEquipment(
            String name, String category, boolean available) {

        return new Equipment(
                "E001", name, category, "Good", available
        );
    }

    @Test
    void testSuitableTeam() {
        RescueTeam team = createTeam(
                TeamStatus.AVAILABLE, 0, 2,
                List.of("Bird"), List.of("First Aid"),
                new ArrayList<>()
        );

        assertTrue(matcher().isSuitable(
                team, createIncident("Bird", "First Aid")
        ));
    }

    @Test
    void testNullTeamRejected() {
        assertFalse(matcher().isSuitable(
                null, createIncident("Bird", "")
        ));
    }

    @Test
    void testNullIncidentRejected() {
        RescueTeam team = createTeam(
                TeamStatus.AVAILABLE, 0, 2,
                List.of("Bird"), List.of(),
                new ArrayList<>()
        );

        assertFalse(matcher().isSuitable(team, null));
    }

    @Test
    void testUnavailableTeamRejected() {
        RescueTeam team = createTeam(
                TeamStatus.UNAVAILABLE, 0, 2,
                List.of("Bird"), List.of(),
                new ArrayList<>()
        );

        assertFalse(matcher().isSuitable(
                team, createIncident("Bird", "")
        ));
    }

    @Test
    void testTeamAtFullCapacityRejected() {
        RescueTeam team = createTeam(
                TeamStatus.AVAILABLE, 2, 2,
                List.of("Bird"), List.of(),
                new ArrayList<>()
        );

        assertFalse(matcher().isSuitable(
                team, createIncident("Bird", "")
        ));
    }

    @Test
    void testUnsupportedAnimalCategoryRejected() {
        RescueTeam team = createTeam(
                TeamStatus.AVAILABLE, 0, 2,
                List.of("Cat"), List.of(),
                new ArrayList<>()
        );

        assertFalse(matcher().isSuitable(
                team, createIncident("Bird", "")
        ));
    }

    @Test
    void testCategoryMatchingIgnoresCase() {
        RescueTeam team = createTeam(
                TeamStatus.AVAILABLE, 0, 2,
                List.of("BIRD"), List.of(),
                new ArrayList<>()
        );

        assertTrue(matcher().isSuitable(
                team, createIncident("bird", "")
        ));
    }

    @Test
    void testRequiredSkillAvailable() {
        RescueTeam team = createTeam(
                TeamStatus.AVAILABLE, 0, 2,
                List.of("Bird"), List.of("First Aid"),
                new ArrayList<>()
        );

        assertTrue(matcher().isSuitable(
                team, createIncident("Bird", "First Aid")
        ));
    }

    @Test
    void testMissingRequiredSkillRejected() {
        RescueTeam team = createTeam(
                TeamStatus.AVAILABLE, 0, 2,
                List.of("Bird"), List.of("Transport"),
                new ArrayList<>()
        );

        assertFalse(matcher().isSuitable(
                team, createIncident("Bird", "First Aid")
        ));
    }

    @Test
    void testAvailableEquipmentSatisfiesRequirement() {
        List<Equipment> equipment = List.of(
                createEquipment("First Aid Kit", "First Aid", true)
        );

        RescueTeam team = createTeam(
                TeamStatus.AVAILABLE, 0, 2,
                List.of("Bird"), List.of(), equipment
        );

        assertTrue(matcher().isSuitable(
                team, createIncident("Bird", "First Aid")
        ));
    }

    @Test
    void testUnavailableEquipmentDoesNotSatisfyRequirement() {
        List<Equipment> equipment = List.of(
                createEquipment("First Aid Kit", "First Aid", false)
        );

        RescueTeam team = createTeam(
                TeamStatus.AVAILABLE, 0, 2,
                List.of("Bird"), List.of(), equipment
        );

        assertFalse(matcher().isSuitable(
                team, createIncident("Bird", "First Aid")
        ));
    }

    @Test
    void testEquipmentNameCanSatisfyRequirement() {
        List<Equipment> equipment = List.of(
                createEquipment("First Aid", "Medical", true)
        );

        RescueTeam team = createTeam(
                TeamStatus.AVAILABLE, 0, 2,
                List.of("Bird"), List.of(), equipment
        );

        assertTrue(matcher().isSuitable(
                team, createIncident("Bird", "First Aid")
        ));
    }

    @Test
    void testEquipmentMatchingIgnoresCase() {
        List<Equipment> equipment = List.of(
                createEquipment("FIRST AID KIT", "MEDICAL", true)
        );

        RescueTeam team = createTeam(
                TeamStatus.AVAILABLE, 0, 2,
                List.of("Bird"), List.of(), equipment
        );

        assertTrue(matcher().isSuitable(
                team, createIncident("Bird", "medical")
        ));
    }

    @Test
    void testMultipleRequirementsMustBeSatisfied() {
        RescueTeam team = createTeam(
                TeamStatus.AVAILABLE, 0, 2,
                List.of("Bird"), List.of("First Aid"),
                List.of(createEquipment(
                        "Transport Box", "Transport", true
                ))
        );

        assertTrue(matcher().isSuitable(
                team, createIncident(
                        "Bird", "First Aid, Transport"
                )
        ));
    }

    @Test
    void testOneMissingRequirementRejectsTeam() {
        RescueTeam team = createTeam(
                TeamStatus.AVAILABLE, 0, 2,
                List.of("Bird"), List.of("First Aid"),
                new ArrayList<>()
        );

        assertFalse(matcher().isSuitable(
                team, createIncident(
                        "Bird", "First Aid, Transport"
                )
        ));
    }

    @Test
    void testEmptyRequirementsNeedNoSpecialSkill() {
        RescueTeam team = createTeam(
                TeamStatus.AVAILABLE, 0, 2,
                List.of("Bird"), List.of(),
                new ArrayList<>()
        );

        assertTrue(matcher().isSuitable(
                team, createIncident("Bird", "")
        ));
    }

    @Test
    void testFindSuitableTeamsReturnsOnlySuitableTeams() {
        TeamMatcher matcher = matcher();

        RescueTeam suitable = createTeam(
                TeamStatus.AVAILABLE, 0, 2,
                List.of("Bird"), List.of("First Aid"),
                new ArrayList<>()
        );

        RescueTeam unsuitable = new RescueTeam(
                "T002",
                "Cat Rescue Team",
                new ArrayList<>(),
                List.of("Cat"),
                List.of("First Aid"),
                new ArrayList<>(),
                TeamStatus.AVAILABLE,
                2
        );

        List<RescueTeam> result = matcher.findSuitableTeams(
                createIncident("Bird", "First Aid"),
                List.of(suitable, unsuitable)
        );

        assertEquals(1, result.size());
        assertTrue(result.contains(suitable));
        assertFalse(result.contains(unsuitable));
    }

    @Test
    void testFindSuitableTeamsWithNullIncidentReturnsEmptyList() {
        assertTrue(matcher().findSuitableTeams(
                null, List.of()
        ).isEmpty());
    }

    @Test
    void testFindSuitableTeamsWithNullTeamListReturnsEmptyList() {
        assertTrue(matcher().findSuitableTeams(
                createIncident("Bird", ""), null
        ).isEmpty());
    }
}
