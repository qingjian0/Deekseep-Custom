#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
MODULE="$ROOT/module"
UNIVERSAL="$ROOT/module-universal"
LEGACY="$ROOT/module-legacy"

grep -Fxq 'ds.dsh.DeepSeek.ModuleEntryRouter' "$UNIVERSAL/assets/xposed_init"
grep -Fxq 'ds.dsh.DeepSeek.ModuleEntryRouter' "$LEGACY/assets/xposed_init"
grep -Fxq '        <item>com.openai.chatgpt</item>' "$UNIVERSAL/res/values/arrays.xml"
grep -Fxq '        <item>com.openai.chatgpt</item>' "$LEGACY/res/values/arrays.xml"
grep -Fq 'com.openai.chatgpt' "$MODULE/src/ds/dsh/DeepSeek/ModuleEntryRouter.java"
grep -Fq 'new ChatGPTEntry().handleLoadPackage(param)' "$MODULE/src/ds/dsh/DeepSeek/ModuleEntryRouter.java"
grep -Fq 'no feature hooks installed' "$MODULE/src/ds/dsh/DeepSeek/ChatGPTEntry.java"
! grep -Fq 'new Main()' "$MODULE/src/ds/dsh/DeepSeek/ChatGPTEntry.java"

echo "ChatGPT Xposed routing regression: PASS"
