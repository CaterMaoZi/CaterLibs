package cn.miaomc.caterlibs;

import cn.miaomc.caterlibs.bans.Reports;
import cn.miaomc.caterlibs.bans.PunishmentHistory;
import cn.miaomc.caterlibs.diting.Diting;
import cn.miaomc.caterlibs.economy.Economy;
import cn.miaomc.caterlibs.levels.Levels;
import cn.miaomc.caterlibs.security.Defender;
import cn.miaomc.caterlibs.security.Sworder;
import cn.miaomc.caterlibs.shout.Shouts;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

/** Look up the current provider. An absent or disabled plugin yields null. */
public final class CaterLibs extends JavaPlugin {
    public static Sworder sworder() { return Bukkit.getServicesManager().load(Sworder.class); }
    public static Defender defender() { return Bukkit.getServicesManager().load(Defender.class); }
    public static Shouts shouts() { return Bukkit.getServicesManager().load(Shouts.class); }
    public static Reports reports() { return Bukkit.getServicesManager().load(Reports.class); }
    public static PunishmentHistory history() { return Bukkit.getServicesManager().load(PunishmentHistory.class); }
    public static Levels levels() { return Bukkit.getServicesManager().load(Levels.class); }
    public static Economy economy() { return Bukkit.getServicesManager().load(Economy.class); }
    public static Diting diting() { return Bukkit.getServicesManager().load(Diting.class); }
}
