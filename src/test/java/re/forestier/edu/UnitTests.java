package re.forestier.edu;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import re.forestier.edu.display.Affichage;
import re.forestier.edu.model.AvatarClass;
import re.forestier.edu.model.Item;
import re.forestier.edu.service.UpdatePlayer;
import re.forestier.edu.model.Player;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;

public class UnitTests {

    private static Player nouveau(AvatarClass classe) {
        return new Player("Florian", "Ruzberg", classe, 200, new ArrayList<>());
    }

    private static Player avecVie(Player p, int actuel) {
        p.healthPoints = 100;
        p.currentHealthPoints = actuel;
        return p;
    }

    @Test
    @DisplayName("The Player is initialized correctly")
    void initialiseLesChamps() {
        Player p = nouveau(AvatarClass.DWARF);
        assertEquals("Florian", p.playerName);
        assertEquals("Ruzberg", p.avatarName);
        assertEquals(AvatarClass.DWARF, p.getAvatarClass());
        assertEquals(200, p.money);
        assertEquals(0, p.getXp());
        assertTrue(p.getInventory().isEmpty());
    }

    @Test
    @DisplayName("Sample test")
    void testplayerName() {
        Player p = new Player("Florian", "Grognak le barbare", AvatarClass.ADVENTURER, 100, new ArrayList<>());
        assertThat(p.playerName, is("Florian"));
    }

    @Test
    @DisplayName("Impossible to have negative money")
    void testNegativeMoney() {
        Player p = new Player("Florian", "Grognak le barbare", AvatarClass.ADVENTURER, 100, new ArrayList<>());
        assertThrows(IllegalArgumentException.class, () -> p.removeMoney(200));
    }

    @Test
    @DisplayName("The Player can add money")
    void testAddMoney() {
        Player p = nouveau(AvatarClass.DWARF);
        p.addMoney(50);
        assertEquals(250, p.money);
    }

    @Test
    @DisplayName("The Player can remove money")
    void testRemoveMoneySuccessfully() {
        Player p = nouveau(AvatarClass.DWARF);
        p.removeMoney(50);
        assertEquals(150, p.money);
    }

    @Test
    @DisplayName("An unknown class does not exist")
    void testWrongClass() {
        assertThrows(IllegalArgumentException.class, () -> AvatarClass.valueOf("KNIGHT"));
    }

    @Test
    @DisplayName("The level changes with XP")
    void testLevelThresholds() {
        Player p = nouveau(AvatarClass.DWARF);
        assertEquals(1, p.retrieveLevel());

        UpdatePlayer.addXp(p, 9);
        assertEquals(1, p.retrieveLevel());

        UpdatePlayer.addXp(p, 1);
        assertEquals(2, p.retrieveLevel());

        UpdatePlayer.addXp(p, 17);
        assertEquals(3, p.retrieveLevel());

        UpdatePlayer.addXp(p, 30);
        assertEquals(4, p.retrieveLevel());

        UpdatePlayer.addXp(p, 54);
        assertEquals(5, p.retrieveLevel());
    }

    @Test
    @DisplayName("addXp returns true only when the level changes")
    void testAddXpReturnValue() {
        Player p = nouveau(AvatarClass.DWARF);
        assertFalse(UpdatePlayer.addXp(p, 9));
        assertTrue(UpdatePlayer.addXp(p, 1));
        assertFalse(UpdatePlayer.addXp(p, 5));
    }

    @Test
    @DisplayName("A level up gives one object")
    void testLevelUpGivesObject() {
        Player p = nouveau(AvatarClass.DWARF);

        UpdatePlayer.addXp(p, 9);
        assertTrue(p.getInventory().isEmpty());

        UpdatePlayer.addXp(p, 1);
        assertEquals(1, p.getInventory().size());

        UpdatePlayer.addXp(p, 5);
        assertEquals(1, p.getInventory().size());

        UpdatePlayer.addXp(p, 12);
        assertEquals(2, p.getInventory().size());
    }

    @Test
    @DisplayName("Dwarf abilities change at each level")
    void testDwarfAbilitiesPerLevel() {
        Player p = nouveau(AvatarClass.DWARF);
        assertEquals(4, p.abilities.get("ALC"));
        assertEquals(1, p.abilities.get("INT"));
        assertEquals(3, p.abilities.get("ATK"));

        UpdatePlayer.addXp(p, 10);
        assertEquals(5, p.abilities.get("ALC"));
        assertEquals(1, p.abilities.get("DEF"));

        UpdatePlayer.addXp(p, 17);
        assertEquals(4, p.abilities.get("ATK"));

        UpdatePlayer.addXp(p, 30);
        assertEquals(2, p.abilities.get("DEF"));

        UpdatePlayer.addXp(p, 54);
        assertEquals(1, p.abilities.get("CHA"));
    }

    @Test
    @DisplayName("Archer abilities change at each level")
    void testArcherAbilitiesPerLevel() {
        Player p = nouveau(AvatarClass.ARCHER);

        UpdatePlayer.addXp(p, 10);
        assertEquals(1, p.abilities.get("DEF"));
        assertEquals(2, p.abilities.get("CHA"));

        UpdatePlayer.addXp(p, 17);
        assertEquals(3, p.abilities.get("ATK"));

        UpdatePlayer.addXp(p, 30);
        assertEquals(2, p.abilities.get("DEF"));

        UpdatePlayer.addXp(p, 54);
        assertEquals(4, p.abilities.get("ATK"));
    }

    @Test
    @DisplayName("Adventurer abilities")
    void testAdventurerAbilitiesPerLevel() {
        Player p = nouveau(AvatarClass.ADVENTURER);
        assertEquals(1, p.abilities.get("INT"));
        assertEquals(2, p.abilities.get("CHA"));

        UpdatePlayer.addXp(p, 10);
        assertEquals(2, p.retrieveLevel());
        assertEquals(2, p.abilities.get("INT"));
        assertEquals(3, p.abilities.get("CHA"));

        UpdatePlayer.addXp(p, 17);
        assertEquals(5, p.abilities.get("ATK"));
        assertEquals(1, p.abilities.get("ALC"));

        UpdatePlayer.addXp(p, 30);
        assertEquals(3, p.abilities.get("DEF"));

        UpdatePlayer.addXp(p, 54);
        assertEquals(1, p.abilities.get("VIS"));
        assertEquals(4, p.abilities.get("DEF"));
    }

    @Test
    void testGoblinAbilitiesPerLevel() {
        Player p = nouveau(AvatarClass.GOBLIN);
        assertEquals(AvatarClass.GOBLIN, p.getAvatarClass());
        assertEquals(2, p.abilities.get("INT"));
        assertEquals(2, p.abilities.get("ATK"));
        assertEquals(1, p.abilities.get("ALC"));

        UpdatePlayer.addXp(p, 10);
        assertEquals(3, p.abilities.get("ATK"));
        assertEquals(4, p.abilities.get("ALC"));

        UpdatePlayer.addXp(p, 17);
        assertEquals(1, p.abilities.get("VIS"));

        UpdatePlayer.addXp(p, 30);
        assertEquals(1, p.abilities.get("DEF"));

        UpdatePlayer.addXp(p, 54);
        assertEquals(2, p.abilities.get("DEF"));
        assertEquals(4, p.abilities.get("ATK"));
        assertEquals(4, p.abilities.get("ALC"));
    }

    @Test
    @DisplayName("KO Player test")
    void testMajFinDeTourKo() {
        Player p = avecVie(nouveau(AvatarClass.DWARF), 0);
        UpdatePlayer.majFinDeTour(p);
        assertEquals(0, p.currentHealthPoints);
    }

    @Test
    @DisplayName("Low health dwarf regenerates 1 HP")
    void testMajFinDeTourDwarf() {
        Player p = avecVie(nouveau(AvatarClass.DWARF), 5);
        UpdatePlayer.majFinDeTour(p);
        assertEquals(6, p.currentHealthPoints);
    }

    @Test
    @DisplayName("Low health dwarf with Holy Elixir regenerates 2 HP")
    void testMajFinDeTourDwarfElixir() {
        Player p = avecVie(nouveau(AvatarClass.DWARF), 5);
        assertTrue(p.addItem(new Item("Holy Elixir", "", 1, 0)));
        UpdatePlayer.majFinDeTour(p);
        assertEquals(7, p.currentHealthPoints);
    }

    @Test
    @DisplayName("Low health archer regenerates 1 HP")
    void testMajFinDeTourArcher() {
        Player p = avecVie(nouveau(AvatarClass.ARCHER), 5);
        UpdatePlayer.majFinDeTour(p);
        assertEquals(6, p.currentHealthPoints);
    }

    @Test
    @DisplayName("Archer with Magic Bow does not regenerate at 5 HP")
    void testMajFinDeTourArcherBowSmall() {
        Player p = avecVie(nouveau(AvatarClass.ARCHER), 5);
        assertTrue(p.addItem(new Item("Magic Bow", "", 1, 0)));
        UpdatePlayer.majFinDeTour(p);
        assertEquals(5, p.currentHealthPoints);
    }

    @Test
    @DisplayName("Adventurer below level 3")
    void testMajFinDeTourAdventurerLowLevel() {
        Player p = avecVie(nouveau(AvatarClass.ADVENTURER), 5);
        UpdatePlayer.majFinDeTour(p);
        assertEquals(6, p.currentHealthPoints);
    }

    @Test
    @DisplayName("Adventurer at level 3 regenerates 2 HP")
    void testMajFinDeTourAdventurerLevel3() {
        Player p = avecVie(nouveau(AvatarClass.ADVENTURER), 5);
        UpdatePlayer.addXp(p, 27);
        UpdatePlayer.majFinDeTour(p);
        assertEquals(7, p.currentHealthPoints);
    }

    @Test
    @DisplayName("Above half health does not regenerate")
    void testMajFinDeTourAboveHalf() {
        Player p = avecVie(nouveau(AvatarClass.DWARF), 75);
        UpdatePlayer.majFinDeTour(p);
        assertEquals(75, p.currentHealthPoints);
    }

    @Test
    @DisplayName("Health above max is restored to 100")
    void testMajFinDeTourOverMax() {
        Player p = avecVie(nouveau(AvatarClass.DWARF), 105);
        UpdatePlayer.majFinDeTour(p);
        assertEquals(100, p.currentHealthPoints);
    }

    @Test
    @DisplayName("Exact text format with no abilities and two items")
    void testAfficherJoueurFormatExact() {
        Player p = nouveau(AvatarClass.DWARF);
        p.abilities.clear();
        assertTrue(p.addItem(new Item("Sword", "", 1, 0)));
        assertTrue(p.addItem(new Item("Shield", "", 1, 0)));

        String attendu = "Joueur Ruzberg joué par Florian"
                + "\nNiveau : 1 (XP totale : 0)"
                + "\n\nCapacités :"
                + "\n\nInventaire :"
                + "\n   Sword"
                + "\n   Shield";

        assertEquals(attendu, Affichage.afficherJoueur(p));
    }

    @Test
    @DisplayName("Spending all the money leaves 0")
    void testRemoveAllMoney() {
        Player p = nouveau(AvatarClass.DWARF);
        p.removeMoney(200);
        assertEquals(0, p.money);
    }

    @Test
    @DisplayName("getXp returns the accumulated XP")
    void testGetXp() {
        Player p = nouveau(AvatarClass.DWARF);
        UpdatePlayer.addXp(p, 12);
        assertEquals(12, p.getXp());
    }

    @Test
    @DisplayName("Exactly half health does not regenerate")
    void testMajFinDeTourExactlyHalf() {
        Player p = avecVie(nouveau(AvatarClass.DWARF), 50);
        UpdatePlayer.majFinDeTour(p);
        assertEquals(50, p.currentHealthPoints);
    }

    @Test
    void testAjoutRespecteLePoidsMaximal() {
        Player p = new Player("Florian", "Ruzberg", AvatarClass.DWARF, 200, List.of(), 3);
        Item sword = new Item("Sword", "", 3, 20);
        Item ring = new Item("Ring", "", 1, 10);

        assertTrue(p.addItem(sword));
        assertFalse(p.addItem(ring));
        assertEquals(List.of(sword), p.getInventory());
    }

    @Test
    void testVendreLibereLePoidsEtCrediteLaValeurUneSeuleFois() {
        Player p = new Player("Florian", "Ruzberg", AvatarClass.DWARF, 200, List.of(), 3);
        Item sword = new Item("Sword", "", 3, 20);
        assertTrue(p.addItem(sword));

        assertTrue(p.sell(sword));
        assertFalse(p.sell(sword));
        assertEquals(220, p.money);
        assertTrue(p.getInventory().isEmpty());
        assertTrue(p.addItem(new Item("Shield", "", 3, 15)));
    }

    @Test
    void testUneRecompenseTropLourdeNeBloquePasLeNiveau() {
        Player p = new Player("Florian", "Ruzberg", AvatarClass.DWARF, 200, List.of(), 0);

        assertTrue(UpdatePlayer.addXp(p, 10));
        assertEquals(2, p.retrieveLevel());
        assertEquals(5, p.abilities.get("ALC"));
        assertTrue(p.getInventory().isEmpty());
    }

    @Test
    void testInventaireInitialTropLourd() {
        Item sword = new Item("Sword", "", 3, 20);
        assertThrows(IllegalArgumentException.class,
                () -> new Player("Florian", "Ruzberg", AvatarClass.DWARF, 200, List.of(sword), 2));
    }

    @Test
    @DisplayName("An unknown level is rejected")
    void testNiveauInconnu() {
        assertThrows(IllegalArgumentException.class, () -> AvatarClass.DWARF.abilitiesAtLevel(0));
        assertThrows(IllegalArgumentException.class, () -> AvatarClass.DWARF.abilitiesAtLevel(6));
    }

    @Test
    @DisplayName("A player needs a class")
    void testClasseNulleRefusee() {
        assertThrows(NullPointerException.class,
                () -> new Player("Florian", "Ruzberg", null, 200, new ArrayList<>()));
    }

    @Test
    @DisplayName("The maximum carry weight cannot be negative")
    void testPoidsMaximalNegatifRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> new Player("Florian", "Ruzberg", AvatarClass.DWARF, 200, List.of(), -1));
    }

    @Test
    @DisplayName("A low health goblin does not regenerate")
    void testMajFinDeTourGoblin() {
        Player p = avecVie(nouveau(AvatarClass.GOBLIN), 5);
        UpdatePlayer.majFinDeTour(p);
        assertEquals(5, p.currentHealthPoints);
    }
}