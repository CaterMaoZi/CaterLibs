package cn.miaomc.caterlibs.security;

import org.bukkit.entity.Item;
import org.bukkit.entity.Player;

/** Bukkit 主线程调用。只为一次具体的玩法动作授权，不关闭收包或格式检查。 */
public interface Sworder {
    /** 传送前重置位移起点；宽限期由本服 Sworder 的传送配置控制。 */
    boolean prepareTeleport(Player player);

    /** 给同世界、指定玩家和掉落物一次远程拾取许可。最多 20 tick，每人只保留最近一件。 */
    boolean allowPickup(Player player, Item item);
}
