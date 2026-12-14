# CaterLibs

CaterLibs 是一个轻量的 Bukkit 插件，为其他插件提供统一的 Java 接口、事件和共享类型。你可以用它查询余额、推进任务、邀请玩家加入对局，或向其他插件提供队伍和场次信息。

CaterLibs 通过 Bukkit 的 `ServicesManager` 查找服务。**安装 CaterLibs 只会提供 API**，具体功能由实现对应接口的插件提供。你可以只接入需要的服务，也可以自己实现这些接口。

## 构建与安装

项目使用 Maven 构建，基于 Spigot API 1.8.8 编译，输出 Java 8 字节码。建议使用 JDK 17 或更高版本构建。

在仓库根目录运行以下命令，将 CaterLibs 安装到本地 Maven 仓库：

```sh
mvn install
```

将生成的 `target/CaterLibs-1.1.0.jar` 和实现所需接口的插件放入 Bukkit、Spigot 或 Paper 的 `plugins/` 目录，随后启动服务端。CaterLibs 本身没有需要填写的配置项。

在调用方的 `pom.xml` 中添加依赖。使用 `provided`，避免把同一份 API 打进多个插件：

```xml
<dependency>
  <groupId>cn.miaomc</groupId>
  <artifactId>caterlibs</artifactId>
  <version>1.1.0</version>
  <scope>provided</scope>
</dependency>
```

## 示例：用 `/passlevel` 查看通行证等级

在已引入 Bukkit API 和 CaterLibs 的示例项目中，创建 `src/main/resources/plugin.yml`：

```yaml
name: PassExample
version: '1.0.0'
main: example.PassExample
depend: [CaterLibs]
commands:
  passlevel:
    description: 查看自己的通行证等级
```

在 `src/main/java/example/PassExample.java` 中，先检查等级服务是否可用，再检查玩家数据是否加载完成。这样就不会把刚进服的玩家误显示为 0 级。

```java
package example;

import cn.miaomc.caterlibs.CaterLibs;
import cn.miaomc.caterlibs.levels.Levels;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class PassExample extends JavaPlugin {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("请在游戏内使用此命令。");
            return true;
        }

        Player player = (Player) sender;
        Levels levels = CaterLibs.levels();
        if (levels == null) {
            player.sendMessage("通行证服务暂不可用。");
        } else if (!levels.isLoaded(player)) {
            player.sendMessage("通行证数据正在加载，请稍后再试。");
        } else {
            player.sendMessage("你的通行证等级：" + levels.getLevel(player));
        }
        return true;
    }
}
```

示例允许等级服务缺席。如果你的插件必须依赖某个实现才能运行，请把该插件的名称也加入 `depend`。需要优先加载某个可选实现时，使用 `softdepend`。

## 服务速查

[所有服务入口](src/main/java/cn/miaomc/caterlibs/CaterLibs.java) 都会查询当前注册的实现。没有可用实现时返回 `null`，请在使用时查询，避免长期缓存服务实例。

| 入口 | 用途 | 调用约定 |
| --- | --- | --- |
| [`CaterLibs.levels()`](src/main/java/cn/miaomc/caterlibs/levels/Levels.java) | 查询等级、增加经验、推进任务 | 在主线程操作在线玩家。调用 `trigger` 前检查 `isLoaded`，返回值是推进的任务数。 |
| [`CaterLibs.economy()`](src/main/java/cn/miaomc/caterlibs/economy/Economy.java) | 查询余额、存取款、转账 | 金额使用最小货币单位。`cached` 返回 `null` 时不能当作余额为零。 |
| [`CaterLibs.shouts()`](src/main/java/cn/miaomc/caterlibs/shout/Shouts.java) | 邀请玩家加入当前对局 | 主线程调用。`inviteRoom` 返回 `true` 表示请求已提交。 |
| [`CaterLibs.reports()`](src/main/java/cn/miaomc/caterlibs/bans/Reports.java) | 请求人工复核、查询旁观状态 | 主线程调用。`notifyCheat` 返回 `true` 表示已发送，不代表有人接单。 |
| [`CaterLibs.history()`](src/main/java/cn/miaomc/caterlibs/bans/PunishmentHistory.java) | 查询近期踢出和封禁记录 | 阻塞查询，只能在工作线程调用。 |
| [`CaterLibs.diting()`](src/main/java/cn/miaomc/caterlibs/diting/Diting.java) | 查询违规分数、申请临时豁免 | 在玩家所属线程调用，时长单位为 tick。 |
| [`CaterLibs.sworder()`](src/main/java/cn/miaomc/caterlibs/security/Sworder.java) | 在传送前通知服务、授权单次拾取 | 主线程调用。拾取许可仅适用于指定玩家和物品。 |
| [`CaterLibs.defender()`](src/main/java/cn/miaomc/caterlibs/security/Defender.java) | 异步查询玩家信誉 | 结果为空表示未知或已过期。 |

经济服务的存取款操作异步完成。发放物品前先确认 `Change.ok()`；如果操作使用了幂等键，还要检查 `Change.replayed`，避免重复发货。回调中需要操作玩家或世界时，先切回相应的游戏线程。

## 让其他插件识别同一场对局

如果一个世界同时承载多场对局，世界名就无法唯一标识一局游戏。请为每一局生成新的场次 ID，并让以下接口共用这个 ID：

- [`InviteRoomProvider`](src/main/java/cn/miaomc/caterlibs/shout/InviteRoomProvider.java)：加入前再次核对场次、队伍和容量。邀请已过期或房间已满时返回 `false`，不要把玩家分配到另一局。
- [`ReportArenaProvider`](src/main/java/cn/miaomc/caterlibs/bans/ReportArenaProvider.java)：管理旁观者的进入和退出。旁观者不占参赛席位，退出时清理临时状态。
- [`VisionArenaProvider`](src/main/java/cn/miaomc/caterlibs/diting/VisionArenaProvider.java)：提供队伍和地图信息。非参赛玩家返回 `INACTIVE`，返回 `null` 则使用记分板判断。

将实现了 `InviteRoomProvider` 的对象 `rooms` 注册到 Bukkit。在插件的 `onEnable()` 中调用：

```java
getServer().getServicesManager().register(
    InviteRoomProvider.class, rooms, this, ServicePriority.Normal);
```

## 监听事件

使用 Bukkit 的 `@EventHandler` 监听 [通行证事件](src/main/java/cn/miaomc/caterlibs/levels) 或 [反作弊事件](src/main/java/cn/miaomc/caterlibs/diting)。例如，玩家一次连升多级时，[`PassLevelUpEvent`](src/main/java/cn/miaomc/caterlibs/levels/PassLevelUpEvent.java) 只触发一次。用 `event.getToLevel() - event.getFromLevel()` 计算实际提升的级数。

## 许可证

[MIT](LICENSE)
