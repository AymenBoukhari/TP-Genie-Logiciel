package re.forestier.edu.rpg;

import java.util.HashMap;
import java.util.Random;

public class UpdatePlayer {

    private final static String[] LEVEL_UP_REWARDS = {"Lookout Ring : Prevents surprise attacks","Scroll of Stupidity : INT-2 when applied to an enemy", "Draupnir : Increases XP gained by 100%", "Magic Charm : Magic +10 for 5 rounds", "Rune Staff of Curse : May burn your ennemies... Or yourself. Who knows?", "Combat Edge : Well, that's an edge", "Holy Elixir : Recover your HP"
    };

    public static HashMap<String, HashMap<Integer, HashMap<String, Integer>>> abilitiesPerTypeAndLevel() {
        HashMap<String, HashMap<Integer, HashMap<String, Integer>>> abilitiesByClass =
                new HashMap<>();
        abilitiesByClass.put("ADVENTURER", adventurerAbilities());
        abilitiesByClass.put("ARCHER", archerAbilities());
        abilitiesByClass.put("DWARF", dwarfAbilities());
        return abilitiesByClass;
    }

    private static HashMap<Integer, HashMap<String, Integer>> adventurerAbilities() {
        HashMap<Integer, HashMap<String, Integer>> byLevel = new HashMap<>();
        HashMap<String, Integer> startingAbilities = new HashMap<>();
        startingAbilities.put("INT", 1);
        startingAbilities.put("DEF", 1);
        startingAbilities.put("ATK", 3);
        startingAbilities.put("CHA", 2);
        byLevel.put(1, startingAbilities);

        // Compatibilité : dans le code initial, ces valeurs s'appliquent dès le niveau 1.
        startingAbilities.put("INT", 2);
        startingAbilities.put("CHA", 3);
        byLevel.put(2, new HashMap<>());

        HashMap<String, Integer> levelThree = new HashMap<>();
        levelThree.put("ATK", 5);
        levelThree.put("ALC", 1);
        byLevel.put(3, levelThree);

        HashMap<String, Integer> levelFour = new HashMap<>();
        levelFour.put("DEF", 3);
        byLevel.put(4, levelFour);

        HashMap<String, Integer> levelFive = new HashMap<>();
        levelFive.put("VIS", 1);
        levelFive.put("DEF", 4);
        byLevel.put(5, levelFive);
        return byLevel;
    }

    private static HashMap<Integer, HashMap<String, Integer>> archerAbilities() {
        HashMap<Integer, HashMap<String, Integer>> byLevel = new HashMap<>();
        HashMap<String, Integer> startingAbilities = new HashMap<>();
        startingAbilities.put("INT", 1);
        startingAbilities.put("ATK", 3);
        startingAbilities.put("CHA", 1);
        startingAbilities.put("VIS", 3);
        byLevel.put(1, startingAbilities);

        HashMap<String, Integer> levelTwo = new HashMap<>();
        levelTwo.put("DEF", 1);
        levelTwo.put("CHA", 2);
        byLevel.put(2, levelTwo);

        HashMap<String, Integer> levelThree = new HashMap<>();
        levelThree.put("ATK", 3);
        byLevel.put(3, levelThree);

        HashMap<String, Integer> levelFour = new HashMap<>();
        levelFour.put("DEF", 2);
        byLevel.put(4, levelFour);

        HashMap<String, Integer> levelFive = new HashMap<>();
        levelFive.put("ATK", 4);
        byLevel.put(5, levelFive);
        return byLevel;
    }

    private static HashMap<Integer, HashMap<String, Integer>> dwarfAbilities() {
        HashMap<Integer, HashMap<String, Integer>> byLevel = new HashMap<>();
        HashMap<String, Integer> startingAbilities = new HashMap<>();
        startingAbilities.put("ALC", 4);
        startingAbilities.put("INT", 1);
        startingAbilities.put("ATK", 3);
        byLevel.put(1, startingAbilities);

        HashMap<String, Integer> levelTwo = new HashMap<>();
        levelTwo.put("DEF", 1);
        levelTwo.put("ALC", 5);
        byLevel.put(2, levelTwo);

        HashMap<String, Integer> levelThree = new HashMap<>();
        levelThree.put("ATK", 4);
        byLevel.put(3, levelThree);

        HashMap<String, Integer> levelFour = new HashMap<>();
        levelFour.put("DEF", 2);
        byLevel.put(4, levelFour);

        HashMap<String, Integer> levelFive = new HashMap<>();
        levelFive.put("CHA", 1);
        byLevel.put(5, levelFive);
        return byLevel;
    }


    public static boolean addXp(player joueur, int xp) {
        int previousLevel = joueur.retrieveLevel();
        joueur.xp += xp;
        int newLevel = joueur.retrieveLevel();

        if (newLevel == previousLevel) {
            return false;
        }

        giveLevelChangeReward(joueur);
        applyAbilityChanges(joueur, newLevel);
        return true;
    }

    private static void giveLevelChangeReward(player joueur) {
        Random random = new Random();
        int rewardIndex = random.nextInt(LEVEL_UP_REWARDS.length);
        joueur.inventory.add(LEVEL_UP_REWARDS[rewardIndex]);
    }

    private static void applyAbilityChanges(player joueur, int newLevel) {
        HashMap<String, HashMap<Integer, HashMap<String, Integer>>> byClass =
                abilitiesPerTypeAndLevel();
        HashMap<Integer, HashMap<String, Integer>> byLevel =
                byClass.get(joueur.getAvatarClass());
        HashMap<String, Integer> changes = byLevel.get(newLevel);
        changes.forEach((ability, value) -> joueur.abilities.put(ability, value));
    }


    // majFinDeTour met à jour les points de vie
    public static void majFinDeTour(player player) {
        if(player.currenthealthpoints == 0) {
            System.out.println("Le joueur est KO !");
            return;
        }

        if(player.currenthealthpoints < player.healthpoints/2) {
            if(!player.getAvatarClass().equals("ADVENTURER")) {
                if(player.getAvatarClass().equals("DWARF")) {
                    if(player.inventory.contains("Holy Elixir")) {
                        player.currenthealthpoints+=1;
                    }
                    player.currenthealthpoints+=1;
                } else if(player.getAvatarClass().equals("ADVENTURER")) {
                    player.currenthealthpoints+=2;
                }


                if(player.getAvatarClass().equals("ARCHER")) {
                    player.currenthealthpoints+=1;
                    if(player.inventory.contains("Magic Bow")) {
                        player.currenthealthpoints+=player.currenthealthpoints/8-1;
                    }
                }
            } else {
                player.currenthealthpoints+=2;
                if(player.retrieveLevel() < 3) {
                    player.currenthealthpoints-=1;
                }
            }
        } else if(player.currenthealthpoints >= player.healthpoints/2){
            if(player.currenthealthpoints >= player.healthpoints) {
                player.currenthealthpoints = player.healthpoints;
                return;
            }
        }


        if(player.currenthealthpoints >= player.healthpoints) {
            player.currenthealthpoints = player.healthpoints;
        }
    }
}