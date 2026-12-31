# MMD 玩家模型支持（NekoAug）

## 用法

1. 把模型放到游戏目录下的 `mmd/` 里（默认路径 `<gameDir>/mmd/model.pmx`）：
   - `D:\pcl2\.minecraft\mmd\model.pmx`
   - 动作文件可选：`D:\pcl2\.minecraft\mmd\anim.vmd`（同一目录）
2. 进游戏 → ClickGUI → `RENDER` → **MMD** → 打开模块。
3. 模块设置：
   - `ModelPath`：PMX 文件绝对路径（默认 `<gameDir>/mmd/model.pmx`）
   - `AnimationPath`：VMD 文件路径（可空；相对路径以模型目录为基准）
   - `Scale`：整体缩放（默认 0.09，PMX 单位 → 方块）
   - `OffsetY`：上下偏移
   - `AnimationSpeed` / `Loop`：动作播放速度与循环
4. 关掉模块即恢复原版玩家模型。

## 已实现

- `net.nekoaug.mmd.PmxParser`：PMX 2.0 / 2.1 解析（头部、顶点 + BDEF1/2/4 + SDEF/QDEF 权重、三角面、贴图表、材质、骨骼；骨骼附加字段的两种常见 flag 方案会自动试探，取能完整解析的一种）。
- `net.nekoaug.mmd.VmdAnimation`：VMD 解析（骨骼通道：帧号、位置、旋转四元数），按帧线性插值位置 + 四元数 slerp。
- `net.nekoaug.mmd.MmdModel`：rest 骨架 → 每帧骨骼世界矩阵 → 蒙皮矩阵（`world * inverse(rest)`）→ CPU 蒙皮顶点/法线。
- `net.nekoaug.mmd.MmdRenderer`：按材质分批用 `Tessellator` 绘制，支持贴图/纯色、透明度、双面（`doubleSided` 关闭背面剔除）、按法线做基础明暗。
- `net.nekoaug.mmd.MmdTextureCache`：从磁盘读 PNG → `DynamicTexture` → 绑定。
- 模块 `net.nekoaug.modules.render.MmdPlayerModel`（RENDER 分类），挂接点 `RenderPlayer.doRender` 首行。

## 尚未实现（后续）

- IK、物理刚体/关节、モーフ（表情/顶点变形）、材质 toon/sphere（スフィア）贴图。
- 骨骼 flag 布局是按规范推测 + 嗅探，**还没有用真实 PMX 验证过**；拿到样本后可据实校准。
- 动画只做了骨骼通道（相机/灯光/表情通道忽略）。
- 顶点变换在 CPU（大模型每帧开销较高，后续可换 VBO/着色器）。

## 自测

`tools/MmdSelfTest.java`（构造最小 PMX/VMD 做往返 + 蒙皮 + 采样断言）：

```
D:\pcl2\JAVA\zulu8.94.0.17-ca-fx-jdk8.0.492-win_x64\bin\javac.exe -proc:none -cp target\classes -d tools\out tools\MmdSelfTest.java
D:\pcl2\JAVA\zulu8.94.0.17-ca-fx-jdk8.0.492-win_x64\bin\java.exe -cp "target\classes;tools\out" MmdSelfTest
```

期望输出 `22 ok, 0 failed`。

## 贴图排查工具

`-Dnekoaug.texprobe=textures/entity/arrow.png` 启动时打印：

```
[TexProbe] minecraft:textures/entity/arrow.png loaded=true textureClass=SimpleTexture classpathImage=32x32
```

`TextureManager` 现在有两条兜底：资源包解析失败时从类路径 `/assets/<domain>/<path>` 直接读图上传；OptiFine 随机实体/自定义 GUI 贴图指向不存在的文件时回退原始路径。
