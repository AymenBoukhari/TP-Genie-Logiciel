package re.forestier.edu.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Player {
    private static final int[] XP_THRESHOLDS = {10, 27, 57, 111};
    private static final int DEFAULT_MAX_CARRY_WEIGHT = 20;

    public String playerName;
    public String avatarName;
    private final AvatarClass avatarClass;

    public int money;
    public int healthPoints;
    public int currentHealthPoints;
    private int xp;

    public Map<String, Integer> abilities = new HashMap<>();
    private final List<Item> inventory = new ArrayList<>();
    private final int maxCarryWeight;

    public Player(String playerName, String avatarName, AvatarClass avatarClass,
                  int money, List<Item> initialInventory) {
        this(playerName, avatarName, avatarClass, money, initialInventory, DEFAULT_MAX_CARRY_WEIGHT);
    }

    public Player(String playerName, String avatarName, AvatarClass avatarClass,
                  int money, List<Item> initialInventory, int maxCarryWeight) {
        if (maxCarryWeight < 0) {
            throw new IllegalArgumentException("Le poids maximal doit être positif ou nul.");
        }
        this.maxCarryWeight = maxCarryWeight;
        this.playerName = playerName;
        this.avatarName = avatarName;
        this.avatarClass = Objects.requireNonNull(avatarClass);
        this.money = money;
        applyAbilitiesOfLevel(1);
        addInitialItems(initialInventory);
    }

    private void addInitialItems(List<Item> initialInventory) {
        for (Item item : initialInventory) {
            if (!addItem(item)) {
                throw new IllegalArgumentException("L’inventaire initial dépasse le poids maximal.");
            }
        }
    }

    public void applyAbilitiesOfLevel(int level) {
        avatarClass.abilitiesAtLevel(level).forEach(abilities::put);
    }

    public void gainXp(int amount) {
        xp += amount;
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

    public AvatarClass getAvatarClass() {
        return avatarClass;
    }

    public void removeMoney(int amount) {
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