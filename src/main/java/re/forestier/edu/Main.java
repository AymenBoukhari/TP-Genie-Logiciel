package re.forestier.edu;
import re.forestier.edu.display.Affichage;
import re.forestier.edu.model.AvatarClass;
import re.forestier.edu.service.UpdatePlayer;
import re.forestier.edu.model.Player;

import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        Player firstPlayer = new Player("Florian", "Ruzberg de Rivehaute", AvatarClass.DWARF, 200, new ArrayList<>());
        firstPlayer.addMoney(400);

        UpdatePlayer.addXp(firstPlayer, 15);
        System.out.println(Affichage.afficherJoueur(firstPlayer));
        System.out.println("------------------");
        UpdatePlayer.addXp(firstPlayer, 20);
        System.out.println(Affichage.afficherJoueur(firstPlayer));
    }
}