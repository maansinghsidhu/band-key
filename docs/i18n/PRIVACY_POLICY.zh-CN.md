# 隐私政策 — BandKey (`com.northfield.bandkey`)

**生效日期：** 2026年12月28日  
**开发商：** Northfield Software LTD (开发者：Maani Singh)  
**注册地址：** 89 Queens Head Road, Birmingham, UK  
**联系邮箱：** `maanindersinghsidhu@gmail.com`

## 1. 离线优先与零强制账号
BandKey 的核心 FCC 考试演练、矢量电路图、频段规划图集、偶极子/驻波比计算器以及每日小测验通知均使用 Room 和 Android DataStore 在您的设备上 100% 本地运行。学习无需创建账号或连接互联网。

## 2. 可选的 Google 登录与 Cloud Firestore 同步
如果您在设置中选择登录 Google 账号以在多台设备间同步您的考试尝试、薄弱子元素、AI 导师笔记以及保存的天线构建：
- 认证通过 Google Credential Manager 和 Firebase Authentication（`fleet-04-maani`，租户 `band-key-vwwzu`）进行处理。
- 同步的记录严格存储在 Cloud Firestore（`band-key`）中您的私有用户文档（`/users/{uid}/...`）下。
- 我们绝不会向广告商或第三方数据经纪人出售、出租或共享您的个人数据。

## 3. 可选的 Gemini AI RF 概念导师
当您点击**咨询 Gemini RF 导师**时，仅会将所选的公开 FCC 试题文本、子元素代码和电路图标题发送至 Firebase AI Logic（`gemini-2.5-flash`）以生成 RF 解释。AI 提示词中不包含任何个人身份信息。

## 4. 支付与 Google Play 计费
订阅和永久解锁由 Google Play 计费直接处理。Northfield Software LTD 绝不会接收或存储您的信用卡或银行账户详细信息。

## 5. 权限与数据删除
BandKey 请求零敏感运行时权限（无相机、位置、麦克风或联系人）。通知权限（`POST_NOTIFICATIONS`）对于每日测验操作完全是可选的。您可以随时登出、导出/删除本地学习记录，或通过发送邮件至 `maanindersinghsidhu@gmail.com` 请求删除云端记录。
