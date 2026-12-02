
package service;

import model.Animal;
import model.Equipment;
import model.RescueIncident;
import model.RescueTeam;

import java.util.ArrayList;
import java.util.List;

public class TeamMatcher {


    public List<RescueTeam> findSuitableTeams(
            RescueIncident incident,
            List<RescueTeam> allTeams) {

        List<RescueTeam> suitableTeams = new ArrayList<>();

        for (RescueTeam team : allTeams) {

            if (isSuitable(team, incident)) {
                suitableTeams.add(team);
            }
        }

        return suitableTeams;
    }


    public boolean isSuitable(
            RescueTeam team,
            RescueIncident incident) {


        if (team.getStatus().equalsIgnoreCase("Unavailable")) {
            return false;
        }

        if (team.getCurrentWorkload()
                >= team.getMaxSimultaneousIncidents()) {
            return false;
        }


        Animal animal = incident.getAnimal();

        if (!containsIgnoreCase(
                team.getSupportedCategories(),
                animal.getAnimalCategory())) {
            return false;
        }

        String requirements = animal.getSpecialRequirements();

        if (requirements != null && !requirements.isBlank()) {

            String[] requiredItems = requirements.split(",");

            for (String item : requiredItems) {

                String requirement = item.trim();

                boolean skillAvailable = containsIgnoreCase(
                        team.getSkills(), requirement);

                boolean equipmentAvailable =
                        hasAvailableEquipment(team, requirement);

                if (!skillAvailable && !equipmentAvailable) {
                    return false;
                }
            }
        }

        return true;
    }


    private boolean containsIgnoreCase(
            List<String> values, String requiredValue) {

        for (String value : values) {

            if (value.equalsIgnoreCase(requiredValue.trim())) {
                return true;
            }
        }

        return false;
    }


    private boolean hasAvailableEquipment(
            RescueTeam team, String requirement) {

        for (Equipment equipment : team.getEquipment()) {

            if (equipment.isAvailable()
                    && (equipment.getEquipmentName()
                    .equalsIgnoreCase(requirement)
                    || equipment.getEquipmentCategory()
                    .equalsIgnoreCase(requirement))) {

                return true;
            }
        }

        return false;
    }
}
