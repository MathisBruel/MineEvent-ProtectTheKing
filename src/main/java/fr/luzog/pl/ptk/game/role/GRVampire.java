package fr.luzog.pl.ptk.game.role;

import fr.luzog.pl.ptk.Main;
import fr.luzog.pl.ptk.events.Events;
import fr.luzog.pl.ptk.game.GPlayer;
import fr.luzog.pl.ptk.utils.Heads;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;
import java.util.Random;

public class GRVampire extends GRole{
    public static class Info extends GRole.Info {

        public Info() {
            super(Roles.VAMPIRE);
        }

        public static GRVampire.Info fromMap(Map<String, Object> map) {
            return new GRVampire.Info();
        }
    }
    public GRVampire() {
        super("Vampire", "Le vampire est un rôle à malus le jour, mais à bonus la nuit. A chaque coup donner, il regen de 0.5 coeurs, mais le jour, il a l'effet de faiblesse.");
        super.setBase(Heads.HEAD_VAMPIRE.getSkull());
    }

    @Events.Event
    public void onDamage(GPlayer p){
        // regen de 0.5 coeurs random / 3
        if (p.getPlayer().getHealth() < 20 && new Random().nextInt(3) == 0) p.getPlayer().setHealth(p.getPlayer().getHealth() + 1);
    }

    @Events.Event
    public void onKill(GPlayer p){
        // regeneration pendant 5 secondes
        p.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 100, 0, false, false), true);
    }

    @Override
    public void tick(GRole.Info roleInfo, GPlayer gp) {
        super.tick(roleInfo, gp);
        Player p = gp.getPlayer();
        if (p != null && gp.getManager().getTime() < 12000) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    p.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 260, 0, false, false), true);
                }
            }.runTask(Main.instance);
        }
    }

}
