package re.forestier.edu;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import re.forestier.edu.display.Affichage;
import re.forestier.edu.model.AvatarClass;
import re.forestier.edu.model.Item;
import re.forestier.edu.service.UpdatePlayer;
import re.forestier.edu.model.Player;

import static org.approvaltests.Approvals.verify;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.fail;

public class GlobalTest {

    @Test
    void testAffichageBase() {
        Player p = new Player("Florian", "Gnognak le Barbare", AvatarClass.ADVENTURER, 200, new ArrayList<>());
        UpdatePlayer.addXp(p, 20);
        p.getInventory().forEach(p::sell);

        verify(Affichage.afficherJoueur(p));
    }
    @Test
    void testAffichageMarkdown() {
        // Aucun lot aléatoire ne peut entrer dans ce sac : les récompenses pèsent au moins 1.
        Player p = new Player("Florian", "Gnognak le Barbare", AvatarClass.ADVENTURER, 200, List.of(), 0);
        UpdatePlayer.addXp(p, 20);
        p.abilities.clear();
        p.abilities.put("INT", 2);
        p.addItem(new Item("Sword", "Lame courte", 0, 20));
        p.addItem(new Item("Shield", "", 0, 15));

        verify(Affichage.afficherJoueurMarkdown(p));
    }
}
