package pl.fakeslots;

import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public final class FakeSlots extends JavaPlugin implements Listener {
    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPing(PaperServerListPingEvent event) {
        int online = getConfig().getInt("online", -1);
        int plus = getConfig().getInt("plus", 0);
        int max = getConfig().getInt("max", -1);
        if (online >= 0) event.setNumPlayers(online);
        else if (plus > 0) event.setNumPlayers(event.getNumPlayers() + plus);
        if (max >= 0) event.setMaxPlayers(max);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("off")) {
            set("online", -1);
            set("plus", 0);
            set("max", -1);
            sender.sendMessage("FakeSlots wylaczone.");
            return true;
        }
        if (args.length != 2) return false;
        String key = args[0].toLowerCase(java.util.Locale.ROOT);
        if (!key.equals("online") && !key.equals("plus") && !key.equals("max")) return false;
        int value;
        try {
            value = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            return false;
        }
        if (value < 0 || value > 100000) return false;
        // "online" i "plus" wykluczaja sie
        if (key.equals("online")) set("plus", 0);
        if (key.equals("plus")) set("online", -1);
        set(key, value);
        sender.sendMessage("Ustawiono " + key + " = " + value);
        return true;
    }

    private void set(String key, int value) {
        getConfig().set(key, value);
        saveConfig();
    }
}
