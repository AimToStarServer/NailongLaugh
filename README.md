# 奶龙大笑 NailongLaugh

将「奶龙捧腹大笑」加入到 Minecraft 中，效果见下：

![预览](images/nailonglaugh_preview.gif)

演示中使用的皮肤为 [https://namemc.com/skin/e450f20336abd8fe](https://namemc.com/skin/e450f20336abd8fe)。

## 支持的版本

> **此模组为客户端模组，安装在服务端无效**

| Minecraft | Fabric | NeoForge | Forge |
|:---------:|:------:|:--------:|:-----:|
| 26.3      | ✅     | ✅       | ❌    |
| 26.2      | ✅     | ✅       | ❌    |
| 26.1.x    | ✅     | ✅       | ❌    |
| 1.21.1    | ✅     | ✅       | ❌    |
| 1.20.1    | ✅     | ❌       | ✅    |

## 触发方法

默认按键为`N`，可在按键绑定中更改。

## 配置项说明

`config/nailonglaugh.json`：

```json
{
  "syncEnabled": true
}
```

若 `syncEnabled` 为 `true`，则在动画触发时会将动画同步至附近的玩家，即允许别人看到你的大笑动画（前提是别人也安装了此模组），若为 `false`，则不进行同步。

部分服务端**可能**会拦截此类功能，如果遇到问题，请将此项设置为 `false`，或者联系你的服主。具体参见 [`LaughBeacon.java`](src/main/java/org/aimtostar/nailonglaugh/client/LaughBeacon.java) 等相关代码。

## 下载

[Modrinth](https://modrinth.com/mod/nailonglaugh)

[CurseForge](https://www.curseforge.com/minecraft/mc-mods/nailonglaugh)

## LICENSE

[MIT](LICENSE)
