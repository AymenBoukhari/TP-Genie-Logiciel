package re.forestier.edu.service;

import re.forestier.edu.model.Item;
import re.forestier.edu.model.Player;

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

    public static boolean addXp(Player joueur, int xp) {
        int previousLevel = joueur.retrieveLevel();
        joueur.gainXp(xp);
        int newLevel = joueur.retrieveLevel();

        if (newLevel == previousLevel) {
            return false;
        }

        giveLevelChangeReward(joueur);
        joueur.applyAbilitiesOfLevel(newLevel);
        return true;
    }

    private static void giveLevelChangeReward(Player joueur) {
        Random random = new Random();
        int rewardIndex = random.nextInt(LEVEL_CHANGE_REWARDS.length);
        joueur.addItem(LEVEL_CHANGE_REWARDS[rewardIndex]);
    }

    public static void majFinDeTour(Player joueur) {
        if (joueur.currentHealthPoints == 0) {
            System.out.println("Le joueur est KO !");
            return;
        }

        if (joueur.currentHealthPoints < joueur.healthPoints / 2) {
            regenerateLowHealth(joueur);
        }

        if (joueur.currentHealthPoints >= joueur.healthPoints) {
            joueur.currentHealthPoints = joueur.healthPoints;
        }
    }

    private static void regenerateLowHealth(Player joueur) {
        switch (joueur.getAvatarClass()) {
            case DWARF -> regenerateDwarf(joueur);
            case ARCHER -> regenerateArcher(joueur);
            case ADVENTURER -> regenerateAdventurer(joueur);
            case GOBLIN -> { }
        }
    }

    private static void regenerateDwarf(Player joueur) {
        joueur.currentHealthPoints += joueur.hasItem(HOLY_ELIXIR) ? 2 : 1;
    }

    private static void regenerateArcher(Player joueur) {
        joueur.currentHealthPoints++;
        if (joueur.hasItem(MAGIC_BOW)) {
            joueur.currentHealthPoints += joueur.currentHealthPoints / 8 - 1;
        }
    }

    private static void regenerateAdventurer(Player joueur) {
        joueur.currentHealthPoints += 2;
        if (joueur.retrieveLevel() < 3) {
            joueur.currentHealthPoints--;
        }
    }
}