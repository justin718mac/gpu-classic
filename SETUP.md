# Setup guide: from a fresh Windows PC to the Plugin Hub

This guide walks through everything needed to build, test and publish GPU Classic.
The project folder is `Documents\gpu-classic`.

---

## Part 1: Install the tools (one time)

### 1. Java Development Kit (JDK) 17

The plugin is compiled for Java 11, and JDK 17 builds it fine and works with the
project's Gradle version (8.10).

1. Go to https://adoptium.net and download **Temurin 17 (LTS)** for Windows x64 (.msi).
2. Run the installer. On the "Custom Setup" screen, turn on
   **Set JAVA_HOME variable** and **Add to PATH**.
3. Open a new Command Prompt and check it:
   ```
   java -version
   ```
   It should print something like `openjdk version "17..."`.

### 2. IntelliJ IDEA Community Edition (recommended)

An editor makes the code much easier to work with, and IntelliJ understands Gradle
projects out of the box.

1. Download **IntelliJ IDEA Community Edition** (free) from https://www.jetbrains.com/idea/download/
2. Install it with the default options.
3. Install the **Lombok** plugin if IntelliJ asks (newer versions include it).

### 3. Git (needed for publishing)

1. Download Git for Windows from https://git-scm.com/download/win and install it
   with the default options.
2. Create a free account at https://github.com if you don't have one.

---

## Part 2: Build and run the developer client

### Option A: IntelliJ

1. Open IntelliJ, choose **Open**, and select `Documents\gpu-classic`.
2. Wait for the Gradle import to finish (progress bar at the bottom right). The
   first time it downloads RuneLite and Gradle, which takes a few minutes.
3. Open the **Gradle** panel (elephant icon on the right) and double-click
   **gpu-classic > Tasks > other > run**.

### Option B: Command Prompt

```
cd %USERPROFILE%\Documents\gpu-classic
gradlew run
```

Either way, a RuneLite window opens in developer mode with GPU Classic loaded.

### If the build fails

The code was written against the newest RuneLite source. The project builds
against the newest RuneLite *release*, which can be a few days behind. If you see
errors like `cannot find symbol` pointing at RuneLite classes, wait for the next
RuneLite release, or copy the full error text back to Claude to fix.

---

## Part 3: Log in to the developer client

The developer client has its own Jagex account sign-in, so you don't need the
Jagex Launcher. Ignore the "You now need to play via the Jagex Launcher" message.

**First time**
1. In the RuneLite sidebar, click the **Jagex auth** panel button.
2. Click **Add Jagex Account** and sign in in the popup. Your characters appear
   in the panel.
3. Select your character, then click **Play Now** on the login screen.

**After that**, pick your character and click **Play Now**.

If you have an old `C:\Users\YOUR-NAME\.runelite\credentials.properties` file from
an earlier developer setup, delete it for account security.

Official guide: https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts

---

## Part 4: Test in-game

1. In the developer client, open the **Configuration** panel (wrench icon).
2. Search for **GPU** and make sure it's off. Then search for **GPU Classic** and
   turn it on. The two can't run at the same time.
3. Work through this checklist:

**Basics**
- [ ] The game renders and nothing is missing or flickering
- [ ] Draw distance 25, 50, 90 and 184: terrain loads further out
- [ ] Turning the plugin off returns to the normal renderer without errors

**Pixelation**
- [ ] 2x, 3x, 4x, 6x, 8x: the 3D scene gets chunkier, and the interface
      (chat, inventory, minimap) stays sharp
- [ ] Tile markers and NPC highlights from other plugins still line up with the scene
- [ ] Fixed, resizable and stretched modes all look right
- [ ] Resizing the window doesn't break the image
- [ ] Zoom-out detail 100%: zooming out keeps detail; 0%: blocks stay the same size

**Classic look**
- [ ] Colour banding 100 vs 0: stepped shading vs smooth shading
- [ ] Classic vertex snapping on vs off: animated models jitter slightly vs move smoothly
- [ ] Texture filtering 0: textures are sharp up close and far away

**Fog**
- [ ] Fog depth 0 turns fog off
- [ ] Each fog colour, curve and style (try Dithered with pixelation on)
- [ ] Black and custom fog also colour the empty sky

**Retro colour**
- [ ] Each colour depth, with and without dithering

**Other**
- [ ] Sailing: boats and their crew render correctly
- [ ] A screenshot (camera icon) captures the pixelated scene
- [ ] Watch the FPS counter with high draw distance

Note anything that looks wrong, with a screenshot and the settings you used.

---

## Part 5: Publish on the Plugin Hub

Only do this once everything in Part 4 works.

### 1. Put the code on GitHub

1. On GitHub, click **+** > **New repository**. Name it `gpu-classic`, set it to
   **Public**, and don't add a README, `.gitignore` or license (the project has them).
2. In Command Prompt:
   ```
   cd %USERPROFILE%\Documents\gpu-classic
   git init
   git config user.name "YOUR-USERNAME"
   git config user.email "your-github-email@example.com"
   git add .
   git commit -m "GPU Classic 1.0.0"
   git branch -M master
   git remote add origin https://github.com/YOUR-USERNAME/gpu-classic.git
   git push -u origin master
   ```
   The first push opens a GitHub sign-in window.
3. Copy the full 40-character commit hash:
   ```
   git rev-parse HEAD
   ```

### 2. Submit to the Plugin Hub

1. Go to https://github.com/runelite/plugin-hub and click **Fork** > **Create fork**.
2. In your fork, click **Add file** > **Create new file** and name it
   `plugins/gpu-classic` (no extension). Its contents:
   ```
   repository=https://github.com/YOUR-USERNAME/gpu-classic.git
   commit=PASTE-THE-40-CHARACTER-HASH
   ```
3. Click **Commit changes**, choose **Create a new branch**, and commit.
4. Click **Contribute** > **Open pull request**. Add a short description and end
   it with this line, which RuneLite's plugin template asks for when AI tools
   helped write the code:
   ```
   Generated-by: Claude Code
   ```

### 3. After opening the pull request

- An automatic build runs. If **RuneLite Plugin Hub Checks** says changes are
  needed, fix them, push a new commit, and update `commit=` in the same pull
  request. Keep everything in that one pull request.
- A RuneLite reviewer then checks the code. Renderer plugins get a closer look,
  and the name's closeness to the built-in "GPU" plugin may come up.
- The code is a clearly marked copy of the official GPU plugin, keeps its
  license, marks every change with `Classic:`, adds no dependencies, and uses no
  reflection, external processes or downloaded code.

### Updating later

When RuneLite's GPU plugin changes, compare its files with this project's and
re-apply the `Classic:` changes. Bump `version` in `build.gradle` and
`runelite-plugin.properties`, push, and update `commit=` in your Plugin Hub file
with a new pull request.
