package cn.miaomc.caterlibs.bans;

import java.util.List;
import java.util.UUID;

/** Blocking query. Call only on a worker thread. */
public interface PunishmentHistory {
    /** Bans and kicks among the latest 50 history entries, newest first. */
    List<Removal> recentRemovals(String playerName, UUID playerId, long sinceMillis);

    final class Removal {
        public final String type, operator;
        public final long createdAt;

        public Removal(String type, String operator, long createdAt) {
            this.type = type;
            this.operator = operator;
            this.createdAt = createdAt;
        }
    }
}
