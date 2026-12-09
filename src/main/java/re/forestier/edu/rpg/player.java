package re.forestier.edu.rpg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class player {
    private static final int[] XP_THRESHOLDS = {10, 27, 57, 111};
    private static final int DEFAULT_MAX_CARRY_WEIGHT = 20;

    public String playerName;
    public String Avatar_name;
    private String AvatarClass;

    public Integer money;
    public int level;
    public int healthpoints;
    public int currenthealthpoints;
    protected int xp;

    public HashMap<String, Integer> abilities;
    private final List<Item> inventory = new ArrayList<>();
    private final int maxCarryWeight;

    public player(String playerName, String avatarName, String avatarClass,
                  int money, List<Item> initialInventory) {
        this(playerName, avatarName, avatarClass, money, initialInventory, DEFAULT_MAX_CARRY_WEIGHT);
    }

    public player(String playerName, String avatarName, String avatarClass,
                  int money, List<Item> initialInventory, int maxCarryWeight) {
        if (maxCarryWeight < 0) {
            throw new IllegalArgumentException("Le poids maximal doit être positif ou nul.");
        }
        this.maxCarryWeight = maxCarryWeight;

        HashMap<String, Integer> initialAbilities = UpdatePlayer.abilitiesAtLevel(avatarClass, 1);
        if (initialAbilities == null) {
            return;
        }

        this.playerName = playerName;
        this.Avatar_name = avatarName;
        this.AvatarClass = avatarClass;
        this.money = money;
        this.abilities = initialAbilities;
        addInitialItems(initialInventory);
    }

    private void addInitialItems(List<Item> initialInventory) {
        for (Item item : initialInventory) {
            if (!addItem(item)) {
                throw new IllegalArgumentException("L’inventaire initial dépasse le poids maximal.");
            }
        }
    }

    public boolean addItem(Item item) {
        if (inventoryWeight() + item.getWeight() > maxCarryWeight) {
            return false;
        }
        inventory.add(item);
        return true;
    }

    private long inventoryWeight() {
        return inventory.stream().mapToLong(Item::getWeight).sum();
    }

    public boolean sell(Item item) {
        int index = inventory.indexOf(item);
        if (index < 0) {
            return false;
        }
        int newBalance = Math.addExact(money, item.getValue());
        inventory.remove(index);
        money = newBalance;
        return true;
    }

    public boolean hasItem(String name) {
        return inventory.stream().anyMatch(item -> item.getName().equals(name));
    }

    public List<Item> getInventory() {
        return List.copyOf(inventory);
    }

    public String getAvatarClass() {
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
        return xp;
    }
}