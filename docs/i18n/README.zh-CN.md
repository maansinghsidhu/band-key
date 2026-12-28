# BandKey — 战术射频现场手册 &amp; FCC 业余无线电考试备考

**BandKey**（`com.northfield.bandkey`）是由 **Northfield Software LTD** 开发的一款 100% 离线优先的业余无线电考试工作簿、交互式矢量电路图训练器、偶极子/馈线计算器以及 ITU/ARRL 频段规划图集。

## 主要功能

### 丰厚的免费版（100% 离线、零广告、零强制登录）
- **完整的初级、中级与高级考试演练**：采用 NCVEC 公共题库，运用莱特纳记忆法进行薄弱子元素间距加权演练。
- **交互式电路图检查器**：矢量 RLC 谐振、π 型匹配、NPN 共射极、桥式整流器、低通滤波器及定向驻波比耦合器图解，支持点击检查元件角色。
- **交互式频段规划频谱直尺**：可触摸滑动的 160m–70cm 频谱直尺，支持按执照级别、模式（CW、数据/FT8、SSB、FM）及频率搜索过滤。
- **偶极子 &amp; 馈线实验室**：半波长（`468 / f_MHz`）与 1/4 波长（`234 / f_MHz`）几何形状可视化器，集成 RG-58、RG-8X、RG-213、LMR-400 及 450 欧姆对称馈线衰减 + 驻波比失配 ERP 计算。
- **每日 FCC 无线电考题通知**：无需打开应用，直接在安卓通知栏中回答 A/B/C/D 选项。
- **纯文本、CSV 及 JSON 备份**：具备公式注入防护的可携式学习日志。

### BandKey Pro (Google Play 计费)
- **Gemini 2.5 Flash RF 概念导师**：结构化现场比对、分步欧姆/分贝数学计算以及错题记忆窍门。
- **可打印的 PDF 诊断数据包**：通过 Android 分享表单导出子元素准备情况和偶极子构建规格书。
- **可选的多设备云端同步**：租户隔离的 Google 登录 + Cloud Firestore 备份。
- **自定义薄弱考点演练生成器**：专门针对低于 74% FCC 及格线的子元素进行强化训练。

## 从源码构建 (GitHub Actions / Gradle)
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## 隐私
请阅读我们的完整[隐私政策](PRIVACY_POLICY.md)或访问 `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#band-key`。
