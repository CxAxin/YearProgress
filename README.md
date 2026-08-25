# YearProgress · 年度进度小部件

<div align="center">

**一个 Android 桌面小部件，告诉你「今年已经过去百分之多少」。**

</div>

参考 Telegram 频道 `YearProgress` 的视觉风格，用纯 Canvas 自绘实现：

- 🟦 **玻璃拟态（Glassmorphism）皮肤**：半透明磨砂卡片浮在你的壁纸上，白色文字 + 细边框 + 左上高光，iPhone 风质感
- 📅 **12 个方块 = 12 个月**：已过月份亮白实块、当前月绿色斜纹 `///`、未来月份低透明
- 🔢 **超大百分比**：一眼看清今年进度（如 `58%`）
- 🌗 **深色模式自适应**：卡片半透明，深色 / 浅色壁纸都自然融合，不再「白底割裂」
- 🔄 **每 30 分钟自动刷新**，跨天 / 调时间 / 跨时区立即更新，点一下也能立刻刷新
- 🛠 **零第三方资源**：所有图形都是代码画的，包体干净

---

## 直接下载

不想编译？已打包好可直接安装的 APK：

- 📦 **[YearProgress.apk](https://github.com/CxAxin/YearProgress/releases/download/v1.0.0/YearProgress.apk)**（GitHub Release v1.0.0）

下载后手机开启「安装未知应用」权限即可安装（见下方「装到手机」）。

---

## 效果

<p align="center">
  <img src="screenshot.png" width="70%" alt="YearProgress 玻璃拟态小部件预览">
</p>

> 实际效果：半透明磨砂玻璃卡片浮在桌面壁纸上，白色文字始终清晰，当前月份用绿色斜纹标记。

---

## 使用教程

B 站视频（怎么把它放到手机桌面、安装与使用）：

- 📺 [YearProgress 使用教程](https://www.bilibili.com/video/BV1Tvh56eEtX/?share_source=copy_web&vd_source=3dd60b9c55eccb67906da1dfb00eb90c)

---

## 一分钟快速上手

> 电脑已装 JDK 17 + Android SDK 的同学直接看 [第二节](#二编译) 即可。

### 1. 装 JDK 17

1. 打开 https://adoptium.net/temurin/releases/?version=17
2. 选 **Windows x64** 的 **JDK 17 - LTS**
3. 下载 `.msi` 安装包（约 180MB）
4. 双击安装，**安装向导里勾上这两项**：
   - ☑ `Set JAVA_HOME variable`
   - ☑ `Add to PATH`
5. 装完打开新的命令行窗口（Win+R 输入 `cmd` 回车），输入 `java -version` 验证

### 2. 装 Android SDK（不装 Studio）

**方案 A（推荐·全自动）**：直接双击本目录的 `setup_sdk.bat`，脚本会：
- 自动下载 cmdline-tools（150MB）
- 自动解压到 `C:\Android\Sdk\cmdline-tools\latest\`
- 自动设置系统环境变量 `ANDROID_HOME=C:\Android\Sdk`
- 自动装好 `platforms;android-34`、`build-tools;34.0.0`、`platform-tools`

**方案 B（手动）**：
1. 浏览器打开 https://developer.android.com/studio#command-line-tools-only
2. 下载 `commandlinetools-win-*.zip`（约 150MB）
3. 解压到 `C:\Android\Sdk\cmdline-tools\latest\`（保证 `latest\bin\sdkmanager.bat` 路径存在）
4. 系统属性 → 高级 → 环境变量 → 新建系统变量 `ANDROID_HOME` = `C:\Android\Sdk`
5. 把 `%ANDROID_HOME%\platform-tools` 加到 `Path`

### 3. 编译

装好后，**双击 `build.bat`**，第一次会下载 Gradle 8.2 + Android Gradle Plugin + 依赖库，大约 5-10 分钟（取决于网速）。

成功后输出：
```
APK 位置: ...\app\build\outputs\apk\debug\app-debug.apk
```

### 4. 装到手机

1. 把 `YearProgress.apk` 拷到手机（微信文件传输助手 / USB / 网盘都行）
2. 手机文件管理里点这个 apk → 同意「允许安装未知来源」→ 安装
3. 桌面长按空白处 → 小组件 → 找到 **"YearProgress · 年度进度"** → 拖到桌面
4. **完工！** 🎉

> 完整操作演示也可以看 [B 站视频教程](https://www.bilibili.com/video/BV1Tvh56eEtX/?share_source=copy_web&vd_source=3dd60b9c55eccb67906da1dfb00eb90c)。

---

## 怎么改样式

打开 `app/src/main/java/com/xhs2wx/yearprogress/YearProgressRenderer.kt`，顶部有带中文注释的参数：

| 想改什么 | 在哪改 | 当前值 |
|---------|--------|--------|
| 主色（当前月斜纹绿） | `stripeColor` | `#3DDC84` |
| 已过方块颜色 | `passedColor` | 白色 `0xFFFFFFFF` |
| 未过方块颜色 | `futureColor` | 白色低透明 |
| 玻璃卡片底色 | `glassFill` | `0xCC1C1C1E`（半透明深灰） |
| 玻璃卡片边框 | `strokeColor` | 白色低透明 |
| 方块圆角 | `blockRadius` | `blockW * 0.22f` |
| 百分比字号 | 自适应（取宽度约束 20% 与可用高度较小值） | — |
| 副标题文字 | `YearProgressRenderer.kt` 里 `subtitle` | "8月1日 · 今年已过 213 天 · 还剩 152 天" |
| 标题文字 | 同文件 `今年已经过去` | — |

改完双击 `build.bat` 重新编译，把新 APK 覆盖装到手机即可。

想换整套风格（比如改成渐变炫彩 / 圆环进度）？整段 `render()` 就是画布逻辑，替换即可。

---

## 项目结构

```
YearProgress/
├── build.bat               ← 双击编译
├── setup_sdk.bat           ← 一键装 Android SDK
├── install.bat             ← 连数据线一键装到手机（需本机有 SDK）
├── clean.bat               ← 清理构建产物
├── gradlew.bat             ← Gradle 启动脚本
├── gradle/wrapper/         ← Gradle Wrapper（含 gradle-wrapper.jar）
├── app/
│   ├── build.gradle        ← app 模块构建配置
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/xhs2wx/yearprogress/
│       │   ├── YearProgressWidget.kt       ← 小部件主类（生命周期 / 刷新）
│       │   ├── YearProgressRenderer.kt     ← Canvas 绘制（所有视觉都在这里）
│       │   └── WidgetUpdateWorker.kt       ← WorkManager 定时刷新
│       └── res/
│           ├── layout/year_progress_widget.xml
│           ├── drawable/ic_launcher.xml
│           ├── drawable/widget_background.xml
│           ├── drawable-night/widget_background.xml   ← 深色模式背景
│           ├── values/{colors,strings,themes}.xml
│           └── xml/{year_progress_widget_info,backup_rules,data_extraction_rules}.xml
├── LICENSE                 ← MIT
└── README.md
```

---

## 常见问题

**Q：编译时 Gradle 下载慢/失败？**
A：配置国内镜像，在用户目录的 `.gradle/init.d\init.gradle` 里加：
```groovy
allprojects {
    repositories {
        maven { url 'https://maven.aliyun.com/repository/google' }
        maven { url 'https://maven.aliyun.com/repository/public' }
    }
}
```

**Q：装到手机后小部件不显示？**
A：手机设置 → 应用 → YearProgress → 自启动 / 后台运行都打开。MIUI / HarmonyOS 经常默认限制后台，导致小部件不刷新。

**Q：深色模式下卡片还是白底？**
A：不会了——本版卡片是半透明的，任意壁纸都自然融合。若仍见白底，长按旧小部件移除、重新拖一个。

**Q：想做成 5x3 大尺寸？**
A：编辑 `app/src/main/res/xml/year_progress_widget_info.xml`，改 `targetCellWidth` `targetCellHeight`；用户拖到桌面时也能手动调大小（`resizeMode="horizontal|vertical"` 已开）。

**Q：怎么添加点击事件？**
A：编辑 `YearProgressWidget.kt` 里 `updateWidget()` 末尾的 `views.setOnClickPendingIntent()`，把 `R.id.widget_root` 换成别的 ID，Intent 指向你的 Activity / 网址 / 别的 App。

---

## 技术栈

- **Kotlin** 1.9.22 + **Android Gradle Plugin** 8.2.2
- **compileSdk** 34 / **minSdk** 24 (Android 7.0+)
- **WorkManager** 2.9.0（定时刷新）
- 纯 Canvas 自绘，无第三方图片资源

## License

[MIT](LICENSE) © 2026 CxAxin
