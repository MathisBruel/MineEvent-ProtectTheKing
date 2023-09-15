package fr.luzog.pl.ptk.game.role;

import fr.luzog.pl.ptk.events.Events;
import fr.luzog.pl.ptk.game.GPlayer;
import fr.luzog.pl.ptk.utils.Heads;
import fr.luzog.pl.ptk.utils.Items;
import fr.luzog.pl.ptk.utils.Utils;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.potion.PotionEffectType;

import java.util.Map;

public class GRMiner extends GRole{
    public static class Info extends GRole.Info {
        public Info() {
            super(Roles.MINER);
        }

        public static GRMiner.Info fromMap(Map<String, Object> map) {
            return new GRMiner.Info();
        }
    }

    public GRMiner() {
        super("Mineur Fou", "Le mineur fou est un rôle de défense. Très utile au début de la partie pour prendre de l'avance sur ses adversaires."
                + "Il peut tout de même secourir son roi en cas de besoin.");
        super.setBase(Heads.HEAD_MINER.getSkull());
        super.addPermaEffects(new Utils.PermaEffect(PotionEffectType.SPEED, 0, false));
        super.addPermaEffects(new Utils.PermaEffect(PotionEffectType.FAST_DIGGING, 0, false));
        super.setDaysRunnable(1, players -> {
            players.forEach(player -> {
                player.addWaitingItem(true,
                        Items.builder(Material.DIAMOND_PICKAXE).addEnchant(Enchantment.DIG_SPEED, 3).addEnchant(Enchantment.DURABILITY, 3).addEnchant(Enchantment.LOOT_BONUS_BLOCKS, 2).build());
                        Items.builder(Material.DIAMOND_AXE).addEnchant(Enchantment.DIG_SPEED, 3).addEnchant(Enchantment.DURABILITY, 3).build();
            });
        });
    }

    @Events.Event
    public void onPlayerExpChange(PlayerExpChangeEvent e, GPlayer gp){
        // doubler l'xp si il en gagne
        if (e.getAmount() > 0){
            e.setAmount(e.getAmount() * 2);
        }
    }
}
