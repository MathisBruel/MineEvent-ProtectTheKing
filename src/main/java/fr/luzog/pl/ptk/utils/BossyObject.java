package fr.luzog.pl.ptk.utils;

import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class BossyObject {
        private final Player player;
        private String text;
        private int health;
        private Location location;
        private boolean spawned;

        public BossyObject(Player player, String text, int health) {
            this.player = player;
            this.text = text;
            this.health = health;
        }

    public BossyObject(Player player, String text, int health, Object o, boolean b) {
        this.player = player;
        this.text = text;
        this.health = health;
        spawned = b;
    }


    WrappedDataWatcher getDataWatcher() {
            WrappedDataWatcher watcher = new WrappedDataWatcher();
            watcher.setObject(0, (byte) 0x20); // invisible
            watcher.setObject(1, (short) 300); // air ticks
            watcher.setObject(2, this.text); // name
            watcher.setObject(3, (byte) 1); // show name
            watcher.setObject(6, (float) this.health, true); // Set health
            watcher.setObject(7, (int) Color.BLACK.asRGB()); // potion color
            watcher.setObject(8, (byte) 0); // potion ambient
            watcher.setObject(15, (byte) 1); // No AI
            watcher.setObject(20, 819); // Invulnerable
            return watcher;
        }
        // Getter pour le champ 'player'
        public Player getPlayer() {
            return player;
        }

        // Getter pour le champ 'text'
        public String getText() {
            return text;
        }

        // Setter pour le champ 'text'
        public void setText(String text) {
            this.text = text;
        }

        // Getter pour le champ 'health'
        public int getHealth() {
            return health;
        }

        // Setter pour le champ 'health'
        public void setHealth(int health) {
            this.health = health;
        }

        // Getter pour le champ 'location'
        public Location getLocation() {
            return location;
        }

        // Setter pour le champ 'location'
        public void setLocation(Location location) {
            this.location = location;
        }

        // Getter pour le champ 'spawned'
        public boolean isSpawned() {
            return spawned;
        }

        // Setter pour le champ 'spawned'
        public void setSpawned(boolean spawned) {
            this.spawned = spawned;
        }


}
