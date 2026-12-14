package cn.miaomc.caterlibs.diting;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Fired after Diting decided what to do about a setback (rubber-band) request, on the thread that issues the teleport
 * (main thread, or the player's region thread on Folia). It reports a decision, it cannot change one - to keep Diting
 * from rubber-banding somebody, register a {@link SetbackAdvisor}.
 *
 * <p>Game plugins use it to undo state the cheated move already earned (a checkpoint, a finish) and to count the
 * setbacks that could not be carried out. Requests that were merely not acted upon (the score gate, a setback still on
 * its way, velocity / block-change immunity, the loop guard, the rate limit) fire nothing. {@code VETOED} and
 * {@code UNAVAILABLE} are fired at most {@code setback.max-per-second} times per second and player.</p>
 */
public final class DitingSetbackEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    public enum Result {
        /** The player was teleported to {@link #getTo()}. */
        ISSUED,
        /** No safe place to put the player was found: nothing was done, flags and VL continue. */
        UNAVAILABLE,
        /** A {@link SetbackAdvisor} refused the setback. */
        VETOED,
        /** The server refused the teleport (another plugin cancelled it, the player cannot be teleported now). */
        FAILED
    }

    private final Player player;
    private final String checkId;
    private final Location from, to;
    private final Result result;
    private final double severity;

    public DitingSetbackEvent(Player player, String checkId, Location from, Location to, Result result, double severity) {
        this.player = player;
        this.checkId = checkId;
        this.from = from;
        this.to = to;
        this.result = result;
        this.severity = severity;
    }

    public Player getPlayer() { return player; }
    /** The check that asked for the setback, or {@code "hold"} for the follow-up of an earlier setback. */
    public String getCheckId() { return checkId; }
    /** Where the client said it was. */
    public Location getFrom() { return from == null ? null : from.clone(); }
    /** Where the player was (or would have been) put; null when there was no target. */
    public Location getTo() { return to == null ? null : to.clone(); }
    public Result getResult() { return result; }
    /** Size of the violation in blocks; NaN when the check has no distance to report. */
    public double getSeverity() { return severity; }

    @Override
    public HandlerList getHandlers() { return HANDLERS; }

    public static HandlerList getHandlerList() { return HANDLERS; }
}
