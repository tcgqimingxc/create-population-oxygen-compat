# Oxygen Popul

Minecraft **1.21.1 / NeoForge** 的配套附加模组：让 **Mekanism 的液态氧**直接作为 **Create Propulsion: Simulated（推进工程：模拟物理）** 普通推进器多方块的氧化剂使用，同时保留原来的推进工程氧化剂。

> 当前目录里放的是**配套模组工程**，不是数据包。原因见下文“为什么不是数据包”。

## 实际效果

多方块推进器的氧化剂槽现在接受以下四种流体：

| 流体 ID | 说明 |
| --- | --- |
| `createpropulsion:oxidizer` | 原来的推进工程氧化剂 |
| `createpropulsion:flowing_oxidizer` | 原来的流动形态 |
| `mekanism:oxygen` | Mekanism 的液态氧（源流体） |
| `mekanism:flowing_oxygen` | Mekanism 的流动液态氧 |

其他流体不会被氧化剂槽接受，例如 `mekanism:hydrogen`、`minecraft:water`。本模组不添加转换配方、新流体、新方块或新物品。

注意：Mekanism 在 1.21.1 中液态氧的流体 ID 是 `mekanism:oxygen`，不是 `mekanism:liquid_oxygen`；气态氧是化学物质注册表中的另一个条目，不在本次修改范围内。

## 为什么不是数据包

原因来自你提供的推进工程 2.2 源码，而不是缺少某个标签：

- `ThrusterBlockEntity.java:88` 的氧化剂槽校验器直接写死了两个流体实例比较：
  `stack.getFluid() == PropulsionFluids.OXIDIZER.get() || stack.getFluid() == PropulsionFluids.FLOWING_OXIDIZER.get()`。
  它不读取流体标签，也不读取 `thruster_fuels`。
- 同一文件第 83 行的 `ThrusterFuelManager.getProperties(...)` 是**燃料槽**的校验器，不是氧化剂槽的校验器。
- 若在数据包里写 `thruster_fuels`，只会改变燃料识别；若写普通流体标签，也不会被上述硬编码比较读取。

因此纯数据包无法让这个槽直接接受第二种流体。本模组用 Mixin 在目标类 `addBehaviours` 的末尾、推进工程原校验器安装结束后，重新给氧化剂槽的 `SmartFluidTank` 安装校验器。新的校验集合正好是原有两个流体 ID 加上两个 Mekanism 液态氧 ID。推进工程源码本身没有改动。

实现入口：

- `src/main/java/dev/oxygenpopul/mixin/ThrusterBlockEntityMixin.java`
- `src/main/java/dev/oxygenpopul/MekanismOxidizerSupport.java`

## 版本与前置

- Minecraft `1.21.1`
- NeoForge `21.1.228` 或更新版本
- Create `6.0.6` 或更新版本
- Mekanism `1.21.1`（模组元数据要求 `mekanism` 存在）
- Create Propulsion: Simulated `1.1.5` 到 `2.2`（模组元数据范围 `[1.1.5,2.3)`）

兼容性验证：

- 使用你提供的 **2.2 源码编译出的目标类**，在 NeoForge 21.1.228、Create 6.0.10、Mekanism 10.7.19.85 的专用服务端中实际加载并运行自测，全部通过。
- 用同样的自测在已安装的 Create Propulsion: Simulated 1.1.5 上复测通过。

## 安装

1. 取得最终 jar：[oxygen-popul-1.0.0.jar](oxygen-popul-1.0.0.jar)；重新构建时产物位于 `build/libs/oxygen-popul-1.0.0.jar`。
2. 将 jar 放进 Minecraft 的 `mods/` 文件夹。因为会改变氧化剂槽的流体校验逻辑，**客户端和服务端都要安装**（单人游戏只需放进实例的 `mods/`）。
3. 确保同时装有上节列出的前置模组，然后启动游戏。
4. 使用普通的 **Thruster**（不是 Ion、Creative 或 Solid Fuel 变体）搭成 2×2×2 或 3×3×3 多方块，接上正常燃料，再向氧化剂槽供应 Mekanism 液态氧。

## 验证方法

自测会在专用服务端启动完成后创建一个普通 Thruster 方块实体，并对其氧化剂槽执行真实 `fill(..., EXECUTE)`：

| 尝试注入的流体 | 期望 | 实测结果 |
| --- | --- | --- |
| `createpropulsion:oxidizer` | 接受 1000 mB | 接受，槽内 1000 mB |
| `createpropulsion:flowing_oxidizer` | 接受 1000 mB | 接受，槽内 1000 mB |
| `mekanism:oxygen` | 接受 1000 mB | 接受，槽内 1000 mB |
| `mekanism:flowing_oxygen` | 接受 1000 mB | 接受，槽内 1000 mB |
| `mekanism:hydrogen` | 拒绝 | 接受量 0 mB |
| `minecraft:water` | 拒绝 | 接受量 0 mB |

日志关键字：`OXYGEN_POPUL_SELFTEST RESULT: PASS`。日志同时确认 Mixin 被应用到 `ThrusterBlockEntity`。

## 重新构建

需要 JDK 21（建议将 `JAVA_HOME` 指向 JDK 21）和可访问 NeoForged Maven 的网络，或者本机已有对应 Gradle 缓存：

```powershell
.\gradlew.bat build
```

输出：`build/libs/oxygen-popul-1.0.0.jar`。

## 边界

- 修改只针对普通 `ThrusterBlockEntity` 的多方块氧化剂槽，不改变燃料列表、推力倍率、消耗倍率、配方或其他推进器。
- 如果推进工程以后改动了 `ThrusterBlockEntity.addBehaviours`、`oxidizerTank` 字段名或 `SmartFluidTank.setValidator`，需要重新验证；当前元数据把兼容上限限定在 `2.3` 之前。

## 许可证

本仓库沿用远程仓库已有的 GNU General Public License v3.0（GPL-3.0-or-later），详见根目录的 `LICENSE`。
