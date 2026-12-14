package cn.miaomc.caterlibs.diting;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/** One complete, acknowledged probe on the player's owning thread. Score is a fit, not a probability. */
public final class DitingVisionEvent extends Event {
    /** A is the bot-like control; B is the natural probe. This describes aim, not client settings. */
    public enum Comparison { NOT_PAIRED, NEITHER, CONTROL_ONLY, NATURAL_ONLY, BOTH, INCONCLUSIVE }

    private static final HandlerList HANDLERS = new HandlerList();
    private final Comparison comparison;
    private final int controlScore;
    private final Player player;
    private final boolean open, strong;
    private final int score, samples, lag;
    private final double initialError, gain, following;

    public DitingVisionEvent(Player player, boolean open, boolean strong, int score, int samples,
                             int lag, double initialError, double gain, double following) {
        this(player, open, strong, score, samples, lag, initialError, gain, following, Comparison.NOT_PAIRED, -1);
    }

    public DitingVisionEvent(Player player, boolean open, boolean strong, int score, int samples,
                             int lag, double initialError, double gain, double following,
                             Comparison comparison, int controlScore) {
        this.comparison = comparison;
        this.controlScore = controlScore;
        this.player = player;
        this.open = open;
        this.strong = strong;
        this.score = score;
        this.samples = samples;
        this.lag = lag;
        this.initialError = initialError;
        this.gain = gain;
        this.following = following;
    }

    public Player getPlayer() { return player; }
    public boolean isOpenArenaProbe() { return open; }
    public boolean isStrong() { return strong; }
    /** Single probe, or the natural (B) leg of a complete comparison. */
    public int getScore() { return score; }
    public Comparison getComparison() { return comparison; }
    /** Score of the preceding control (A), or -1 for a single probe. */
    public int getControlScore() { return controlScore; }
    public int getSampleTicks() { return samples; }
    public int getResponseTicks() { return lag; }
    public double getInitialErrorDegrees() { return initialError; }
    public double getImprovementDegrees() { return gain; }
    public double getDirectionMatch() { return following; }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
