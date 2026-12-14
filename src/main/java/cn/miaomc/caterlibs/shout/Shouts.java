package cn.miaomc.caterlibs.shout;

import org.bukkit.entity.Player;

public interface Shouts {
    /** 主线程：请求广播玩家所在场次的邀请。true 只代表已提交，代理仍会检查次数和冷却。 */
    boolean inviteRoom(Player host, String message);
}
