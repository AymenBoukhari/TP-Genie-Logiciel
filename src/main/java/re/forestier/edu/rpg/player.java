package re.forestier.edu.rpg;

import java.util.ArrayList;
import java.util.HashMap;

public class player {
    public String playerName;
    public String Avatar_name;
    private String AvatarClass;

    public Integer money;
    private static final int[] XP_THRESHOLDS = {10, 27, 57, 111};


    public int level;
    public int healthpoints;
    public int currenthealthpoints;
    protected int xp;


    public HashMap<String, Integer> abilities;
    public ArrayList<String> inventory;
    public player(String playerName, String avatar_name, String avatarClass,
                  int money, ArrayList<String> inventory) {
        HashMap<String, Integer> initialAbilities = UpdatePlayer.abilitiesAtLevel(avatarClass, 1);
        if (initialAbilities == null) {
            return;
        }

        this.playerName = playerName;
        this.Avatar_name = avatar_name;
        this.AvatarClass = avatarClass;
        this.money = money;
        this.inventory = inventory;
        this.abilities = initialAbilities;
    }


    public String getAvatarClass () {
        return AvatarClass;
    }

    public void removeMoney(int amount) throws IllegalArgumentException {
        if (money - amount < 0) {
            throw new IllegalArgumentException("Player can't have a negative money!");
        }
        money -= amount;
    }
    public void addMoney(int amount) {
        money += amount;
    }
    public int retrieveLevel() {
        int currentLevel = 1;
        for (int threshold : XP_THRESHOLDS) {
            if (xp < threshold) {
                break;
            }
            currentLevel++;
        }
        return currentLevel;
    }

    public int getXp() {
        return this.xp;
    }

    /*
    Ингредиенты:
        Для теста:

            250 г муки
            125 г сливочного масла (холодное)
            70 г сахара
            1 яйцо
            1 щепотка соли
     */

}