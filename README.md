<p align="center">
  <img src="docs/images/whatsappsrv-logo-512.png" alt="WhatsAppSRV Logo" width="128">
</p>

<h1 align="center">WhatsAppSRV</h1>

<p align="center"><strong>Bridge your Minecraft server and WhatsApp community with one JAR.</strong></p>

<p align="center">
  <a href="https://github.com/mohsinmomin440/WhatsAppSRV/actions/workflows/build.yml"><img alt="Build" src="https://github.com/mohsinmomin440/WhatsAppSRV/actions/workflows/build.yml/badge.svg"></a>
  <img alt="Version 1.1.0" src="https://img.shields.io/badge/version-1.1.0-25D366.svg">
  <a href="LICENSE"><img alt="License" src="https://img.shields.io/badge/license-MIT-25D366.svg"></a>
  <img alt="Paper and Spigot 1.16.5+" src="https://img.shields.io/badge/Paper%20%7C%20Spigot-1.16.5%2B-62B47A">
  <img alt="Java 8+ / Node.js 24+" src="https://img.shields.io/badge/Java%208%2B%20%7C%20Node.js%2024%2B-3776AB">
</p>

<p align="center">
  <a href="#quick-start">Quick start</a>
  · <a href="#gallery">Gallery</a>
  · <a href="#commands-from-whatsapp">WhatsApp commands</a>
  · <a href="#building-from-source">Build from source</a>
  · <a href="SECURITY.md">Security</a>
</p>

<p align="center">
  <img src="docs/images/console-banner.png" alt="WhatsAppSRV v1.1.0 startup banner in a Minecraft server console" width="880">
</p>

<p align="center"><sub>The WhatsAppSRV v1.1.0 startup banner in a Minecraft server console.</sub></p>

WhatsAppSRV relays chat and server events, renders real player skins along with graphical status, advancement, and death cards, and exposes a deliberately small set of safe WhatsApp commands. Its private Node.js + `whatsapp-web.js` bridge is packaged inside the plugin JAR and managed automatically, including on Linux x64 and ARM64 Pterodactyl hosts.

> [!WARNING]
> WhatsAppSRV uses the unofficial `whatsapp-web.js` client. It is not affiliated with or endorsed by WhatsApp or Meta. Automated accounts can be logged out, rate-limited, or restricted. Avoid spam and use a separate WhatsApp account you can afford to lose.

## At a glance

| | |
| --- | --- |
| **Install** | Drop one JAR into `plugins/`; the private bridge and browser are prepared automatically. |
| **Minecraft** | Paper or Spigot 1.16.5 and newer. |
| **Hosting** | Linux x64 and ARM64, including restricted Pterodactyl containers. |
| **WhatsApp target** | Select one group or DM by its readable name. |
| **Session** | Linked-device login persists across normal server restarts. |
| **Created by** | [Mohsinali Momin](https://github.com/mohsinmomin440). |

## Highlights

- One-JAR installation with an embedded, localhost-only bridge (`127.0.0.1:3210`)
- Automatic private Node.js runtime setup on Linux x64 and ARM64
- QR login in the server console and saved as `plugins/WhatsAppSRV/bridge/qr.png`
- Persistent linked-device session across normal server restarts
- Readable group and DM selection with `/wasrv chats` and `/wasrv select`
- Two-way Unicode chat relay, including normal WhatsApp emoji
- Join/leave cards with the player's real skin head and online count
- Graphical 960×540 advancement cards with the player's skin and readable advancement titles
- Graphical 960×540 death-location cards with exact coordinates and a real nearby-block map
- Optional `SkinsRestorer` integration, Bukkit profile fallback, then Steve/Alex fallback
- Startup and shutdown notifications
- Safe WhatsApp commands with direct replies and progress/result reactions (`⏳`, `✅`, `❌`)
- Graphical `/status` card with server icon, TPS, memory, uptime, version, players, and skin heads
- Admin-only `/whitelist add`, `/whitelist remove`, and `/whitelist list`
- Exact sender + exact full-command allowlists for optional console commands
- Colored, fixed-width ASCII startup branding with built-in Mohsinali Momin credits

## Gallery

<table>
  <tr>
    <td align="center" colspan="2">
      <img src="docs/images/status-card-preview.png" alt="WhatsAppSRV graphical /status card preview" width="85%">
      <br>
      <sub><strong>Live Server Status (<code>/status</code>)</strong> — TPS, memory usage, uptime, server version, icon, and online player heads.</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="docs/images/advancement-card-preview.png" alt="WhatsAppSRV advancement card preview" width="100%">
      <br>
      <sub><strong>Advancement Card</strong> — player avatar, advancement title, progression category, and description.</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/images/death-card-preview.png" alt="WhatsAppSRV death location card preview" width="100%">
      <br>
      <sub><strong>Death Location Card</strong> — death cause, exact coordinates, world/biome metadata, and sampled terrain block map.</sub>
    </td>
  </tr>
</table>

## Requirements

- Paper or Spigot 1.16.5 or newer
- A Java version supported by your Minecraft server (Java 17 or newer is recommended; plugin bytecode targets Java 8)
- Linux x64 or ARM64 for automatic Node.js runtime installation
- Node.js 24 or newer only when supplying a custom `runtime.node-executable` (the automatic runtime is already compatible)
- At least 750 MB of free persistent storage (1 GB recommended) for Node.js, npm packages, Chromium, and session data
- Outbound HTTPS access to download the verified Node.js runtime and browser dependencies
- Permission to launch child processes inside the host container

## Quick start

1. Build `WhatsAppSRV.jar` from source (see [Building from source](#building-from-source)).
2. Copy `target/WhatsAppSRV.jar` (Maven) or `build/libs/WhatsAppSRV.jar` (Gradle) into your server's `plugins` directory.
3. Start the Minecraft server and allow the first-start installation to finish. Small hosts can take several minutes.
4. In WhatsApp, open **Linked devices → Link a device** and scan the QR shown in the server console. You can also download `plugins/WhatsAppSRV/bridge/qr.png` through your host file manager.
5. Wait for `WhatsApp client is ready` in the console.
6. Run `/wasrv chats` from the server console or as a server operator.
7. Choose the numbered group or DM with `/wasrv select <number>`.
8. After the automatic bridge restart is ready, run `/wasrv test`.

Example console setup:

```text
wasrv chats
wasrv select 2
wasrv status
wasrv test
```

The linked-device login is saved in `plugins/WhatsAppSRV/session`. A normal restart does not require another QR scan. Never publish, share, or commit that directory.

## Minecraft administration commands

All commands require `whatsappsrv.admin`, which defaults to server operators (`op`).

| Command | Description |
| --- | --- |
| `/wasrv status` | Show the embedded runtime, bridge readiness, and selected target. |
| `/wasrv chats` | List up to 50 WhatsApp groups and DMs by readable name. |
| `/wasrv select <number>` | Save an item from the latest chat list and restart the bridge. |
| `/wasrv senders` | Privately show recently observed sender IDs in the Minecraft console. |
| `/wasrv test` | Queue a test message to the selected WhatsApp chat. |
| `/wasrv reload` | Reload configuration and restart the embedded bridge. |
| `/wasrv credits`, `/wasrv about` | Show the colored WhatsAppSRV banner, version, and creator credit. |

`/wasrv senders` exists for configuration only. Sender IDs are never exposed by a WhatsApp command.

## Commands from WhatsApp

A message beginning with `/` in the selected chat is treated as a command and is not broadcast into Minecraft. WhatsAppSRV reacts with `⏳` while it works, then replies directly to that message and changes the reaction to `✅` or `❌`.

| Command | Access | Result |
| --- | --- | --- |
| `/players`, `/list`, `/online` | Read-only | Online count and player names. |
| `/status` | Read-only | Graphical server card with TPS, RAM, uptime, version, server icon, and online player heads. |
| `/tps` | Read-only | Paper's 1, 5, and 15 minute TPS values. |
| `/version` | Read-only | Full Minecraft server version. |
| `/ping` | Read-only | Bridge/server response check and player count. |
| `/about`, `/credits` | Read-only | WhatsAppSRV version, project link, and creator credit. |
| `/help`, `/commands` | Read-only | Available WhatsApp commands. |
| `/whitelist add <username>` | WhatsApp group admin | Add one validated Minecraft username to the whitelist. |
| `/whitelist remove <username>` | WhatsApp group admin | Remove one validated Minecraft username from the whitelist. |
| `/whitelist list` | WhatsApp group admin | List the current Minecraft whitelist. |

Whitelist usernames must match normal Minecraft account-name syntax (`[A-Za-z0-9_]{3,16}`). These dedicated commands never expose `whitelist on`, `whitelist off`, `reload`, or arbitrary arguments.

### Authorization model

The defaults are intentionally conservative:

1. Built-in status commands are read-only. An empty `whatsapp-commands.allowed-sender-ids` list allows members of the selected chat to use them; populate the list to restrict access.
2. Whitelist changes require the sender to be an administrator of the selected WhatsApp group. Explicit IDs in `whatsapp-commands.admin-sender-ids` can grant the same limited administrative access where group-admin metadata is unavailable, such as a selected DM. A populated general `allowed-sender-ids` list still applies first.
3. Arbitrary console execution is disabled by default. If enabled, the sender must pass the group-admin/explicit-admin gate, independently match `whatsapp-commands.console.allowed-sender-ids`, and send a command that **exactly** matches an entire entry in `whatsapp-commands.console.allowlist`.

There is no prefix or partial matching for console commands. Allowing `tps` does not allow `tps anything`, and allowing `whitelist list` does not allow `whitelist off`.

## Relayed events and media

Each relay can be enabled independently under `forward` and its text can be changed under `formats`:

- Minecraft chat → WhatsApp
- WhatsApp text and Unicode emoji → Minecraft
- Player joins and leaves
- Death messages (with graphical location card)
- Non-recipe advancements (with graphical trophy card)
- Server startup and shutdown

Advancements are delivered as 960×540 trophy cards using the same `SkinsRestorer`-first avatar lookup as the status command. Deaths are delivered as location cards containing the death message, player avatar, world, biome, dimension, exact X/Y/Z coordinates, and a top-down map sampled from the real blocks around the death point.

Vanilla Minecraft chat cannot embed a WhatsApp sticker, image, video, document, location, or voice note. WhatsAppSRV preserves those messages as readable labels such as `[Sticker]`, `[Image]`, and `[Voice message]`, including a text caption when available. Normal Unicode emoji is kept unchanged; its appearance in Minecraft depends on the client's font or resource pack.

## Player skins and status graphics

For join/leave images and the `/status` player grid, skin lookup follows this order:

1. The selected skin reported by `SkinsRestorer`, when the plugin is installed and exposes a compatible API.
2. The texture attached to the Bukkit player profile.
3. A deterministic Steve or Alex fallback.

`SkinsRestorer` is a soft dependency; WhatsAppSRV starts normally without it. Image downloads and rendering happen off the server thread, and a text fallback is sent if image delivery fails.

The status card uses the server icon when one is available and falls back to a built-in visual when it is not. TPS is available on Paper-compatible servers; unsupported metrics are shown as unavailable rather than failing the command.

## Configuration

The generated configuration is `plugins/WhatsAppSRV/config.yml` (template: [`src/main/resources/config.yml`](src/main/resources/config.yml)). Important sections are:

| Key | Purpose |
| --- | --- |
| `target-chat-id` / `target-chat-name` | Selected WhatsApp destination; normally managed by `/wasrv select`. |
| `whatsapp-commands` | Command toggle, cooldown, reply limits, and sender access. |
| `whatsapp-commands.admin-sender-ids` | Optional explicit administrators for limited whitelist commands. |
| `whatsapp-commands.console` | Disabled-by-default exact console allowlists. |
| `player-heads` | Join/leave image toggles. |
| `event-cards` | Advancement/death image toggles and death-map radius (`3–8`). |
| `forward` | Individual relay event toggles. |
| `formats` | Outbound and inbound message templates. |
| `incoming.max-message-codepoints` | Maximum WhatsApp text relayed into Minecraft. |
| `runtime` | Automatic startup, crash auto-restart (`auto-restart`, `max-restart-attempts`), Node version, custom executable, and install timeout. |
| `console-banner.enabled` | Show the colored ASCII startup banner and Mohsinali Momin credit. |

After editing configuration, run `/wasrv reload`. Do not hand-edit `bridge/config.json`; it is regenerated automatically from `config.yml`.

### Safe console allowlist example

```yaml
whatsapp-commands:
  console:
    enabled: true
    allowed-sender-ids:
      - "919999999999@c.us"
    allowlist:
      - "say Maintenance begins in 5 minutes"
      - "tps"
```

Only add commands whose complete effect you understand. Avoid permission, plugin-management, file, account, and shutdown commands.

## Generated data and privacy

The local bridge listens only on `127.0.0.1` and requires a generated 256-bit bearer token. The following files are credentials or generated runtime data and must never be shared or committed:

- `plugins/WhatsAppSRV/config.yml` — contains the private API token
- `plugins/WhatsAppSRV/session/` — contains the linked WhatsApp session
- `plugins/WhatsAppSRV/bridge/config.json` — generated bridge token/configuration
- `plugins/WhatsAppSRV/bridge/qr.png` — a live login QR while pairing
- `runtime/`, `browser-cache/`, `browser-work/`, and `node_modules/` directories

WhatsApp messages are briefly held in a bounded in-memory queue (up to 500 entries) before Minecraft retrieves them from the localhost bridge. WhatsAppSRV does not require a public web port.

See [SECURITY.md](SECURITY.md) for reporting and hardening guidance.

## Project structure

```text
WhatsAppSRV-main/
├── bridge/                                      # Embedded Node.js + whatsapp-web.js bridge
│   ├── index.js                                 # Authenticated localhost HTTP API & WhatsApp client
│   ├── bridge.test.js                           # Node.js unit tests (node --test)
│   ├── package.json / package-lock.json         # Pinned Node dependencies (Puppeteer & Chromium)
│   └── .puppeteerrc.cjs                         # Browser cache configuration
├── src/
│   ├── main/java/mohsin/claude/whatsappsrv/     # Bukkit/Paper Java plugin source
│   │   ├── WhatsAppSRVPlugin.java               # Main plugin lifecycle, events, polling & /wasrv
│   │   ├── BridgeProcessManager.java            # Runtime download, bridge extraction & process manager
│   │   ├── BridgeClient.java                    # Authenticated localhost HTTP client
│   │   ├── InboundCommandHandler.java           # WhatsApp /command handler & Bukkit dispatch
│   │   ├── CommandPolicy.java                   # Command parsing, username & sender allowlist rules
│   │   ├── TemplateFormatter.java               # Single-pass placeholder formatter
│   │   ├── StatusCardRenderer.java              # AWT /status graphical card renderer
│   │   ├── EventCardRenderer.java               # Advancement & death-map card renderer
│   │   ├── PlayerHeadRenderer.java              # SkinsRestorer / Bukkit / fallback skin head renderer
│   │   └── ConsoleBranding.java                 # Fixed-width ASCII console startup banner
│   ├── main/resources/
│   │   ├── config.yml                           # Default plugin configuration
│   │   └── plugin.yml                           # Bukkit plugin descriptor
│   └── test/java/mohsin/claude/whatsappsrv/     # JUnit 5 unit tests
├── docs/images/                                 # Documentation artwork & rendered previews
├── .mvn/wrapper/                                # Maven Wrapper properties (v3.3.4)
├── mvnw / mvnw.cmd                              # Cross-platform Maven Wrapper scripts
├── pom.xml                                      # Maven build & shade configuration
└── build.gradle / settings.gradle               # Gradle build & ShadowJar configuration
```

## Troubleshooting

### `WhatsApp ready: false`

Authentication and readiness are separate. After scanning the QR, wait for `WhatsApp client is ready`, then run `/wasrv status`. If WhatsApp revoked the linked device, remove only the stale plugin session after backing it up, restart, and pair once more.

### A QR appears after every restart

Confirm that `plugins/WhatsAppSRV/session` is on persistent storage, writable by the container user, and not removed by a host cleanup job. Also check **Linked devices** in the phone app for an explicit logout.

### Chromium does not launch

Automatic Linux setup supports x64 and ARM64, including the `@sparticuz/chromium-min` bundle used on many ARM64 Pterodactyl images. If the host blocks subprocesses, executable files, outbound downloads, or required kernel features, the plugin cannot bypass that container policy. Ask the provider to permit them or provide a compatible browser through `CHROME_PATH`.

### `ENOSPC` despite free disk space

Container `/tmp`, inode, or per-directory quotas can be smaller than the advertised server disk. WhatsAppSRV redirects browser work into persistent plugin storage, but the provider may still enforce another quota. Check the container allocation, inode usage, and temporary-storage limits.

### `/wasrv chats` fails immediately after login

Wait until the bridge reports ready. A successful `authenticated` event alone does not guarantee that WhatsApp Web has finished loading chats.

## Updating

1. Back up `plugins/WhatsAppSRV/config.yml` and `plugins/WhatsAppSRV/session`.
2. Stop the server.
3. Replace the old JAR; do not run two WhatsAppSRV JARs together.
4. Start the server and review any new configuration options.
5. Run `/wasrv status` and `/wasrv test`.

Do not copy a linked-device session between two simultaneously running servers. WhatsApp may invalidate it.

## Building from source

Java 17 (compiling Java 8-compatible bytecode) and Maven 3.9+ (or Gradle) are recommended for building.

### Using Maven (or Maven Wrapper — no pre-installed Maven required)

Linux / macOS:

```bash
./mvnw -B clean verify
node --check bridge/index.js
node --test bridge/bridge.test.js
```

Windows (PowerShell / CMD):

```powershell
.\mvnw.cmd -B clean verify
node --check bridge/index.js
node --test bridge/bridge.test.js
```

Output JAR: `target/WhatsAppSRV.jar`

### Using Gradle

```bash
gradle build
node --check bridge/index.js
node --test bridge/bridge.test.js
```

Output JAR: `build/libs/WhatsAppSRV.jar`

The bridge source and pinned npm lockfile (`bridge/package-lock.json`) are embedded inside the shaded JAR; `bridge/node_modules` is not bundled. See [CONTRIBUTING.md](CONTRIBUTING.md) before submitting a change.

## Project status

WhatsApp Web changes without notice, so occasional compatibility updates are expected.

## Credits

Created by [**Mohsinali Momin**](https://github.com/mohsinmomin440). Run `/wasrv credits` in the Minecraft console or `/credits` in WhatsApp at any time to display the version and creator credits.

## License

WhatsAppSRV is available under the [MIT License](LICENSE). Third-party components retain their own licenses; see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
