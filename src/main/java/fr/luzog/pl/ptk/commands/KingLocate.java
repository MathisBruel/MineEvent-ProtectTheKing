package fr.luzog.pl.ptk.commands;

import fr.luzog.pl.ptk.Main;
import fr.luzog.pl.ptk.game.GManager;
import fr.luzog.pl.ptk.game.GPlayer;
import fr.luzog.pl.ptk.game.role.GRKing;
import fr.luzog.pl.ptk.game.role.GRSpy;
import fr.luzog.pl.ptk.game.role.GRole;
import fr.luzog.pl.ptk.utils.Bossy;
import fr.luzog.pl.ptk.utils.CmdUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;

public class KingLocate implements CommandExecutor {
    public static final String syntaxe = "/kinglocate";

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String msg, String[] args) {

        CmdUtils u = new CmdUtils(sender, cmd, msg, args, syntaxe);
        if (sender instanceof Player) {
            GPlayer gp;
            if (GManager.getCurrentGame() == null
                    || (gp = GManager.getCurrentGame().getPlayer(sender.getName(), false)) == null) {
                sender.sendMessage("§cVous n'êtes pas dans une partie !");
                return true;
            }
            if (gp.getRoleInfo() instanceof GRSpy.Info) {
                if(gp.getRoleInfo().getSpyLimit() != null && gp.getRoleInfo().getSpyLimit() > 0){
                    sender.sendMessage("§cVous ne pouvez pas espionner aujourd'hui ! Vous devez attendre 20 minutes au total.");
                    return true;
                }
                // si il y a au moins un roi de connecté
                ArrayList<GPlayer> kingsOnline = new ArrayList<>();
                for (GPlayer p : GManager.getCurrentGame().getPlayers()) {
                    if (p.getRoleInfo() instanceof GRKing.Info) {
                        if (p.getTeam() != gp.getTeam() && Bukkit.getOnlinePlayers().contains(p.getPlayer())) kingsOnline.add(p);
                    }
                }
                if (kingsOnline.size() == 0) {
                    sender.sendMessage("§cIl n'y a pas de roi de connecté !");
                    return true;
                }
                gp.getRoleInfo().setSpyLimit(20);
                ArrayList<GPlayer> kings = new ArrayList<>();
                for (GPlayer p : GManager.getCurrentGame().getPlayers()) {
                    if (p.getRoleInfo() instanceof GRKing.Info) {
                        if (p.getTeam() != gp.getTeam()) kings.add(p);
                    }
                }
                u.warn("Espionnage en cours...");
                GPlayer king = kings.get((int) (Math.random() * kings.size()));
                while (!Bukkit.getOnlinePlayers().contains(king.getPlayer())){
                    king = kings.get((int) (Math.random() * kings.size()));
                }

                //wait 30 secondes asynchroniously

                GPlayer finalKing = king;
                Bukkit.getScheduler().runTaskLater(Main.instance, () -> {
                    u.succ("Les services secrets ont localisé le roi de l'équipe " + finalKing.getTeam().getName() + " ! Il se trouve en " + finalKing.getPlayer().getLocation().getBlockX() + ", " + finalKing.getPlayer().getLocation().getBlockY() + ", " + finalKing.getPlayer().getLocation().getBlockZ() + " !");

                    double x = Double.parseDouble(String.valueOf(finalKing.getPlayer().getLocation().getBlockX())), y = Double.parseDouble(String.valueOf(finalKing.getPlayer().getLocation().getBlockY())), z = Double.parseDouble(String.valueOf(finalKing.getPlayer().getLocation().getBlockZ()));
                    Location loc = new Location(u.getPlayer().getWorld(), x, y, z);
                    String name = String.format("données confidentielles (" + finalKing.getTeam().getName() + "§6) (%.2f %.2f %.2f)", x, y, z);
                    double radius = 0.1;
                    gp.setCompass(new GPlayer.Compass(name, radius, loc), true);
                    gp.getPlayer().sendTitle("§cLe roi "+ finalKing.getTeam().getName()+" §ca été localisé !", "§6" + finalKing.getPlayer().getName() + "§c est en " + finalKing.getPlayer().getLocation().getBlockX() + ", " + finalKing.getPlayer().getLocation().getBlockY() + ", " + finalKing.getPlayer().getLocation().getBlockZ() + " !");
                }, 20 * 30);
                Bossy bossy = Main.bossy;
                bossy.set(gp.getPlayer(), "§cVous devez encore patienter §e20 minutes §cavant de pouvoir espionner", 1f);
                bossy.show(gp.getPlayer());
                // executer toutes les minutes et mettre à jour la barre de vie
                new BukkitRunnable() {
                    float timeLeft = 20;
                    @Override
                    public void run() {
                        gp.getRoleInfo().setSpyLimit((int) timeLeft);
                        if (timeLeft == 0) {
                            bossy.hide(gp.getPlayer());
                            cancel();
                        }
                        bossy.set(gp.getPlayer(), "§cVous devez encore patienter §e"+ (int) timeLeft +" minutes §cavant de pouvoir espionner", timeLeft / 20);
                        timeLeft--;
                    }
                }.runTaskTimer(Main.instance, 0, 20*60);


            }
        } else {
            sender.sendMessage("§cVous devez être un joueur pour utiliser cette commande !");
        }
        return false;
    }
}
