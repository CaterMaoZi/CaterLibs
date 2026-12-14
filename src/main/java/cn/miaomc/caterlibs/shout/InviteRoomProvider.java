package cn.miaomc.caterlibs.shout;

import org.bukkit.entity.Player;

/** 多房间玩法注册在 Bukkit ServicesManager 的本服服务，方法只在主线程调用。 */
public interface InviteRoomProvider {
    /** 返回本场不可复用的标识（1–128 个字符）。不在可邀请的场次时返回 null。 */
    String matchId(Player host);

    /** 原子核对邀请者所在场次、容量及队伍规则后加入。失败返回 false，禁止随机分配。 */
    boolean join(Player guest, Player host, String matchId);
}
