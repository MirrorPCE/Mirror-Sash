# 对话式上网（`ChatSurf`）与推窗（`Mirror Sash`）安全及交互公开标准规范 v1.0

> **规范编号**：`PCE-SPEC-SASH-1.0`  
> **许可协议**：知识共享 署名-非商业性使用 4.0 国际（`CC BY-NC 4.0`）  
> **配套开源接口契约**：[`com.mirror.sash.api`](https://github.com/MirrorPCE/Mirror-Sash)（`Apache License 2.0`）· JSON Schema：`https://mirrorpce.com/schemas/sash_session_v1.schema.json`  
> **制定与维护者**：JadeAurum（MirrorPCE）· [https://mirrorpce.com/pce](https://mirrorpce.com/pce)

---

## 一、范式定义：从「浏览器牢笼」走向「对话式上网（`ChatSurf`）」

当大模型取代传统搜索引擎蓝链列表成为超过三分之二日常信息查询的第一入口，继续强迫手机用户点开塞满资讯流的臃肿浏览器主页、忍受固定地址栏外壳、清理几十个未关标签页并防备流氓网页强行拉起外部 App，已成为移动体验的沉重包袱；而将整页 DOM 与表单输入值实时回传云端代点代填的「云端全自动 AI 浏览器」，又带来了间接提示词劫持与凭证外泄风险。

**对话式上网（`Conversational Surfing`，简称 `ChatSurf`）** 定义了一种以用户本机主权为核心的移动端上网新范式，由三种有机协同形态组成：

1. **`对话主页`（`Chat Home`）**：以干净的对话界面作为上网唯一大门。纯查讯需求无需拉起沉重浏览器外壳即可直出净读答案；需要眼见核实商品、时刻表、长文或登录付款时，按需一秒滑开净窗。
2. **`推窗`（`Sash` / 全称 `Mirror Sash`）**：命名源自 17 世纪平衡滑动玻璃净窗（*Sash Window*），取「澄澈无框玻璃净窗」之意，省去传统浏览器层层堆叠的工具栏边框外壳（UI chrome）——保留真实网页原貌、默认保留同站自营优惠券与公告，同时滤除跨站追踪广告与无手势流氓强跳 App，仅配一颗可自由拖动避让的 `[← | 🌐 域名 | ×]` 微控胶囊，绝不死钉遮挡网页正文与按钮。
3. **`气泡随行`（`Bubble Sidecar`）**：窗一推开，AI 立即退隐为屏幕边缘物理零抢焦（`FLAG_NOT_FOCUSABLE`）的随行小气泡，支持用户一路深点逛网页、随时追问本页内容或一句话收藏网页。

---

## 二、五项强制安全与主权不变量（Security & Sovereignty Invariants）

任何实现 `com.mirror.sash.api.MirrorSashController` 公开契约的引擎或适配层，必须严格满足以下五项机械安全不变量：

1. **显式出境门禁（`PORT_4`）与双进程物理隔离**：
   - 一切网页请求与 `WebView` 生命周期必须受用户可控的 `PORT_4` 独立开关管辖（全新安装默认关闭）；`:ml` 端侧推理子进程启动首行强制禁用 `WebView.disableWebView()`；外部网页重定向严禁探测 `127.0.0.1` 或局域网私网地址（防 SSRF），仅在用户显式手输本机/内网地址时放行。
2. **数据围栏物理隔离（网页文本零指令权）**：
   - 一切网页标题、正文摘要与离线识字结果必须硬锁标记 `speaker = "webview_summary"`，经宿主防注入消毒后关入 `<data_fence>` 参考数据栏，严禁拼入拥有指令权的 `AcceptRequest.userText`。
3. **密码与敏感页「原地闭眼（`FLAG_SECURE`）」且保留站内 `Cookie`**：
   - 一旦 URL 命中网银、支付收银台、政务、医疗或登录路径，或视口中出现可见密码框、短信验证码框、银行卡输入框，必须在毫秒级切换至 **`blindfoldActive = true`**：
     ① 立即清空交互控件快照与跨模态接力槽位（任何模式下均物理禁止读取输入框 `.value`）；
     ② 宿主窗口立即挂起系统级强制（`SurfaceFlinger` 合成器阻断）`WindowManager.LayoutParams.FLAG_SECURE`（`0x00002000`）防截屏防录屏，随行气泡闭麦让位系统安全键盘；
     ③ 本页硬锁 `0` 字节历史/书签落盘，但保持网页留在当前窗口内不断开，使普通网站登录后的 `Cookie` 稳留本窗。
4. **人机验证（CAPTCHA）、凭证与最终付款的绝对人类主权**：
   - 严禁编写任何自动破解、点击绕过或代填图形/滑块验证码（CAPTCHA / Turnstile）、登录密码、短信验证码与收银台最终付款的逻辑；用户主动点击拉起支付宝/微信支付或系统级同栈安全授权通道时采用同任务栈往返，办完即原路弹回当前网页。
5. **诚实覆盖边界与开源可替换降级**：
   - `Sash` 面向约 `85%～90%` 手机日常网页阅读、比价与轻表单事务设计（设计目标覆盖范围）；对禁止内嵌或强制绑定广告追踪脚本的少数网页，直白提示并经确认后交接手机默认浏览器。
   - 公开接口契约 `com.mirror.sash.api` 与系统浏览器降级桩 `SystemBrowserFallbackSashController` 按 **`Apache License 2.0`** 开源，确保无闭源二进制包时宿主应用 `100%` 可独立编译运行；官方 **镜·始（Mirror Origin）** 发行版搭载由 **JadeAurum（玉可金）** 独立持有并永久闭源的 `Mirror Sash` 核心引擎包（`mirror-sash-release.aar`）。
