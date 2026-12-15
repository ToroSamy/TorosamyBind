# TorosamyBind

[![Release](https://img.shields.io/github/v/release/ToroSamy/TorosamyBind?display_name=tag&sort=semver)](https://github.com/ToroSamy/TorosamyBind/releases)
[![License](https://img.shields.io/github/license/ToroSamy/TorosamyBind)](LICENSE)

基于 NBT 的物品灵魂绑定插件：把物品绑定到某位玩家后，绑定信息写进物品自身的 NBT，物品一旦流失，其他人既拿不走也用不了。

TorosamyBind 不依赖数据库，也不记录额外的数据文件。绑定关系只保存在物品的 `CustomData`（NBT）中，因此物品被复制、掉落、放入箱子时绑定信息会跟着一起走，重启服务器也不会丢失。

## 功能特性

- **物品级绑定**：`/bind` 对主手物品绑定或解除绑定，无需额外指令与菜单。
- **NBT 存储**：主人名写入物品 NBT 的 `ownerName` 标签，与物品本身同生共死，不占用任何插件数据文件。
- **防止转移**：非主人拾取、在物品栏中点击、以及绑定者本人丢弃都会被拦截，避免绑定物品被带走或反复流转。
- **盔甲架保护**：手持已绑定物品与盔甲架交互会被拦截，防止借盔甲架更换、取出绑定物品。
- **查询主人**：`/bind owner` 查看主手物品绑定的主人。
- **OP 例外**：管理员（OP）可以正常拾取与操作绑定物品，方便处理误绑与回收。
- **提示文本全可自定义**：所有玩家可见文本位于 `lang.yml`，支持 `&` 颜色代码与 PlaceholderAPI 变量。

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 服务端 | Paper（`api-version: 1.13`；编译基于 paper-api 26.3 与 NMS `CustomData`，建议使用较新的 Paper 版本） |
| 前置插件 | [TorosamyCore](https://github.com/ToroSamy/TorosamyCore)（**必需**，缺少时插件无法启动） |
| 传递前置 | [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/)（TorosamyCore 的硬前置，必须一并安装） |
| Java | 构建需要 JDK 25 |

## 下载

前往 [Releases](https://github.com/ToroSamy/TorosamyBind/releases) 下载最新版本的 `TorosamyBind-x.y.z.jar`。
**不要**使用仓库页面上的 “Source code” 压缩包，那是源码，不是可用的插件。

## 安装

1. 将 `PlaceholderAPI`、`TorosamyCore`、`TorosamyBind` 的 jar 放入服务端的 `plugins/` 目录。
2. 启动服务器。首次启动后会在 `plugins/TorosamyBind/` 生成 `lang.yml`。
3. 按需修改提示文本，执行 `/bind reload` 生效，无需重启服务器。

## 指令

主指令为 `/bind`。

| 指令 | 说明 | 所需权限 |
| --- | --- | --- |
| `/bind` | 主手物品未绑定时绑定给执行者；已绑定且执行者是主人时解除绑定 | `torosamybind.use` |
| `/bind owner` | 查看主手物品绑定的主人 | `torosamybind.look` |
| `/bind reload` | 重载 `lang.yml` | `torosamybind.reload` |

说明：

- `/bind` 与 `/bind owner` 需要主手持有物品；主手为空时静默返回，不会提示。
- 对已绑定物品执行 `/bind`：主人会解除绑定并收到提示；非主人只会收到「您不是该物品的主人」。
- 指令基于 Cloud 注解注册，因此没有在 `plugin.yml` 中单独声明 `commands` 节点。

## 权限

| 权限节点 | 说明 | 默认 |
| --- | --- | --- |
| `torosamybind.use` | 使用 `/bind` 绑定/解绑 | 仅 OP |
| `torosamybind.look` | 使用 `/bind owner` 查询主人 | 仅 OP |
| `torosamybind.reload` | 使用 `/bind reload` 重载配置 | 仅 OP |

以上权限均未在 `plugin.yml` 中声明，默认仅 OP 拥有。请使用 LuckPerms 等权限插件分配，例如：

```
/lp group admin permission set torosamybind.reload true
/lp group default permission set torosamybind.use true
/lp group default permission set torosamybind.look true
```

## 工作机制

绑定关系保存在物品 NBT 的 `ownerName` 标签中，插件在以下时机校验：

| 场景 | 行为 |
| --- | --- |
| 绑定者丢弃已绑定物品 | 取消丢弃（绑定者无法丢出自己的绑定物品） |
| 非主人拾取已绑定物品 | 取消拾取（OP 例外） |
| 非主人在物品栏中点击已绑定物品 | 取消操作并提示「您不是该物品的主人」（OP 例外） |
| 手持已绑定物品与盔甲架交互 | 取消交互（OP 例外，主人同样会被拦截） |

补充说明：

- 绑定信息随物品本身存在，因此**复制物品会连同主人一起复制**（切换创造模式取出物品、结构方块等），需要自行管控复制途径。
- 玩家死亡掉落时物品仍保留绑定，其他人无法捡起，只有主人与 OP 可以取回。
- 卸载插件后 NBT 中的 `ownerName` 依然保留，重新安装后绑定关系立即恢复。

## 配置文件

### `lang.yml`

所有玩家可见文本都在此配置，支持 `&` 颜色代码；带玩家上下文的提示会被 PlaceholderAPI 解析，可使用 `%player_name%` 等变量。

```yaml
reload-message: "&b[服务器娘]&a插件 &eTorosamyBind &a重载成功喵~"

# 绑定成功，%player_name% 为执行者
bind-success: "&b[服务器娘]&a成功绑定玩家 &e%player_name%"
# 解绑成功，%player_name% 为执行者
unbind-success: "&b[服务器娘]&a成功解除 &e%player_name% &a的绑定"

# 尝试操作他人绑定物品时
not-owner: "&b[服务器娘]&c错误 您不是该物品的主人"
# 主手物品没有任何绑定
no-owner: "&b[服务器娘]&a该物品还没有任何玩家绑定"
# /bind owner 的输出，{owner} 会被替换为主人名
show-owner: "&b[服务器娘]&a该物品主人: {owner}"
```

占位符：

| 占位符 | 含义 |
| --- | --- |
| `%player_name%` | 执行指令的玩家名（由 PlaceholderAPI 提供） |
| `{owner}` | 物品绑定的主人名，仅在 `show-owner` 中生效 |

> 仓库中默认的 `lang.yml` 还带有一个 `prevent-take` 键，当前版本未使用，插件保存配置后会被移除。

## 常见问题

**Q：绑定后可以给同队玩家使用吗？**
不可以。非主人拾取、点击该物品的操作都会被取消，只有主人在指令层面解绑后物品才会恢复自由状态。OP 是唯一例外。

**Q：为什么主人丢弃物品也会被拦截？**
绑定物品被设计为「跟人走」，丢弃会被其他玩家（包括误触）接触。需要转移请先用 `/bind` 解除绑定。

**Q：能用漏斗把箱子里的绑定物品抽出来吗？**
可以。插件只拦截玩家侧的拾取、点击、丢弃与盔甲架交互，红石物流（漏斗、投掷器、漏斗矿车等）不在拦截范围内；存放绑定物品时请避开会被自动抽取的容器。

**Q：`/bind` 没有任何反应？**
说明主手没有物品。另外确认执行者拥有 `torosamybind.use`，权限缺失时由 TorosamyCore 统一提示「没有权限」。

**Q：不小心把物品绑给了别人怎么办？**
OP 可以直接拾取并处理该物品；也可以让主人登录后自行执行 `/bind` 解除。需要强制解绑时，清除物品 `CustomData` 中的 `ownerName` 标签即可。

**Q：换服或跨服同步会丢绑定吗？**
不会。绑定信息在物品 NBT 中，跟随物品数据一起同步。

## 开源协议

本项目使用 [GPL-3.0](LICENSE) 协议开源。
