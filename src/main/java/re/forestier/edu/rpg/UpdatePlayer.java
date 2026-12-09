package re.forestier.edu.rpg;

import java.util.HashMap;
import java.util.Objects;
import java.util.Random;

public class UpdatePlayer {

    private static final String HOLY_ELIXIR = "Holy Elixir";
    private static final String MAGIC_BOW = "Magic Bow";

    private static final Item[] LEVEL_CHANGE_REWARDS = {
            new Item("Lookout Ring", "Prevents surprise attacks", 1, 25),
            new Item("Scroll of Stupidity", "INT-2 when applied to an enemy", 1, 10),
            new Item("Draupnir", "Increases XP gained by 100%", 1, 50),
            new Item("Magic Charm", "Magic +10 for 5 rounds", 1, 20),
            new Item("Rune Staff of Curse", "May burn your ennemies... Or yourself. Who knows?", 4, 35),
            new Item("Combat Edge", "Well, that's an edge", 3, 25),
            new Item(HOLY_ELIXIR, "Recover your HP", 1, 15)
    };


    private static HashMap<String, Integer> singleAbility(String name, int value) {
        HashMap<String, Integer> abilities = new HashMap<>();
        abilities.put(name, value);
        return abilities;
    }
    static HashMap<String, Integer> abilitiesAtLevel(String avatarClass, int level) {
        Objects.requireNonNull(avatarClass);
        HashMap<Integer, HashMap<String, Integer>> levels =
                abilitiesPerTypeAndLevel().get(avatarClass);
        return levels == null ? null : levels.get(level);
    }

    public static HashMap<String, HashMap<Integer, HashMap<String, Integer>>> abilitiesPerTypeAndLevel() {
        HashMap<String, HashMap<Integer, HashMap<String, Integer>>> abilitiesByClass =
                new HashMap<>();
        abilitiesByClass.put("ADVENTURER", adventurerAbilities());
        abilitiesByClass.put("ARCHER", archerAbilities());
        abilitiesByClass.put("DWARF", dwarfAbilities());
        abilitiesByClass.put("GOBLIN", goblinAbilities());
        return abilitiesByClass;
    }

    private static HashMap<Integer, HashMap<String, Integer>> adventurerAbilities() {
        HashMap<Integer, HashMap<String, Integer>> levels = new HashMap<>();

        HashMap<String, Integer> levelOne = new HashMap<>();
        levelOne.put("INT", 1);
        levelOne.put("DEF", 1);
        levelOne.put("ATK", 3);
        levelOne.put("CHA", 2);
        levels.put(1, levelOne);

        HashMap<String, Integer> levelTwo = new HashMap<>();
        levelTwo.put("INT", 2);
        levelTwo.put("CHA", 3);
        levels.put(2, levelTwo);

        HashMap<String, Integer> levelThree = new HashMap<>();
        levelThree.put("ATK", 5);
        levelThree.put("ALC", 1);
        levels.put(3, levelThree);
        levels.put(4, singleAbility("DEF", 3));

        HashMap<String, Integer> levelFive = new HashMap<>();
        levelFive.put("VIS", 1);
        levelFive.put("DEF", 4);
        levels.put(5, levelFive);
        return levels;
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
    private static HashMap<Integer, HashMap<String, Integer>> goblinAbilities() {
        HashMap<Integer, HashMap<String, Integer>> levels = new HashMap<>();

        HashMap<String, Integer> levelOne = new HashMap<>();
        levelOne.put("INT", 2);
        levelOne.put("ATK", 2);
        levelOne.put("ALC", 1);
        levels.put(1, levelOne);

        HashMap<String, Integer> levelTwo = new HashMap<>();
        levelTwo.put("ATK", 3);
        levelTwo.put("ALC", 4);
        levels.put(2, levelTwo);

        levels.put(3, singleAbility("VIS", 1));
        levels.put(4, singleAbility("DEF", 1));

        HashMap<String, Integer> levelFive = new HashMap<>();
        levelFive.put("DEF", 2);
        levelFive.put("ATK", 4);
        levels.put(5, levelFive);
        return levels;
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
        int rewardIndex = random.nextInt(LEVEL_CHANGE_REWARDS.length);
        joueur.addItem(LEVEL_CHANGE_REWARDS[rewardIndex]);
    }

    private static void applyAbilityChanges(player joueur, int newLevel) {
        HashMap<String, HashMap<Integer, HashMap<String, Integer>>> byClass =
                abilitiesPerTypeAndLevel();
        HashMap<Integer, HashMap<String, Integer>> byLevel =
                byClass.get(joueur.getAvatarClass());
        HashMap<String, Integer> changes = byLevel.get(newLevel);
        changes.forEach((ability, value) -> joueur.abilities.put(ability, value));
    }


    public static void majFinDeTour(player joueur) {
        if (joueur.currenthealthpoints == 0) {
            System.out.println("Le joueur est KO !");
            return;
        }

        if (joueur.currenthealthpoints < joueur.healthpoints / 2) {
            regenerateLowHealth(joueur);
        }

        if (joueur.currenthealthpoints >= joueur.healthpoints) {
            joueur.currenthealthpoints = joueur.healthpoints;
        }
    }

    private static void regenerateLowHealth(player joueur) {
        switch (joueur.getAvatarClass()) {
            case "DWARF":
                regenerateDwarf(joueur);
                break;
            case "ARCHER":
                regenerateArcher(joueur);
                break;
            case "ADVENTURER":
                regenerateAdventurer(joueur);
                break;
            default:
                break;
        }
    }

    private static void regenerateDwarf(player joueur) {
        joueur.currenthealthpoints += joueur.hasItem(HOLY_ELIXIR) ? 2 : 1;
    }

    private static void regenerateArcher(player joueur) {
        joueur.currenthealthpoints++;
        if (joueur.hasItem(MAGIC_BOW)) {
            joueur.currenthealthpoints += joueur.currenthealthpoints / 8 - 1;
        }
    }

    private static void regenerateAdventurer(player joueur) {
        joueur.currenthealthpoints += 2;
        if (joueur.retrieveLevel() < 3) {
            joueur.currenthealthpoints--;
        }
    }

}