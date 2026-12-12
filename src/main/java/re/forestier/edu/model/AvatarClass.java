package re.forestier.edu.model;

import java.util.List;
import java.util.Map;

public enum AvatarClass {
    ADVENTURER(
            Map.of("INT", 1, "DEF", 1, "ATK", 3, "CHA", 2),
            Map.of("INT", 2, "CHA", 3),
            Map.of("ATK", 5, "ALC", 1),
            Map.of("DEF", 3),
            Map.of("VIS", 1, "DEF", 4)),
    ARCHER(
            Map.of("INT", 1, "ATK", 3, "CHA", 1, "VIS", 3),
            Map.of("DEF", 1, "CHA", 2),
            Map.of("ATK", 3),
            Map.of("DEF", 2),
            Map.of("ATK", 4)),
    DWARF(
            Map.of("ALC", 4, "INT", 1, "ATK", 3),
            Map.of("DEF", 1, "ALC", 5),
            Map.of("ATK", 4),
            Map.of("DEF", 2),
            Map.of("CHA", 1)),
    GOBLIN(
            Map.of("INT", 2, "ATK", 2, "ALC", 1),
            Map.of("ATK", 3, "ALC", 4),
            Map.of("VIS", 1),
            Map.of("DEF", 1),
            Map.of("DEF", 2, "ATK", 4));

    private final List<Map<String, Integer>> abilitiesByLevel;

    @SafeVarargs
    AvatarClass(Map<String, Integer>... abilitiesByLevel) {
        this.abilitiesByLevel = List.of(abilitiesByLevel);
    }

    public Map<String, Integer> abilitiesAtLevel(int level) {
        if (level < 1 || level > abilitiesByLevel.size()) {
            throw new IllegalArgumentException("Niveau inconnu : " + level);
        }
        return abilitiesByLevel.get(level - 1);
    }
}