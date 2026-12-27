# 隐私政策 — InkMatrix

**生效日期：** 2026年12月27日  
**开发者：** Northfield Software LTD, 89 Queens Head Road, Birmingham, UK  
**联系邮箱：** maanindersinghsidhu@gmail.com  
**在线政策：** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ink-matrix

## 1. 离线优先与零追踪原则
InkMatrix 在处理服装尺码报价、丝网/刺绣成本计算以及车间工作单/CSV 导出时，默认 100% 离线运行。我们**不展示任何广告**，且**不包含任何第三方广告 SDK 或行为分析追踪器**。

## 2. 本地存储数据
报价单、空白成衣成本、潘通色站预设以及车间工时费率偏好均使用 Android Room 和 DataStore Preferences 安全地存储在您的本地设备上。

## 3. 可选的云端同步与 Google 登录
如果您选择在设置中登录 Google 账号，InkMatrix 将使用 Google Credential Manager、隔离的 Firebase Authentication 租户 (`ink-matrix-bkdes`) 以及专用的 Cloud Firestore 数据库 (`ink-matrix`)，专门用于在 `/users/{uid}/` 路径下备份和同步您自己的报价数据。

## 4. 设计规格 AI 分析 (Gemini 2.5 Flash)
当您主动选择效果图进行 AI 估算时，所选图像将通过 Firebase AI Logic (`gemini-2.5-flash`) 进行处理，仅用于返回分色和刺绣针数预估。在离线状态下，InkMatrix 将执行本地启发式色彩分析，绝不进行任何网络传输。

## 5. 购买与数据删除
应用内订阅和永久买断授权均通过 Google Play 账单服务处理。若要删除本地数据，请卸载应用或在“画册”标签页中删除已保存的报价。如需请求删除云端数据，请联系 `maanindersinghsidhu@gmail.com`。
