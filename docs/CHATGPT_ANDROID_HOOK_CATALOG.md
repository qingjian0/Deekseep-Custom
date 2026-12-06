# ChatGPT Android Hook 功能逆向与实现目录

> 状态：研究基线 / Hook 设计文档；不是已完成的宿主适配器。
> 目标宿主：官方 ChatGPT Android，包名 com.openai.chatgpt。
> 已分析样本：ChatGPT_1.2026.335.apks（来自此前会话的 DEX 逆向记录）。
> 注意：下列混淆符号仅属于该样本快照。在重新核验 APK 集合、DEX SHA-256、签名证书和 versionCode 前，不得作为生产 Hook 目标。

## 1. 目标与边界

以 YunSeek / Deekseep 的功能完整度为参考，为 ChatGPT Android 建立独立宿主适配器。复用 ROI 项目的 Hook 生命周期、证据注册、功能隔离、配置和回归测试机制；不复用 DeepSeek 的混淆类名、请求结构或数据库结构。

目标是扩展用户可控制的客户端功能：提示词配置、模型选择状态、请求参数观察/可选覆盖、会话工具、数据导出、诊断和可审计的 Agent 辅助能力。

本项目只分析和修改本地客户端行为。服务端系统提示词、模型内部策略和服务端隐藏状态不在 APK 中；客户端 Hook 不能据此声称已还原 GPT 的完整系统提示词。不得尝试提取账户凭据或会话令牌，不得绕过登录、风控、订阅/额度、地区或反滥用控制，也不得伪装自动化流量。

## 2. 逆向样本与证据等级

### 2.1 已有静态逆向记录

以下记录来自此前对 ChatGPT_1.2026.335.apks 的 DEX 方法级分析，是样本级观察，不是跨版本稳定 API。

| 符号 / 方法 | 已观察语义 | 证据等级 | 当前动作 |
|---|---|---:|---|
| Lk5a1 | StickyChatModelSelectionStore，持久化/恢复模型选择状态 | B | 只读跟踪读写时机 |
| Li0o0.c() | 返回 modelSlug | A | 模型标识读取候选 |
| Luzn0 | 模型选择器状态对象 | B | 追踪状态构造、更新和 UI 绑定 |
| Lfta1.a/d | 请求模型与思考强度覆盖相关字段/访问路径 | B | 核验字段类型、写入者和序列化结果 |
| Lexl1.i() | 序列化 model_request_override_model_slug 与 model_request_override_thinking_effort | A | 请求构建前后做无敏感内容的参数对照 |
| Lhtn.get_usage_limits | Usage / limits 工具或调用入口 | B | 只读解析客户端已展示的额度信息 |
| Lw0x、Lnxv | 模型选择/请求调用链中的相关类型，职责待进一步关联 | C | 静态调用图与签名核验 |
| Ly0v.R、Lw3e1.b | 已定位的关键方法候选，语义归属尚需补充证据 | C | 不安装 Hook |
| Lsou.invoke、Luou.invoke | Kotlin/协程调用路径候选 | C | 确认 Continuation、返回类型和调用时序 |
| Llmp0.O0/Q0 | 状态/请求处理链候选 | C | 确认调用者、参数传播和副作用 |
| Lf2v、Lc2v、Lz1v | 与模型/请求功能相关的候选类 | C | 继续结构指纹和调用图关联 |

证据等级：
- A：此前分析确认了直接返回值或序列化字段名。
- B：类/方法语义已有较强关联，但仍需用当前 APK 的完整签名、调用者和运行时观察复核。
- C：只确认其位于相关调用链附近；不代表职责已确定，更不代表可安全 Hook。

### 2.2 每个版本必须补齐的样本证据

1. base APK、所有 split APK 的文件名、大小和 SHA-256；
2. packageName、versionName、versionCode、签名证书摘要；
3. DEX 文件数量、校验值、类/方法数量；
4. 目标类完整描述符、方法完整 JVM descriptor、访问标志、父类/接口；
5. 静态调用者/被调用者、关键字段读写位置；
6. 运行时 ClassLoader 身份和目标方法是否真实执行；
7. Hook 前后行为契约、异常和返回值一致性。

证据不足时，候选只允许进入 DISCOVERED / CORRELATED，不允许进入生产激活目录。

## 3. 功能 Hook 目录

状态：已观察 = 样本静态证据存在；待实现 = 需要独立开发；待验证 = 候选点证据不完整；不做 = 明确排除。

| 功能域 | 目标能力 | 首选 Hook 层 | 依赖 | 状态 |
|---|---|---|---|---|
| 宿主识别 | 包名、版本、渠道、APK/DEX 指纹 | LoadPackage / PackageManager / DEX inventory | 样本元数据 | 待实现 |
| 模型选择 | 读取当前模型 slug、选择器状态 | Li0o0.c()、Luzn0、Lk5a1 | 精确签名、生命周期 | 已观察 / 待验证 |
| 模型选择记忆 | 按会话记住模型选择 | Sticky selection store 边界 | 存储键与会话 ID 关系 | 待实现 |
| 思考强度 | 读取 UI 选择值与请求最终值 | Lfta1 -> Lexl1.i() | 字段/序列化关联 | 已观察 / 待验证 |
| 请求参数诊断 | 观察 model slug、thinking effort 等非敏感字段 | Request builder / serializer | DTO 识别 | 待实现 |
| 请求参数覆盖 | 用户显式开启后覆盖支持的模型/思考字段 | 序列化前已验证 DTO 边界 | 参数约束、回归测试 | 待实现 |
| 自定义提示词 | 用户编辑、启停、分层组合本地提示词 | 客户端消息/指令构建边界 | 确认真实组装点 | 待验证 |
| 提示词库 | 分类、增删改、导入导出 | 模块本地 UI/存储 | 与注入层解耦 | 待实现 |
| 会话管理 | 置顶、隐藏、标签、搜索 | 本地索引/列表 UI | 稳定会话 ID | 待实现 |
| 会话导出 | 单条/整段导出 Markdown、TXT、JSON | UI 数据模型/本地缓存 | 消息模型解析 | 待实现 |
| 草稿恢复 | 按会话保存输入草稿 | Compose 输入状态 | 输入框状态机 | 待实现 |
| 沉浸阅读 | 消息纯阅读视图、字体/行距 | 消息渲染层 | 消息内容模型 | 待实现 |
| Usage 面板 | 显示客户端已可见的 Usage / Limits | Lhtn.get_usage_limits 周边 | 返回契约、脱敏 | 待验证 |
| Agent 辅助 | 任务拆分、工具建议、结果确认回传 | 独立 Agent Core + 确认 UI | 工具权限策略 | 待实现 |
| 日志诊断 | Hook 命中、耗时、失败原因、宿主指纹 | Hook registry / logger | 脱敏策略 | 待实现 |
| 凭据/令牌捕获 | 读取、导出或记录认证信息 | 不安装 | — | 不做 |
| 风控/额度/订阅绕过 | 改写安全判定、伪造设备/账户状态 | 不安装 | — | 不做 |
| 反检测/流量伪装 | 隐藏 Hook 或 Agent 自动化行为 | 不安装 | — | 不做 |

## 4. 推荐 Hook 架构

Xposed LoadPackage
- ChatGPTHostDetector：包名、版本、渠道、APK/DEX 指纹、ClassLoader scope。
- 已知且审查通过的 profile：模型选择、请求参数、提示词、会话、Usage 只读、诊断等独立 installer。
- 未知构建：仅发现和诊断，不安装功能 Hook。
- 每个 installer：精确 descriptor 解析 -> 证据注册授权 -> 独立安装/回滚 -> pass-through 行为检查 -> 脱敏状态记录。

实现约束：
- ChatGPT 必须拥有单独的 ChatGPTHostProfile；不能把 DeepSeek 的 HostCompat 版本标志当成 ChatGPT 标志。
- 逻辑角色与混淆符号分离。符号表绑定 APK-set fingerprint、签名证书和 ClassLoader scope。
- 禁止仅凭类名、字符串或单个方法名安装 Hook。
- Hook 默认 pass-through；用户不开启功能时不修改原始参数。
- 每个功能独立安装、回滚和报告状态；一个 Hook 失败不能阻断其他功能或宿主启动。
- 不在主线程执行 DEX 扫描、数据库导出或大文本处理。
- 不记录 Prompt/Completion 正文、Cookie、Bearer Token、账号标识或附件内容。

## 5. 第一批实现顺序

### P0 — 宿主识别与只读诊断
- 新增 com.openai.chatgpt 独立宿主身份。
- 识别 APK-set 指纹与 ClassLoader。
- 对模型选择器/请求序列化候选做只读命中统计。
- 未知版本只输出诊断报告，不安装功能 Hook。

验收：DeepSeek 原有宿主路径不变；ChatGPT 目标进程可被识别；扫描异常不影响 ChatGPT 启动。

### P1 — 模型与思考强度
- 核实 modelSlug 读取点和模型选择器状态更新链。
- 核实 model_request_override_model_slug / model_request_override_thinking_effort 的最终序列化值。
- 先只读显示，再实现显式开启的本地覆盖。
- 不伪造订阅权限、不调用隐藏模型、不改变服务端授权。

验收：UI 选择、请求 DTO 和序列化字段三者一致；覆盖关闭时保持原值。

### P2 — 本地提示词与提示词库
- 追踪客户端消息/指令组装链，区分服务端下发上下文和客户端本地附加内容。
- 只在确认的客户端组装边界添加用户自己的提示词。
- 提示词来源、启用状态、优先级和长度限制可见、可编辑、可回滚。

验收：禁用时请求行为不变；启用时只增加用户配置内容；不声称读取或还原服务端隐藏系统提示词。

### P3 — 会话工具
- 识别会话 ID、消息对象和分页/流式更新机制。
- 提供本地置顶、隐藏、搜索、导出和草稿。
- 优先使用只读模型层，不直接改写 ChatGPT 私有数据库。

验收：不丢消息、不改变远端会话；导出完整且脱敏策略明确。

### P4 — Agent 与高级功能
- 复用 ROI Kotlin Agent Core 的状态机、deadline、取消、幂等和权限策略。
- 默认半自动；工具结果经用户确认后才发送。
- 外部副作用工具逐次确认；不伪装自动化流量。

## 6. 与现有 ROI 仓库的集成边界

当前 dev 分支的 Xposed 入口、宿主包名和存储路径仍以 DeepSeek 为中心。首期不要直接把 ChatGPT 加进 TARGET 常量，也不要复用 Main 中硬编码的 /data/data/com.deepseek.chat 路径。

建议先抽象：
- HostIdentity：package / version / signer / APK-set fingerprint / ClassLoader scope；
- HostAdapter：detector、profile、feature installer；
- HostStorage：宿主私有目录或模块私有目录的隔离访问；
- FeatureInstaller：单功能安装、状态、回滚；
- EvidenceCatalog：仅接受源码审查过的精确 Hook 证据。

ChatGPT 与 DeepSeek 的偏好文件、日志、提示词库、会话索引必须使用独立命名空间，避免跨宿主数据污染。

## 7. 真实完成度标准

| 等级 | 标准 |
|---|---|
| L0 | 已定位代码/符号 |
| L1 | 完成静态结构与 descriptor 核验 |
| L2 | 完成调用图和字段数据流关联 |
| L3 | 在目标进程观察到真实运行时调用 |
| L4 | Hook 安装后通过行为契约、异常和回滚测试 |
| L5 | 在目标 ChatGPT 版本真机完成完整功能验收 |

不能把静态类名、编译通过、Hook 安装成功或日志出现，单独宣称为功能可用。

## 8. 下一轮逆向工作清单

1. 重新取得 ChatGPT_1.2026.335.apks，核验 base/split 清单与哈希；此前记录不替代当前样本。
2. 导出完整 DEX descriptor 表，确认上述类和方法的真实 JVM descriptor。
3. 围绕 Li0o0.c()、Luzn0、Lk5a1 追踪模型选择器：UI -> store -> state -> request。
4. 围绕 Lfta1.a/d、Lexl1.i() 追踪参数：UI -> request override -> serializer -> network boundary；只记录字段名/类型，不记录请求正文或认证数据。
5. 围绕提示词候选链追踪客户端可见的 message/instruction 构建路径，明确哪些内容来自服务端、哪些由客户端生成。
6. 对 Lhtn.get_usage_limits 只读核实返回结构与 UI 展示来源。
7. 形成逐版本 Hook Evidence 表后，再实现首个只读 Hook；禁止先写一批猜测性 Hook 再靠崩溃日志碰运气。

## 9. 当前结论

已有可用的模型选择和请求参数逆向线索，但尚无足够证据安全启用 ChatGPT 生产 Hook。最短可靠路径是先把 P0 只读宿主识别与 P1 模型/思考强度链路做实，再逐项扩展提示词和会话功能。


## 10. 当前分支实现快照

分支 feature/chatgpt-hook-adapter 已完成首个隔离接入批次：
- 新增 ModuleEntryRouter，按精确包名将 DeepSeek 路由到原 Main，将 ChatGPT 路由到独立 ChatGPTEntry。
- 两种 APK 构建变体的 Xposed scope 均加入 com.openai.chatgpt。
- ChatGPTEntry 只记录包名、UID、SDK、进程名，以及 base/split APK 的 SHA-256 和文件大小。
- ChatGPTEntry 不调用 DeepSeek Main，不读写 DeepSeek 私有目录，不安装任何 ChatGPT 业务 Hook。
- 逆向功能目录和证据等级已提交。

**尚未完成：** 本分支尚未执行 Android 构建、APK 安装或真机验收；仓库现有 build workflow 仅监听 dev/main 的 push，feature 分支不会自动触发该工作流。ChatGPT 的模型/思考强度、提示词和会话 Hook 仍未启用。
