# ROI

ROI 是面向官方 DeepSeek Android 客户端（com.deepseek.chat）的 LSPosed / Xposed 项目，并在 feature/chatgpt-hook-adapter 分支加入官方 ChatGPT Android（com.openai.chatgpt）的实验性只读宿主识别入口。ChatGPT 目前仅记录 APK-set 指纹，不安装业务 Hook；模型、思考强度、提示词与会话功能仍处于逆向验证阶段。

> **开发状态提醒：** 当前开发分支已扩展 OpenAI Chat Completions、Responses、Anthropic Messages、SSE 与工具调用协议桥接；但 Open 版 DeepSeek 原生 Completion Adapter 仍未接通。协议路由可访问不代表模型已经可调用。

## 当前工程基线

| 项目 | 当前值 |
|---|---|
| 日常开发基线 | dev |
| DeepSeek 宿主 | com.deepseek.chat |
| 实验性 ChatGPT 宿主 | com.openai.chatgpt（只读识别，不安装业务 Hook） |
| 模块包名 | ds.dsh.DeepSeek |
| Xposed 入口 | ds.dsh.DeepSeek.ModuleEntryRouter |

ChatGPT 功能逆向与 Hook 目录见 [docs/CHATGPT_ANDROID_HOOK_CATALOG.md](docs/CHATGPT_ANDROID_HOOK_CATALOG.md)。


