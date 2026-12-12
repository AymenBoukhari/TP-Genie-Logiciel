package re.forestier.edu.model;

import java.util.Objects;

public final class Item {
    private final String name;
    private final String description;
    private final int weight;
    private final int value;

    public Item(String name, String description, int weight, int value) {
        if (weight < 0 || value < 0) {
            throw new IllegalArgumentException("Le poids et la valeur doivent être positifs ou nuls.");
        }
        this.name = Objects.requireNonNull(name);
        this.description = Objects.requireNonNull(description);
        this.weight = weight;
        this.value = value;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getWeight() { return weight; }
    public int getValue() { return value; }

    @Override
    public String toString() {
        return description.isEmpty() ? name : name + " : " + description;
    }
}

