package fr.luzog.pl.ptk.game.role;

import fr.luzog.pl.ptk.Main;
import fr.luzog.pl.ptk.events.Events;
import fr.luzog.pl.ptk.game.GManager;
import fr.luzog.pl.ptk.game.GPlayer;
import fr.luzog.pl.ptk.utils.Bossy;
import fr.luzog.pl.ptk.utils.CustomNBT;
import fr.luzog.pl.ptk.utils.Heads;
import fr.luzog.pl.ptk.utils.Items;
import net.minecraft.server.v1_8_R3.NBTTagCompound;
import net.minecraft.server.v1_8_R3.NBTTagList;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import xyz.xenondevs.particle.ParticleBuilder;
import xyz.xenondevs.particle.ParticleEffect;

import java.util.ArrayList;
import java.util.Map;

public class GRDoctorOfPlague extends GRole {
    public static class Info extends GRole.Info {
        public Info() {
            super(Roles.DOCTOR_OF_PLAGUE);
        }

        public static GRDoctorOfPlague.Info fromMap(Map<String, Object> map) {
            return new GRDoctorOfPlague.Info();
        }
    }


    public GRDoctorOfPlague() {
        super("Médecin de peste", "Avec ses pouvoirs de destabilisation, il peut, grâce à son item spécial, donner nausée aux adversaire autour de lui. Il peut aussi soigner les maladies de ses coéquipiers grâce à une potion de regeneration qui lui est donnée chaque jour !"
                + "Il est également immunisé contre le poison");
        super.setBase(Heads.HEAD_DOCTOR_OF_PLAGUE.getSkull());
        super.addStarterKitItem(addGlow(new CustomNBT(Items.builder(Material.BLAZE_ROD)
                .setName("§cBâton de la peste")
                .setLore("§7Clic droit pour donner nausée aux joueurs autour de vous !")
                .setUnbreakable(true)
                .build()).setBoolean("PlagueBaton", true).build()));
        super.addStarterKitItem(new ItemStack(Material.POTION, 1, (short) 8193));
    }


    public ItemStack addGlow(ItemStack item)
    {
        net.minecraft.server.v1_8_R3.ItemStack nmsStack = CraftItemStack.asNMSCopy(item);
        NBTTagCompound tag = null;

        if (!nmsStack.hasTag())
        {
            tag = new NBTTagCompound();
            nmsStack.setTag(tag);
        }

        if (tag == null)
        {
            tag = nmsStack.getTag();
        }

        NBTTagList ench = new NBTTagList();
        tag.set("ench", ench);
        nmsStack.setTag(tag);

        return CraftItemStack.asCraftMirror(nmsStack);
    }



    @Override
    public void tick(GRole.Info roleInfo, GPlayer gp) {
        super.tick(roleInfo, gp);
        Player p = gp.getPlayer();
        if (p != null && p.hasPotionEffect(PotionEffectType.POISON)) {
            p.removePotionEffect(PotionEffectType.POISON);
        }

    }

    @Events.Event
    public void usePower(GPlayer gp) {
        Player p = gp.getPlayer();
        if(gp.getRoleInfo().getSpyLimit() != null && gp.getRoleInfo().getSpyLimit() > 0){
            p.sendMessage("§cVous ne pouvez pas utiliser votre pouvoir maintenant !");
            return;
        }
        gp.getRoleInfo().setSpyLimit(20);
        // créer une liste de tout les joueur à 10 blocks de p
        ArrayList<Player> players = new ArrayList<Player>();
        for (Player player : p.getWorld().getPlayers()) {
            if (player.getLocation().distance(p.getLocation()) < 10) {
                GPlayer gp2;
                if (GManager.getCurrentGame() == null
                        || (gp2 = GManager.getCurrentGame().getPlayer(player.getName(), false)) == null) {
                    return;
                }
                if (gp2.getTeam() != gp.getTeam()) players.add(player);
            }
        }
        // donner nausée à tout les joueurs pendant 15 secondes
        for (Player player : players) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, 300, 0, false, false), true);
            player.sendTitle("§6Vous avez été toucher", "§6par le §cmédecin de peste");
        }
        gp.getPlayer().sendMessage("§aVous avez donné nausée aux joueurs autour de vous !");
        new ParticleBuilder(ParticleEffect.SPELL_WITCH, p.getLocation())
                .setAmount(50)
                .setSpeed(0.15f)
                .display();
        Bossy bossy = Main.bossy;
        bossy.set(gp.getPlayer(), "§cVous devez encore patienter §e20 minutes §cavant de pouvoir utiliser votre pouvoir", 1f);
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
                bossy.set(gp.getPlayer(), "§cVous devez encore patienter §e" + (int) timeLeft + " minutes §cavant de pouvoir utiliser votre pouvoir", timeLeft / 20f);
                timeLeft--;
            }
        }.runTaskTimer(Main.instance, 0, 20*60);
    }

}
