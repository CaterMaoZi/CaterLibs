package cn.miaomc.caterlibs.diting;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

/**
 * Optional Bukkit service. Called on the player's owning thread for PvP worlds only.
 * Return null to use the scoreboard, INACTIVE for a lobby, eliminated player or spectator.
 * Reuse the immutable side for everyone in a team. A match id must identify one round.
 */
public interface VisionArenaProvider {
    Side side(Player player);

    Side INACTIVE = new Side("", "", "", ChatColor.WHITE);

    /** An arena landmark (generator, bed or bridge entrance) where a probe would be misleading. */
    final class Zone {
        public final double x, y, z, radius;
        public Zone(double x, double y, double z, double radius) {
            if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)
                    || !Double.isFinite(radius) || radius <= 0) throw new IllegalArgumentException("Invalid vision zone");
            this.x = x; this.y = y; this.z = z; this.radius = radius;
        }

        public boolean excludes(double px, double py, double pz) {
            double dx = px-x, dy = py-y, dz = pz-z;
            return dx*dx + dy*dy + dz*dz <= (radius+1)*(radius+1);
        }
    }

    final class Side {
        public final String match, team, prefix;
        public final ChatColor color;
        public final List<Zone> exclusions;

        public Side(String match, String team, String prefix, ChatColor color) {
            this(match, team, prefix, color, Collections.emptyList());
        }

        public Side(String match, String team, String prefix, ChatColor color, List<Zone> exclusions) {
            this.exclusions = Collections.unmodifiableList(new ArrayList<>(exclusions));
            this.match = Objects.requireNonNull(match);
            this.team = Objects.requireNonNull(team);
            this.prefix = Objects.requireNonNull(prefix);
            this.color = color != null && color.isColor() ? color : ChatColor.WHITE;
        }

        public boolean sameRound(Side other) {
            return other != null && match.equals(other.match) && team.equals(other.team);
        }
    }
}
