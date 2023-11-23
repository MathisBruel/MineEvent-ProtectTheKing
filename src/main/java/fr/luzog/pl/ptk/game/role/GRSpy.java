package fr.luzog.pl.ptk.game.role;

import com.nametagedit.plugin.NametagEdit;
import fr.luzog.pl.ptk.Main;
import fr.luzog.pl.ptk.game.GManager;
import fr.luzog.pl.ptk.game.GPlayer;
import fr.luzog.pl.ptk.game.GTeam;
import fr.luzog.pl.ptk.utils.Config;
import fr.luzog.pl.ptk.utils.Heads;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.NameTagVisibility;
import xyz.xenondevs.particle.ParticleBuilder;
import xyz.xenondevs.particle.ParticleEffect;

import java.awt.*;
import java.util.Map;

public class GRSpy extends GRole {
    public static class Info extends GRole.Info {

        public Info() {
            super(GRole.Roles.SPY);
        }

        public static GRSpy.Info fromMap(Map<String, Object> map) {
            return new Info();
        }
    }

    public GRSpy(){
        super("Espion", "L'espion est un rôle qui se bat à distance, mais qui peut aussi se battre au corps à corps. Il est très utile pour espionner les ennemis et les rois adverse.");
        super.setBase(Heads.HEAD_SPY.getSkull());
    }


    @Override
    public void tick(GRole.Info roleInfo, GPlayer gp) {
        super.tick(roleInfo, gp);
        Player p = gp.getPlayer();
        if (p != null && gp.getManager().getTime() > 12000) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    p.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 260, 0, false, false), true);
                }
            }.runTask(Main.instance);
        }
        // if p has invisibility effect
        if(p != null && p.hasPotionEffect(PotionEffectType.INVISIBILITY)){
            // retirer le pseudo au dessus de la tête
            NametagEdit.getApi().hideNametag(p);

        } else {
            // sinon, on le remet
            if(p != null) NametagEdit.getApi().showNametag(p);
        }
        if(p != null){

            new BukkitRunnable() {
                @Override
                public void run() {
                    // faire spawn des particules au pieds de toutes les personnes invisibles connectées au serveur
                    // Mais seul les espions peuvent voir les particules
                    for(Player player : Bukkit.getOnlinePlayers()){
                        if(player.hasPotionEffect(PotionEffectType.INVISIBILITY) && p != player) {
                            new ParticleBuilder(ParticleEffect.FLAME, player.getLocation())
                                    .setAmount(2)
                                    .setSpeed(0.05f)
                                    .display(
                                    p
                            );
                        }
                    }
                }
            }.runTask(Main.instance);
        }
    }

}
