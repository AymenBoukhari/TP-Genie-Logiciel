package re.forestier.edu.display;

import re.forestier.edu.model.Player;

public class Affichage {
    public static String afficherJoueur(Player joueur) {
        StringBuilder texte = new StringBuilder();
        texte.append("Joueur ").append(joueur.avatarName)
                .append(" joué par ").append(joueur.playerName)
                .append("\nNiveau : ").append(joueur.retrieveLevel())
                .append(" (XP totale : ").append(joueur.getXp()).append(')');

        texte.append("\n\nCapacités :");
        joueur.abilities.forEach((nom, niveau) ->
                texte.append("\n   ").append(nom).append(" : ").append(niveau));

        texte.append("\n\nInventaire :");
        joueur.getInventory().forEach(objet -> texte.append("\n   ").append(objet));

        return texte.toString();
    }

    public static String afficherJoueurMarkdown(Player joueur) {
        StringBuilder markdown = new StringBuilder();
        markdown.append("# ").append(joueur.avatarName)
                .append("\n\nJoué par *").append(joueur.playerName).append('*')
                .append("\n\n**Niveau :** ").append(joueur.retrieveLevel())
                .append(" (XP totale : ").append(joueur.getXp()).append(')');

        markdown.append("\n\n## Capacités");
        joueur.abilities.forEach((nom, niveau) ->
                markdown.append("\n* ").append(nom).append(" : ").append(niveau));

        markdown.append("\n\n## Inventaire");
        joueur.getInventory().forEach(objet -> markdown.append("\n* ").append(objet));

        return markdown.toString();
    }
}