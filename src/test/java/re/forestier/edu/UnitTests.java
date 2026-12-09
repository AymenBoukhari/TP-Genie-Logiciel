package re.forestier.edu;
import re.forestier.edu.rpg.Affichage;
import org.junit.jupiter.api.*;
import re.forestier.edu.rpg.UpdatePlayer;
import re.forestier.edu.rpg.player;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

public class UnitTests {



    private static player nouveau(String classe) {
        return new player("Florian", "Ruzberg", classe, 200, new ArrayList<>());
    }

    private static player avecVie(player p, int actuel) {
        p.healthpoints = 100;
        p.currenthealthpoints = actuel;
        return p;
    }

    @Test
    @DisplayName("The player is intialized correctly")
    void initialiseLesChamps() {
        player p = nouveau("DWARF");
        assertEquals("Florian", p.playerName);
        assertEquals("Ruzberg", p.Avatar_name);
        assertEquals("DWARF", p.getAvatarClass());
        assertEquals(200, p.money);
        assertEquals(0, p.getXp());
        assertTrue(p.inventory.isEmpty());
    }

    @Test
    @DisplayName("Sample test")
    void testPlayerName() {
        player player = new player("Florian", "Grognak le barbare", "ADVENTURER", 100, new ArrayList<>());
        assertThat(player.playerName, is("Florian"));
    }

    @Test
    @DisplayName("Impossible to have negative money")
    void testNegativeMoney() {
        player p = new player("Florian", "Grognak le barbare", "ADVENTURER", 100, new ArrayList<>());

        try {
            p.removeMoney(200);
        } catch (IllegalArgumentException e) {
            return;
        }
        fail();
    }


    @Test
    @DisplayName("The player can add money")
    void testAddMoney() {
        player p = nouveau("DWARF");
        p.addMoney(50);
        assertEquals(250, p.money);
    }

    @Test
    @DisplayName("The player can remove money")
    void testRemoveMoneySuccessfully() {
        player p = nouveau("DWARF");
        p.removeMoney(50);
        assertEquals(150, p.money);
    }

    @Test
    @DisplayName("The class cant be outside of the 3 classes")
    void testWrongClass() {
        player p = nouveau("KNIGHT");
        assertNull(p.getAvatarClass());
        assertNull(p.playerName);
        assertNull(p.money);
        assertNull(p.abilities);
    }


    @Test
    @DisplayName("The level change with XP")
    void testLevelThresholds() {
        player p = nouveau("DWARF");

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
        player p = nouveau("DWARF");
        assertFalse(UpdatePlayer.addXp(p, 9));
        assertTrue(UpdatePlayer.addXp(p, 1));
        assertFalse(UpdatePlayer.addXp(p, 5));
    }

    @Test
    @DisplayName("A level up gives one object")
    void testLevelUpGivesObject() {
        player p = nouveau("DWARF");

        UpdatePlayer.addXp(p, 9);
        assertTrue(p.inventory.isEmpty());

        UpdatePlayer.addXp(p, 1);
        assertEquals(1, p.inventory.size());

        UpdatePlayer.addXp(p, 5);
        assertEquals(1, p.inventory.size());

        UpdatePlayer.addXp(p, 12);
        assertEquals(2, p.inventory.size());
    }

    @Test
    @DisplayName("Dwarf abilities change at each level")
    void testDwarfAbilitiesPerLevel() {
        player p = nouveau("DWARF");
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
        player p = nouveau("ARCHER");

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
        player p = nouveau("ADVENTURER");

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
        player p = nouveau("GOBLIN");
        assertEquals("GOBLIN", p.getAvatarClass());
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
    @DisplayName("KO player test")
    void testMajFinDeTourKo() {
        player p = avecVie(nouveau("DWARF"), 0);
        UpdatePlayer.majFinDeTour(p);
        assertEquals(0, p.currenthealthpoints);
    }

    @Test
    @DisplayName("Low health dwarf regenerates 1 HP")
    void testMajFinDeTourDwarf() {
        player p = avecVie(nouveau("DWARF"), 5);
        UpdatePlayer.majFinDeTour(p);
        assertEquals(6, p.currenthealthpoints);
    }

    @Test
    @DisplayName("Low health dwarf with Holy Elixir regenerates 2 HP")
    void testMajFinDeTourDwarfElixir() {
        player p = avecVie(nouveau("DWARF"), 5);
        p.inventory.add("Holy Elixir");
        UpdatePlayer.majFinDeTour(p);
        assertEquals(7, p.currenthealthpoints);
    }

    @Test
    @DisplayName("Low health archer regenerates 1 HP")
    void testMajFinDeTourArcher() {
        player p = avecVie(nouveau("ARCHER"), 5);
        UpdatePlayer.majFinDeTour(p);
        assertEquals(6, p.currenthealthpoints);
    }

    @Test
    @DisplayName("Archer with Magic Bow and small health mechanism")
    void testMajFinDeTourArcherBowSmall() {
        player p = avecVie(nouveau("ARCHER"), 5);
        p.inventory.add("Magic Bow");
        UpdatePlayer.majFinDeTour(p);
        assertEquals(5, p.currenthealthpoints);
    }



    @Test
    @DisplayName("Adventurer below level 3")
    void testMajFinDeTourAdventurerLowLevel() {
        player p = avecVie(nouveau("ADVENTURER"), 5);
        UpdatePlayer.majFinDeTour(p);
        assertEquals(6, p.currenthealthpoints);
    }

    @Test
    @DisplayName("Adventurer at level 3 regenerates 2 hp")
    void testMajFinDeTourAdventurerLevel3() {
        player p = avecVie(nouveau("ADVENTURER"), 5);
        UpdatePlayer.addXp(p, 27);
        UpdatePlayer.majFinDeTour(p);
        assertEquals(7, p.currenthealthpoints);
    }

    @Test
    @DisplayName("Above half health doesnt regenerate")
    void testMajFinDeTourAboveHalf() {
        player p = avecVie(nouveau("DWARF"), 75);
        UpdatePlayer.majFinDeTour(p);
        assertEquals(75, p.currenthealthpoints);
    }

    @Test
    @DisplayName("Health above max restored to 100")
    void testMajFinDeTourOverMax() {
        player p = avecVie(nouveau("DWARF"), 105);
        UpdatePlayer.majFinDeTour(p);
        assertEquals(100, p.currenthealthpoints);
    }

    @Test
    @DisplayName("exact format with abilities and inventory emptied")
    void testAfficherJoueurFormatExact() {
        player p = nouveau("DWARF");
        p.abilities.clear();
        p.inventory.add("Sword");
        p.inventory.add("Shield");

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
        player p = nouveau("DWARF");
        p.removeMoney(200);
        assertEquals(0, p.money);
    }

    @Test
    @DisplayName("getXp returns the accumulated XP")
    void testGetXp() {
        player p = nouveau("DWARF");
        UpdatePlayer.addXp(p, 12);
        assertEquals(12, p.getXp());
    }

    @Test
    @DisplayName("Exactly half health does not regenerate")
    void testMajFinDeTourExactlyHalf() {
        player p = avecVie(nouveau("DWARF"), 50);
        UpdatePlayer.majFinDeTour(p);
        assertEquals(50, p.currenthealthpoints);
    }
}
