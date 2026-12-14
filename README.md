# CaterLibs 1.1.0

玩法插件只需引用 CaterLibs，就能上报任务、请求举报复核、查询余额和调用谛听。公共库只提供接口、事件和共享类型；数据库、网络通信和调度仍由各业务插件负责。

## 整套升级

这是一次不保留旧 Java API 的迁移。停服后备份原插件、配置、玩家数据和数据库，移走同名旧 JAR，按服务器角色替换，再重启。不要用热重载混用两套类。未纳入本包的自有插件若直接引用过旧 API，也要迁移后重新编译。

- **Bukkit / Spigot / Paper**：所有使用新版插件的子服都放入 `CaterLibs-1.1.0.jar`。从 `providers/` 按原用途选装 CaterBans、CaterLevels、CaterEconomy、Diting、CaterShout 和 CaterSworder；从 `bukkit/` 选装独立插件 CaterSlots、CaterChatColor；从 `games/` 只取本服原有的玩法插件。各插件自身的 MC 版本、Java 版本和其他依赖要求仍然有效，不能把整包丢进一个服。MLGRush 使用项目配套的 PandaSpigot 1.8.8；普通 PaperSpigot 1.8.8 缺少它使用的 World.spawn 重载。
- **BungeeCord**：从 `providers/` 取与子服完全相同的 CaterBans、CaterLevels、CaterShout JAR（按已启用的功能选择），从 `proxy/` 选装仅代理使用的 CaterDefender、CaterBCTAB 和 CaterStaff，不装 CaterLibs。
- **恢复旧版本**：同时换回原来的提供方和调用方。已有业务数据仍由原插件读取，不用导入公共库。

### 版本与启动提示

- 1.1.0：CaterLibs、CaterShout、CaterSworder。CaterSworder 仍需单独安装 PacketEvents。
- 1.0.1：CaterChatColor、CaterSlots、MiaoLobby、CaterTokenShop、NoahArk、MLGRush。
- 1.1.1：Diting、CaterEconomy、CaterLevels、CaterStaff、CaterBCTAB。
- CaterDefender 3.6.1、CaterBans 1.2.4、DeathRun 3.0.1、MiaoSkyCore 0.1.1。

Diting 启动后会在控制台逐行显示谛听字标。需要精简日志时，在 `plugins/Diting/config.yml` 顶层设置 `startup-animation: false`，下次启动仍会输出版本、服务端、检查数和档案。

### 方舟和天工

请从同一份 1.1.0 套件取出公共库和业务插件。方舟用 `games/NoahArk.jar`（插件版本 `1.0.1`），天工用 `games/MiaoSkyCore-0.1.1.jar`。两服使用 `providers/CaterEconomy-1.1.1.jar`，保留各自的货币 ID、存储和表前缀。经济插件会按需补建操作回执表和银行幂等键索引。独立的 TianGongTech 沿用原 JAR，不在包内。举报两端用 CaterBans 1.2.4。

打包基线：方舟取自 2026-12-07 正式服构建目录的源码，维护在 `bg/NoahArk-release/`，本机用其 `mkjar.ps1` 编译。天工用 `bg/_wt/msc-release/`（redo-1203，基线 2692f1a）。不要改用旧的 `bg/NoahArk/`、`bg/MiaoSkyCore/` 产物。构建各插件后从 CaterLibs 目录运行 `python package.py`（需要 PyYAML）。今后线上有修改时，先重新核对部署包与构建目录，再更新打包基线。

## 举报传送

代理和目标服使用同一 CaterBans 版本、MySQL 库和表前缀，且玩家 UUID 一致。初始化需有建表权限；短期授权存在 `<表前缀>report_visits`。后端保持 `settings.proxy-signal: true`，代理 `report.yml` 开启 `enabled`。谛听复核还需开启 `diting-enabled` 和子服 `vision.yml` 中的 `evidence.caterbans-report.enabled`。

给管理员代理权限 `caterbans.reportadmin`。点击举报或执行 `/reporttp <编号>`，目标服确认接收后，管理员切换旁观并定位到目标附近。再次执行同一指令重新定位；`/reportleave` 退出并释放举报单，`/bccrban <编号> none` 无违规结案。跨服返回原服，同服恢复原位置和模式。

旁观期间，CaterBans 向其他玩家隐藏管理员实体和原生 TAB 条目，抑制进退服消息，并为 CaterBCTAB 的默认隐藏权限提供状态。另有自制 TAB、全服列表或入服广播时，发布前也要过滤 `reports.isObserving(player)`，尤其不能自行向普通客户端发旁观者资料。进入和退出旁观时，CaterBans 向谛听申请 20 tick 移动豁免；如果装有 CaterSworder，还会通知它更新传送前的位置记录。

## 编译与调用

在 CaterLibs 项目执行 `mvn install`。使用 Java 8 字节码；玩法插件只在编译时引用库，不要打入自己的 JAR，也不要重定位类名。

```xml
<dependency>
  <groupId>cn.miaomc</groupId>
  <artifactId>caterlibs</artifactId>
  <version>1.1.0</version>
  <scope>provided</scope>
</dependency>
```

```yaml
# 玩法插件的 plugin.yml
depend: [CaterLibs]
softdepend: [CaterLevels, CaterBans, CaterEconomy, Diting, CaterSworder, CaterShout]
```

服务由 Bukkit ServicesManager 管理。服务不存在或已停用时，入口返回 null。不要在静态字段里长期保存服务实例。对于必须存在的业务插件，把对应名称移入 depend。

```java
import cn.miaomc.caterlibs.CaterLibs;
import cn.miaomc.caterlibs.levels.Levels;

// 在主线程收到胜利事件后，按玩家推进一次 CUSTOM 任务
Levels levels = CaterLibs.levels();
if (levels != null && levels.isLoaded(player)) {
    levels.trigger(player, "bedwars_win", 1);
}
```

| 入口 | 用途 |
| --- | --- |
| `CaterLibs.levels()` | 本服在线玩家的任务、等级、经验、补领卡和占位符。数据尚未加载时延后上报；已加载时返回 0 不等于失败。 |
| `CaterLibs.economy()` | `ready` 检查货币，`cached` 返回内存余额或 null。金额使用最小单位。异步 `deposit` / `withdraw` 要检查 `Change.ok()`，成功后再发货；操作 Bukkit 前切回主线程。 |
| `CaterLibs.diting()` | 在玩家所属线程调用 `exempt`、`exemptCheck`、`expectVelocity`、`score`、`categoryScores`、`visionFit` 等。原生检查工厂涉及谛听内部类型，仍在谛听内通过 `DitingPlugin.checkRegistry().register(...)` 注册。 |
| `CaterLibs.reports()` | 主线程调用 `notifyCheat(player, reason)` 请求人工复核。原因使用不超过 100 字的纯文本。true 表示已发送，不代表已接单。用 `isObserving` 判断举报旁观。 |
| `CaterLibs.history()` | 仅工作线程调用 `recentRemovals(name, uuid, sinceMillis)`，读取最近 50 条记录中时间窗口内的踢出和封禁。 |
| `CaterLibs.sworder()` | 传送前调用 `prepareTeleport(player)`；远程拾取前调用 `allowPickup(player, item)`。只在主线程使用。 |
| `CaterLibs.defender()` | 异步 `reputation(uuid)`。由子服 Sworder 已有的 Defender 只读连接提供；未配置时无此服务，过期或未知时结果为空。 |
| `CaterLibs.shouts()` | `inviteRoom(host, message)` 发起邀请，返回 true 表示请求已提交。冷却、次数和广播由代理处理。 |

事件包：`cn.miaomc.caterlibs.levels`（经验、升级、奖励、任务完成和领取），`cn.miaomc.caterlibs.diting`（处罚、回拉和视觉判定）。照常使用 Bukkit 的 `@EventHandler`。

## 玩法动作与 Sworder

```java
Sworder guard = CaterLibs.sworder();
if (guard != null) guard.prepareTeleport(player);
player.teleport(destination);
```

传送宽限使用 Sworder 本服配置。远程拾取只允许本玩家对同世界的指定掉落物拾取一次，仅放宽距离判断。许可约 1 秒过期，新许可替换旧许可，离线清除。

## 起床战争等多房间玩法

举报旁观、邀请参赛和反透视分别注册服务，共用一个场次 ID。未注册旁观服务时，普通服只按目标所在世界定位，不能区分共用世界的对局。DeathRun 在 `cn.miaomc.deathrun.game.ReportArenas` 按场次和世界核对，MLGRush 在 `GameManager.ReportArenas` 按同一世界内的对局编号核对。举报管理员不会计入参赛者或公开观战人数。

```java
// 在玩法插件 onEnable 中注册本插件实现的两个服务
getServer().getServicesManager().register(
    ReportArenaProvider.class, reportArenas, this, ServicePriority.Normal);
getServer().getServicesManager().register(
    VisionArenaProvider.class, visionArenas, this, ServicePriority.Normal);
```

- `cn.miaomc.caterlibs.bans.ReportArenaProvider`：`matchId(target)` 返回唯一场次 ID，无有效场次或不允许旁观时返回 null。同一地图开两局、同一房间重开都要换 ID。跨服到达前已经可以查询 `isObserving`，入服时据此跳过自动排队、选队和加入广播。
- `enter(observer, target, matchId)` 再核对场次，只授予该局单向可见性，不分配参赛席位，不发战绩或奖励。返回 false 拒绝进入。模式与传送交给 CaterBans；`leave(observer, disconnecting)` 释放临时状态，即使之前只完成了部分初始化也要能清理。断线时不重新排队。
- `cn.miaomc.caterlibs.diting.VisionArenaProvider`：`side(player)` 返回同一场次 ID、队伍、前缀、颜色和地图排除区。大厅、淘汰者和旁观者返回 `INACTIVE`；null 表示交回记分板判断。不要在这些回调里查询数据库。

### 邀请加入指定场次

1. 代理和目标子服安装同版 CaterShout，目标服安装 CaterLibs。代理 `plugins/CaterShout/config.yml` 的 `invite.room-servers` 填子服名，例如 `[bedwars01]`。留空时保留原来的整服邀请。
2. 玩法插件在主线程注册 `cn.miaomc.caterlibs.shout.InviteRoomProvider`。`matchId(host)` 使用和旁观、透视接口相同的场次标识，房间重开必须换 ID。没有可邀请的场次时返回 null。
3. 点击前后都核对邀请者是否仍在原局。`join(guest, host, matchId)` 必须在同一次操作内复核人数、队伍和入场条件并完成加入。失败返回 false，不得自动匹配到其他房间。多人房间服务器应让刚进服的玩家先停在等待区，避免提前自动分配。

```java
getServer().getServicesManager().register(
    InviteRoomProvider.class, rooms, this, ServicePriority.Normal);

// 玩家也可以直接输入 /yq 留言
Shouts shouts = CaterLibs.shouts();
if (shouts != null) shouts.inviteRoom(host, "来一起守家！");
```

代理发出的点击令牌绑定子服、邀请者、场次和过期时间。跨服时先核对原场次，再等目标服收到玩家入服事件后交给玩法插件。同服加入不需要切服。已有邀请过期、邀请者换局或房间已满时不会改投其他局。
