package cn.miaomc.caterlibs.diting;

import java.util.Map;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/** Call on the thread that owns the player. All exemption durations are in server ticks. */
public interface Diting {
    void exempt(Player player, Category category, int ticks);
    void exemptCheck(Player player, String checkId, int ticks);
    void exemptAll(Player player, int ticks);
    default void expectVelocity(Player player, int ticks) { exempt(player, Category.MOVEMENT, ticks); }
    double score(Player player);
    /** Last valid trajectory fit, or -1 if no observation has completed. */
    int visionFit(Player player);
    Map<Category, Double> categoryScores(Player player);
    String clientVersion(Player player);
    void resetViolations(Player player);
    void addSetbackAdvisor(Plugin owner, SetbackAdvisor advisor);
    void removeSetbackAdvisors(Plugin owner);
}
