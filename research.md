---
title: "aulo research"
tags:
  - aulo
  - research
---

# aulo — research

> The product is now implemented in Kotlin/Native (Gradle KMP).
> Sources below still include the Rust-ecosystem survey from the first research pass.

All sources checked on **2026-10-07** unless a different date is given. "cd" means "checked date".
Facts backed only by press, blogs or forums are marked **unverified**. Star counts and versions come from
the GitHub REST API (`api.github.com/repos/...`) and the crates.io / Hugging Face registry APIs, queried on 2026-10-07.

Notes on access: `openai.com` and `help.openai.com` return HTTP 403 to automated fetches, and so does `x.ai/news`.
For those pages the facts below come from search-engine extracts of the vendor page itself (still the vendor's
words) plus vendor docs that did load (`docs.x.ai`, `developers.openai.com`). Where only press coverage confirmed a
detail, it is marked **unverified**.

---

## Part 1. The three products the creator named

### 1.1 "Grok Bot" — SpaceXAI (formerly xAI) Grok Bot

**What it is.** Always-on "AI teammates" that each work on a persistent cloud computer (browser, filesystem,
terminal), sign into your tools, run multi-step jobs, and come back only when they need approval.
- Announced **2026-08-11** — https://x.ai/news/introducing-grok-bot (cd 2026-10-07).
- Release notes list "Grok Bot availability … durable AI teammates that work on a persistent cloud computer" under
  August 2026 — https://docs.x.ai/developers/release-notes.
- Voice mode added **2026-09-17** (desktop + mobile, rolled out over several days) — **unverified** (only
  https://runtimewire.com/article/grok-bot-adds-voice-desktop-mobile); vendor FAQ confirms voice chat exists (below).
- Status: generally available to paid subscribers; enterprise via waitlist. Closed source.
- Access: SuperGrok / SuperGrok Plus / SuperGrok Heavy, Cursor Pro / Pro+ / Ultra, Cursor Teams Standard / Premium —
  https://x.ai/news/introducing-grok-bot. The FAQ defers security and data retention to "the applicable Cursor terms"
  — https://docs.x.ai/grok-bot/faq. (So Grok Bot ships jointly with Cursor; the corporate story behind that is
  **unverified** from primary sources.)
- Platforms (client apps): macOS (Apple silicon and Intel), Windows x64/Arm64, Linux x64/Arm64, iOS 18+, Android 9+ —
  https://docs.x.ai/grok-bot/faq, https://docs.x.ai/grok-bot/overview.

**Architecture (from docs.x.ai/grok-bot/*):**
- *Execution*: one persistent cloud computer per account, shared by all of the user's Bots: shared files
  (`/workspace`), shared browser cookies and logged-in sessions; each Bot gets its own screen on that computer and
  can run one computer-use task at a time — https://docs.x.ai/grok-bot/computer-and-apps. The OS/VM technology is
  not documented.
- *Control*: browser + CLI on the cloud machine; user can open "Agent Computer" to watch clicks/typing/navigation live
  and **take over** for passwords, 2FA, CAPTCHAs, payment verification —
  https://docs.x.ai/grok-bot/computer-and-apps, https://docs.x.ai/grok-bot/faq.
- *Local machine*: the cloud computer is separate from your Mac/PC; running commands on the local computer requires
  that capability to be enabled **and** approved under a "local-computer policy" — https://docs.x.ai/grok-bot/computer-and-apps.
- *Tools*: "Connectors" installed as plugins from a Marketplace, attached with `@` in chat, account-wide; API
  connectors where available, computer use as fallback for sites "with no clean API or MCP" —
  https://docs.x.ai/grok-bot/computer-and-apps, https://x.ai/news/introducing-grok-bot. MCP support in Bot itself is
  not documented; the developer Voice Agent API does accept `mcp` tools (below).
- *Skills*: "A skill describes how to perform a task"; created via **"Teach a task"** — a screen recording of up to
  10 minutes that the Bot turns into a reusable skill — https://docs.x.ai/grok-bot/faq.
- *Routines*: scheduled runs; closing the app/laptop/phone does not stop a background turn or routine —
  https://docs.x.ai/grok-bot/faq.
- *Memory*: stable preferences, role context, summaries of prior work — https://docs.x.ai/grok-bot/overview.
- *Safety*: sensitive/consequential actions stop for approval; user-defined **Auto-review rules** decide which actions
  need approval; human-only steps via takeover — https://docs.x.ai/grok-bot/faq.
- *Voice*: "Start voice chat starts a live conversation on desktop, iPhone, and Android. Bots can also send a voice
  memo" — https://docs.x.ai/grok-bot/faq. Approval requests can arrive inside a call (**unverified**, runtimewire).
- *Model*: not named in Bot docs. Grok 4.6 (Aug 2026) and Grok 4.7 (Sep 2026, 500k context) are the current frontier
  models — https://docs.x.ai/developers/release-notes.

**xAI developer voice stack (what a Grok voice front-end most likely sits on):**
- Speech-to-speech Voice Agent API over WebSocket `wss://api.x.ai/v1/realtime?model=grok-voice-latest`, JSON events
  (OpenAI-Realtime-style); `turn_detection: {type: "server_vad"}` emits `input_audio_buffer.speech_started` and
  auto-creates responses; tools: `file_search`, `web_search`, `x_search`, `mcp`, `function`; custom/cloned voices;
  idle timeout that re-engages the user; BCP-47 language hint updatable mid-session; ephemeral tokens for clients —
  https://docs.x.ai/developers/model-capabilities/audio/voice-agent,
  https://docs.x.ai/developers/model-capabilities/audio/ephemeral-tokens.
- STT "Grok Voice Transcribe 2.0" default since Sep 2026; `grok-voice-transcribe-1.0` EOL 2026-10-02 —
  https://docs.x.ai/developers/release-notes.

**Worth borrowing:** shared-machine/multiple-screens model (many agents, one logged-in browser profile); "Teach a task"
by demonstration → skill; human takeover as a first-class step instead of the agent typing secrets; user-editable
Auto-review rules; voice as a *delegation channel* on top of the same permission model (voice never widens access).
**Improve on:** no local-first option, the shared cookie jar means one compromised Bot reaches every session.

### 1.2 "Meta Muse" — Meta Muse personal agent (model: Muse Spark)

**What it is.** Meta's consumer personal agent that runs long tasks (email, travel, bills, forms, purchases,
plans) in a dedicated cloud VM.
- Announced **2026-09-08** — https://about.fb.com/news/2026/09/introducing-muse-personal-ai-agent/.
- Platforms at launch: iOS, Android, web (muse.ai), US only; free tier plus paid tiers —
  same URL. $20 "Power" / $100 "Maximum" tiers and WhatsApp access — **unverified**
  (https://techcrunch.com/2026/09/08/meta-debuts-its-muse-ai-agent-will-consumers-trust-it/).
- **Muse for Mac with computer use** ("with your permission, Muse can now drive any app on your Mac"; keeps working
  after you walk away) announced at Connect, **2026-09-23** —
  https://www.meta.com/blog/meta-connect-2026-everything-we-announced/.
- Glasses: "say your agent's name" (wake word = the user-chosen agent name) and Muse acts on what you are looking at;
  "coming months" — https://about.fb.com/news/2026/09/the-biggest-news-from-connect-2026/,
  https://www.meta.com/blog/muse-personal-agent-ai-glasses/.
- "Muse Charm" pocket device with "a state of the art real-time voice model"; Muse Realtime Voice + Muse Realtime
  Avatar; Muse gets its own email address — https://about.fb.com/news/2026/09/the-biggest-news-from-connect-2026/,
  https://www.meta.com/blog/meta-connect-2026-everything-we-announced/.
- Closed source. Model **Muse Spark** (announced 2026-04-08, updated 2026-05-12): closed weights, "hope to
  open-source future versions", API in private preview for select partners; multimodal (text+image), parallel
  sub-agents; Meta AI voice lets users "interrupt, switch topics, or swap languages" —
  https://about.fb.com/news/2026/04/introducing-muse-spark-meta-superintelligence-labs/. Muse launched on
  "Muse Spark 1.3" — **unverified** (TechCrunch).

**Architecture:**
- *Execution*: **Muse Secure VM** — a dedicated VM per user that holds both the agent and the user's data, with its
  own browser the user can watch — https://about.fb.com/news/2026/09/introducing-muse-personal-ai-agent/.
- *Safety*: a separate **Sentinel** agent gatekeeps approvals and internet requests; Sentinel runs on the same VM
  but isolated at system level (**unverified** detail, TechCrunch); encrypted credential storage where passwords are
  hidden from the agent; audit trail of all actions; approval before sensitive actions; planned "Confidential VM"
  with user-held keys; payments via Link wallet, Shop Pay later — vendor launch post above.
- *Connectors*: per-app choice of access level; Connect added Walmart, Best Buy, Gap, Sephora, Wayfair, Shop Pay,
  PayPal, Instacart, Notion, Granola, GitHub, Box, … — https://about.fb.com/news/2026/09/the-biggest-news-from-connect-2026/.
- *Memory*: remembers preferences; user can tell it to "forget" specific facts; training on queries by default with
  opt-out — vendor launch post.
- *Voice*: Realtime Voice where "Muse gets work done in the background while you're still talking"; voice style
  set by describing it (speed, accent) — https://www.meta.com/blog/meta-connect-2026-everything-we-announced/.
  Pipeline type (S2S vs cascade) not disclosed.
- Controversy: Amazon blocked Muse access on 2026-09-21 — **unverified** (Wikipedia
  https://en.wikipedia.org/wiki/Muse_(AI_agent)).

**Worth borrowing:** a *second, isolated policy agent* (Sentinel) that approves egress/actions instead of trusting
the acting model; secrets vault the agent can use but never read; agent-own email identity; wake word = the
agent's own name; "keep working while still talking" (talk thread and work thread decoupled).

### 1.3 "GPT Dots" — OpenAI "dots" (ChatGPT dots), always-on agents

**What it most likely is.** OpenAI **dots**, always-on agents inside ChatGPT, announced at DevDay
**2026-09-29** — https://openai.com/index/introducing-dots/ (403 to fetch; facts via search extracts of that page and
of https://help.openai.com/en/articles/20001530-getting-started-with-your-dot), https://openai.com/index/devday-2026-recap/.
Other candidates for "GPT Dots": none credible found. ⚠ **Do not use** `github.com/OpenAI-Dots/OpenAI-Dots`: a
user account created 2026-09-30 with 1 star, offering an "official free download" Windows zip — that is a classic
malware lure, not OpenAI (GitHub API, cd 2026-10-07; OpenAI's org is `github.com/openai`).

- Status: rolling out to Pro and Business Premium (first dot included), enterprise beta; EU/CH/UK excluded at
  first (**unverified**, press). Closed source.
- Model: **GPT-6 Astra** (system card https://deploymentsafety.openai.com/gpt-6-astra/).
- Each dot: persistent responsibility between conversations, **its own cloud computer + browser** the user can open
  to watch, can start work on its own (proactive), schedules/recurring checks — openai.com/index/introducing-dots
  and help article (search extracts).
- Tools: >4,000 apps via OpenAI plugins; with permission it can also work directly on the owner's laptop —
  vendor page; laptop control detail confirmed by https://siliconangle.com/2026/09/29/openai-launches-dots-always-on-ai-agents-in-chatgpt-with-their-own-cloud-computers/.
- Channels: message **or call** the dot in ChatGPT desktop/web/mobile; Slack and Teams; context follows the agent
  across channels; user can name it and pick an avatar/pet character — vendor page (search extract) + press.
- Safety: when doing proactive background research, connected apps are **read-only** (cannot send messages,
  change content, or control your browser/computer); installing software or changing a password needs approval;
  account-affecting/sharing actions pass an **auto-review** check; a monitor can pause/stop the agent — vendor page
  (search extract) + SiliconANGLE.

**OpenAI voice + agent plumbing behind it (developer side):**
- **GPT-Live 1** (GA 2026-09-10): full-duplex voice model that "can continue while a backend model or agent handles
  reasoning and tools"; endpoint `v1/live/sessions` only (not Realtime/WebRTC/SIP); audio+text in/out;
  function calling; $0.05/min — https://developers.openai.com/api/docs/models/gpt-live-1.md,
  https://developers.openai.com/api/docs/changelog.
- Realtime API (`gpt-realtime-2.1` is the previous generation per GPT-Live docs). Transcription: GPT Transcribe and
  GPT Live Transcribe (2026-07-28); `whisper-1` and `gpt-4o-*-transcribe` shut down 2027-02-26 — changelog above.
- **Realtime and GPT-Live wire protocols** (checked 2026-10-07; implemented in `aulo-realtime`, T8.10). Primary sources:
  OpenAI's API docs (markdown form: append `.md`), the API reference pages and the openai-python SDK.
  - Realtime WebSocket: `wss://api.openai.com/v1/realtime?model=gpt-realtime-2.1`, header `Authorization: Bearer <key>`,
    optional `OpenAI-Safety-Identifier`; JSON text messages, audio base64 inside them —
    https://developers.openai.com/api/docs/guides/voice-websockets.md. A browser WebSocket may use an ephemeral
    token in the subprotocols (`realtime`, `openai-insecure-api-key.<token>`) — same page.
  - Realtime client events used: `session.update` (`session.type: "realtime"`, `instructions`, `output_modalities`,
    `audio.input.turn_detection`, `audio.input.transcription.model`, `audio.output.voice`, `tools`, `tool_choice`),
    `input_audio_buffer.append` (`audio`, base64, at most 15 MiB, no acknowledgment), `response.cancel`,
    `conversation.item.create` with a `function_call_output` item, `response.create` —
    https://developers.openai.com/api/reference/resources/realtime/client-events.md and
    https://developers.openai.com/api/docs/guides/realtime-conversations.md.
  - Realtime server events used: `session.created`, `error` (`error.type`, `code`, `message`, `event_id`),
    `input_audio_buffer.speech_started` (`audio_start_ms`, `item_id`) and `speech_stopped` (`audio_end_ms`),
    `conversation.item.input_audio_transcription.delta` / `.completed` (`item_id`, `delta` / `transcript`,
    `languages[].code`), `response.output_audio.delta` (`delta`, base64), `response.output_audio_transcript.delta` /
    `.done` (`transcript`), `response.function_call_arguments.done` (`call_id`, `name`, `arguments`), `response.done` —
    https://developers.openai.com/api/reference/resources/realtime/server-events.md.
  - PCM format for Realtime: only 24 kHz mono 16-bit (`{"type":"audio/pcm","rate":24000}`); G.711 `audio/pcmu` and
    `audio/pcma` also exist — https://developers.openai.com/api/reference/resources/realtime/subresources/client_secrets/methods/create.md.
  - GPT-Live WebSocket: `wss://api.openai.com/v1/live/sessions`, no query parameters, same bearer header; the first
    message is `session.start` with `session.model`, `instructions`, `audio.format` (24 kHz or 16 kHz PCM, G.711 at
    8 kHz; one format for both directions), `audio.output.voice`, `delegation`; wait for `session.started`; audio in
    `session.input_audio.append`, out in `session.output_audio.delta` (no timing, no done event); transcript fragments
    `session.input_transcript.delta` / `session.output_transcript.delta` (`delta`, `start_ms`, `end_ms`, no turn
    marker); `session.usage.updated`; `session.close` answered by `session.closed` (`usage.seconds`, `reason`);
    `error` with `client_event_id` — https://developers.openai.com/api/docs/guides/voice-websockets.md (GPT-Live tab),
    https://developers.openai.com/api/docs/guides/live-conversations.md; path confirmed in openai-python v3.26.0
    `src/openai/resources/live/live.py` (`/live/sessions`) — https://github.com/openai/openai-python.
  - Ephemeral client secrets (Realtime): `POST https://api.openai.com/v1/realtime/client_secrets`, body
    `expires_after {anchor: "created_at", seconds: 10..7200, default 600}` and `session` (`type: "realtime"`, `model`,
    `audio.output.voice`, `instructions`); reply `value` (`ek_...`), `expires_at` (seconds since epoch), `session`;
    the session set on the secret can be overridden by the client connection; set `OpenAI-Safety-Identifier` on the
    minting request —
    https://developers.openai.com/api/reference/resources/realtime/subresources/client_secrets/methods/create.md,
    https://developers.openai.com/api/docs/guides/voice-webrtc.md, and `src/openai/resources/realtime/client_secrets.py`
    in openai-python v3.26.0. GPT-Live documents no client secrets: its browsers use WebRTC through a server
    (`POST /v1/live/sessions` with the SDP offer, key kept on the server) — voice-webrtc guide, GPT-Live tab.
  - Stale: the OpenAPI document `manual_spec` at https://github.com/openai/openai-openapi (checked 2026-10-07) lists only
    the old `/realtime/sessions` and `/realtime/transcription_sessions`; it has no `client_secrets` and no `/live`.
  - **Unverified** (docs silent): the close codes, the HTTP status of a bad key at the WebSocket handshake (assumed
    401), and whether a `response.output_audio.delta` can exceed 1 MiB (the client caps messages at 1 MiB).
- **Agents API** public beta 2026-09-10 (managed Codex harness, compaction, recovery); **computer use** in Agents
  API 2026-09-29 in an OpenAI-hosted browser with site-access approvals and sign-in handled by your app; remote MCP
  in Responses API since 2026-05-20 — changelog above. Agents SDK (Python + TS) has sandbox execution, handoffs,
  guardrails, tracing, MCP — https://openai.com/index/the-next-evolution-of-the-agents-sdk/ (search extract).
- Codex CLI can start and steer tasks by voice; voice agent speaks "checking your calendar…" fillers while tools run —
  https://openai.com/index/devday-2026-recap/ (search extract).
- Older: ChatGPT agent (2025-07) with confirmations for high-impact actions, prompt-injection monitoring and "watch
  mode" on sensitive sites (pauses if you leave the tab); logged-out mode — https://help.openai.com/en/articles/11752874-chatgpt-agent,
  https://help.openai.com/en/articles/12628199-using-ask-chatgpt-sidebar-and-chatgpt-agent-on-atlas (search
  extracts). Atlas browser later deprecated — **unverified**.

**Worth borrowing:** split *voice front model* (full-duplex, cheap) from *backend agent* (slow, tool-heavy) — the
front talks, the back works; read-only mode for unattended/proactive work, write mode only with a human present;
audible progress fillers while tools run; one agent identity reachable over many channels with shared context.

---

## Part 2. Other relevant agents (2025–2026)

### 2.1 Anthropic — Claude computer use (API), Cowork/Desktop computer use, Claude in Chrome, voice mode
- **API tool** `computer_toolset_20260801` (GA; older `computer_20251124` being phased out): 17 member actions
  (screenshot, zoom, clicks, drag, mouse down/up, type, key, hold_key, scroll, wait, cursor_position); model can
  batch several actions per turn — run sequentially, stop on first failure; pair with `bash_20250124` and
  `text_editor_20250728`; coordinates in screenshot pixels, scale for Retina; ≤20 screenshots per request
  recommended; screenshot classifiers scan for prompt injection —
  https://platform.claude.com/docs/en/agents-and-tools/tool-use/computer-use-tool.
  Reference impl: Docker + Xvfb + Mutter/Tint2 — https://github.com/anthropics/anthropic-quickstarts/tree/main/computer-use-demo.
- **Desktop computer use** (beta, Pro/Max, macOS + Windows, launched with **Dispatch** 2026-03-23 — assign tasks from
  the phone, finish on desktop): tool priority **connectors → browser → screen**; per-app permission prompts; some
  app categories (investment, crypto) blocked by default; user blocklist; on macOS 15+ works in **background windows
  without taking the pointer/keyboard** and waits while you type; no sandbox —
  https://claude.com/blog/dispatch-and-computer-use, https://support.claude.com/en/articles/14128542-let-claude-use-your-computer-in-cowork.
- **Claude in Chrome**: per-action "Manually approve" mode, per-site "Always allow", some sites always require
  approval, permission history — https://support.claude.com/en/articles/12902446-claude-in-chrome-permissions-guide.
- **Voice mode** (beta, all plans, mobile/desktop/web): hands-free (listens continuously, responds to pauses; barge-in
  by speaking) or push-to-talk; can use connectors (Gmail, Calendar, Docs, Slack) in voice —
  https://support.claude.com/en/articles/11101966-use-voice-mode. Claude Code has voice dictation —
  https://code.claude.com/docs/en/voice-dictation.
- **Borrow:** connectors-first/screen-last ladder; background-window control so the user keeps the machine; per-app
  allowlist + category blocklist; batched actions with stop-on-first-failure semantics.

### 2.2 Google — Gemini computer use, Chrome auto browse, Gemini Live API
- **Computer Use tool** in Gemini API: models Gemini 3.8 Flash (recommended), 3.7 Flash, 3.5 Flash(-Lite), 3 Flash
  Preview; environments `ENVIRONMENT_BROWSER`, `ENVIRONMENT_MOBILE` (open_app, list_apps), `ENVIRONMENT_DESKTOP`;
  **normalized 0–999 coordinates**; response carries `safety_decision` = `require_confirmation` for six policy
  categories (can be disabled); Playwright reference loop —
  https://ai.google.dev/gemini-api/docs/generate-content/computer-use. Computer use built into Gemini 3.5 Flash
  announced 2026-06-24, with optional confirmation and auto-stop on detected indirect prompt injection —
  https://blog.google/innovation-and-ai/models-and-research/gemini-models/introducing-computer-use-gemini-3-5-flash/.
  Computer Use + Shell sandboxes GA in Gemini Enterprise Agent Platform 2026-09-09 —
  https://docs.cloud.google.com/gemini-enterprise-agent-platform/release-notes (search extract).
- **Chrome auto browse** (Gemini 3, AI Pro/Ultra, US, preview; confirms sensitive actions) —
  https://blog.google/products-and-platforms/products/chrome/gemini-3-auto-browse/ (search extract).
- **Gemini 3.8 Live** + **3.8 Live Extended Thinking** (2026-09-15): native speech-to-speech, **asynchronous
  function calling** (tools run while audio keeps streaming; NON_BLOCKING mode), sees what the user sees, 97+
  languages; $0.005/min in, $0.018/min out; partners include LiveKit and Pipecat —
  https://blog.google/innovation-and-ai/technology/developers-tools/build-real-time-voice-applications-gemini-audio/,
  https://ai.google.dev/gemini-api/docs/live-api/tools.
- **Borrow:** normalized coordinates (resolution-independent); model-emitted `require_confirmation` merged with a
  local policy; async/non-blocking tool calls in a live voice session.

### 2.3 Microsoft — Windows agent workspace, Copilot Actions, MCP on Windows, "Hey Copilot"
- **Agent workspace** (experimental): each agent gets its **own Windows account and session/desktop** (runtime
  isolation, scoped authorization); default access to six known folders with per-agent Allow always / Ask every time /
  Never; tamper-evident audit logs; Copilot Actions runs there —
  https://support.microsoft.com/en-us/windows/ai/ai-features/experimental-agentic-features (last updated 2025-12-05).
- **MCP on Windows**: On-device Agent Registry (ODR) of "agent connectors" (MCP servers), contained by default,
  managed via Settings/Intune; built-in File Explorer and Settings connectors —
  https://learn.microsoft.com/en-us/windows/ai/mcp/overview, https://learn.microsoft.com/en-us/windows/ai/mcp/servers/mcp-containment.
- "Hey Copilot" wake word runs locally and only activates on the phrase; Copilot Vision shares screen in voice chat —
  https://support.microsoft.com/en-us/microsoft-copilot/getting-started-with-copilot-on-windows (search extract),
  https://support.microsoft.com/en-us/microsoft-copilot/using-copilot-vision-with-microsoft-copilot.
- **Borrow:** a separate OS user/session for the agent is the cheapest strong sandbox on a desktop; OS-level registry
  of MCP servers with per-agent grants.

### 2.4 OpenClaw (open source, local-first personal agent — the "Clawdbot-style" one)
- https://github.com/openclaw/openclaw — MIT, TypeScript, ~391k stars, latest **v2026.9.8 (2026-10-03)**, very active.
  Stewarded by the OpenClaw Foundation (501(c)(3)), no paid tier (README). Earlier names Clawdbot/Moltbot —
  **unverified** (not checked in primary source).
- Architecture: a local **Gateway** = control plane for sessions, tools, events, channels; Control UI / CLI / TUI;
  20+ chat channels (WhatsApp, Telegram, Slack, Discord, Signal, iMessage, …); companion apps/"nodes" on
  macOS/iOS/Android/Windows/Linux add voice, Canvas, camera, screen, device-local actions; models and agent harnesses
  (Claude, Codex, local) are swappable plugins; skills follow AgentSkills spec, distributed via ClawHub —
  README. Design rule "**trusted gateway, untrusted execution, deterministic policy**": credentials + policy stay in
  the Gateway; execution in sandboxes/nodes/cloud machines without standing credentials; tool denial is
  rule-based, approvals **fail closed**; sandbox off by default (`agents.defaults.sandbox.mode: "all"`, Docker or
  OpenShell backends); in-process native plugins mitigated by pinning and SDK boundaries; `openclaw skills verify` —
  https://docs.openclaw.ai/start/why-openclaw. Unknown DM senders must be paired/approved (README).
- **Voice ("Talk mode")**: native STT on Apple platforms via `SFSpeechRecognizer` (may use network), Android speech
  service; TTS providers ElevenLabs, local **MLX** (macOS, voice cloning), or system; `interruptOnSpeech` (barge-in,
  default true); end-of-turn by silence timeout (700 ms macOS/Android, 900 ms iOS); code-heavy replies are spoken as
  "look at the screen"; optional realtime S2S: OpenAI Realtime `gpt-realtime-2.1` over WebRTC, Google over
  WebSocket, GPT-Live; realtime tool calls routed through `realtime.brain` = `agent-consult` (through Gateway
  policy) / `direct-tools` / `none` — https://docs.openclaw.ai/nodes/talk.
- **Voice wake**: one global wake-word list owned by the Gateway (≤32 triggers; defaults `openclaw`, `claude`,
  `computer`), synced to nodes over WebSocket (`voicewake.changed`); macOS requires macOS 26+; Android on-device,
  foreground only, pauses when another feature owns audio; triggers can route to a session or agent —
  https://docs.openclaw.ai/nodes/voicewake.
- **Borrow:** the realtime voice model never calls tools directly — it *consults* the main agent, which enforces
  policy (`agent-consult`); wake-word → route-to-agent mapping; audio-ownership arbitration; "say less, show on screen"
  for code. **Improve:** sandbox off by default; in-process plugins.

### 2.5 Goose (open source, Rust, MCP-native)
- https://github.com/aaif-goose/goose — Apache-2.0, Rust, ~55k stars, latest **v1.53.0 (2026-10-02)**; moved from
  `block/goose` to the Agentic AI Foundation at the Linux Foundation (README). Desktop app (mac/Linux/Windows), CLI,
  API; 15+ providers incl. Ollama, ACP to reuse Claude/ChatGPT/Gemini subscriptions; 70+ MCP extensions (README).
- Uses **`rmcp` 3.4.1** and **`candle` 0.11** (workspace `Cargo.toml`); built-in MCP servers in `crates/goose-mcp`:
  `computercontroller`, `memory`, `peekaboo` (macOS screen capture/inspection), `autovisualiser`; **dictation** with
  local Whisper (`dictation/whisper.rs`, feature `local-inference`) or OpenAI-compatible / ElevenLabs transcription
  (`crates/goose/src/dictation/providers.rs`) — repo tree via GitHub API, cd 2026-10-07.
- **Borrow:** the closest Rust reference for an MCP-host agent with local STT; "custom distros" pattern.

### 2.6 Open Interpreter / 01
- https://github.com/openinterpreter/openinterpreter — now a **Rust fork of OpenAI Codex** optimized for low-cost
  open models (Kimi K3, GLM 5.3) with switchable "harness emulation" (`/harness`: native, claude-code, kimi-code,
  qwen-code…); Apache-2.0, latest `rust-v0.0.55` (2026-09-30) — README.
- https://github.com/OpenInterpreter/01 (voice interface for desktop/mobile/ESP32, AGPL-3.0) — **last push
  2024-11-01: unmaintained**.
- **Borrow:** harness emulation (prompt/tool-format per model family) to get the most out of cheap/local models.

### 2.7 UI-TARS Desktop / Agent TARS (ByteDance) and Agent S (Simular)
- https://github.com/bytedance/UI-TARS-desktop — Apache-2.0, TS, ~39k stars, pushed 2026-10-05, last release
  v0.3.0 (2025-11-04): native GUI agent on the UI-TARS VLM with **local and remote computer operators and browser
  operators**; Agent TARS CLI with MCP — README.
- https://github.com/simular-ai/Agent-S — Apache-2.0, Python; pure screenshot → click/type/scroll framework;
  Agent S3 72.6% OSWorld (2025-12-15), hosted "Sai" 73% on OSWorld 2.0 (2026-08-28, vendor claim) — README.
- **Borrow:** pluggable "operator" abstraction (local desktop / remote VM / browser) behind one agent loop.

### 2.8 Voice-agent frameworks (pipelines, not computer control)
- **Pipecat** https://github.com/pipecat-ai/pipecat — BSD-2, Python, latest **v1.12.0 (2026-09-26)**; frame-based
  composable pipelines; each pipeline is an agent (handoff, parallel fan-out, sidecars); transports Daily/LiveKit
  WebRTC, WebSocket; S2S services (Gemini Live, Nova Sonic, Azure Voice Live, OpenAI Realtime); Silero VAD, Krisp;
  Whisker debugger — README. **Smart Turn v3** end-of-turn model, BSD-2 — https://github.com/pipecat-ai/smart-turn,
  https://huggingface.co/pipecat-ai/smart-turn-v3.
- **LiveKit Agents** https://github.com/livekit/agents — Apache-2.0, latest **livekit-agents@1.8.5 (2026-10-06)**;
  mix STT/LLM/TTS or a realtime model in one `AgentSession`; **semantic turn detection** transformer (model under
  "LiveKit Model License", HF tag `license:other` — https://huggingface.co/livekit/turn-detector); native MCP;
  SIP telephony; agent handoffs — README. Rust client SDK https://github.com/livekit/rust-sdks (`livekit` crate 0.9.3).
- **Kyutai Unmute** https://github.com/kyutai-labs/unmute — MIT; cascade wrapper that makes any text LLM talk using
  Kyutai streaming STT/TTS over WebSockets (STT model `kyutai/stt-1b-en_fr`, TTS `kyutai/tts-1.6b-en_fr`,
  CC-BY-4.0) — README, HF API. Moshi (full-duplex S2S, Apache-2.0) https://github.com/kyutai-labs/moshi.
- **Handy** https://github.com/cjpais/Handy — MIT, Rust/Tauri, ~33k stars, **v0.9.8 (2026-10-03)**; offline
  push-to-talk STT: `cpal` + `rubato` + Silero VAD (`vad-rs`) + Whisper / **Parakeet V3** via `transcribe-rs`
  0.3.8 / `transcribe-cpp`, text injection via `enigo` 0.6.1, global keys via `rdev` fork and `handy-keys`, signed
  Tauri updater — README + `src-tauri/Cargo.toml`. The best ready Rust reference for the *input half* of a voice agent.

### 2.9 Browser-control agents/servers
- **Playwright MCP** https://github.com/microsoft/playwright-mcp — Apache-2.0, **v0.0.83 (2026-09-28)**; acts on
  Playwright **accessibility snapshots**, no vision model; README now notes coding agents prefer a token-cheaper
  **CLI + skill** form over MCP schemas — README.
- **Chrome DevTools MCP** https://github.com/ChromeDevTools/chrome-devtools-mcp — Apache-2.0, **v1.10.1
  (2026-09-23)**; Puppeteer/CDP, debugging + performance traces; sends usage stats and optional CrUX lookups
  (disable flags) — README.
- **browser-use** https://github.com/browser-use/browser-use — MIT, Python, **0.13.10 (2026-09-04)**; library, CLI,
  and hosted cloud — README.

---

## Part 3. Architecture patterns across the field

| Concern | What leaders do (2026) | Sources |
|---|---|---|
| Voice front end | Full-duplex S2S front model that delegates to a backend agent (GPT-Live 1, Gemini 3.8 Live async tools, Muse Realtime Voice "works while you talk"); cascade STT→LLM→TTS still common for local/any-LLM (Unmute, OpenClaw Talk, Pipecat, LiveKit) | 1.3, 2.2, 1.2, 2.4, 2.8 |
| Turn-taking | Server VAD (xAI, OpenAI); semantic end-of-turn models (LiveKit turn-detector, Smart Turn v3); silence timeout 700–900 ms (OpenClaw); barge-in on by default | 1.1, 2.8, 2.4 |
| Wake word | Local only; wake word = agent's name (Muse glasses, OpenClaw list, "Hey Copilot") | 1.2, 2.4, 2.3 |
| Where the agent runs | Cloud VM per user/agent (Grok Bot, Muse Secure VM, dots), separate OS account (Windows agent workspace), or the user's own desktop in background windows (Claude, Muse for Mac, dots with permission) | 1.x, 2.1, 2.3 |
| How it controls | Ladder: API connectors/MCP → browser via accessibility tree/DOM/CDP → screenshots + coordinates; human takeover for secrets/2FA/CAPTCHA | 2.1, 1.1, 2.9 |
| Safety | Per-app/per-site grants; category blocklists (finance, crypto); model-emitted `require_confirmation`; separate reviewer (Muse Sentinel, OpenAI/Grok "auto-review"); read-only mode when unattended; prompt-injection classifiers on screenshots; tamper-evident audit logs; credentials vaulted out of model reach | 2.1, 2.2, 1.2, 1.3, 1.1, 2.3 |
| Skills | Teach-by-demonstration (Grok "Teach a task"); AgentSkills spec + registry (OpenClaw/ClawHub); CLI+skill instead of heavy MCP schemas (Playwright) | 1.1, 2.4, 2.9 |
| Memory | Preferences + role + summaries of prior work; user can "forget" | 1.1, 1.2 |

---

## Part 4. Building blocks (prefer Rust)

Versions: crates.io API `max_stable_version` (or newest pre-release) and GitHub releases API, cd 2026-10-07.
"Maintained" = release or push within ~6 months. Dates for crates are the crate's `updated_at` on crates.io (≈ last publish).

### 4.1 Speech-to-text

| Block | Repo | Latest | Maintained | Notes |
|---|---|---|---|---|
| whisper.cpp | https://github.com/ggml-org/whisper.cpp | v1.9.5, 2026-10-06 | yes | MIT, C/C++, Metal/CUDA |
| `whisper-rs` | https://codeberg.org/tazz4843/whisper-rs (moved from GitHub) | 0.16.0, 2026-03-12 | yes | bindings to whisper.cpp |
| **sherpa-onnx** (+ official `sherpa-onnx` crate) | https://github.com/k2-fsa/sherpa-onnx | v2.0.3, 2026-11-22 (checked 2026-11-23; was v1.13.8 / crate 1.13.8 on 2026-09-10) | yes, very active | Apache-2.0; C API bound from Kotlin/Native through a local Conan recipe over the prebuilt archives (`docs/spikes/sherpa-onnx.md`); one Rust crate covers streaming Zipformer, **Parakeet TDT**, Whisper, **Moonshine v2**, SenseVoice, Qwen3-ASR, plus VAD, KWS, TTS, diarization, speaker ID, speech enhancement — `rust-api-examples/examples/` |
| `sherpa-rs` (3rd-party) | https://github.com/thewh1teagle/sherpa-rs | 0.6.8, 2025-10-05 | slowing | superseded by official crate |
| Parakeet TDT 0.6B v3 | https://huggingface.co/nvidia/parakeet-tdt-0.6b-v3 | modified 2026-08-05 | yes | CC-BY-4.0, 25 languages per HF tags incl. **ru** and uk; NeMo repo now `NVIDIA-NeMo/Speech` v3.0.0 2026-08-07 |
| `parakeet-rs` | https://github.com/altunenes/parakeet-rs | 0.3.8, 2026-09-23 | yes | ONNX via `ort` |
| `transcribe-rs` | https://github.com/cjpais/transcribe-rs | 0.3.12, 2026-10-02 | yes | multi-engine (Whisper, Parakeet, Moonshine…) used by Handy |
| Moonshine | https://github.com/moonshine-ai/moonshine | v0.1.5, 2026-08-24 | yes | streaming models (`moonshine-streaming-medium` MIT on HF); repo license NOASSERTION — check per model |
| Vosk | https://github.com/alphacep/vosk-api | v0.3.50, 2024-04-22 (push 2026-08) | stale releases | `vosk` crate 0.3.1 (2024-10) — avoid for new work |
| Kyutai STT | https://github.com/kyutai-labs/delayed-streams-modeling | no releases, push 2026-01 | moderate | streaming, has Rust server; CC-BY-4.0 weights |
| Apple SpeechAnalyzer/SpeechTranscriber | https://developer.apple.com/documentation/speech/speechanalyzer | macOS/iOS 26 | yes (OS) | on-device; Rust via `objc2-speech` 0.3.2 or a Swift helper |
| Remote: Deepgram | https://github.com/deepgram/deepgram-rust-sdk | `deepgram` 0.11.0, 2026-09-14 | yes | official Rust SDK |
| Remote: OpenAI | GPT Live Transcribe / GPT Transcribe | 2026-07-28 | yes | `whisper-1` shuts 2027-02-26 (changelog) |
| Remote: xAI | Grok Voice Transcribe 2.0 | 2026-09 | yes | docs.x.ai release notes |

### 4.2 Text-to-speech

| Block | Repo | Latest | Maintained | Notes |
|---|---|---|---|---|
| Piper (new home) | https://github.com/OHF-Voice/piper1-gpl | v1.8.0, 2026-09-04 | yes | **GPL-3.0** now; old `rhasspy/piper` (MIT) archived; voices MIT on HF `rhasspy/piper-voices` |
| `piper-rs` + `espeak-rs` | https://github.com/thewh1teagle/piper-rs | 0.2.0 / 0.2.0, 2026-05-21 | yes | phonemizer via espeak-ng (GPL-3.0) — license impact |
| Kokoro-82M | https://huggingface.co/hexgrad/Kokoro-82M | weights Apache-2.0, 2025-04-10 | model frozen | run via sherpa-onnx (`kokoro_tts_en.rs`) or `kokoro-tts` crate 0.3.3 (2026-06-01) |
| sherpa-onnx TTS | (above) | 2.0.3 | yes | Kokoro, Kitten, Matcha, VITS/Piper, Pocket TTS, Supertonic, ZipVoice. Since 2.0.0 no espeak-ng or piper-phonemize (CHANGELOG @ v2.0.3, #4055): text goes through a lexicon and unknown words are skipped, or the caller passes phonemes (`phoneme_codepoints`) |
| espeak-ng | https://github.com/espeak-ng/espeak-ng | 1.52.0, 2024-12-12 (push 2026-09) | slow | GPL-3.0, robotic but tiny |
| System TTS | `tts` crate https://github.com/ndarilek/tts-rs | 0.26.3, 2024-07-06 | stale | wraps AVSpeech/SAPI/Speech Dispatcher; or call `say` / AVSpeechSynthesizer via objc2 |
| Kyutai TTS | https://huggingface.co/kyutai/tts-1.6b-en_fr | 2025-09-11 | moderate | streaming, CC-BY-4.0 |
| Chatterbox / CosyVoice / Orpheus / Dia | github.com/resemble-ai/chatterbox (MIT), QwenAudio/CosyVoice (Apache), canopyai/Orpheus-TTS, nari-labs/dia | pushes 2025-11…2026-07 | mixed | Python/GPU, heavier |
| Remote: ElevenLabs | `elevenlabs_rs` https://github.com/rwxbytes/elevenlabs_rs | 0.7.1, 2026-07-27 | community | no official Rust SDK found |
| Remote: OpenAI / xAI / Gemini TTS | `async-openai` 0.42.1 (2026-09-28) https://github.com/64bit/async-openai | — | yes | xAI Voice API is OpenAI-Realtime-shaped |

Kokoro catalog entry `kokoro-multi-lang-v1_0` (T7.9), checked 2026-10-07:

- Archive: release `tts-models` asset `kokoro-multi-lang-v1_0.tar.bz2` of https://github.com/k2-fsa/sherpa-onnx/releases/tag/tts-models — GitHub API digest `sha256:c5f7e2d2caf082bc1d20fb70334a61d99d20b484500aad32e7cf84c128ea3298`, 349,906,910 bytes (asset updated 2026-09-08). Re-uploaded 2026-10-26: now `sha256:60703707bc05ccd48d60e1eb723f38b07d6e474795a0b6a588d7220400e0f7a4`, 349,886,476 bytes (GitHub API, checked 2026-11-23); the per-file list below was not re-checked against it. Per-file sizes and SHA-256 in `crates/aulo-models/data/models.json` were computed from that archive (377 files, 401,239,297 bytes).
- Download: the same files from https://huggingface.co/csukuangfj/kokoro-multi-lang-v1_0 at commit `f7b96bb6bef5c5da4d3aa4f4e0498fbbf62dc78b`; all 377 sizes and hashes (LFS SHA-256, git blob SHA-1) matched the archive.
- Voice ids (sid 0–53): `scripts/kokoro/v1.0/generate_voices_bin.py` at https://github.com/k2-fsa/sherpa-onnx/tree/v1.13.8, matching the model's `speaker2id` metadata. Languages and grades: https://huggingface.co/hexgrad/Kokoro-82M/blob/main/VOICES.md. No Russian voice.
- Licences: weights Apache-2.0 (https://huggingface.co/hexgrad/Kokoro-82M); `espeak-ng-data` GPL-3.0-or-later (spec §17 D9). sherpa-onnx 2.x never reads `espeak-ng-data`; it needs `lexicon-us-en.txt` (178,401 entries, 6.21% of FLEURS en dev words missing, `docs/spikes/sherpa-onnx.md` R6).

### 4.3 VAD, turn detection, wake word

| Block | Repo | Latest | Maintained | Notes |
|---|---|---|---|---|
| Silero VAD | https://github.com/snakers4/silero-vad | v6.2.3, 2026-09-23 | yes | MIT; ONNX; in sherpa-onnx; `voice_activity_detector` crate 0.2.1 (2025-08) |
| **earshot** | https://github.com/pykeio/earshot | 1.2.2, 2026-08-19 | yes | pure-Rust streaming VAD, 16 ms frames @16 kHz; vendor claims 40× faster than Silero v6 / TEN VAD and more accurate (self-reported) |
| `webrtc-vad` | https://github.com/kaegi/webrtc-vad | 0.4.0, **2019-10-01** | no | legacy GMM VAD, avoid |
| TEN VAD | via sherpa-onnx (`ten_vad_remove_silence.rs`) | — | yes | alternative model |
| Smart Turn v3 | https://github.com/pipecat-ai/smart-turn | HF 2026-01-07 | moderate | BSD-2, semantic end-of-turn (audio) |
| LiveKit turn-detector | https://huggingface.co/livekit/turn-detector | 2026-02-11 | yes | text-based EOU, custom license |
| openWakeWord | https://github.com/dscripka/openWakeWord | v0.6.0, 2024-02-11 (push 2025-12) | low | code Apache-2.0 but **pre-trained models CC BY-NC-SA 4.0** (README); Rust port `oww-rs` 0.3.3 (2026-06-12) |
| Porcupine | https://github.com/Picovoice/porcupine | v4.0, 2025-12-11 | yes | needs Picovoice **AccessKey**; v4 bindings list has **no Rust** (`binding/`: android, dotnet, flutter, ios, java, nodejs, python, react(-native), web); `pv_porcupine` crate stale |
| `rustpotter` | https://github.com/GiviMAD/rustpotter | 3.0.2, **2023-10-01** | no | avoid |
| **sherpa-onnx KWS** | (above) `keyword_spotter.rs` | 2.0.3 | yes | open-vocabulary keywords (no per-word training), Apache-2.0 — best Rust wake-word option |

### 4.4 Audio I/O and echo cancellation

| Block | Repo | Latest | Maintained | Notes |
|---|---|---|---|---|
| `cpal` | https://github.com/RustAudio/cpal | 0.18.2, 2026-08-16 | yes | CoreAudio/WASAPI/ALSA/PipeWire |
| `rodio` | https://github.com/RustAudio/rodio | 0.22.2, 2026-03-05 | yes | playback on top of cpal |
| `rubato` | https://github.com/HEnquist/rubato | 5.0.1, 2026-10-01 | yes | resampling to 16 kHz |
| `ringbuf` | https://github.com/agerasev/ringbuf | 0.5.2, 2026-09-13 | yes | lock-free audio buffers |
| `webrtc-audio-processing` | https://github.com/tonarino/webrtc-audio-processing | 2.1.0, 2026-05-13 | yes | WebRTC APM: AEC3, NS, AGC (C++ build) |
| `aec3` (pure Rust port) | https://github.com/RubyBit/aec3-rs | 0.4.0, 2026-09-16 | young | evaluate before relying on it |
| macOS Voice Processing I/O | `AVAudioInputNode.setVoiceProcessingEnabled` — https://developer.apple.com/videos/play/wwdc2019/510/, https://developer.apple.com/videos/play/wwdc2023/10235/ | OS | yes | system AEC/NS/AGC; needs both I/O nodes in VP mode, engine stopped when enabling, may change channel count |
| sherpa-onnx speech enhancement | GTCRN / DPDFNet examples | 2.0.3 | yes | denoise, not AEC |

### 4.5 Agent plumbing: LLM clients, MCP, plugins

| Block | Repo | Latest | Maintained | Notes |
|---|---|---|---|---|
| **`rmcp`** (official MCP Rust SDK) | https://github.com/modelcontextprotocol/rust-sdk | **3.5.1, 2026-10-05** | yes | client+server, stdio/child-process/streamable HTTP, OAuth, protocol negotiation incl. new `server/discover` lifecycle |
| MCP spec | https://github.com/modelcontextprotocol/modelcontextprotocol/tree/main/schema | latest dated schema **2026-07-28** (prev 2025-11-25) | yes | — |
| `async-openai` | https://github.com/64bit/async-openai | 0.42.1, 2026-09-28 | yes | OpenAI incl. realtime types |
| `genai` | https://github.com/jeremychone/rust-genai | 0.6.5, 2026-10-05 | yes | multi-provider |
| `rig-core` | https://github.com/0xPlaygrounds/rig | 0.43.0, 2026-09-30 | yes | agent framework |
| `tokio-tungstenite` | https://github.com/snapview/tokio-tungstenite | 0.30.0, 2026-07-11 | yes | realtime WebSocket APIs |
| `livekit` | https://github.com/livekit/rust-sdks | 0.9.3, 2026-09-25 | yes | WebRTC client |
| `ort` | https://github.com/pykeio/ort | 2.0.0-rc.13, 2026-07-28 | yes (still RC) | ONNX Runtime for VAD/KWS/STT models |
| `candle-core` | https://github.com/huggingface/candle | 0.11.0, 2026-06-26 | yes | pure-Rust inference (Goose uses it) |
| `wasmtime` / `wasmtime-wasi` | https://github.com/bytecodealliance/wasmtime | **49.0.2, 2026-10-02** | yes | component model + WIT for sandboxed plugins; `component-model-async` evolving (v46 notes) — WASI P3 readiness **not verified** |
| `extism` | https://github.com/extism/extism | 1.30.0, 2026-06-04 | yes (slower) | simpler WASM plugin ABI, many guest PDKs |
| `jsonrpsee` | https://github.com/paritytech/jsonrpsee | 0.26.1, 2026-09-30 | yes | subprocess/WebSocket JSON-RPC plugins (or just use MCP over stdio) |
| `rquickjs` / `mlua` | github.com/DelSkayn/rquickjs, github.com/mlua-rs/mlua | 0.14.0 / 0.12.2 (2026-09/10) | yes | embedded scripting alternative |

### 4.6 Browser and desktop control

| Block | Repo | Latest | Maintained | Notes |
|---|---|---|---|---|
| `chromiumoxide` | https://github.com/mattsse/chromiumoxide | 0.9.1, 2026-02-25 (push 2026-04) | moderate | async CDP client, typed protocol |
| `headless_chrome` | https://github.com/rust-headless-chrome/rust-headless-chrome | 1.0.22, 2026-06-11 | yes | sync CDP |
| `fantoccini` / `thirtyfour` | github.com/jonhoo/fantoccini, github.com/stevepryde/thirtyfour | 0.22.1 / 0.37.5 | yes | WebDriver (incl. BiDi in thirtyfour) |
| `playwright` crate | https://github.com/octaltree/playwright-rust | 0.0.20, **2022-08-20** | no | use Playwright MCP / CLI as subprocess instead |
| Playwright MCP / Chrome DevTools MCP | see 2.9 | 0.0.83 / 1.10.1 | yes | spawn via `rmcp` child-process transport |
| `enigo` | https://github.com/enigo-rs/enigo | 0.6.1, 2025-08-28 (push 2026-10) | yes | synthetic mouse/keyboard, mac/Win/X11/Wayland(libei) |
| `xcap` | https://github.com/nashaofu/xcap | 0.9.8, 2026-08-01 | yes | screenshots per monitor/window |
| macOS AX | `objc2-application-services` 0.3.2 (AXUIElement), https://github.com/madsmtm/objc2; `accessibility`/`accessibility-sys` 0.2.0 (2025-03) https://github.com/eiz/accessibility; `macos-accessibility-client` 0.0.2 (trust prompt) | 2025-10 | yes (objc2) | read AX tree, perform AXPress; needs Accessibility + Screen Recording TCC grants |
| Linux AT-SPI | `atspi` https://github.com/odilia-app/atspi | 0.30.0, 2026-05-06 | yes | over `zbus` 5.19.0 |
| Windows UIA | `uiautomation` https://github.com/leexgone/uiautomation-rs | 0.25.1, 2026-09-04 | yes | or raw `windows` crate 0.62.2 |
| `accesskit` | https://github.com/AccessKit/accesskit | 0.25.1, 2026-09-25 | yes | **provider** side (makes *your* UI accessible); not for controlling other apps |
| `rdev` | https://github.com/Narsil/rdev | 0.5.3, 2023-06-26 | no (forks used, e.g. rustdesk-org) | global hotkeys; `handy-keys` 0.3.4 (2026-08-07) is a maintained alternative |
| `tauri` | https://github.com/tauri-apps/tauri | 2.12.1, 2026-10-01 | yes | desktop shell (Handy) |

### 4.7 Local speech-to-speech models (for a fully local full-duplex front end)
- Moshi (Kyutai) — https://github.com/kyutai-labs/moshi, Apache-2.0/MIT, repo has `rust/`, `moshi_mlx/` and Python implementations; push 2026-09.
- Qwen3-Omni-30B-A3B — https://huggingface.co/Qwen/Qwen3-Omni-30B-A3B-Instruct, `license:other`, 2025-09-22.
- Ultravox — https://github.com/fixie-ai/ultravox, MIT, v0.6 (2025-08-18), push 2025-12 (slowing).
- Sesame CSM — https://github.com/SesameAILabs/csm, Apache-2.0, last push 2025-05 (stale).

### 4.8 Opus codec for remote audio (T6.7)

Choice: `opus` 0.4.0 (safe bindings) over `opusic-sys` 0.7.5, which bundles libopus 1.6.1 and builds it with cmake.
Versions, dates, licences and download counts from the crates.io API (`crates.io/api/v1/crates/<name>`), repository facts
from the GitHub REST API, and crate contents from the published `.crate` files, all checked on 2026-10-07.

| Crate | Latest, updated | Licence | Build | Verdict |
|---|---|---|---|---|
| `opus` — https://github.com/SpaceManiac/opus-rs | 0.4.0, 2026-08-23; 2.6M downloads, 1.4M recent | MIT/Apache-2.0 | libopus via `opusic-sys` | **chosen**: safe API (`Encoder`, `Decoder`, `packet::get_nb_frames`), maintained, real libopus decoder for untrusted input |
| `opusic-sys` — https://github.com/DoumanAsh/opusic-sys | 0.7.5, 2026-08-06; MSRV 1.82 | BSD-3-Clause | feature `bundled` (default) builds libopus 1.6.1 with `cmake`; without it, `libopus` from `$PATH` or `OPUS_LIB_DIR` | the sys crate under `opus`; README: "bundled" needs `cmake` (`opusic-sys-0.7.5/README.md`) |
| `audiopus` / `audiopus_sys` — https://github.com/lakelezz/audiopus | 0.2.0 / 0.2.2, both 2021-04-22; last push 2023-05-09 | ISC | bundled or system libopus | rejected: unmaintained since 2021 |
| `opus-rs` (restsend) — https://github.com/restsend/opus-rs | 0.1.37, 2026-10-07; 186k downloads | BSD-3-Clause | pure Rust, no C | rejected for now: a hand port of libopus 1.6 with 278 `unsafe` occurrences (`grep -c` over `src/`), 0.1.x with a release almost daily, and a decoder fed by untrusted clients should be libopus, which is fuzzed continuously upstream. Revisit if the C build becomes a blocker |
| `unsafe-libopus` — https://github.com/DCNick3/unsafe-libopus | 0.2.0, 2024-11-21 | BSD-3-Clause | pure Rust (c2rust output of libopus **1.3.1**) | rejected: README calls it "full of unsafe", is two minor versions behind libopus, and needs a fork of `opus` |
| `opus-codec` — https://github.com/Deniskore/opus-codec | 0.2.0, 2026-08-16 | MIT OR Apache-2.0 | bindgen + cmake + pkg-config at build time | rejected: heavier build (bindgen needs libclang) than `opus` for the same libopus |
| `magnum-opus`, `opus-sys` | 2020-06-06, 2016-07-04 | MIT/Apache-2.0, MIT | | rejected: abandoned |

- libopus itself: https://github.com/xiph/opus, tag `v1.6.1` (the `tags` API lists `v1.6.1`, `v1.6`, `v1.5.2`); licence
  BSD-3-Clause (`COPYING` in the repo and in the bundled `opusic-sys-0.7.5/opus/`). Compatible with the project's
  licence; `opusic-sys` states it "has the same license requirements as C source code" (README).
- Build cost: the C build is behind the off-by-default `opus` feature of `aulo-audio`, so the default workspace build
  and CI are unchanged. The GitHub-hosted `ubuntu-24.04`, `windows-2025` and `macos-15-arm64` images list CMake
  (https://github.com/actions/runner-images, `images/*/…-Readme.md`). Windows MSVC and Linux aarch64 builds of
  `opusic-sys` are **unverified**: only macOS arm64 was built here.
- Caps (our choice, not a spec number): a packet is at most 1500 bytes (a single Opus frame is at most 1275 bytes,
  RFC 6716 §3.2.1, https://www.rfc-editor.org/rfc/rfc6716) and at most 6 frames, which bounds the decode buffer at
  120 ms, the longest Opus packet.
- SNR target (spec.md names none, so this is a proposal): 8 dB, round trip of 3 s of synthetic voiced speech (120 Hz
  pulse train through three formant resonators, 4 Hz syllable envelope) at 16 kHz, 20 ms frames, VoIP mode, aligned by
  the encoder's lookahead (104 samples). Measured: 9.8 dB at 12 kbit/s, 10.1 at 16, 10.4 at 24 (the default, 11.5 kbit/s
  average), 10.5 at 32 and 10.4 at 64. Opus is perceptual, so the waveform SNR plateaus near 10 dB whatever the rate
  and a higher target would only test the signal; 8 dB keeps about 2 dB of margin. **Unverified on real speech**: no
  recorded clip was used, and WER through the STT engine on decoded audio is not measured here.

---

### 4.9 Protobuf and gRPC for Kotlin/Native (T3.2)

Checked 2026-11-23. aulo builds for macosArm64, linuxX64, linuxArm64 and mingwX64 (spec §17 D3); no library offers a gRPC transport on all four.

| Block | Repo | Latest | Licence | Native targets | Notes |
|---|---|---|---|---|---|
| **Wire** (chosen, D10) | https://github.com/square/wire | 7.2.2, 2026-11-17 | Apache-2.0 | `wire-runtime`: all four | Its own proto parser (no `protoc`); generates messages and service interfaces |
| kotlinx-rpc gRPC | https://github.com/Kotlin/kotlinx-rpc | pre-release `0.11.0-grpc-190`, 2026-09-18 | Apache-2.0 | Apple and Linux, no mingwX64 | Client and server on gRPC core |
| pbandk | https://github.com/streem/pbandk | 0.16.0, 2024-09-03 | MIT | all four | Messages only; no release in two years, so not used |

Sources:

- **Wire artifacts per target.** Maven Central, https://repo1.maven.org/maven2/com/squareup/wire/:
  - `wire-runtime-{macosarm64,linuxx64,linuxarm64,mingwx64}/7.2.2/` exist;
  - `wire-grpc-client-linuxarm64/` does not exist, so the generated client role cannot build for linuxArm64.
- **Wire has no native gRPC transport.** Outside the JVM `GrpcClient` is an abstract class with no implementation: https://github.com/square/wire/blob/7.2.2/wire-grpc-client/src/nonJvmMain/kotlin/com/squareup/wire/GrpcClient.kt. Wire has no server runtime for native either. The transport is T3.3's.
- **kotlinx-rpc gRPC targets.** "Jvm, Android, Apple, Linux": https://github.com/Kotlin/kotlinx-rpc/blob/0.11.0-grpc-190/docs/pages/kotlinx-rpc/topics/platforms.topic. The module table there lists no `mingwX64` for any `grpc-*` module.
- **kotlinx-rpc gRPC is pre-release only.** Every gRPC build on https://github.com/Kotlin/kotlinx-rpc/releases is tagged `-grpc-<n>` and marked pre-release; the stable line (0.10.4) has no gRPC.
- **pbandk.** `lastUpdated` 2024-09-03 in https://repo1.maven.org/maven2/pro/streem/pbandk/pbandk-runtime/maven-metadata.xml.

### 4.10 HTTP/2 for the gRPC transport (T3.3)

Checked 2026-11-23. gRPC runs over HTTP/2; aulo needs it on all four targets (spec §17 D3). The creator chose nghttp2 through Conan (D11).

- **Ktor's native server has no HTTP/2.** On Kotlin/Native the CIO engine is Ktor's only server engine (https://github.com/ktorio/ktor-documentation/blob/main/topics/server-native.md), and the engine table marks CIO without HTTP/2 (https://github.com/ktorio/ktor-documentation/blob/main/topics/server-engines.md); both on `main` at 2026-11-23.
- **nghttp2** (https://github.com/nghttp2/nghttp2) is MIT: https://github.com/nghttp2/nghttp2/blob/v1.68.1/COPYING.
  - Releases: v1.71.0 (2026-11-02), v1.70.0 (2026-07-29), v1.69.0 (2026-04-19), v1.68.1 (2026-03-18) — https://github.com/nghttp2/nghttp2/releases.
  - Advisories: the newest, CVE-2026-27135 (GHSA-6933-cjhr-5qg6, high), is fixed in 1.68.1; none is newer — https://github.com/nghttp2/nghttp2/security/advisories.
  - With `NGHTTP2_STATICLIB` undefined, `nghttp2.h` declares the API as imported from a DLL on Windows (https://github.com/nghttp2/nghttp2/blob/v1.68.1/lib/includes/nghttp2/nghttp2.h); the recipe defines it for MSVC only, so `aulo-grpc`'s `nghttp2.def` defines it for mingw.
- **Conan Center** (https://github.com/conan-io/conan-center-index/tree/master/recipes/libnghttp2, checked 2026-11-23): the newest recipe is `libnghttp2/1.68.1`, revision `3a79da87678aa68876fd527ac668f52b`, pinned in `aulo-grpc/conan.lock`. It has no `tool_requires`, and the programs (`with_app`) and the HPACK tools (`with_hpack`) are off by default.
- **Its prebuilt binaries** (`conan list "libnghttp2/1.68.1#3a79da87678aa68876fd527ac668f52b:*" -r conancenter`, Conan 2.33.0): macOS armv8 and x86_64 (apple-clang 17), Windows x86_64 and armv8 (msvc 194), Linux x86_64 (gcc 13). None for Linux armv8 or MinGW.
  - aulo takes the macOS binary only. Its objects say `minos 13.0` (`otool -l`); Kotlin/Native 2.4.21 links macOS binaries for 12.0 (`minVersion.macos`), and aulo supports macOS 15+ (D3). The macOS test binary links and runs.
  - The Linux and Windows libraries are built from the recipe with Kotlin/Native's own compiler and sysroots, so they reference nothing the sysroot that links them lacks.
- **Kotlin/Native's toolchains** (https://github.com/JetBrains/kotlin/blob/v2.4.21/kotlin-native/konan/konan.properties): Linux x86_64 links against a GCC 8.3.0 / glibc 2.19 sysroot, Linux aarch64 against GCC 8.3.0 / glibc 2.25, Windows against `msys2-mingw-w64-x86_64-2` (GCC 9.2.0). The host's LLVM (`llvmHome.<host>`) has `clang`, `clang++`, `ld.lld` and `llvm-ar`, and no `llvm-ranlib` (`llvm-21-aarch64-macos-essentials-97`, listed 2026-11-23). `llvm-ar` writes the archive index itself, so the profiles in `conan/` turn CMake's ranlib off on macOS and Linux hosts.
- **Kotlin installs that toolchain in a task.** The Kotlin Gradle plugin 2.4.21 registers `downloadKotlinNativeDistribution` in every project with native targets: https://github.com/JetBrains/kotlin/blob/v2.4.21/libraries/tools/kotlin-gradle-plugin/src/common/kotlin/org/jetbrains/kotlin/gradle/targets/native/internal/KotlinNativeDownloadTask.kt. It installs Kotlin/Native and unpacks the dependencies of the project's targets. aulo's Conan tasks depend on it, so the sysroots exist on a cold cache.
- **Conan's cache is not concurrent.** Conan 2's guidelines say so and tell parallel jobs to use separate caches through `CONAN_HOME`: https://docs.conan.io/2/knowledge/guidelines.html. aulo's Conan tasks run one at a time (a Gradle build service) in their own `build/conan-home`; pyrlyn-kit's Conan task uses `~/.conan2`.
- **Sockets: ktor-network 3.6.1.** Apache-2.0; depends on kotlinx-coroutines-core 1.11.0 (the version aulo pins) and ktor-utils 3.6.1 (https://repo1.maven.org/maven2/io/ktor/ktor-network/3.6.1/ktor-network-3.6.1.pom). Maven Central has it for `macosarm64`, `linuxx64`, `linuxarm64` and `mingwx64`, with TCP and Unix-socket addresses (`InetSocketAddress`, `UnixSocketAddress`) in its common API (resolved by Gradle, 2026-11-23). aulo-grpc uses it for bytes only; HTTP/2 stays in nghttp2.
- **nghttp2's manual flow control.** With `nghttp2_option_set_no_auto_window_update`, window comes back only through `nghttp2_session_consume`. For a stream that is already gone it still updates the connection window, and closing a stream returns nothing on its own (https://github.com/nghttp2/nghttp2/blob/v1.68.1/lib/nghttp2_session.c, `nghttp2_session_consume`), so aulo-grpc consumes a closed stream's unread bytes itself.
- **Health and reflection protos.** `grpc/health/v1/health.proto` (Check, List, Watch) and `grpc/reflection/v1/reflection.proto` from grpc/grpc-proto at commit `a0515b76877ff1298b0f430198043705a216541d`, Apache-2.0 (https://github.com/grpc/grpc-proto, licence from the GitHub API, checked 2026-11-23). Both set `java_package`, and Wire 7.2.2's Kotlin target puts their classes there (`io.grpc.health.v1`, `io.grpc.reflection.v1`; seen in the generated sources, 2026-11-23).
- **Descriptors for reflection.** Kotlin/Native has no runtime reflection, so the descriptors are made at build time: `com.squareup.wire.schema.internal.SchemaEncoder(schema).encode(protoFile)` in wire-schema 7.2.2 returns a `FileDescriptorProto` (the class in `wire-schema-jvm-7.2.2.jar`, read with `javap`, 2026-11-23). The package is `internal`, so a Wire update may move it; the build of `aulo-server` then fails, not the server. A custom target takes a `SchemaHandler.Factory` instance (`CustomOutput.schemaHandlerFactory` in `wire-gradle-plugin-7.2.2.jar`).
- **grpcurl 1.9.4 and reflection v1.** grpcurl 1.9.4 lists services, describes a service and calls health against a server that serves only `grpc.reflection.v1` (aulo-server's `GrpcurlTest`, macOS arm64, 2026-11-23; release https://github.com/fullstorydev/grpcurl/releases/tag/v1.9.4).
- **Shared native source sets.** With `kotlin.mpp.enableCInteropCommonization=true` (https://github.com/JetBrains/kotlin/blob/v2.4.21/libraries/tools/kotlin-gradle-plugin/src/common/kotlin/org/jetbrains/kotlin/gradle/plugin/PropertiesProvider.kt), `nativeMain` sees one commonized binding of every target. Compiling that metadata (`assemble`, IDE sync) therefore runs Conan for every target the host builds; a per-target compile runs only its own.

### 4.11 Token storage and randomness (T3.4)

Checked 2026-11-23. aulod keeps its first API token in the OS keychain and only the token's hash in `aulo.db`; tokens come from the OS's random source.

- **Random bytes.** pyrlyn-kit has no CSPRNG (its `fs` and `process` modules, pyrlyn/packages 0.0.5). `org.kotlincrypto.random:crypto-rand` 0.6.0 (https://github.com/KotlinCrypto/random, Apache-2.0: https://github.com/KotlinCrypto/random/blob/0.6.0/LICENSE; artifacts for all four aulo targets at https://repo1.maven.org/maven2/org/kotlincrypto/random/) reads `getrandom(2)` (with a `/dev/urandom` fallback) on Linux, `CCRandomGenerateBytes` on Apple, and `BCryptGenRandom` with the system-preferred RNG on Windows (`library/crypto-rand/src/{linuxAndroidMain,darwinMain,mingwMain}` at the 0.6.0 tag).
- **macOS.** Keychain Services generic passwords: `SecItemAdd`, `SecItemUpdate`, `SecItemCopyMatching`, `SecItemDelete` (https://developer.apple.com/documentation/security/keychain-services), from Kotlin/Native's `platform.Security`.
- **Windows.** Credential Manager: `CredWriteW`, `CredReadW`, `CredDeleteW`, `CredFree` in `wincred.h`, `advapi32` (https://learn.microsoft.com/en-us/windows/win32/api/wincred/). Kotlin/Native's `platform.windows` (2.4.21) leaves `wincred.h` out, so `:aulo-secrets` binds it with its own cinterop.
- **Linux.** The Secret Service through libsecret (https://gitlab.gnome.org/GNOME/libsecret; LGPL-2.1-or-later, `COPYING` in the repository; API https://gnome.pages.gitlab.gnome.org/libsecret/). The `*v_sync` password functions take a `SecretSchema` and a `GHashTable` of attributes; they carry no `Since:` tag in `libsecret/secret-password.c` (main branch), so they predate the 0.19 additions there. libsecret and glib are LGPL, so the creator chose `dlopen` of the system library over linking it (T3.4). Neither header is in Kotlin/Native's Linux sysroot, so the few ABI types are declared in `aulo-secrets/src/nativeInterop/cinterop/libsecret.def`.
  - Checked against a real Secret Service: Ubuntu 24.04 arm64 in Colima, `libsecret-1-0` and `gnome-keyring` from the Ubuntu archive, under `dbus-run-session` with an unlocked keyring; the round-trip test passed with no fallback (2026-11-23).
  - Conan Center has a `libsecret` recipe (0.20.x and 0.21.x, listed 2026-11-23, https://conan.io/center/recipes/libsecret); not used, since it would link LGPL code into aulo.

### 4.12 TLS for TCP listeners (T3.8)

Checked 2026-11-23. The creator chose Mbed TLS (T3.8) for TLS 1.3 on all four targets through Conan.

- **Licence.** Apache-2.0 OR GPL-2.0-or-later; aulo takes it under Apache-2.0 (`LICENSE` in the Conan package of `mbedtls/3.6.7`, the same text as https://github.com/Mbed-TLS/mbedtls/blob/mbedtls-3.6.7/LICENSE).
- **Versions.** Releases: 3.6.8, 4.1.2 and 4.3.0 (2026-11-16); 3.6.7 (2026-07-07) — https://github.com/Mbed-TLS/mbedtls/releases. The 3.6 LTS branch is supported until 2027-03-28; the 3.6.8 notes recommend 4.1.x LTS for TLS users (same page).
- **Conan Center.** `conan list "mbedtls/*" -r conancenter` (Conan 2.33.0, 2026-11-23): newest 3.6.7, no 4.x; `tf-psa-crypto`, which 4.x needs, is not there either. The recipe's `config.yml` on `master` of https://github.com/conan-io/conan-center-index lists the same.
- **Configuration of the Conan build** (the deployed `mbedtls/mbedtls_config.h`, 3.6.7): TLS 1.2 and 1.3, TLS 1.3 ephemeral key exchange, ALPN, `KEEP_PEER_CERTIFICATE`, x509 write, PEM write, PSA crypto; no `THREADING_C`, so aulo's shim serialises every call; the p256-m driver is off.
- **Advisories fixed in 3.6.8, against aulo's use of 3.6.7** (https://github.com/Mbed-TLS/mbedtls/releases/tag/mbedtls-3.6.8, each linked advisory under https://mbed-tls.readthedocs.io/en/latest/security-advisories/):
  - CVE-2026-115490 (a TLS 1.3 client finishing a handshake without key material, high) needs a client configuration that permits both TLS 1.2 and 1.3; aulo sets the minimum and maximum to 1.3 on every configuration, which is the advisory's workaround.
  - CVE-2026-93845 (p256-m side channel) needs the p256-m driver, which is off.
  - The TLS 1.3 ticket leak (CVE-2026-115491) needs a valid ticket; aulo's server issues none. The rest concern TLS 1.2, renegotiation, CRLs, SAN matching, PKCS5/12 or EC J-PAKE, which aulo does not use, or local side channels (Spectre-PHT, AES table reads) that need an attacker's code on the same machine.
  - So 3.6.7 is usable for T3.8; 3.6.8 replaces it once Conan Center publishes it (a version bump needs the creator's permission).

### 4.13 Running aulod as a user service (T3.9)

Checked 2026-11-23. The design follows cofre's `owner-listener` service module (`apps/cofre/packages/crates/rust/owner-listener/src/service/`, Rust): every backend talks to a fake-able `ServiceManager`.

- **Task Scheduler** (Microsoft Learn):
  - `schtasks /Create` takes `/XML`; `/TR` "must not exceed 262 characters"; `/F` replaces an existing task — https://learn.microsoft.com/en-us/windows-server/administration/windows-commands/schtasks-create (updated 2025-10-22). The encoding `/XML` accepts is not documented (**unverified**); aulo writes UTF-16LE with a BOM and declares it, as Task Scheduler's own exports do.
  - "By default, a task will be stopped 72 hours after it starts"; `PT0S` lets it run indefinitely — https://learn.microsoft.com/en-us/windows/win32/api/taskschd/nf-taskschd-itasksettings-put_executiontimelimit.
  - `DisallowStartIfOnBatteries` and `StopIfGoingOnBatteries` default to true; `MultipleInstancesPolicy` defaults to `IgnoreNew` — https://learn.microsoft.com/en-us/windows/win32/taskschd/taskschedulerschema-settingstype-complextype.
  - `RestartOnFailure` needs `Interval` (`PT1M` to `P31D`) and `Count` (unsignedByte) — https://learn.microsoft.com/en-us/windows/win32/taskschd/taskschedulerschema-interval-restarttype-element.
  - A user without administrator rights can register a task for their own account with `InteractiveToken` and `LeastPrivilege`, without a password — https://learn.microsoft.com/en-us/windows/win32/taskschd/security-contexts-for-running-tasks (updated 2025-05-12). A `LogonTrigger` with a `UserId` starts it when that user logs on — https://learn.microsoft.com/en-us/windows/win32/taskschd/taskschedulerschema-logontrigger-triggergroup-element.
  - `/Run` starts a task now; `/End` stops the instances it started; `/Delete` does not stop a running program — https://learn.microsoft.com/en-us/windows-server/administration/windows-commands/schtasks-run, …/schtasks-end, …/schtasks-delete. The `Status` text of `/Query` is localised in practice (**unverified**), so aulo reads "Running" only as a hint.
- **launchd** (`man launchctl` and `man launchd.plist`, macOS 27.0.1): `bootstrap`/`bootout` take `gui/<uid>` and `gui/<uid>/<label>`; the output of `print` is "NOT API"; `KeepAlive` with `SuccessfulExit` false restarts the job only after a non-zero exit.
- **systemd** (systemd 262 man pages):
  - `systemctl --user enable --now`, `daemon-reload`, `is-active`, `is-enabled` and their exit codes — https://www.freedesktop.org/software/systemd/man/latest/systemctl.html.
  - `StandardOutput=append:` exists since systemd 240 — https://www.freedesktop.org/software/systemd/man/latest/systemd.exec.html and https://github.com/systemd/systemd/blob/main/NEWS.
  - Without lingering the user manager stops after the last session ends; `loginctl enable-linger` keeps it — https://www.freedesktop.org/software/systemd/man/latest/loginctl.html, https://www.freedesktop.org/software/systemd/man/latest/logind.conf.html.

### 4.14 Model downloads (T7.3)

Checked 2026-11-23.

- **Parakeet TDT 0.6B v3, int8 ONNX for sherpa-onnx** — `csukuangfj/sherpa-onnx-nemo-parakeet-tdt-0.6b-v3-int8`, pinned at commit `2bda32ec70b097a55adaa07d9a7173915b43cc78` (repo last modified 2026-11-07). Sizes and SHA-256 of `decoder.int8.onnx`, `encoder.int8.onnx` and `joiner.int8.onnx` are the LFS `oid`s of the Hub API tree at that commit — https://huggingface.co/api/models/csukuangfj/sherpa-onnx-nemo-parakeet-tdt-0.6b-v3-int8/tree/2bda32ec70b097a55adaa07d9a7173915b43cc78. `tokens.txt` is not in LFS, so its SHA-256 was computed from the downloaded file. Licence CC-BY-4.0 per the model card's metadata — https://huggingface.co/csukuangfj/sherpa-onnx-nemo-parakeet-tdt-0.6b-v3-int8. The catalog is `aulo-models/data/models.json`.
- **Moonshine base, English, quantized, for sherpa-onnx** (T7.4) — `csukuangfj2/sherpa-onnx-moonshine-base-en-quantized-2026-02-27`, pinned at commit `8f4d6c58c03d40bcea40043bb7120a878f2bbef6` (repo last modified 2026-02-27; checked 2026-11-23). Sizes and SHA-256 of `decoder_model_merged.ort` and `encoder_model.ort` are the LFS `oid`s of the Hub API tree at that commit — https://huggingface.co/api/models/csukuangfj2/sherpa-onnx-moonshine-base-en-quantized-2026-02-27/tree/8f4d6c58c03d40bcea40043bb7120a878f2bbef6. `tokens.txt` is not in LFS; its SHA-256 was computed from the downloaded file. All three files are byte-identical to the `asr-models` release archive measured in the T0.5 spike (`docs/spikes/sherpa-onnx.md`). The model card has no licence metadata; the repository's `LICENSE` (13344 bytes at that commit) says the English models are released under MIT, as does the upstream https://github.com/moonshine-ai/moonshine `LICENSE`.
- **Hugging Face `resolve` URLs** (observed 2026-11-23 with `curl -IL`): an LFS file at a commit answers 302 to `us.aws.cdn.hf.co` with `accept-ranges: bytes`; `tokens.txt`, which is not in LFS, answers 307 to `/api/resolve-cache/…`. A commit in the path keeps the bytes fixed. Checked end to end: `aulo models pull` of the whole model verified every hash, and a partial truncated to 100 MB resumed with a 206 and still matched the pin.
- **Range requests**: `Range: bytes=N-`, a `206` with `Content-Range: bytes N-M/L`, a `200` from a server that ignores the range, and `416` for an unsatisfiable range — RFC 9110 §14 (https://www.rfc-editor.org/rfc/rfc9110#section-14).
- **Streaming SHA-256**: okio's `HashingSink.sha256` is in okio's common code, so all four native targets have it — https://github.com/lysine-dev/okio/blob/parent-3.18.2/okio/src/commonMain/kotlin/okio/HashingSink.kt (okio 3.18.2, the version Wire 7.2.2 brings; `github.com/square/okio` now redirects there). It replaces a second hashing library (ketch uses KotlinCrypto `sha2`, `apps/ketch`).
- **Durability**: pyrlyn-kit's `appendSink` cannot fsync (`fs/Entries.kt`, pyrlyn/packages 0.0.5), so a verified file is renamed without an fsync. A power loss can leave a short file under the final name; `aulo models` tells it apart by the pinned size and downloads it again.

### 4.15 Markdown parsing for speech (T7.15)

The speakable-text normalizer in `aulo-voice` needs a CommonMark parser with GFM tables and strikethrough that runs on every Kotlin/Native target.

- **org.jetbrains:markdown 0.7.18** (JetBrains, the parser behind IntelliJ's Markdown support). Apache-2.0; latest version on Maven Central, published 2026-10-15; native artifacts for `macosArm64`, `linuxX64`, `linuxArm64` and `mingwX64`, none with dependencies of their own. Sources: https://repo1.maven.org/maven2/org/jetbrains/markdown/0.7.18/markdown-0.7.18.pom and https://repo1.maven.org/maven2/org/jetbrains/markdown/maven-metadata.xml (checked 2026-11-23); https://github.com/JetBrains/markdown.
- API in 0.7.18 (from its sources jar on Maven Central, checked 2026-11-23): `MarkdownParser(flavour, assertionsEnabled, cancellationToken)` and `buildMarkdownTreeFromString(CharSequence)`; the one-argument constructor and the `String` overload are deprecated. `GFMFlavourDescriptor` adds tables, strikethrough, autolinks, math, alerts and highlights. `EntityConverter.replaceEntities` escapes for HTML output (it turns `&` back into `&amp;`), so it cannot decode entities into plain text; `Entities.map` is the public name-to-code-point table.
- Measured here (`SpeakableTest`, macOS debug build): parse time grows with the square of block-quote nesting depth — 4000 nested `>` take 0.8 s and 64 KiB of `>` take about 3.5 minutes — so the normalizer keeps at most 16 quote and list markers per line before parsing. Other hostile 64 KiB inputs (nested brackets, emphasis, backticks, `<`) parse in about 1 s.

### 4.16 OpenAI-compatible transcription (T7.6)

Checked 2026-11-23. The pages carry no version or date. Sources:
- Reference (R): https://developers.openai.com/api/reference/resources/audio/subresources/transcriptions/methods/create
- Guide (G): https://developers.openai.com/api/docs/guides/speech-to-text

`platform.openai.com/docs/api-reference/audio/createTranscription` and `/docs/guides/speech-to-text` redirect (301) to these.

- **Request**: `POST /v1/audio/transcriptions` as `multipart/form-data`. Only `file` and `model` are required (R).
  - Accepted file types: flac, mp3, mp4, mpeg, mpga, m4a, ogg, wav, webm (R).
  - Files are at most 25 MB (G). aulo sends 16 kHz 16-bit mono WAV and caps an utterance at 10 minutes (19.2 MB).
- **Fields aulo sends**:
  - `response_format`: `json` is the default, and the only format `gpt-4o-transcribe` and `gpt-4o-mini-transcribe` take (R).
  - `stream`: `true` asks for server-sent events. `whisper-1` ignores it (R). The guide streams with `gpt-transcribe` and says existing `gpt-4o-*-transcribe` integrations stream too (G).
  - `language`: one ISO-639-1 code (R). For `gpt-transcribe`, the guide says "`languages` replaces the singular `language` field. Don't send both fields." (G). What `gpt-transcribe` does with `language` alone is **unverified**, so aulo sends `languages[]` to models named `gpt-transcribe*`.
  - Array fields use the bracket form, one part per element: `-F 'languages[]=en'`, `-F "include[]=logprobs"` (R, G).
- **Models**: the guide says to "Start with gpt-transcribe". It lists `whisper-1`, `gpt-4o-transcribe`, `gpt-4o-mini-transcribe` and `gpt-4o-transcribe-diarize` as deprecated, shutting down on 2027-02-26 (G). The reference's enum also has `gpt-4o-mini-transcribe-2025-12-15` (R).
- **JSON answer** (`response_format=json`):
  - `text`, plus `usage` (`type` `tokens` or `duration`) (R).
  - `languages`, an array of `{code}`, comes from `gpt-transcribe` only (R).
  - `logprobs` comes only with `include[]=logprobs` (R).
  - Other compatible servers may return a single `language`. aulo takes either when it is a language tag.
- **Stream**: server-sent events, in the format MDN describes (R). Each event is a `data:` line with a JSON object, and a blank line ends it.
  - `transcript.text.delta` carries `delta` (plus `segment_id` when diarizing).
  - `transcript.text.done` carries `text`, `languages` (`gpt-transcribe`) and `usage`.
  - `transcript.text.segment` comes only with `diarized_json` (R, G).
  - The examples end with `transcript.text.done`. Neither page shows a `data: [DONE]` sentinel, nor the response's `Content-Type`; both are **unverified**.
  - aulo ends the stream at `transcript.text.done`, accepts a `[DONE]` as chat-style servers send it, and reads a JSON body from a server that answers without a stream.
- **Errors**: neither page documents the error body. aulo reads the `{"error": {"message": ...}}` shape of OpenAI's other endpoints when it is there (**unverified** for this endpoint) and the raw text otherwise.
- **The local model runner**: at pyrlyn/runa `b86ede9` (2026-11-22), `git grep -i transcri` finds nothing. The Kotlin rewrite has no transcription endpoint yet; the `serve.rs` row in 6.2 describes the retired Rust workspace.

### 4.17 OpenAI-compatible speech (T7.13)

Checked 2026-11-23. Sources:
- Spec (S): `openapi.yaml` in https://github.com/openai/openai-openapi at `2a24dea` (2026-11-21), `createSpeech` and `CreateSpeechRequest`.
- Guide (G): https://developers.openai.com/api/docs/guides/text-to-speech (no version or date on the page).

- **Request**: `POST /v1/audio/speech` with a JSON body; `model`, `input` and `voice` are required (S).
  - `input` is at most 4096 characters (S). aulo cuts longer text at whitespace into several requests.
  - `voice`: a built-in name (`alloy`, `ash`, `ballad`, `coral`, `echo`, `fable`, `onyx`, `nova`, `sage`, `shimmer`, `verse`, `marin`, `cedar`) or a custom `{ "id": ... }` (S). There is no call that lists voices, so aulo takes its voice list from config and sends a name.
  - `response_format`: `mp3` (default), `opus`, `aac`, `flac`, `wav`, `pcm` (S). `pcm` is "the raw samples in 24kHz (16-bit signed, low-endian), without the header" (G). The Java example plays it as 24 000 Hz, 16-bit, mono (G).
  - `speed`: 0.25 to 4.0, default 1.0 (S). aulo's `SpeechRate` (0.5 to 2.0) fits inside and is sent only when it is not 1.0.
  - `instructions` (not for `tts-1` and `tts-1-hd`) and `stream_format` (`audio`, the default, or `sse`) exist (S); aulo sends neither and reads the default raw audio stream.
- **Answer**: the audio file content, sent chunked; the listed types include `audio/pcm` and `application/octet-stream` (S). Which of them a `pcm` answer carries is **unverified**, so aulo takes either, or none. The error body is not documented for this endpoint; aulo reads the `{"error": {"message": ...}}` shape when it is there (**unverified**), as for transcription.
- **Models and their end**: `tts-1`, `tts-1-hd`, `gpt-4o-mini-tts`, `gpt-4o-mini-tts-2025-03-20` and `gpt-4o-mini-tts-2025-12-15` are deprecated and shut down on 2027-01-06 (S, G). The guide says to migrate to `gpt-realtime-2.1-mini` through the Realtime API, which "isn't a supported model for /v1/audio/speech" (G). After that date the endpoint matters for OpenAI-compatible local and third-party servers only; speaking through OpenAI itself needs a Realtime API engine.

### 4.18 macOS system voices (T7.10)

Sources: the macOS 27.2 SDK header `AVFAudio.framework/Headers/AVSpeechSynthesis.h` (Xcode command line tools, checked 2026-11-23) and spikes on macOS 27.0 (Darwin 27.0.0, Apple silicon, 2026-11-23; Swift scripts, not kept).

- `-[AVSpeechSynthesizer writeUtterance:toBufferCallback:]` (macOS 10.15+) hands synthesized audio to a callback instead of the speaker; the header says it is for storing or further processing speech. This is what lets aulod play the audio itself, so barge-in and echo cancellation see it.
- The header: the buffers come in the format of the voice's `audioFileSettings` (macOS 10.15+). Spike: `AVSampleRateKey` there matched the rate of every buffer written (16 000, 22 050 or 48 000 Hz), and the buffers were mono `Float32`, non-interleaved. The voice list therefore carries each voice's rate, and nothing is resampled.
- `AVSpeechUtterance.rate` is pinned between `AVSpeechUtteranceMinimumSpeechRate` and `AVSpeechUtteranceMaximumSpeechRate` (header); at run time they are 0.0 and 1.0, and `AVSpeechUtteranceDefaultSpeechRate` is 0.5. The header gives no pace for a rate. Spike, one 13-word sentence: Samantha (en-US) lasted 7.25, 6.04, 5.24, 4.43, 4.04, 2.97, 2.35, 1.62, 1.29 and 1.00 s at rates 0, 0.1, 0.25, 0.375, 0.5, 0.5625, 0.625, 0.75, 0.875 and 1; Milena (ru-RU) gave the same pace ratios within 2%. `appleRate` in `aulo-speech-system` interpolates between these points.
- Spike: with no run loop on the main thread no buffer ever arrives. With the main thread in `CFRunLoopRun`, `writeUtterance` may be called from another thread and the callbacks arrive on the main thread; a zero-length buffer ends the utterance. A first sentence took 1.1 s to synthesize 4.8 s of speech, later ones 0.07–0.8 s.
- Spike: `stopSpeakingAtBoundary:` returns false and does not stop a `writeUtterance`; the helper therefore drops a cancelled reply's late audio instead of stopping the synthesizer.
- `AVSpeechSynthesisVoice.speechVoices` listed 180 voices on the spike machine; `voiceWithLanguage:` with nil gave the voice of the system's language (Samantha), and per language it gives that language's default (49 defaults).

## Part 5. Conclusions and ideas to borrow (for a Rust voice computer-control agent)

1. **Two-brain voice design.** Front: cheap full-duplex/realtime voice (GPT-Live 1, Gemini 3.8 Live, xAI Voice
   Agent) or a local cascade. Back: the real agent with tools. The front never executes tools directly; it consults
   the back, which enforces policy (OpenClaw `agent-consult`, GPT-Live "delegate to backend agent"). Speak progress
   fillers while tools run (DevDay 2026), and "look at the screen" instead of reading code.
2. **Local cascade in Rust is fully buildable today**: `cpal` → macOS VP-IO or `webrtc-audio-processing` (AEC) →
   `earshot` or Silero (VAD) → sherpa-onnx KWS (wake word = agent's name) → sherpa-onnx Parakeet/Moonshine streaming
   STT (or Apple SpeechAnalyzer) → LLM → sherpa-onnx Kokoro TTS (Apache weights; avoid Piper's GPL if that matters)
   → `rodio`. Add a semantic end-of-turn model (Smart Turn v3, BSD-2) on top of VAD; barge-in on by default.
   One crate (`sherpa-onnx` 1.13.8) covers VAD+KWS+STT+TTS — fewest moving parts.
3. **Control ladder**: MCP/connectors (`rmcp` 3.5.1) → browser via accessibility tree (Playwright MCP / CDP via
   `chromiumoxide`) → OS accessibility tree (AX / AT-SPI / UIA) → screenshot + vision + `enigo` as last resort. Use
   normalized coordinates (Gemini 0–999) to stay resolution-independent; batch actions with stop-on-first-failure.
4. **Isolation options**, cheapest first: background-window control on the user's desktop (Claude, macOS 15+);
   separate OS user/session (Windows agent workspace idea, portable to macOS as a second user + Screen Sharing);
   VM/container (Grok Bot, Muse Secure VM, dots). Human takeover for passwords/2FA/CAPTCHA — never let the agent type
   secrets; vault credentials out of model reach (Muse).
5. **Permission model** that holds up: per-app and per-site grants (Allow once / Always / Never), category blocklist
   (finance, crypto), deterministic fail-closed policy outside the model (OpenClaw), a separate reviewer step for
   consequential actions (Muse Sentinel, "auto-review" at OpenAI/Grok), **read-only mode when unattended** (dots),
   tamper-evident audit log (Windows). Voice must not widen access (Grok Bot).
6. **Skills**: record-a-demo → skill (Grok "Teach a task"); AgentSkills-style folders; prefer CLI+skill over huge MCP
   schemas for token cost (Playwright MCP README).
7. **Plugins**: MCP over stdio as the default extension ABI (every product above speaks it); WASM components via
   `wasmtime` 49 for untrusted in-process plugins; avoid in-process native plugins (OpenClaw's weak spot).
8. **Avoid / stale**: `webrtc-vad` (2019), `rustpotter` (2023), `playwright` crate (2022), `vosk` releases (2024),
   `OpenInterpreter/01` (2024), Porcupine for Rust (no binding, AccessKey), openWakeWord pre-trained models in
   commercial use (CC BY-NC-SA), the fake `OpenAI-Dots` GitHub repo.

---

## Part 6. Reusable code in the listepo workspace

Read from the local checkouts on 2026-10-07 (primary source: the repositories' own files). Paths are relative to
`/Users/listepo/GitHub/listepo/`. GitHub homes: `pyrlyn/cox`, `pyrlyn/runa`, `pyrlyn/rtok`, `pyrlyn/ketch`.

### 6.1 cox (terminal coding agent, Rust, GPL-3.0-or-later OR LicenseRef-cox-Royalty-Free — `apps/cox/Cargo.toml`)

None of the coding agent crates is on crates.io; internal deps use `path` + `version = "0.1.2"`. Crate ownership:
`apps/cox/AGENTS.md:28-62`.

| What | Where | Notes |
| --- | --- | --- |
| Provider trait | `apps/cox/crates/cox-protocol/src/traits.rs:172-197` | `stream(req, sink, cancel) -> Usage`; `Caps`, `count_tokens` |
| Neutral types | `apps/cox/crates/cox-protocol/src/types.rs:1566` (`Request`), `:1594` (`ProviderEvent`), `:1658` (`Caps`), `:1673` (`ToolSpec` with `Risk`, `Concurrency`) | Streamed text and tool calls on every wire |
| Submission / Event | `types.rs:976`, `types.rs:1147` | The event-driven core every surface consumes |
| Wires | `cox-provider-openai` (Chat, Responses), `cox-provider-anthropic` (Messages, typify types), `cox-provider/src/lmstudio.rs` | OpenAI-compatible vendors need no code (`apps/cox/config/default.toml:45-145`) |
| Credentials | `apps/cox/crates/cox-provider-http/src/http.rs:53-77` | env var first, then keyring `cox/<section>` |
| One provider per session (limitation) | `apps/cox/crates/cox-session/src/provider.rs:27-120` | Tiers only change the model |
| Model catalog | `apps/cox/crates/cox-models/src/catalog.rs:247` (`Catalog::load`), `:294` (`get`) | Built-in < config < prices.toml + served overlay |
| Agent loop | `apps/cox/crates/cox-core/src/session.rs:289` (`Session::new`), `:908` (`submit`) | Loop states and rules: `apps/cox/plan.md:315-347` |
| Tool trait | `apps/cox/crates/cox-protocol/src/traits.rs:242` | `spec`, `subject`, `risk`, `touches`, `call(input, &ToolCx)` |
| Permissions | `apps/cox/crates/cox-permission/src/lib.rs:115` (`decide`) | Claude Code rule grammar; decision order `apps/cox/plan.md:560-576` |
| Bash risk classifier | `apps/cox/crates/cox-tools/src/bash/classify.rs` | tree-sitter |
| Sandbox | `apps/cox/crates/cox-sandbox/src/sandbox/mod.rs:87` (`command`), `:126` (`argv`), `src/path.rs:41` (`confine`) | Seatbelt, bwrap, Landlock+seccomp |
| Sanitizer | `apps/cox/crates/cox-sanitize/src/lib.rs:33` | Terminal escapes and bidi |
| MCP client and server | `apps/cox/crates/cox-mcp/src/client.rs:244` (`connect`), `:357` (`tools`), `:442` (`connect_all`); `discovery.rs`, `auth.rs`, `elicit.rs`, `server.rs` | rmcp 3.2 (lock 3.5.0); failing server becomes a notice |
| Hooks, skills | `apps/cox/crates/cox-ext/src/hooks.rs` (`HookChain`:123), `skills.rs`; hook events `cox-protocol/src/types.rs:488` | Claude Code JSON protocol |
| WASM plugins | `apps/cox/crates/cox-plugin` (extism 1.30, wasmtime 43), `grant.rs` | Grants tied to the package digest, per-call deadline and memory cap |
| Voice (push-to-talk) | `apps/cox/crates/cox-voice/src/capture.rs:36,68`, `transcribe.rs:29,55`, `lib.rs:85`; trait `cox-protocol/src/traits.rs:728` | whisper-rs 0.16, cpal 0.18, rubato 5; pinned model hashes in `data/whisper-models.json` |
| Browser trait (host-supplied) | `apps/cox/crates/cox-app/src/browser.rs` | `browser_open`, `browser_read`, `browser_screenshot` |
| Config, store, telemetry | `cox-config` (figment, provenance, schema drift test), `cox-store` (Diesel + SQLite), `cox-telemetry` | Pattern for aulo-config/store/telemetry |
| Crate-boundary test | `apps/cox/crates/cox/tests/deps.rs` | Pattern for T2.2 |

### 6.2 the local model runner (local-first AI runner, Rust, MIT OR Apache-2.0 — `apps/runa/Cargo.toml`)

| What | Where | Notes |
| --- | --- | --- |
| OpenAI/Anthropic-compatible server (Rust workspace, retired; see 4.16) | `apps/runa/crates/runa/src/serve.rs:143-149` | `/v1/chat/completions`, `/v1/messages`, `/v1/embeddings`, `/v1/audio/transcriptions`; axum 0.8, port 8080 |
| Streaming caveat | `serve.rs:548` (`generate_events` returns `Vec<GenEvent>`), `serve.rs:330-339` (replayed as SSE) | Time to first token = full generation time (T1.19) |
| Engine | `apps/runa/crates/runa-engine/src/load.rs:685`, `generate.rs:134,146` | llama-cpp-2 =0.1.133, optional mistralrs =0.8.1 |
| Fit checker | `apps/runa/crates/runa-fit` (`verdict.rs`, `planner.rs`) | GGUF header reader, hardware probe |
| ASR and audio | `apps/runa/crates/runa-media/src/asr.rs:100,300-325,441` | whisper-rs, energy VAD, decode/resample, WER helper; Parakeet is a stub |
| Cloud clients | `apps/runa/crates/runa-cloud/src/openai.rs:131,150`, `anthropic.rs:147`, `secrets.rs` | Collect-then-return, not incremental; `reject_inline_secrets` |
| MCP client | `apps/runa/crates/runa/src/mcp.rs` | stdio only, `pub(crate)` |
| Bin-only crate | `apps/runa/crates/runa` | serve/pool/mcp are `pub(crate)` (T1.20) |

### 6.3 the token-reduction CLI, the package manager, packages

| What | Where | Notes |
| --- | --- | --- |
| MCP server over stdio | `apps/rtok/src/mcp.rs:61` (`run`), `:573`, `:591`, `:657` (`call_tool`) | rmcp 3.2 model types |
| Register MCP in agent hosts | `apps/rtok/crates/rtok-agent-sdk/src/lib.rs:84` (`backup`), `:325` (`write_atomic`), `:377` (`register_mcp`), `:424` (`unregister_mcp`) | Foreign-config rule in practice |
| Plugin SDK and WASM host | `apps/rtok/crates/rtok-plugin-sdk/src/lib.rs:328` (`trait Plugin`), `apps/rtok/src/plugins/wasm.rs:74,101,243` | wasmi host behind feature `wasm-host` |
| Hooks with fail-open | `apps/ketch/crates/ketch-core/src/hooks.rs:96,100,144` | `run_or_warn` |
| Resident IPC | `apps/rtok/crates/rtok-hook/src/lib.rs:1-6` | Length-prefixed frames over UDS / named pipe |
| Process capture | `apps/rtok/src/proc.rs:34` | Never waits on pipe EOF |
| Single-instance lock, kill process group | `apps/rtok/crates/rtok-sys/src/lib.rs:11` | The only crate allowed `unsafe` |
| Layered config | `apps/rtok/src/config/layers.rs:379,504,584`; `apps/ketch/crates/ketch-core/src/toml_file.rs:21,27,105` | Known duplicate to extract (T1.14) |
| Sanitizer | `apps/rtok/src/sanitize.rs:34,70,82` | Duplicate of cox-sanitize and ketch changelog::sanitize |
| Rotating log | `apps/rtok/crates/rtok-log/src/lib.rs:23,76,121` | |
| Storage | `apps/rtok/src/store/mod.rs` | One SQLite file, WAL, FTS5, Diesel |
| Signature checks | `apps/ketch/crates/ketch-core/src/trust.rs` | sigstore / minisign / pgp (T11.11) |
| File backup | `packages/crates/file-backup/src/lib.rs:19,31` | crates.io 0.1.1 |
| CI templates | `packages/infra/.github/workflows/ci-rust.yml`; `packages/crates/.github/workflows/{ci,bump,release,pipeline}.yml`; `apps/ketch/.github/workflows/ci.yml:28-63` | Linux x86_64/aarch64, macOS aarch64, Windows x86_64 |
| Release | `apps/ketch/dist-workspace.toml` | cargo-dist 0.32.0, Homebrew tap |

### 6.4 Not found anywhere in the workspace

TTS, wake-word detection, streaming ASR, Silero VAD, gRPC, browser automation, desktop accessibility control, and
a tray/desktop UI written in Rust (the package manager and the coding agent desktops are SwiftUI/WinUI over UniFFI). These are new code in aulo,
built on the blocks in Part 4.
