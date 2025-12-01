# Arcane Arena

Arcane Arena is a fast-paced survival arena shooter built with **LibGDX**.  
You control a wandering spirit trapped inside a vast mystical battlefield filled with shadow creatures, glowing runes, destructible objects, and dynamic atmospheric effects. The goal is simple: survive as long as possible while enemies scale in strength, speed, and aggression.

Every run becomes a chaotic blend of movement, shooting, upgrades, and dodging. Smart enemy AI hunts you, ghost companions assist you, bosses challenge you, and powerful abilities help you push deeper into endless waves.

---

## 🌀 Features

- Smooth dual-joystick controls  
- Manual aim + smart auto-aim  
- Ghost companions and temporary ghost clones  
- Bullet-hell shooting with scalable stats  
- Smart enemies with unique behaviors  
- Boss fights every few waves  
- Randomized upgrades on level-up  
- Destructible objects with loot drops  
- Dynamic lighting, pulsing runes, fog trails, dust particles  
- Day/night cycle and ambient animations  
- Screen shake, hit effects, and polished particles  
- Endless survival mode  

---

# 🎮 How to Play

## Movement
You move using the **left joystick** on touchscreen or **WASD / Arrow Keys** on keyboard.

- Drag anywhere on the *left half* of the screen to move  
- Movement speed increases with upgrades  
- Colliding with objects slows you slightly  

---

## Aiming & Shooting

### Touchscreen:
- Touch the **right half** of the screen to aim  
- Holding without dragging → **auto-aim**  
- Dragging → full manual aim  

### Keyboard + Mouse:
- Aim with your mouse  
- Hold **Left Mouse Button** to shoot  

Bullets have visual effects, can pierce, and scale with upgrades.

---

## Special Ability
Use your special ability to unleash a massive attack.

- Mobile → tap the **Special Button**  
- PC → press **SPACE**  

This ability:

- Fires a 360° blast of empowered bullets  
- Summons a ghost clone for 8 seconds  
- Grants momentary invulnerability  
- Triggers screen shake + particle explosion  

Cooldown decreases with upgrades.

---

## Ghost Companions
You start with a basic ghost companion orbiting you and firing at enemies.  
You can gain additional ghosts from upgrades and pickups.

Ghost types include:

- **Basic Ghost** – standard shooter  
- **Healer Ghost** – restores your HP occasionally  
- **Tank Ghost** – higher health, close-range  
- **Ranged Ghost** – long-distance shots  

Special ability clones behave similarly but disappear after 8 seconds.

---

## Enemy Waves

Enemies spawn continuously and scale with time.

- Every **60 seconds**, wave difficulty increases  
- New enemy types spawn at higher waves  
- Fast, tanky, ranged, and heavy enemies appear  
- Ranged enemies shoot projectiles  
- Some enemies have auras or death effects  

### Bosses
Every few waves, a boss spawns with:

- High HP  
- Faster attacks  
- Special patterns  
- Reward drops  

---

## Leveling System

Enemies drop **Experience Orbs**.  
Filling the XP bar pauses the game and opens the upgrade menu.

Choose 1 of 3 random upgrades such as:

- Damage  
- Fire rate  
- Max HP  
- Health regeneration  
- Bullet pierce  
- Movement speed  
- Luck  
- Magnet range  
- Special cooldown  
- Extra ghost companion  

Leveling up fully restores your health.

---

## Pickups

Enemies and destructible objects drop:

- **Health** – heals you  
- **Speed Boost** – temporary speed  
- **Special Reset** – refreshes special cooldown  
- **Ghost Companion** – adds a new ghost  
- **Shield** – temporary invincibility  
- **Time Freeze** – slows enemies  
- **Bomb** – big explosion  
- **Mega Shot** – next bullet deals huge damage  

Pickups glow and rotate so you can recognize them instantly.

---

## World & Environment

The battlefield is large (4000×4000) and atmospheric:

- Barrels, crates, and crystals you can destroy  
- Floating dust particles and drifting fog  
- Glowing runes and magical symbols  
- Flickering lights and ambience  
- Full day/night cycle  
- Camera smoothing, shake, and focus effects  

---

## Game States

- **Menu** – Tap/click anywhere to start  
- **Playing** – Normal gameplay  
- **Level Up** – Choose upgrades  
- **Paused** – Pause button  
- **Game Over** – Tap/click to restart instantly  

---

## Death

When your HP reaches zero:

- Death animation plays  
- Final stats appear  
- Tap/click to restart immediately  

## 📜 License

This project is open-source.  
Feel free to modify, expand, or use it in your own projects.

---

A [libGDX](https://libgdx.com/) project generated with [gdx-liftoff](https://github.com/libgdx/gdx-liftoff).

This project was generated with a template including simple application launchers and an `ApplicationAdapter` extension that draws libGDX logo.

## Platforms

- `core`: Main module with the application logic shared by all platforms.
- `lwjgl3`: Primary desktop platform using LWJGL3; was called 'desktop' in older docs.
- `android`: Android mobile platform. Needs Android SDK.
- `html`: Web platform using GWT and WebGL. Supports only Java projects.

## Gradle

This project uses [Gradle](https://gradle.org/) to manage dependencies.
The Gradle wrapper was included, so you can run Gradle tasks using `gradlew.bat` or `./gradlew` commands.
Useful Gradle tasks and flags:

- `--continue`: when using this flag, errors will not stop the tasks from running.
- `--daemon`: thanks to this flag, Gradle daemon will be used to run chosen tasks.
- `--offline`: when using this flag, cached dependency archives will be used.
- `--refresh-dependencies`: this flag forces validation of all dependencies. Useful for snapshot versions.
- `android:lint`: performs Android project validation.
- `build`: builds sources and archives of every project.
- `cleanEclipse`: removes Eclipse project data.
- `cleanIdea`: removes IntelliJ project data.
- `clean`: removes `build` folders, which store compiled classes and built archives.
- `eclipse`: generates Eclipse project data.
- `html:dist`: compiles GWT sources. The compiled application can be found at `html/build/dist`: you can use any HTTP server to deploy it.
- `html:superDev`: compiles GWT sources and runs the application in SuperDev mode. It will be available at [localhost:8080/html](http://localhost:8080/html). Use only during development.
- `idea`: generates IntelliJ project data.
- `lwjgl3:jar`: builds application's runnable jar, which can be found at `lwjgl3/build/libs`.
- `lwjgl3:run`: starts the application.
- `test`: runs unit tests (if any).

Note that most tasks that are not specific to a single project can be run with `name:` prefix, where the `name` should be replaced with the ID of a specific project.
For example, `core:clean` removes `build` folder only from the `core` project.
