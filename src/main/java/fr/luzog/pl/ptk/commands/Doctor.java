package fr.luzog.pl.ptk.commands;

import fr.luzog.pl.ptk.game.GManager;
import fr.luzog.pl.ptk.game.GPlayer;
import fr.luzog.pl.ptk.game.GTeam;
import fr.luzog.pl.ptk.game.role.GRDoctorOfPlague;
import fr.luzog.pl.ptk.utils.CmdUtils;
import fr.luzog.pl.ptk.utils.CustomNBT;
import fr.luzog.pl.ptk.utils.Items;
import net.minecraft.server.v1_8_R3.NBTTagCompound;
import net.minecraft.server.v1_8_R3.NBTTagList;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.atomic.AtomicReference;

public class Doctor implements CommandExecutor {
    public static final String syntaxe = "/doctor";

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
            if(gp.getRoleInfo() instanceof GRDoctorOfPlague.Info || gp.getTeam().getId() == GTeam.GODS_ID){
                AtomicReference<Boolean> bool = new AtomicReference<>(true);
                gp.getPlayer().getInventory().forEach(itemStack -> {
                    CustomNBT nbt  = new CustomNBT(itemStack);
                    if(nbt.getBoolean("PlagueBaton")){
                        bool.set(false);
                    }
                });
                if(bool.get()){
                    gp.getPlayer().getInventory().addItem(addGlow(new CustomNBT(Items.builder(Material.BLAZE_ROD)
                            .setName("§cBâton de la peste")
                            .setLore("§7Clic droit pour donner nausée aux joueurs autour de vous !")
                            .setUnbreakable(true)
                            .build()).setBoolean("PlagueBaton", true).build()));
                    gp.getPlayer().sendMessage("§aVous avez reçu votre bâton de médecin de la peste !");
                }else{
                    gp.getPlayer().sendMessage("§cVous avez déjà votre bâton de médecin de la peste !");
                }
            }else{
                sender.sendMessage("§cVous n'êtes pas un médecin de la peste !");
                return true;
            }
            return false;
        }
        return false;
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
}
