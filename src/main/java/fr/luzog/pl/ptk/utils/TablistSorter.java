package fr.luzog.pl.ptk.utils;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.util.List;

public class TablistSorter {

    public static void sortTablist(List<Player> playerOrder) {
        // Vérifier que la liste de joueurs est non nulle et non vide
        if (playerOrder == null || playerOrder.isEmpty()) {
            return;
        }

        // Récupérer la liste des joueurs connectés
        Player[] players = Bukkit.getOnlinePlayers().toArray(new Player[0]);

        // Vérifier que le nombre de joueurs connectés correspond à la taille de la liste donnée
        if (players.length != playerOrder.size()) {
            // Vous pouvez ajouter ici un traitement d'erreur approprié si la taille ne correspond pas.
            return;
        }

        // Parcourir la liste de joueurs dans l'ordre donné et définir leur position dans le tablist
        for (int i = 0; i < players.length; i++) {
            Player player = players[i];
            Player player2 = playerOrder.get(i);
            player.setPlayerListName(player2.getName());
        }
    }
}