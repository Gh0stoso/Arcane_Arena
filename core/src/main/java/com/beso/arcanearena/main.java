package com.beso.arcanearena;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;
import com.badlogic.gdx.utils.Pools;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.Iterator;
import java.util.Random;

public class main extends ApplicationAdapter implements InputProcessor {

    // --- Color Palette (Optimized Constants) ---
    private static final Color BG_DEEP_INDIGO = new Color(0.102f, 0.078f, 0.196f, 1f);
    private static final Color BG_DARK_PURPLE = new Color(0.176f, 0.149f, 0.314f, 1f);
    private static final Color ENVIRONMENT_STONE = new Color(0.271f, 0.231f, 0.42f, 1f);
    private static final Color OBSIDIAN_BLACK = new Color(0.039f, 0.031f, 0.082f, 1f);
    private static final Color GHOSTLY_TEAL = new Color(0.294f, 0.486f, 0.494f, 1f);
    private static final Color TORCHLIGHT_AMBER = new Color(0.722f, 0.451f, 0.29f, 1f);
    private static final Color CRIMSON_WINE = new Color(0.42f, 0.157f, 0.259f, 1f);
    private static final Color CORRUPTED_OLIVE = new Color(0.353f, 0.42f, 0.243f, 1f);
    private static final Color ETHEREAL_BLUE = new Color(0.38f, 0.34f, 0.62f, 1f);
    private static final Color GLOWING_RUNE = new Color(0.647f, 0.463f, 0.722f, 1f);
    private static final Color PARCHMENT = new Color(0.824f, 0.706f, 0.549f, 1f);
    private static final Color LEATHER_PANEL = new Color(0.251f, 0.157f, 0.094f, 0.9f);
    private static final Color ARCANE_BORDER = new Color(0.463f, 0.227f, 0.561f, 0.8f);
    private static final Color TEXT_PARCHMENT = new Color(0.922f, 0.855f, 0.745f, 1f);

    // Particle Colors
    private static final Color PARTICLE_SOUL = new Color(0.7f, 0.7f, 0.9f, 0.8f);
    private static final Color PARTICLE_SHADOW = new Color(0.2f, 0.1f, 0.3f, 0.9f);
    private static final Color PARTICLE_WISP = new Color(0.8f, 0.8f, 1.0f, 0.6f);
    private static final Color PARTICLE_DUST = new Color(0.5f, 0.4f, 0.6f, 0.3f);
    private static final Color PARTICLE_RUNE = new Color(0.7f, 0.5f, 0.8f, 0.7f);
    private static final Color PARTICLE_GHOST = new Color(0.6f, 0.7f, 0.9f, 0.5f);

    // Enemy Auras
    private static final Color ENEMY_AURA_BASIC = new Color(0.3f, 0.5f, 0.2f, 0.4f);
    private static final Color ENEMY_AURA_FAST = new Color(0.4f, 0.2f, 0.3f, 0.4f);
    private static final Color ENEMY_AURA_TANK = new Color(0.3f, 0.2f, 0.4f, 0.5f);
    private static final Color ENEMY_AURA_RANGED = new Color(0.7f, 0.4f, 0.2f, 0.4f);
    private static final Color ENEMY_AURA_BOSS = new Color(0.7f, 0.1f, 0.1f, 0.7f);

    // Day/Night cycle colors
    private static final Color DAY_TINT = new Color(1.0f, 0.95f, 0.8f, 0.2f);
    private static final Color NIGHT_TINT = new Color(0.1f, 0.05f, 0.2f, 0.4f);

    // --- Rendering Systems ---
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private BitmapFont fontLarge, fontMedium, fontSmall;
    private OrthographicCamera camera, hudCamera;
    private Viewport viewport;
    private GlyphLayout glyphLayout;

    // --- Game Constants & Logic ---
    private static final int WORLD_SIZE = 4000;
    private static final float CAMERA_LERP = 5.0f;
    private static final int MAX_ENEMIES = 200;
    private static final int MAX_PARTICLES = 1000;
    private static final float VIRTUAL_WIDTH = 1280;
    private static final float VIRTUAL_HEIGHT = 720;
    private float screenWidth, screenHeight;
    private float aspectRatio;

    // --- Object Pools (Critical for Performance) ---
    private final Pool<Bullet> bulletPool = Pools.get(Bullet.class, 200);
    private final Pool<Particle> particlePool = Pools.get(Particle.class, 500);
    private final Pool<Enemy> enemyPool = Pools.get(Enemy.class, 100);
    private final Pool<Projectile> projectilePool = Pools.get(Projectile.class, 100);

    // --- Game State Data ---
    private final Vector2 player = new Vector2(2000, 2000);
    private final Vector2 cameraPos = new Vector2(2000, 2000);
    private final Vector2 tmpVec = new Vector2();
    private final Vector2 tmpVec2 = new Vector2();
    private final Vector3 tmpVec3 = new Vector3();

    private int playerScore = 0;
    private float playerHealth = 100, playerMaxHealth = 100;
    private float playerSpeed = 450.0f;
    // ... other constants (like VIRTUAL_WIDTH, VIRTUAL_HEIGHT)
    private static final float JOYSTICK_RADIUS = 100f;
    private static final float JOYSTICK_KNOB_RADIUS = 40f;
    private static final float SHOOT_BUTTON_RADIUS = 100f;
    private static final float SHOOT_BUTTON_KNOB_RADIUS = 40f;
    private static final float SPECIAL_BUTTON_RADIUS = 60f; // For the centered ability button

    // --- New UI/Input State Variables (Around line 180) ---
// Note: Keeping existing leftPointer, rightPointer, leftOrigin, etc.
    private boolean isShooting = false;  // Tracks if the player is holding the shoot button
    private boolean autoAimEngaged = false; // Flag for auto-aim
    private final Vector2 lastShootDirection = new Vector2(1, 0); // Stores last direction for non-target shooting
    // ...
    private float bulletDamage = 15.0f;
    private float fireRate = 0.2f;
    private int bulletPierce = 1;
    private float lastDamageTime = 0;
    private float specialAbilityCooldown = 0;
    private float specialAbilityTimer = 0.0f;
    private boolean specialAbilityActive = false;
    private float damageVignette = 0;
    private float playerInvulnerable = 0;

    // Leveling
    private int playerLevel = 1;
    private int playerExp = 0;
    private int expToNextLevel = 100;
    private final Vector2 calcShootDir = new Vector2();
    private Array<Enhancement> availableEnhancements = new Array<>();

    // Day/Night cycle
    private float dayNightCycle = 0;
    private boolean isDayTime = true;

    // Entity Lists
    private final Array<Bullet> bullets = new Array<>();
    private final Array<Enemy> enemies = new Array<>();
    private final Array<ExpOrb> expOrbs = new Array<>();
    private final Array<Particle> particles = new Array<>();
    private final Array<Pickup> pickups = new Array<>();
    private final Array<EnvironmentTile> environmentTiles = new Array<>();
    private final Array<GhostCompanion> ghostCompanions = new Array<>();
    // Ghost Clone system
    private static class GhostClone {
        Vector2 pos = new Vector2();
        Vector2 vel = new Vector2();
        float life = 8.0f;        // seconds
        float maxLife = 8.0f;
        float shootTimer = 0f;
        float shootRate = 0.35f;
        float size = 22f;
        boolean active = true;
        Color color = new Color(GHOSTLY_TEAL);
        void reset(Vector2 spawnPos) {
            pos.set(spawnPos);
            vel.set(0,0);
            life = maxLife;
            shootTimer = 0f;
            active = true;
            color.set(GHOSTLY_TEAL);
        }
    }
    private final Array<GhostClone> ghostClones = new Array<>();

    private final Array<RuneSymbol> runeSymbols = new Array<>();
    private final Array<Projectile> projectiles = new Array<>();
    private final Array<DestructibleObject> destructibleObjects = new Array<>();

    // Atmospheric lists
    private final Array<DustParticle> dustParticles = new Array<>();
    private final Array<FogTendril> fogTendrils = new Array<>();
    private final Array<LightSource> lightSources = new Array<>();

    // Controls
    private boolean leftActive = false, rightActive = false;
    private int leftPointer = -1, rightPointer = -1;
    private final Vector2 leftOrigin = new Vector2();
    private final Vector2 leftPos = new Vector2();
    private final Vector2 rightOrigin = new Vector2();
    private final Vector2 rightPos = new Vector2();
    private float joystickDeadzone = 15f; // Added deadzone for better control

    // UI Positions
    private final Vector2 leftJoystickCenter = new Vector2();
    private final Vector2 rightShootCenter = new Vector2();
    private final Vector2 specialButtonCenter = new Vector2();
    private final Vector2 pauseButtonCenter = new Vector2();

    // Timers
    private float shootTimer = 0;
    private float spawnTimer = 0;
    private float gameTime = 0;
    private float screenShakeTimer = 0;
    private float screenShakeIntensity = 0;
    private float waveDifficultyMult = 1.0f;
    private int waveNumber = 1;
    private float waveTimer = 0;
    private float bossSpawnTimer = 0;
    private boolean bossActive = false;

    private final Random random = new Random();

    private enum GameState { MENU, PLAYING, PAUSED, GAME_OVER, LEVEL_UP }
    private GameState gameState = GameState.MENU;

    // --- Inner Classes ---

    // Enhancements System
    private enum Enhancement {
        DAMAGE, FIRERATE, HEALTH, SPEED, PIERCE, SPECIAL_COOLDOWN, HEALTH_REGEN,
        COMPANION_DAMAGE, COMPANION_COUNT, LUCK, MAGNET_RANGE
    }

    private static class PlayerEnhancement {
        String name, description;
        int currentLevel, maxLevel;
        float baseValue, upgradeValue;
        Color color;
        PlayerEnhancement(String n, String d, int m, float b, float u, Color c) {
            name = n; description = d; maxLevel = m; baseValue = b; upgradeValue = u; color = c;
        }
    }
    private PlayerEnhancement[] playerEnhancements;

    // --- Entities ---

    // Pooled Bullet
    public static class Bullet implements Pool.Poolable {
        Vector2 pos = new Vector2();
        Vector2 vel = new Vector2();
        float life, damage, rotation, size;
        int pierceCount;
        boolean active, isSpecial, isGhost;
        Color color = new Color();

        @Override
        public void reset() {
            active = false; pierceCount = 0; isSpecial = false; isGhost = false;
            color.set(TORCHLIGHT_AMBER);
        }
    }

    // Pooled Projectile (for ranged enemies)
    public static class Projectile implements Pool.Poolable {
        Vector2 pos = new Vector2();
        Vector2 vel = new Vector2();
        float life, damage, size;
        boolean active;
        Color color = new Color();

        @Override
        public void reset() {
            active = false;
            color.set(CRIMSON_WINE);
        }
    }

    // Pooled Particle
    public static class Particle implements Pool.Poolable {
        Vector2 pos = new Vector2();
        Vector2 vel = new Vector2();
        Color color = new Color();
        float life, maxLife, size, rotation;
        boolean spectral;
        ParticleType type;

        @Override
        public void reset() { spectral = false; }
    }

    // Pooled Enemy
    public static class Enemy implements Pool.Poolable {
        Vector2 pos = new Vector2();
        float radius, speed, hitFlash, maxHealth, currentHealth, rotation;
        boolean alive;
        int expValue;
        EnemyType type;
        Color auraColor;
        float shootTimer = 0;

        @Override
        public void reset() { alive = false; hitFlash = 0; shootTimer = 0; }
        enum EnemyType { BASIC, FAST, TANK, RANGED, BOSS }
    }

    private static class ExpOrb {
        Vector2 pos = new Vector2();
        boolean active = true;
        int expValue;
        float life = 30f, pulseTime, rotation;
    }

    private static class Pickup {
        Vector2 pos = new Vector2();
        boolean active = true;
        PickupType type;
        float life = 20f, pulseTime, rotation;
        enum PickupType {
            HEALTH, SPECIAL_AMMO, SPEED_BOOST, DAMAGE_BOOST, GHOST_SUMMON,
            SHIELD, TIME_FREEZE, BOMB, MEGASHOT
        }
    }

    private static class GhostCompanion {
        Vector2 pos = new Vector2();
        boolean active = true, isFollowing = true;
        float health, maxHealth, damage, fireRate, shootTimer;
        float size = 25f, opacity = 0.7f, pulse;
        float orbitRadius = 80f, orbitAngle;
        boolean specialAbilityActive;
        float specialAbilityDuration;
        CompanionType type;
        enum CompanionType { BASIC, HEALER, TANK, RANGED }
    }

    // Decoration Classes
    private static class EnvironmentTile {
        float x, y, width, height, runePulse;
        Color color;
        boolean hasRune;
        boolean isDestructible;
        float health;
    }

    private static class DustParticle {
        Vector2 pos = new Vector2();
        Vector2 vel = new Vector2();
        float size, opacity, life;
    }

    private static class FogTendril {
        Vector2[] points = new Vector2[5];
        Vector2 vel = new Vector2();
        float opacity, thickness, life;
        FogTendril() { for(int i=0; i<5; i++) points[i] = new Vector2(); }
    }

    private static class RuneSymbol {
        Vector2 pos = new Vector2();
        float size, rotation, pulse, glow;
        int type;
    }

    private static class LightSource {
        Vector2 pos = new Vector2();
        float radius, intensity, pulseSpeed, pulseTime;
        Color color = new Color();
    }

    private static class DestructibleObject {
        Vector2 pos = new Vector2();
        float width, height, health, maxHealth;
        boolean active = true;
        ObjectType type;
        enum ObjectType { BARREL, CRATE, CRYSTAL }
    }

    private enum ParticleType {
        MUZZLE_FLASH, BULLET_TRAIL, ENEMY_HIT, ENEMY_DEATH, EXP_COLLECT,
        LEVEL_UP, PLAYER_DAMAGE, SPECIAL_ABILITY, HEALTH_PICKUP,
        SOUL_ABSORPTION, SHADOW_WAVE, WISP, RUNE_GLOW, GHOST_SUMMON,
        DESTRUCTION, HEAL, SHIELD, TIME_FREEZE, BOMB_EXPLOSION
    }

    // --- Lifecycle Methods ---

    @Override
    public void create() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        glyphLayout = new GlyphLayout();

        // Setup Fonts (Linear filter for sharpness)
        fontLarge = new BitmapFont();
        fontLarge.getRegion().getTexture().setFilter(com.badlogic.gdx.graphics.Texture.TextureFilter.Linear, com.badlogic.gdx.graphics.Texture.TextureFilter.Linear);
        fontLarge.getData().setScale(4.0f);
        fontLarge.setColor(TEXT_PARCHMENT);

        fontMedium = new BitmapFont();
        fontMedium.getRegion().getTexture().setFilter(com.badlogic.gdx.graphics.Texture.TextureFilter.Linear, com.badlogic.gdx.graphics.Texture.TextureFilter.Linear);
        fontMedium.getData().setScale(2.8f);
        fontMedium.setColor(TEXT_PARCHMENT);

        fontSmall = new BitmapFont();
        fontSmall.getRegion().getTexture().setFilter(com.badlogic.gdx.graphics.Texture.TextureFilter.Linear, com.badlogic.gdx.graphics.Texture.TextureFilter.Linear);
        fontSmall.getData().setScale(2.0f);
        fontSmall.setColor(TEXT_PARCHMENT);

        camera = new OrthographicCamera();
        // Changed to ExtendViewport for full screen without black bars
        viewport = new ExtendViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT, camera);
        hudCamera = new OrthographicCamera();

        Gdx.input.setInputProcessor(this);

        // Set initial screen dimensions
        screenWidth = Gdx.graphics.getWidth();
        screenHeight = Gdx.graphics.getHeight();
        aspectRatio = screenWidth / screenHeight;

        createEnhancementDefinitions();
        generateEnvironment();
        initAtmosphericEffects();
        resetGame();
    }

    // Call this ONLY inside create()
    private void createEnhancementDefinitions() {
        playerEnhancements = new PlayerEnhancement[Enhancement.values().length];

        // Define the upgrades ONCE
        playerEnhancements[0] = new PlayerEnhancement("Soul Strike", "Increase Damage", 10, 15.0f, 5.0f, TORCHLIGHT_AMBER);
        playerEnhancements[1] = new PlayerEnhancement("Arcane Haste", "Increase Fire Rate", 10, 0.2f, -0.015f, GHOSTLY_TEAL);
        playerEnhancements[2] = new PlayerEnhancement("Vitality Ward", "Max Health", 10, 100.0f, 25.0f, CRIMSON_WINE);
        playerEnhancements[3] = new PlayerEnhancement("Ethereal Step", "Movement Speed", 10, 450.0f, 35.0f, ETHEREAL_BLUE);
        playerEnhancements[4] = new PlayerEnhancement("Phantom Pierce", "Pierce Count", 5, 1.0f, 1.0f, GLOWING_RUNE);
        playerEnhancements[5] = new PlayerEnhancement("Ritual Mastery", "Ability Cooldown", 5, 10.0f, -1.5f, GLOWING_RUNE);
        playerEnhancements[6] = new PlayerEnhancement("Restoration", "Health Regen", 5, 0.0f, 1.0f, CORRUPTED_OLIVE);
        playerEnhancements[7] = new PlayerEnhancement("Spirit Bond", "Companion Dmg", 5, 10.0f, 5.0f, GHOSTLY_TEAL);
        playerEnhancements[8] = new PlayerEnhancement("Ghost Army", "Companion Count", 3, 1.0f, 1.0f, GHOSTLY_TEAL);
        playerEnhancements[9] = new PlayerEnhancement("Fortune's Favor", "Luck", 5, 1.0f, 0.2f, TORCHLIGHT_AMBER);
        playerEnhancements[10] = new PlayerEnhancement("Soul Magnet", "Magnet Range", 5, 150.0f, 50.0f, GLOWING_RUNE);

        // Initial calculation
        recalculateStats();
    }

    private void recalculateStats() {
        bulletDamage = getStatValue(Enhancement.DAMAGE);
        fireRate = getStatValue(Enhancement.FIRERATE);

        // Health Logic: Check difference so we don't heal fully, but do increase current HP
        float oldMax = playerMaxHealth;
        playerMaxHealth = getStatValue(Enhancement.HEALTH);

        if (playerMaxHealth > oldMax) {
            // Add the difference to current health immediately
            playerHealth += (playerMaxHealth - oldMax);
        }

        playerSpeed = getStatValue(Enhancement.SPEED);
        bulletPierce = (int)getStatValue(Enhancement.PIERCE);

        // Note: Other stats are accessed dynamically in update(), so we don't need to cache them here
    }

    // Helper to keep code clean
    private float getStatValue(Enhancement e) {
        PlayerEnhancement pe = playerEnhancements[e.ordinal()];
        return pe.baseValue + (pe.currentLevel * pe.upgradeValue);
    }

    private void generateEnvironment() {
        environmentTiles.clear();
        destructibleObjects.clear();
        lightSources.clear();

        // Generate environment tiles
        for (int i = 0; i < 150; i++) {
            EnvironmentTile tile = new EnvironmentTile();
            tile.x = random.nextFloat() * WORLD_SIZE;
            tile.y = random.nextFloat() * WORLD_SIZE;
            tile.width = 100 + random.nextFloat() * 200;
            tile.height = 100 + random.nextFloat() * 200;
            tile.color = new Color(ENVIRONMENT_STONE).add(random.nextFloat()*0.05f, random.nextFloat()*0.05f, 0, 0);
            tile.hasRune = random.nextFloat() < 0.2f;
            tile.isDestructible = random.nextFloat() < 0.3f;
            if (tile.isDestructible) tile.health = 50 + random.nextFloat() * 50;
            environmentTiles.add(tile);
        }

        // Generate destructible objects
        for (int i = 0; i < 100; i++) {
            DestructibleObject obj = new DestructibleObject();
            obj.pos.set(random.nextFloat() * WORLD_SIZE, random.nextFloat() * WORLD_SIZE);
            obj.width = 30 + random.nextFloat() * 40;
            obj.height = obj.width;
            obj.type = DestructibleObject.ObjectType.values()[random.nextInt(3)];
            obj.maxHealth = 30 + random.nextFloat() * 40;
            obj.health = obj.maxHealth;
            destructibleObjects.add(obj);
        }

        // Generate light sources
        for (int i = 0; i < 50; i++) {
            LightSource light = new LightSource();
            light.pos.set(random.nextFloat() * WORLD_SIZE, random.nextFloat() * WORLD_SIZE);
            light.radius = 100 + random.nextFloat() * 200;
            light.intensity = 0.3f + random.nextFloat() * 0.5f;
            light.pulseSpeed = 0.5f + random.nextFloat() * 1.5f;
            light.color.set(
                0.5f + random.nextFloat() * 0.5f,
                0.3f + random.nextFloat() * 0.5f,
                0.7f + random.nextFloat() * 0.3f,
                0.5f
            );
            lightSources.add(light);
        }
    }

    private void initAtmosphericEffects() {
        dustParticles.clear();
        for (int i = 0; i < 200; i++) {
            DustParticle dust = new DustParticle();
            dust.pos.set(random.nextFloat() * WORLD_SIZE, random.nextFloat() * WORLD_SIZE);
            dust.vel.set(random.nextFloat() * 10 - 5, random.nextFloat() * 10 - 5);
            dust.size = random.nextFloat() * 3 + 1;
            dust.opacity = random.nextFloat() * 0.3f + 0.1f;
            dust.life = random.nextFloat() * 100;
            dustParticles.add(dust);
        }

        runeSymbols.clear();
        for (int i = 0; i < 30; i++) {
            RuneSymbol rune = new RuneSymbol();
            rune.pos.set(random.nextFloat() * WORLD_SIZE, random.nextFloat() * WORLD_SIZE);
            rune.size = random.nextFloat() * 15 + 10;
            rune.rotation = random.nextFloat() * 360;
            rune.type = random.nextInt(5);
            runeSymbols.add(rune);
        }
    }

    // NEW HELPER METHOD: Finds the closest active enemy within a visible range (700 units)
    private Enemy findClosestEnemy() {
        Enemy closestEnemy = null;
        float minDistanceSq = Float.MAX_VALUE;
        float maxRangeSq = 700 * 700; // Only target enemies somewhat near the player

        for (Enemy e : enemies) {
            if (!e.alive) continue;

            float distSq = player.dst2(e.pos);

            if (distSq < minDistanceSq && distSq < maxRangeSq) {
                minDistanceSq = distSq;
                closestEnemy = e;
            }
        }
        return closestEnemy;
    }

    private void resetGame() {
        player.set(WORLD_SIZE/2f, WORLD_SIZE/2f);
        cameraPos.set(player);
        playerScore = 0;
        playerHealth = playerMaxHealth;
        playerLevel = 1;
        playerExp = 0;
        expToNextLevel = 100;
        waveNumber = 1;
        waveDifficultyMult = 1.0f;
        bossActive = false;
        dayNightCycle = 0;
        isDayTime = true;

        // Reset Pools/Lists
        for (Bullet b : bullets) bulletPool.free(b);
        bullets.clear();
        for (Enemy e : enemies) enemyPool.free(e);
        enemies.clear();
        for (Particle p : particles) particlePool.free(p);
        particles.clear();
        for (Projectile p : projectiles) projectilePool.free(p);
        projectiles.clear();
        expOrbs.clear();
        pickups.clear();
        ghostCompanions.clear();

        // Reset Enhancements to Level 0
        if (playerEnhancements != null) {
            for (PlayerEnhancement pe : playerEnhancements) {
                pe.currentLevel = 0;
            }
        }

        recalculateStats(); // Apply the reset stats

        spawnGhostCompanion();
        gameState = GameState.PLAYING;
    }

    // --- Input Handling ---
    private final Vector2 tmpHudInput = new Vector2();
    private final Vector2 tmpGameInput = new Vector2();

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        // Convert to HUD coordinates for UI checks
        tmpHudInput.set(screenX, screenY);
        hudCamera.unproject(tmpVec3.set(tmpHudInput.x, tmpHudInput.y, 0));
        tmpHudInput.set(tmpVec3.x, tmpVec3.y);

        if (gameState != GameState.PLAYING) {
            return handleMenuTouch(screenX, screenY); // Pass screen coords, let method handle projection
        }

        // 1. UI: Pause Button
        if (tmpHudInput.dst(pauseButtonCenter) < 50) {
            gameState = GameState.PAUSED;
            return true;
        }

        // 2. UI: Special Ability (Fixed Right Side Button)
        // Check purely based on distance to the button center
        if (tmpHudInput.dst(specialButtonCenter) < SPECIAL_BUTTON_RADIUS + 20) {
            if (specialAbilityCooldown <= 0) {
                activateSpecialAbility();
            }
            return true; // Consume touch
        }

        // 3. Gameplay Controls (Dynamic Joysticks)
        // We determine Left vs Right based on screen width
        boolean isLeftSide = screenX < Gdx.graphics.getWidth() / 2;

        if (isLeftSide) {
            if (leftPointer == -1) { // Only if joystick isn't already active
                leftPointer = pointer;
                leftOrigin.set(tmpHudInput);
                leftPos.set(tmpHudInput);
                leftActive = true;
            }
        } else {
            if (rightPointer == -1) { // Only if shoot joystick isn't already active
                rightPointer = pointer;
                rightOrigin.set(tmpHudInput);
                rightPos.set(tmpHudInput);
                rightActive = true;
                isShooting = true;
                autoAimEngaged = true; // Default to auto, switch to manual on drag
            }
        }
        return true;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        if (gameState != GameState.PLAYING) return false;

        // Convert to HUD coordinates
        tmpHudInput.set(screenX, screenY);
        hudCamera.unproject(tmpVec3.set(tmpHudInput.x, tmpHudInput.y, 0));
        tmpHudInput.set(tmpVec3.x, tmpVec3.y);

        if (pointer == leftPointer) {
            leftPos.set(tmpHudInput);
            // Clamp logic
            if (leftPos.dst(leftOrigin) > JOYSTICK_RADIUS) {
                tmpVec.set(leftPos).sub(leftOrigin).nor().scl(JOYSTICK_RADIUS);
                leftPos.set(leftOrigin).add(tmpVec);
            }
        }
        else if (pointer == rightPointer) {
            rightPos.set(tmpHudInput);
            // Detect manual aim threshold
            if (rightPos.dst(rightOrigin) > 30) {
                autoAimEngaged = false;
            }
        }
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (pointer == leftPointer) {
            leftActive = false;
            leftPointer = -1;
        }
        if (pointer == rightPointer) {
            rightActive = false;
            rightPointer = -1;
            isShooting = false;
            autoAimEngaged = false;
        }
        return true;
    }

    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    // Unused input methods
    public boolean keyDown(int k) { return false; }
    public boolean keyUp(int k) { return false; }
    public boolean keyTyped(char c) { return false; }
    public boolean mouseMoved(int x, int y) { return false; }
    public boolean scrolled(float a, float b) { return false; }

    // Helper method to convert screen coordinates to HUD world coordinates
    private Vector2 screenToWorldHUD(int screenX, int screenY) {
        tmpVec3.set(screenX, screenY, 0);
        hudCamera.unproject(tmpVec3);
        return new Vector2(tmpVec3.x, tmpVec3.y);
    }

    private boolean handleMenuTouch(float screenX, float screenY) {
        // Convert screen coordinates to HUD world coordinates
        Vector2 touchPos = screenToWorldHUD((int)screenX, (int)screenY);

        // 1. Level Up Selection
        if (gameState == GameState.LEVEL_UP) {
            handleLevelUpSelection(touchPos.x, touchPos.y);
            return true;
        }

        // 2. Menu / Pause / Game Over Interaction
        // We make the button hit area very large to ensure the click registers.
        // Center X +/- 250 pixels, Center Y +/- 150 pixels
        float cx = screenWidth / 2;
        float cy = screenHeight / 2;

        // Adjusted bounds to cover the text drawn below the center
        boolean touchedCenterArea =
            touchPos.x > cx - 250 && touchPos.x < cx + 250 &&
                touchPos.y > cy - 150 && touchPos.y < cy + 150;

        if (touchedCenterArea) {
            if (gameState == GameState.PAUSED) {
                gameState = GameState.PLAYING; // Resume
            }
            else if (gameState == GameState.MENU || gameState == GameState.GAME_OVER) {
                resetGame(); // Restart
            }
            // Add a small delay/input blocker here if you want to prevent accidental double taps
        }
        return true;
    }
    // --- Update Logic ---

    @Override
    public void render() {
        float dt = Gdx.graphics.getDeltaTime();
        if (dt > 0.1f) dt = 0.1f; // Cap dt to prevent spiraling physics
        gameTime += dt;

        update(dt);
        draw();
    }

    private void update(float dt) {
        if (gameState != GameState.PLAYING) return;
        if (specialAbilityTimer > 0) {
            specialAbilityTimer -= dt; // DECREMENT the TIMER
            if (specialAbilityTimer < 0) {
                specialAbilityTimer = 0;
            }
        }
        updatePlayer(dt);
        updateCamera(dt);
        updateEnemies(dt);
        updateBullets(dt);
        updateProjectiles(dt);
        updateParticles(dt);
        updateGameLogic(dt);
        updateCompanions(dt);
        updateGhostClones(dt);
        updateEnvironment(dt);
        updateDayNightCycle(dt);
    }

    private void updatePlayer(float dt) {
        // --- 1. MOVEMENT (Touch OR Keyboard) ---
        Vector2 moveDir = new Vector2();

        // Check Touch
        if (leftActive) {
            moveDir.set(leftPos).sub(leftOrigin);
            float len = moveDir.len();
            if (len > joystickDeadzone) {
                moveDir.nor().scl(Math.min(len, 100) / 100f);
            } else {
                moveDir.setZero();
            }
        }

        // Check Keyboard (WASD) - Overrides touch if pressed
        boolean keyMoved = false;
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.W) || Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.UP)) { moveDir.y = 1; keyMoved = true; }
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.S) || Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.DOWN)) { moveDir.y = -1; keyMoved = true; }
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.A) || Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.LEFT)) { moveDir.x = -1; keyMoved = true; }
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.D) || Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.RIGHT)) { moveDir.x = 1; keyMoved = true; }

        if (keyMoved) moveDir.nor(); // Normalize diagonal speed

        // Apply Movement
        if (moveDir.len2() > 0) {
            player.mulAdd(moveDir, playerSpeed * dt);
            player.x = MathUtils.clamp(player.x, 0, WORLD_SIZE);
            player.y = MathUtils.clamp(player.y, 0, WORLD_SIZE);

            if (MathUtils.randomBoolean(0.3f)) {
                spawnParticle(player.x + MathUtils.random(-20, 20), player.y + MathUtils.random(-20, 20), PARTICLE_DUST, ParticleType.BULLET_TRAIL);
            }
        }

        // --- 2. SHOOTING (Touch OR Mouse) ---
        boolean wantsToShoot = false;
        calcShootDir.setZero();

        // Check Touch Aim
        if (rightActive && isShooting) {
            wantsToShoot = true;
            if (autoAimEngaged) {
                Enemy target = findClosestEnemy();
                if (target != null) {
                    calcShootDir.set(target.pos).sub(player).nor();
                } else {
                    calcShootDir.set(lastShootDirection);
                }
            } else {
                calcShootDir.set(rightPos).sub(rightOrigin).nor();
            }
        }
        // Check Mouse Aim (If not using touch)
        else if (Gdx.input.isButtonPressed(com.badlogic.gdx.Input.Buttons.LEFT)) {
            wantsToShoot = true;
            // Unproject mouse position to game world
            tmpVec3.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(tmpVec3);
            calcShootDir.set(tmpVec3.x, tmpVec3.y).sub(player).nor();
            // Mouse is always "Manual Aim"
        }

        // Execute Shot
        if (wantsToShoot) {
            shootTimer -= dt;
            if (shootTimer <= 0) {
                if (calcShootDir.len2() > 0.01f) {
                    shoot(calcShootDir);
                    lastShootDirection.set(calcShootDir);
                    shootTimer = fireRate;
                }
            }
        }

        // Spacebar for Special Ability
        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.SPACE)) {
            if (specialAbilityCooldown <= 0) {
                activateSpecialAbility();
            }
        }

        // ... (Keep existing Regen and Cooldown logic below) ...
        float regenAmt = playerEnhancements[Enhancement.HEALTH_REGEN.ordinal()].currentLevel * 2.0f;
        if (playerHealth < playerMaxHealth && regenAmt > 0 && gameTime - lastDamageTime > 3.0f) {
            playerHealth = Math.min(playerHealth + regenAmt * dt, playerMaxHealth);
        }
        if (specialAbilityCooldown > 0) specialAbilityCooldown -= dt;
        if (damageVignette > 0) damageVignette = Math.max(0, damageVignette - dt);
        if (screenShakeTimer > 0) screenShakeTimer -= dt;
        if (playerInvulnerable > 0) playerInvulnerable -= dt;
    }

    private void updateGameLogic(float dt) {
        waveTimer += dt;
        if (waveTimer > 60) {
            waveNumber++;
            waveTimer = 0;
            waveDifficultyMult += 0.2f;
        }

        spawnTimer -= dt;
        if (spawnTimer <= 0 && enemies.size < MAX_ENEMIES) {
            spawnEnemy();
            spawnTimer = Math.max(0.1f, 1.0f - (waveNumber * 0.05f));
        }

        // Boss spawning
        if (!bossActive && waveNumber > 5 && waveNumber % 5 == 0) {
            bossSpawnTimer += dt;
            if (bossSpawnTimer > 10) {
                spawnBoss();
                bossSpawnTimer = 0;
                bossActive = true;
            }
        }
    }

    private void updateEnemies(float dt) {
        Iterator<Enemy> iter = enemies.iterator();
        while (iter.hasNext()) {
            Enemy e = iter.next();
            if (!e.alive) {
                enemyPool.free(e);
                iter.remove();
                continue;
            }

            // Move towards player
            tmpVec.set(player).sub(e.pos).nor().scl(e.speed * dt);
            e.pos.add(tmpVec);

            if (e.hitFlash > 0) e.hitFlash -= dt * 5;

            // Ranged enemies shoot at player
            if (e.type == Enemy.EnemyType.RANGED || e.type == Enemy.EnemyType.BOSS) {
                e.shootTimer -= dt;
                if (e.shootTimer <= 0 && e.pos.dst(player) < 500) {
                    shootProjectile(e);
                    e.shootTimer = e.type == Enemy.EnemyType.BOSS ? 1.5f : 2.5f;
                }
            }

            // Collision with Player
            if (e.pos.dst2(player) < (e.radius + 15) * (e.radius + 15) && playerInvulnerable <= 0) {
                takeDamage(e.type == Enemy.EnemyType.TANK ? 30 : 15);
            }
        }
    }

    private void updateBullets(float dt) {
        Iterator<Bullet> iter = bullets.iterator();
        while (iter.hasNext()) {
            Bullet b = iter.next();
            if (!b.active) {
                bulletPool.free(b);
                iter.remove();
                continue;
            }

            b.pos.mulAdd(b.vel, dt);
            b.life -= dt;
            b.rotation += dt * 720; // Rotate bullets for visual effect

            // Trail particle
            if (MathUtils.randomBoolean(0.3f)) {
                spawnParticle(b.pos.x, b.pos.y, b.color, ParticleType.BULLET_TRAIL);
            }

            // Collision with Enemy
            if (checkBulletCollisions(b)) {
                if (b.pierceCount >= bulletPierce) b.active = false;
            }

            // Collision with Destructible Objects
            for (DestructibleObject obj : destructibleObjects) {
                if (obj.active &&
                    b.pos.x > obj.pos.x - obj.width/2 && b.pos.x < obj.pos.x + obj.width/2 &&
                    b.pos.y > obj.pos.y - obj.height/2 && b.pos.y < obj.pos.y + obj.height/2) {

                    obj.health -= b.damage;
                    if (obj.health <= 0) {
                        destroyObject(obj);
                    }
                    b.active = false;
                    break;
                }
            }

            if (b.life <= 0 || b.pos.x < 0 || b.pos.x > WORLD_SIZE ||
                b.pos.y < 0 || b.pos.y > WORLD_SIZE) b.active = false;
        }
    }

    private void updateProjectiles(float dt) {
        Iterator<Projectile> iter = projectiles.iterator();
        while (iter.hasNext()) {
            Projectile p = iter.next();
            if (!p.active) {
                projectilePool.free(p);
                iter.remove();
                continue;
            }

            p.pos.mulAdd(p.vel, dt);
            p.life -= dt;

            // Trail particle
            if (MathUtils.randomBoolean(0.2f)) {
                spawnParticle(p.pos.x, p.pos.y, p.color, ParticleType.BULLET_TRAIL);
            }

            // Collision with Player
            if (p.pos.dst2(player) < (p.size + 15) * (p.size + 15) && playerInvulnerable <= 0) {
                takeDamage(p.damage);
                p.active = false;
            }

            if (p.life <= 0 || p.pos.x < 0 || p.pos.x > WORLD_SIZE ||
                p.pos.y < 0 || p.pos.y > WORLD_SIZE) p.active = false;
        }
    }

    private boolean checkBulletCollisions(Bullet b) {
        boolean hit = false;
        // Simple optimization: Don't check exact collision if they are far apart
        for (Enemy e : enemies) {
            if (!e.alive) continue;

            // Quick Manhattan distance check (faster than Euclidean)
            float dx = Math.abs(b.pos.x - e.pos.x);
            float dy = Math.abs(b.pos.y - e.pos.y);
            if (dx > e.radius + b.size + 10 || dy > e.radius + b.size + 10) continue;

            // Now do the expensive circle calculation
            if (b.pos.dst2(e.pos) < (e.radius + b.size)*(e.radius + b.size)) {
                // ... existing collision logic
                e.currentHealth -= b.damage;
                e.hitFlash = 1.0f;
                b.pierceCount++;
                hit = true;

                spawnParticle(e.pos.x, e.pos.y, CRIMSON_WINE, ParticleType.ENEMY_HIT);

                if (e.currentHealth <= 0) {
                    killEnemy(e);
                }

                if (b.pierceCount >= bulletPierce) break;
            }
        }
        return hit;
    }

    private void killEnemy(Enemy e) {
        e.alive = false;
        playerScore += 10;

        // Spawn Exp Orb
        ExpOrb orb = new ExpOrb();
        orb.pos.set(e.pos);
        orb.expValue = e.expValue;
        expOrbs.add(orb);

        // Chance for Pickup (increased with luck enhancement)
        float pickupChance = 0.05f + (playerEnhancements[Enhancement.LUCK.ordinal()].currentLevel * 0.02f);
        if (random.nextFloat() < pickupChance) {
            Pickup p = new Pickup();
            p.pos.set(e.pos);
            p.type = Pickup.PickupType.values()[random.nextInt(Pickup.PickupType.values().length)];
            pickups.add(p);
        }

        // Create death particles
        for (int i = 0; i < 10; i++) {
            spawnParticle(e.pos.x, e.pos.y, PARTICLE_SHADOW, ParticleType.ENEMY_DEATH);
        }

        // Check if boss was killed
        if (e.type == Enemy.EnemyType.BOSS) {
            bossActive = false;
            playerScore += 500;
            // Create special effect for boss death
            for (int i = 0; i < 30; i++) {
                spawnParticle(e.pos.x, e.pos.y, GLOWING_RUNE, ParticleType.SPECIAL_ABILITY);
            }
            screenShakeTimer = 1.0f;
            screenShakeIntensity = 15f;
        }
    }

    private void updateCompanions(float dt) {
        for(GhostCompanion g : ghostCompanions) {
            if (!g.active) continue;

            g.orbitAngle += dt;
            float tx = player.x + MathUtils.cos(g.orbitAngle) * g.orbitRadius;
            float ty = player.y + MathUtils.sin(g.orbitAngle) * g.orbitRadius;
            g.pos.lerp(new Vector2(tx, ty), 5f * dt);

            g.shootTimer -= dt;
            if(g.shootTimer <= 0) {
                // Find nearest enemy
                Enemy nearest = null;
                float minDst = Float.MAX_VALUE;
                for(Enemy e : enemies) {
                    float d = e.pos.dst(g.pos);
                    if(d < minDst) { minDst = d; nearest = e; }
                }

                if(nearest != null) {
                    companionShoot(g, nearest);
                }
                g.shootTimer = g.fireRate;
            }

            // Healer companion heals player
            if (g.type == GhostCompanion.CompanionType.HEALER && MathUtils.randomBoolean(0.01f)) {
                playerHealth = Math.min(playerHealth + 5, playerMaxHealth);
                spawnParticle(player.x, player.y, PARTICLE_SOUL, ParticleType.HEAL);
            }
        }
    }

    private void updateParticles(float dt) {
        Iterator<Particle> iter = particles.iterator();
        while (iter.hasNext()) {
            Particle p = iter.next();
            p.pos.mulAdd(p.vel, dt);
            p.life -= dt;
            p.rotation += 90 * dt;

            // Apply gravity to certain particle types
            if (p.type == ParticleType.ENEMY_DEATH || p.type == ParticleType.DESTRUCTION) {
                p.vel.y -= 50 * dt;
            }

            if (p.life <= 0) {
                particlePool.free(p);
                iter.remove();
            }
        }

        // Update Orbs & Pickups
        Iterator<ExpOrb> orbIter = expOrbs.iterator();
        while(orbIter.hasNext()) {
            ExpOrb orb = orbIter.next();
            float magnetRange = playerEnhancements[Enhancement.MAGNET_RANGE.ordinal()].baseValue +
                (playerEnhancements[Enhancement.MAGNET_RANGE.ordinal()].currentLevel *
                    playerEnhancements[Enhancement.MAGNET_RANGE.ordinal()].upgradeValue);
            float dst = orb.pos.dst(player);
            if(dst < magnetRange) { // Magnet
                orb.pos.lerp(player, 5f * dt);
                if(dst < 30) {
                    playerExp += orb.expValue;
                    checkLevelUp();
                    orbIter.remove();
                    // Create collection effect
                    for (int i = 0; i < 5; i++) {
                        spawnParticle(orb.pos.x, orb.pos.y, PARTICLE_SOUL, ParticleType.EXP_COLLECT);
                    }
                }
            }
        }

        Iterator<Pickup> pickIter = pickups.iterator();
        while(pickIter.hasNext()) {
            Pickup p = pickIter.next();
            p.pulseTime += dt;
            p.rotation += dt * 50;
            if(p.pos.dst(player) < 40) {
                applyPickup(p.type);
                pickIter.remove();
            }
        }
    }

    private void updateEnvironment(float dt) {
        // Update dust particles
        for (DustParticle dust : dustParticles) {
            dust.pos.mulAdd(dust.vel, dt);
            dust.life -= dt;

            // Wrap around world
            if (dust.pos.x < 0) dust.pos.x = WORLD_SIZE;
            if (dust.pos.x > WORLD_SIZE) dust.pos.x = 0;
            if (dust.pos.y < 0) dust.pos.y = WORLD_SIZE;
            if (dust.pos.y > WORLD_SIZE) dust.pos.y = 0;

            // Respawn if dead
            if (dust.life <= 0) {
                dust.pos.set(random.nextFloat() * WORLD_SIZE, random.nextFloat() * WORLD_SIZE);
                dust.vel.set(random.nextFloat() * 10 - 5, random.nextFloat() * 10 - 5);
                dust.life = random.nextFloat() * 100;
            }
        }

        // Update rune symbols
        for (RuneSymbol rune : runeSymbols) {
            rune.rotation += dt * 10;
            rune.pulse = MathUtils.sin(gameTime * 2) * 0.2f + 1.0f;
            rune.glow = MathUtils.sin(gameTime * 3) * 0.3f + 0.7f;
        }

        // Update light sources
        for (LightSource light : lightSources) {
            light.pulseTime += dt * light.pulseSpeed;
            light.intensity = 0.3f + MathUtils.sin(light.pulseTime) * 0.2f;
        }
    }

    private void updateDayNightCycle(float dt) {
        dayNightCycle += dt * 0.05f; // Slow cycle
        if (dayNightCycle > MathUtils.PI2) {
            dayNightCycle -= MathUtils.PI2;
        }

        // Determine if it's day or night
        isDayTime = MathUtils.sin(dayNightCycle) > 0;
    }

    private void updateCamera(float dt) {
        cameraPos.lerp(player, CAMERA_LERP * dt);
        float hw = viewport.getWorldWidth() / 2;
        float hh = viewport.getWorldHeight() / 2;
        camera.position.x = MathUtils.clamp(cameraPos.x, hw, WORLD_SIZE - hw);
        camera.position.y = MathUtils.clamp(cameraPos.y, hh, WORLD_SIZE - hh);
        camera.update();

        // Screenshake
        if (screenShakeTimer > 0) {
            camera.translate(MathUtils.random(-screenShakeIntensity, screenShakeIntensity),
                MathUtils.random(-screenShakeIntensity, screenShakeIntensity));
            camera.update();
        }
    }

    // --- Action Methods ---

    // NEW METHOD: Shoot in a specified direction (used by dynamic controls)
    private void shoot(Vector2 dir) {
        // You can determine isSpecial/isGhost based on player state if needed,
        // but for now, we default to standard shooting:
        shoot(dir, false, false, 1.0f);
    }

    private void shoot(boolean isSpecial, boolean isGhost) {
        // Determine the direction based on last used direction or a default forward vector
        Vector2 dir = lastShootDirection.len2() > 0.01f ? lastShootDirection : tmpVec2.set(1, 0);
        shoot(dir, isSpecial, isGhost, 1.0f);
    }

    private void shoot(Vector2 dir, boolean isSpecial, boolean isGhost, float speedMult) {
        Bullet b = bulletPool.obtain();
        b.reset();
        Vector2 origin = tmpVec.set(player.x + dir.x * 20, player.y + dir.y * 20); // Bullet origin offset

        b.pos.set(origin);
        b.vel.set(dir).scl(1000f * speedMult);
        b.life = 1.5f;
        b.damage = bulletDamage * (isSpecial ? 3.0f : 1.0f); // Apply damage boost for special
        b.pierceCount = isSpecial ? 5 : bulletPierce; // Apply pierce boost for special
        b.size = isSpecial ? 15 : 6;
        b.isGhost = isGhost;
        b.isSpecial = isSpecial;
        b.active = true;
        b.color.set(isGhost ? GHOSTLY_TEAL : (isSpecial ? GLOWING_RUNE : TORCHLIGHT_AMBER));
        bullets.add(b);

        // Muzzle flash effect
        spawnParticle(origin.x, origin.y, b.color, ParticleType.MUZZLE_FLASH);
        shootTimer = fireRate;
    }

    private void companionShoot(GhostCompanion companion, Enemy target) {
        Bullet b = bulletPool.obtain();
        b.reset();

        b.pos.set(companion.pos);

        // Direction to target
        Vector2 dir = new Vector2(target.pos).sub(companion.pos).nor();
        b.vel.set(dir).scl(1000f);
        b.life = 1.5f;
        b.damage = playerEnhancements[Enhancement.COMPANION_DAMAGE.ordinal()].baseValue +
            (playerEnhancements[Enhancement.COMPANION_DAMAGE.ordinal()].currentLevel *
                playerEnhancements[Enhancement.COMPANION_DAMAGE.ordinal()].upgradeValue);
        b.pierceCount = 0;
        b.size = 6;
        b.isGhost = true;
        b.active = true;
        b.color.set(GHOSTLY_TEAL);
        bullets.add(b);

        // Muzzle flash effect
        spawnParticle(companion.pos.x + dir.x * 20, companion.pos.y + dir.y * 20,
            GHOSTLY_TEAL, ParticleType.MUZZLE_FLASH);
    }

    private void shootProjectile(Enemy enemy) {
        Projectile p = projectilePool.obtain();
        p.reset();

        p.pos.set(enemy.pos);

        // Direction to player
        Vector2 dir = new Vector2(player).sub(enemy.pos).nor();
        p.vel.set(dir).scl(500f);
        p.life = 3.0f;
        p.damage = enemy.type == Enemy.EnemyType.BOSS ? 20 : 10;
        p.size = enemy.type == Enemy.EnemyType.BOSS ? 10 : 6;
        p.active = true;
        p.color.set(enemy.type == Enemy.EnemyType.BOSS ? ENEMY_AURA_BOSS : CRIMSON_WINE);
        projectiles.add(p);
    }

    // --- Ghost Clone helpers ---
    private void spawnGhostClone() {
        GhostClone c = new GhostClone();
        c.reset(player); // spawn at player
        // small initial push
        c.vel.set(MathUtils.random(-80f, 80f), MathUtils.random(-80f, 80f));
        ghostClones.add(c);

        // visual burst
        for (int i=0;i<12;i++) spawnParticle(player.x + MathUtils.random(-10,10), player.y + MathUtils.random(-10,10), PARTICLE_GHOST, ParticleType.GHOST_SUMMON);
        // short screenshake
        screenShakeTimer = 0.25f;
        screenShakeIntensity = 4f;
    }

    private void updateGhostClones(float dt) {
        if (ghostClones.size == 0) return;
        Iterator<GhostClone> it = ghostClones.iterator();
        while(it.hasNext()) {
            GhostClone c = it.next();
            if (!c.active) { it.remove(); continue; }

            // Simple steering: move toward nearest enemy, else linger near player
            Enemy target = null;
            float best = Float.MAX_VALUE;
            for (Enemy e : enemies) {
                if (!e.alive) continue;
                float d = e.pos.dst2(c.pos);
                if (d < best) { best = d; target = e; }
            }

            if (target != null) {
                // accelerate toward target
                tmpVec.set(target.pos).sub(c.pos).nor().scl(400f * dt);
                c.vel.mulAdd(tmpVec, 1.0f);
                // limit speed
                if (c.vel.len() > 420f) c.vel.nor().scl(420f);
            } else {
                // gently orbit player
                tmpVec.set(player).sub(c.pos).nor().scl(60f * dt);
                c.vel.lerp(tmpVec, 0.02f);
            }

            c.pos.mulAdd(c.vel, dt);
            c.life -= dt;

            // shooting
            c.shootTimer -= dt;
            if (c.shootTimer <= 0) {
                c.shootTimer = c.shootRate;
                // fire a bullet from clone toward nearest enemy or forward
                Bullet b = bulletPool.obtain();
                b.reset();
                b.pos.set(c.pos);
                Vector2 dir = new Vector2(1,0);
                if (target != null) dir.set(target.pos).sub(c.pos).nor();
                else dir.set(player).sub(c.pos).nor();
                b.vel.set(dir).scl(1100f);
                b.life = 2.0f;
                b.damage = bulletDamage * 0.9f; // slightly weaker than player
                b.pierceCount = 0;
                b.size = 8;
                b.isGhost = true;
                b.isSpecial = false;
                b.active = true;
                b.color.set(GHOSTLY_TEAL);
                bullets.add(b);
                spawnParticle(c.pos.x + dir.x * 8, c.pos.y + dir.y * 8, GHOSTLY_TEAL, ParticleType.MUZZLE_FLASH);
            }

            // expiration
            if (c.life <= 0) {
                // final burst
                for (int i=0;i<18;i++) spawnParticle(c.pos.x + MathUtils.random(-16,16), c.pos.y + MathUtils.random(-16,16), GLOWING_RUNE, ParticleType.LEVEL_UP);
                it.remove();
            }
        }
    }


    private void activateSpecialAbility() {
        specialAbilityActive = true;
        specialAbilityCooldown = 10.0f;

        if (specialAbilityTimer <= 0) {


            //Reset the TIMER using the COOLDOWN duration
            specialAbilityTimer = specialAbilityCooldown;
        }

        // Ring of bullets
        for(int i=0; i<36; i++) {
            Bullet b = bulletPool.obtain();
            b.reset();
            b.pos.set(player);
            b.vel.set(1,0).rotate(i*10).scl(800);
            b.active = true;
            b.damage = bulletDamage * 3;
            b.life = 3f;
            b.size = 15;
            b.isSpecial = true;
            b.color.set(GLOWING_RUNE);
            bullets.add(b);
        }

        // Spawn one Ghost Clone for 8 seconds. Cooldown prevents spam.
        spawnGhostClone();
        // Small player invuln/frame to feel epic
        playerInvulnerable = 0.6f;

        screenShakeTimer = 0.5f;
        screenShakeIntensity = 5f;
    }

    private void takeDamage(float amount) {
        if (playerInvulnerable > 0) return;

        playerHealth -= amount;
        lastDamageTime = gameTime;
        damageVignette = 1.0f;
        screenShakeTimer = 0.3f;
        screenShakeIntensity = 10f;

        // Make player briefly invulnerable
        playerInvulnerable = 0.5f;

        // Create damage particles
        for (int i = 0; i < 5; i++) {
            spawnParticle(player.x, player.y, CRIMSON_WINE, ParticleType.PLAYER_DAMAGE);
        }

        if (playerHealth <= 0) {
            gameState = GameState.GAME_OVER;
        }
    }

    private void spawnEnemy() {
        Enemy e = enemyPool.obtain();
        e.reset();

        // Spawn at edge of screen
        float angle = random.nextFloat() * 360;
        float dist = 800; // Outside viewport
        e.pos.set(player.x + MathUtils.cosDeg(angle)*dist, player.y + MathUtils.sinDeg(angle)*dist);
        e.pos.x = MathUtils.clamp(e.pos.x, 0, WORLD_SIZE);
        e.pos.y = MathUtils.clamp(e.pos.y, 0, WORLD_SIZE);

        e.alive = true;

        // Determine enemy type based on wave
        if (waveNumber < 3) {
            e.type = Enemy.EnemyType.BASIC;
        } else if (waveNumber < 6) {
            e.type = Enemy.EnemyType.values()[random.nextInt(3)]; // BASIC, FAST, TANK
        } else {
            e.type = Enemy.EnemyType.values()[random.nextInt(4)]; // Including RANGED
        }

        // Stats based on type
        switch(e.type) {
            case BASIC:
                e.radius=20; e.speed=100; e.maxHealth=30; e.auraColor=ENEMY_AURA_BASIC;
                break;
            case FAST:
                e.radius=15; e.speed=180; e.maxHealth=15; e.auraColor=ENEMY_AURA_FAST;
                break;
            case TANK:
                e.radius=35; e.speed=60; e.maxHealth=80; e.auraColor=ENEMY_AURA_TANK;
                break;
            case RANGED:
                e.radius=20; e.speed=90; e.maxHealth=25; e.auraColor=ENEMY_AURA_RANGED;
                break;
        }

        e.maxHealth *= waveDifficultyMult;
        e.currentHealth = e.maxHealth;
        e.expValue = 10 + (waveNumber * 2);

        enemies.add(e);
    }

    private void spawnBoss() {
        Enemy e = enemyPool.obtain();
        e.reset();

        // Spawn at edge of screen
        float angle = random.nextFloat() * 360;
        float dist = 800;
        e.pos.set(player.x + MathUtils.cosDeg(angle)*dist, player.y + MathUtils.sinDeg(angle)*dist);
        e.pos.x = MathUtils.clamp(e.pos.x, 0, WORLD_SIZE);
        e.pos.y = MathUtils.clamp(e.pos.y, 0, WORLD_SIZE);

        e.alive = true;
        e.type = Enemy.EnemyType.BOSS;

        // Boss stats
        e.radius = 50;
        e.speed = 50;
        e.maxHealth = 500 * waveDifficultyMult;
        e.currentHealth = e.maxHealth;
        e.auraColor = ENEMY_AURA_BOSS;
        e.expValue = 100 * waveNumber;

        enemies.add(e);

        // Screen effect for boss spawn
        screenShakeTimer = 1.0f;
        screenShakeIntensity = 10f;
    }

    private void spawnParticle(float x, float y, Color color, ParticleType type) {
        if(particles.size > MAX_PARTICLES) return;
        Particle p = particlePool.obtain();
        p.reset();
        p.pos.set(x,y);
        p.color.set(color);
        p.type = type;

        // Set particle properties based on type
        switch(type) {
            case MUZZLE_FLASH:
                p.life = 0.1f;
                p.maxLife = 0.1f;
                p.size = MathUtils.random(5, 15);
                p.vel.set(MathUtils.random(-20,20), MathUtils.random(-20,20));
                break;
            case BULLET_TRAIL:
                p.life = 0.5f;
                p.maxLife = 0.5f;
                p.size = MathUtils.random(2, 5);
                p.vel.set(MathUtils.random(-30,30), MathUtils.random(-30,30));
                break;
            case ENEMY_HIT:
                p.life = 0.3f;
                p.maxLife = 0.3f;
                p.size = MathUtils.random(3, 8);
                p.vel.set(MathUtils.random(-100,100), MathUtils.random(-100,100));
                break;
            case ENEMY_DEATH:
                p.life = 1.0f;
                p.maxLife = 1.0f;
                p.size = MathUtils.random(5, 15);
                p.vel.set(MathUtils.random(-150,150), MathUtils.random(50,200));
                break;
            case EXP_COLLECT:
                p.life = 0.5f;
                p.maxLife = 0.5f;
                p.size = MathUtils.random(3, 8);
                p.vel.set(MathUtils.random(-50,50), MathUtils.random(-50,50));
                break;
            case LEVEL_UP:
                p.life = 2.0f;
                p.maxLife = 2.0f;
                p.size = MathUtils.random(5, 20);
                p.vel.set(MathUtils.random(-100,100), MathUtils.random(100,300));
                break;
            case PLAYER_DAMAGE:
                p.life = 0.3f;
                p.maxLife = 0.3f;
                p.size = MathUtils.random(3, 8);
                p.vel.set(MathUtils.random(-100,100), MathUtils.random(-100,100));
                break;
            case SPECIAL_ABILITY:
                p.life = 1.0f;
                p.maxLife = 1.0f;
                p.size = MathUtils.random(10, 25);
                p.vel.set(MathUtils.random(-200,200), MathUtils.random(-200,200));
                break;
            case HEALTH_PICKUP:
                p.life = 0.5f;
                p.maxLife = 0.5f;
                p.size = MathUtils.random(3, 8);
                p.vel.set(MathUtils.random(-30,30), MathUtils.random(30,100));
                break;
            case SOUL_ABSORPTION:
                p.life = 0.7f;
                p.maxLife = 0.7f;
                p.size = MathUtils.random(2, 6);
                p.vel.set(MathUtils.random(-20,20), MathUtils.random(-20,20));
                break;
            case SHADOW_WAVE:
                p.life = 1.0f;
                p.maxLife = 1.0f;
                p.size = MathUtils.random(10, 30);
                p.vel.set(MathUtils.random(-50,50), MathUtils.random(-50,50));
                break;
            case WISP:
                p.life = 1.5f;
                p.maxLife = 1.5f;
                p.size = MathUtils.random(3, 10);
                p.vel.set(MathUtils.random(-30,30), MathUtils.random(-30,30));
                p.spectral = true;
                break;
            case RUNE_GLOW:
                p.life = 2.0f;
                p.maxLife = 2.0f;
                p.size = MathUtils.random(5, 15);
                p.vel.set(MathUtils.random(-20,20), MathUtils.random(-20,20));
                p.spectral = true;
                break;
            case GHOST_SUMMON:
                p.life = 1.0f;
                p.maxLife = 1.0f;
                p.size = MathUtils.random(5, 15);
                p.vel.set(MathUtils.random(-100,100), MathUtils.random(-100,100));
                p.spectral = true;
                break;
            case DESTRUCTION:
                p.life = 0.8f;
                p.maxLife = 0.8f;
                p.size = MathUtils.random(5, 15);
                p.vel.set(MathUtils.random(-200,200), MathUtils.random(50,200));
                break;
            case HEAL:
                p.life = 0.5f;
                p.maxLife = 0.5f;
                p.size = MathUtils.random(3, 8);
                p.vel.set(MathUtils.random(-20,20), MathUtils.random(20,80));
                p.spectral = true;
                break;
            case SHIELD:
                p.life = 0.3f;
                p.maxLife = 0.3f;
                p.size = MathUtils.random(5, 15);
                p.vel.set(MathUtils.random(-30,30), MathUtils.random(-30,30));
                break;
            case TIME_FREEZE:
                p.life = 1.0f;
                p.maxLife = 1.0f;
                p.size = MathUtils.random(10, 30);
                p.vel.set(MathUtils.random(-50,50), MathUtils.random(-50,50));
                p.spectral = true;
                break;
            case BOMB_EXPLOSION:
                p.life = 0.8f;
                p.maxLife = 0.8f;
                p.size = MathUtils.random(10, 30);
                p.vel.set(MathUtils.random(-300,300), MathUtils.random(-300,300));
                break;
        }

        particles.add(p);
    }

    private void spawnGhostCompanion() {
        GhostCompanion g = new GhostCompanion();
        g.pos.set(player);
        g.fireRate = 0.5f;
        g.type = GhostCompanion.CompanionType.BASIC;
        ghostCompanions.add(g);
    }

    private void destroyObject(DestructibleObject obj) {
        obj.active = false;

        // Create destruction particles
        for (int i = 0; i < 10; i++) {
            spawnParticle(obj.pos.x, obj.pos.y, ENVIRONMENT_STONE, ParticleType.DESTRUCTION);
        }

        // Chance to spawn pickup
        if (random.nextFloat() < 0.3f) {
            Pickup p = new Pickup();
            p.pos.set(obj.pos);
            p.type = Pickup.PickupType.values()[random.nextInt(Pickup.PickupType.values().length)];
            pickups.add(p);
        }
    }

    private void applyPickup(Pickup.PickupType type) {
        switch(type) {
            case HEALTH:
                playerHealth = Math.min(playerMaxHealth, playerHealth + 30);
                for (int i = 0; i < 5; i++) {
                    spawnParticle(player.x, player.y, PARTICLE_SOUL, ParticleType.HEALTH_PICKUP);
                }
                break;
            case SPEED_BOOST:
                playerSpeed += 50;
                break;
            case SPECIAL_AMMO:
                specialAbilityCooldown = 0;
                break;
            case GHOST_SUMMON:
                spawnGhostCompanion();
                for (int i = 0; i < 10; i++) {
                    spawnParticle(player.x, player.y, PARTICLE_GHOST, ParticleType.GHOST_SUMMON);
                }
                break;
            case SHIELD:
                playerInvulnerable = 5.0f;
                for (int i = 0; i < 10; i++) {
                    spawnParticle(player.x, player.y, ETHEREAL_BLUE, ParticleType.SHIELD);
                }
                break;
            case TIME_FREEZE:
                // Freeze all enemies temporarily
                for (Enemy e : enemies) {
                    e.speed *= 0.1f;
                }
                for (int i = 0; i < 20; i++) {
                    spawnParticle(player.x, player.y, GHOSTLY_TEAL, ParticleType.TIME_FREEZE);
                }
                break;
            case BOMB:
                // Explode and damage all nearby enemies
                for (Enemy e : enemies) {
                    if (e.pos.dst(player) < 300) {
                        e.currentHealth -= 50;
                        if (e.currentHealth <= 0) {
                            killEnemy(e);
                        }
                    }
                }
                for (int i = 0; i < 30; i++) {
                    spawnParticle(player.x, player.y, TORCHLIGHT_AMBER, ParticleType.BOMB_EXPLOSION);
                }
                screenShakeTimer = 0.5f;
                screenShakeIntensity = 15f;
                break;
            case MEGASHOT:
                // Next shot does massive damage
                bulletDamage *= 5;
                break;
            default:
                playerScore += 100;
        }
    }

    private void checkLevelUp() {
        while (playerExp >= expToNextLevel) {
            playerLevel++;
            playerExp -= expToNextLevel;
            expToNextLevel *= 1.2f;

            // Only trigger the UI state once, but calculate the math
            if (gameState != GameState.LEVEL_UP) {
                gameState = GameState.LEVEL_UP;

                // Heal player
                playerHealth = playerMaxHealth;

                // ... (particle spawning code) ...
                // Create level up effect
                for (int i = 0; i < 20; i++) {
                    spawnParticle(player.x, player.y, GLOWING_RUNE, ParticleType.LEVEL_UP);
                }

                // Select random enhancements
                availableEnhancements.clear();
                Array<Enhancement> allEnhancements = new Array<>(Enhancement.values());

                // Remove maxed out items
                for (int i = allEnhancements.size - 1; i >= 0; i--) {
                    Enhancement e = allEnhancements.get(i);
                    if (playerEnhancements[e.ordinal()].currentLevel >= playerEnhancements[e.ordinal()].maxLevel) {
                        allEnhancements.removeIndex(i);
                    }
                }

                // Pick 3
                for(int i=0; i<3 && i < allEnhancements.size; i++) {
                    int index = random.nextInt(allEnhancements.size);
                    availableEnhancements.add(allEnhancements.get(index));
                    allEnhancements.removeIndex(index);
                }
            }
        }
    }

    private void handleLevelUpSelection(float x, float y) {
        // Very simple hit detection for 3 cards centered
        float cardW = 600;
        float cardH = 150;
        float startY = screenHeight/2 + 200;

        for(int i=0; i<availableEnhancements.size; i++) {
            float cy = startY - (i * (cardH + 20));
            if(x > screenWidth/2 - cardW/2 && x < screenWidth/2 + cardW/2 &&
                y < cy && y > cy - cardH) {
                applyEnhancement(availableEnhancements.get(i));
                gameState = GameState.PLAYING;
                break;
            }
        }
    }

    private void applyEnhancement(Enhancement e) {
        PlayerEnhancement pe = playerEnhancements[e.ordinal()];

        // Increment level
        if (pe.currentLevel < pe.maxLevel) {
            pe.currentLevel++;
        }

        // Apply "One Time" effects
        if (e == Enhancement.COMPANION_COUNT) {
            spawnGhostCompanion();
        }

        recalculateStats();
    }

    // --- Drawing ---

    private void draw() {
        Gdx.gl.glClearColor(BG_DEEP_INDIGO.r, BG_DEEP_INDIGO.g, BG_DEEP_INDIGO.b, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);

        if (gameState == GameState.MENU) {
            drawMenu();
        } else if (gameState == GameState.GAME_OVER) {
            drawGameOver();
        } else if (gameState == GameState.LEVEL_UP) {
            drawLevelUp();
        } else if (gameState == GameState.PAUSED) {
            drawWorld();
            drawPauseScreen();
        } else {
            drawWorld();
            drawHUD();
        }
    }

    private void drawWorld() {
        shapeRenderer.setProjectionMatrix(camera.combined);
        // Enable blending for glows
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // 1. Background Elements
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Draw dust particles
        for (DustParticle dust : dustParticles) {
            shapeRenderer.setColor(PARTICLE_DUST.r, PARTICLE_DUST.g, PARTICLE_DUST.b, dust.opacity);
            shapeRenderer.circle(dust.pos.x, dust.pos.y, dust.size);
        }

        // Draw environment tiles
        for (EnvironmentTile t : environmentTiles) {
            shapeRenderer.setColor(t.color);
            shapeRenderer.rect(t.x, t.y, t.width, t.height);
            if(t.hasRune) {
                shapeRenderer.setColor(GLOWING_RUNE.r, GLOWING_RUNE.g, GLOWING_RUNE.b, 0.3f + MathUtils.sin(gameTime*2)*0.1f);
                shapeRenderer.circle(t.x + t.width/2, t.y + t.height/2, 10);
            }
        }

        // Draw destructible objects
        for (DestructibleObject obj : destructibleObjects) {
            if (!obj.active) continue;

            switch(obj.type) {
                case BARREL:
                    shapeRenderer.setColor(0.4f, 0.2f, 0.1f, 1f);
                    break;
                case CRATE:
                    shapeRenderer.setColor(0.6f, 0.4f, 0.2f, 1f);
                    break;
                case CRYSTAL:
                    shapeRenderer.setColor(0.5f, 0.3f, 0.7f, 0.8f);
                    break;
            }

            shapeRenderer.rect(obj.pos.x - obj.width/2, obj.pos.y - obj.height/2, obj.width, obj.height);

            // Health bar
            if (obj.health < obj.maxHealth) {
                float hpPct = obj.health / obj.maxHealth;
                shapeRenderer.setColor(Color.BLACK);
                shapeRenderer.rect(obj.pos.x - obj.width/2, obj.pos.y + obj.height/2 + 5, obj.width, 4);
                shapeRenderer.setColor(Color.RED);
                shapeRenderer.rect(obj.pos.x - obj.width/2, obj.pos.y + obj.height/2 + 5, obj.width * hpPct, 4);
            }
        }

        // Draw light sources
        for (LightSource light : lightSources) {
            shapeRenderer.setColor(light.color.r, light.color.g, light.color.b, light.intensity * 0.2f);
            shapeRenderer.circle(light.pos.x, light.pos.y, light.radius);
        }

        // Draw rune symbols
        for (RuneSymbol r : runeSymbols) {
            shapeRenderer.setColor(GLOWING_RUNE.r, GLOWING_RUNE.g, GLOWING_RUNE.b, r.glow * 0.3f);
            shapeRenderer.circle(r.pos.x, r.pos.y, r.size * r.pulse);
        }

        // 2. Entities
        for(ExpOrb o : expOrbs) {
            shapeRenderer.setColor(CORRUPTED_OLIVE.r, CORRUPTED_OLIVE.g, CORRUPTED_OLIVE.b,
                0.7f + MathUtils.sin(gameTime * 5) * 0.3f);
            shapeRenderer.circle(o.pos.x, o.pos.y, 6 + MathUtils.sin(gameTime * 5) * 2);
        }

        for(Pickup p : pickups) {
            switch(p.type) {
                case HEALTH:
                    shapeRenderer.setColor(CRIMSON_WINE);
                    break;
                case SPEED_BOOST:
                    shapeRenderer.setColor(GHOSTLY_TEAL);
                    break;
                case SPECIAL_AMMO:
                    shapeRenderer.setColor(GLOWING_RUNE);
                    break;
                case GHOST_SUMMON:
                    shapeRenderer.setColor(PARTICLE_GHOST);
                    break;
                case SHIELD:
                    shapeRenderer.setColor(ETHEREAL_BLUE);
                    break;
                case TIME_FREEZE:
                    shapeRenderer.setColor(Color.CYAN);
                    break;
                case BOMB:
                    shapeRenderer.setColor(Color.ORANGE);
                    break;
                case MEGASHOT:
                    shapeRenderer.setColor(Color.YELLOW);
                    break;
                default:
                    shapeRenderer.setColor(TORCHLIGHT_AMBER);
            }
            shapeRenderer.circle(p.pos.x, p.pos.y, 10 + MathUtils.sin(p.pulseTime * 5) * 3);
        }

        for (Bullet b : bullets) {
            shapeRenderer.setColor(b.color.r, b.color.g, b.color.b, 0.8f);
            shapeRenderer.circle(b.pos.x, b.pos.y, b.size);
        }

        for (Projectile p : projectiles) {
            shapeRenderer.setColor(p.color.r, p.color.g, p.color.b, 0.8f);
            shapeRenderer.circle(p.pos.x, p.pos.y, p.size);
        }

        for (GhostCompanion g : ghostCompanions) {
            if (!g.active) continue;

            shapeRenderer.setColor(GHOSTLY_TEAL.r, GHOSTLY_TEAL.g, GHOSTLY_TEAL.b,
                g.opacity * (0.5f + MathUtils.sin(gameTime * 3) * 0.2f));
            shapeRenderer.circle(g.pos.x, g.pos.y, g.size);

            // Draw companion type indicator
            switch(g.type) {
                case HEALER:
                    shapeRenderer.setColor(CRIMSON_WINE.r, CRIMSON_WINE.g, CRIMSON_WINE.b, 0.5f);
                    shapeRenderer.circle(g.pos.x, g.pos.y, g.size * 0.5f);
                    break;
                case TANK:
                    shapeRenderer.setColor(ENVIRONMENT_STONE.r, ENVIRONMENT_STONE.g, ENVIRONMENT_STONE.b, 0.5f);
                    shapeRenderer.rect(g.pos.x - g.size/2, g.pos.y - g.size/2, g.size, g.size);
                    break;
                case RANGED:
                    shapeRenderer.setColor(TORCHLIGHT_AMBER.r, TORCHLIGHT_AMBER.g, TORCHLIGHT_AMBER.b, 0.5f);
                    shapeRenderer.circle(g.pos.x, g.pos.y, g.size * 0.7f);
                    break;
            }
        }

        // Draw Ghost Clones
        for (GhostClone c : ghostClones) {
            if (!c.active) continue;
            float alpha = Math.max(0.2f, c.life / c.maxLife);
            shapeRenderer.setColor(c.color.r, c.color.g, c.color.b, alpha * 0.9f);
            shapeRenderer.circle(c.pos.x, c.pos.y, c.size);
            // inner core
            shapeRenderer.setColor(1f,1f,1f, alpha*0.6f);
            shapeRenderer.circle(c.pos.x, c.pos.y, c.size * 0.45f);
        }


        // Player
        if (playerInvulnerable > 0 && MathUtils.floor(gameTime * 10) % 2 == 0) {
            // Flashing effect when invulnerable
            shapeRenderer.setColor(ETHEREAL_BLUE.r, ETHEREAL_BLUE.g, ETHEREAL_BLUE.b, 0.5f);
        } else {
            shapeRenderer.setColor(ETHEREAL_BLUE);
        }
        shapeRenderer.circle(player.x, player.y, 20);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.circle(player.x, player.y, 10);

        if(specialAbilityActive) {
            shapeRenderer.setColor(GLOWING_RUNE.r, GLOWING_RUNE.g, GLOWING_RUNE.b, 0.3f);
            //shapeRenderer.circle(player.x, player.y, 80 * (specialAbilityDuration/3f));
        }

        // Enemies
        for (Enemy e : enemies) {
            if(e.hitFlash > 0) {
                shapeRenderer.setColor(Color.WHITE);
            } else {
                shapeRenderer.setColor(e.auraColor);
            }
            shapeRenderer.circle(e.pos.x, e.pos.y, e.radius);

            // Draw enemy type indicator
            if (e.type == Enemy.EnemyType.RANGED) {
                shapeRenderer.setColor(CRIMSON_WINE);
                shapeRenderer.circle(e.pos.x, e.pos.y, e.radius * 0.5f);
            } else if (e.type == Enemy.EnemyType.BOSS) {
                shapeRenderer.setColor(ENEMY_AURA_BOSS);
                shapeRenderer.circle(e.pos.x, e.pos.y, e.radius * 0.7f);
            }

            // Health bar
            float hpPct = e.currentHealth / e.maxHealth;
            shapeRenderer.setColor(Color.BLACK);
            shapeRenderer.rect(e.pos.x - 15, e.pos.y + e.radius + 5, 30, 4);
            shapeRenderer.setColor(Color.RED);
            shapeRenderer.rect(e.pos.x - 15, e.pos.y + e.radius + 5, 30 * hpPct, 4);
        }

        // Particles
        for(Particle p : particles) {
            float alpha = p.life/p.maxLife;
            if (p.spectral) {
                alpha *= 0.5f;
            }
            shapeRenderer.setColor(p.color.r, p.color.g, p.color.b, alpha);

            if (p.type == ParticleType.BULLET_TRAIL || p.type == ParticleType.WISP) {
                // Draw as line for trail effect
                tmpVec.set(p.pos).sub(p.vel.x * 0.05f, p.vel.y * 0.05f);
                shapeRenderer.line(tmpVec.x, tmpVec.y, p.pos.x, p.pos.y);
            } else {
                shapeRenderer.circle(p.pos.x, p.pos.y, p.size);
            }
        }

        shapeRenderer.end();

        // Draw day/night overlay
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (!isDayTime) {
            shapeRenderer.setColor(NIGHT_TINT);
        } else {
            shapeRenderer.setColor(DAY_TINT);
        }
        shapeRenderer.rect(0, 0, WORLD_SIZE, WORLD_SIZE);
        shapeRenderer.end();
    }

    private void drawHUD() {
        shapeRenderer.setProjectionMatrix(hudCamera.combined);
        batch.setProjectionMatrix(hudCamera.combined);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Damage Vignette
        if(damageVignette > 0) {
            shapeRenderer.setColor(0.5f, 0, 0, damageVignette * 0.5f);
            shapeRenderer.rect(0,0,screenWidth, screenHeight);
        }

        // Controls
        // --- 1. Draw Left Joystick (Dynamic) ---
        if (leftPointer != -1) {
            // Draw the static ring at the touch-down point (leftOrigin)
            shapeRenderer.setColor(BG_DARK_PURPLE.r, BG_DARK_PURPLE.g, BG_DARK_PURPLE.b, 0.5f);
            shapeRenderer.circle(leftOrigin.x, leftOrigin.y, JOYSTICK_RADIUS);

            // Draw the movable knob at the touch-drag point (leftPos)
            shapeRenderer.setColor(GHOSTLY_TEAL.r, GHOSTLY_TEAL.g, GHOSTLY_TEAL.b, 0.9f);
            shapeRenderer.circle(leftPos.x, leftPos.y, JOYSTICK_KNOB_RADIUS);
        }

// --- 2. Draw Right Shoot Button (Dynamic with Aim Mode Visual) ---
        if (rightPointer != -1) {
            // Draw the static ring at the touch-down point (rightOrigin)
            shapeRenderer.setColor(BG_DARK_PURPLE.r, BG_DARK_PURPLE.g, BG_DARK_PURPLE.b, 0.5f);
            shapeRenderer.circle(rightOrigin.x, rightOrigin.y, SHOOT_BUTTON_RADIUS);

            // Draw the movable knob based on aim state
            if (autoAimEngaged) {
                // Auto-aim: Draw knob centered, glowing green
                shapeRenderer.setColor(0.3f, 1f, 0.3f, 0.9f);
                shapeRenderer.circle(rightOrigin.x, rightOrigin.y, SHOOT_BUTTON_KNOB_RADIUS);
            } else {
                // Manual aim: Draw knob at the dragged position
                shapeRenderer.setColor(TORCHLIGHT_AMBER.r, TORCHLIGHT_AMBER.g, TORCHLIGHT_AMBER.b, 0.9f);
                shapeRenderer.circle(rightPos.x, rightPos.y, SHOOT_BUTTON_KNOB_RADIUS);
            }
        }
        // --- 3. Draw Fixed Special Ability Button ---
        float currentRadius = SPECIAL_BUTTON_RADIUS;

// Visual cue: Grow/pulse the button when ready
        if (specialAbilityCooldown <= 0) {
            shapeRenderer.setColor(TORCHLIGHT_AMBER.r, TORCHLIGHT_AMBER.g, TORCHLIGHT_AMBER.b, 0.9f);
            currentRadius += 10 * (1 - Math.abs(MathUtils.sin(gameTime * 2f))); // Pulsing glow
        } else {
            // Show cooldown progression
            float alpha = 0.5f + 0.5f * (1 - specialAbilityTimer / specialAbilityCooldown);
            shapeRenderer.setColor(GLOWING_RUNE.r, GLOWING_RUNE.g, GLOWING_RUNE.b, alpha);

            // Draw cooldown overlay arc (filling up the button)
            shapeRenderer.arc(specialButtonCenter.x, specialButtonCenter.y, currentRadius,
                90, 360 * (specialAbilityTimer / specialAbilityCooldown));

            // Draw the static ring behind the arc
            shapeRenderer.setColor(BG_DARK_PURPLE.r, BG_DARK_PURPLE.g, BG_DARK_PURPLE.b, 0.8f);
            shapeRenderer.circle(specialButtonCenter.x, specialButtonCenter.y, currentRadius);
        }
// Draw the central icon or text for the ability
        shapeRenderer.circle(specialButtonCenter.x, specialButtonCenter.y, currentRadius * 0.6f);
        drawButton(pauseButtonCenter, false, PARCHMENT);

        // XP Bar
        float xpPct = (float)playerExp / expToNextLevel;
        shapeRenderer.setColor(Color.BLACK);
        shapeRenderer.rect(0, screenHeight-10, screenWidth, 10);
        shapeRenderer.setColor(CORRUPTED_OLIVE);
        shapeRenderer.rect(0, screenHeight-10, screenWidth * xpPct, 10);

        // Health Bar
        float hpPct = playerHealth / playerMaxHealth;
        shapeRenderer.setColor(Color.BLACK);
        shapeRenderer.rect(0, screenHeight-25, screenWidth, 15);
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(0, screenHeight-25, screenWidth * hpPct, 15);

        shapeRenderer.end();

        // Text
        batch.begin();
        fontMedium.draw(batch, "HP: " + (int)playerHealth + "/" + (int)playerMaxHealth, 20, screenHeight - 30);
        fontMedium.draw(batch, "WAVE: " + waveNumber, 20, screenHeight - 70);
        fontMedium.draw(batch, "SCORE: " + playerScore, screenWidth - 250, screenHeight - 30);
        fontMedium.draw(batch, "LEVEL: " + playerLevel, screenWidth - 250, screenHeight - 70);

        if(specialAbilityCooldown > 0) {
            fontSmall.draw(batch, String.format("%.1f", specialAbilityCooldown), specialButtonCenter.x-15, specialButtonCenter.y+10);
        }

        // Draw day/night indicator
        fontSmall.draw(batch, isDayTime ? "DAY" : "NIGHT", screenWidth/2 - 30, screenHeight - 30);

        batch.end();
    }

    private void drawPauseScreen() {
        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        fontLarge.draw(batch, "PAUSED", screenWidth/2 - 100, screenHeight/2);
        fontMedium.draw(batch, "TAP TO RESUME", screenWidth/2 - 120, screenHeight/2 - 50);
        batch.end();
    }

    private void drawJoystick(Vector2 center, Vector2 pos, boolean active) {
        shapeRenderer.setColor(LEATHER_PANEL);
        shapeRenderer.circle(center.x, center.y, 80);
        shapeRenderer.setColor(ARCANE_BORDER);
        if(active) shapeRenderer.line(center.x, center.y, pos.x, pos.y);
        shapeRenderer.setColor(active ? ETHEREAL_BLUE : Color.GRAY);
        shapeRenderer.circle(pos.x, pos.y, 40);
    }

    private void drawButton(Vector2 center, boolean active, Color color) {
        shapeRenderer.setColor(LEATHER_PANEL);
        shapeRenderer.circle(center.x, center.y, 60);
        shapeRenderer.setColor(active ? color.cpy().mul(0.5f, 0.5f, 0.5f, 1f) : color);
        shapeRenderer.circle(center.x, center.y, 50);
    }

    private void drawMenu() {
        // Add dark overlay
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.setProjectionMatrix(hudCamera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.85f); // 85% opacity black
        shapeRenderer.rect(0, 0, screenWidth, screenHeight);
        shapeRenderer.end();

        drawGenericOverlay("CURSED CATACOMBS", "TAP OR CLICK TO BEGIN");
    }

    private void drawGameOver() {
        // Add dark overlay
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.setProjectionMatrix(hudCamera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.2f, 0, 0, 0.85f); // Red-tinted black
        shapeRenderer.rect(0, 0, screenWidth, screenHeight);
        shapeRenderer.end();

        drawGenericOverlay("YOU DIED", "TAP OR CLICK TO RETRY\nScore: " + playerScore + "\nWave: " + waveNumber);
    }

    private void drawGenericOverlay(String title, String sub) {
        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        glyphLayout.setText(fontLarge, title);
        fontLarge.draw(batch, title, screenWidth/2 - glyphLayout.width/2, screenHeight/2 + 100);
        glyphLayout.setText(fontMedium, sub);
        fontMedium.draw(batch, sub, screenWidth/2 - glyphLayout.width/2, screenHeight/2 - 50);
        batch.end();
    }

    private void drawLevelUp() {
        shapeRenderer.setProjectionMatrix(hudCamera.combined);
        batch.setProjectionMatrix(hudCamera.combined);

        // Darken BG
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0,0,0,0.8f);
        shapeRenderer.rect(0,0,screenWidth, screenHeight);

        // Draw Cards
        float cardW = 600;
        float cardH = 150;
        float startY = screenHeight/2 + 200;

        for(int i=0; i<availableEnhancements.size; i++) {
            Enhancement e = availableEnhancements.get(i);
            PlayerEnhancement pe = playerEnhancements[e.ordinal()];
            float cy = startY - (i * (cardH + 20));

            shapeRenderer.setColor(LEATHER_PANEL);
            shapeRenderer.rect(screenWidth/2 - cardW/2, cy - cardH, cardW, cardH);
            shapeRenderer.setColor(pe.color);
            shapeRenderer.rect(screenWidth/2 - cardW/2, cy - cardH, 20, cardH);
        }
        shapeRenderer.end();

        batch.begin();
        fontLarge.draw(batch, "LEVEL UP!", screenWidth/2 - 100, screenHeight - 50);

        for(int i=0; i<availableEnhancements.size; i++) {
            Enhancement e = availableEnhancements.get(i);
            PlayerEnhancement pe = playerEnhancements[e.ordinal()];
            float cy = startY - (i * (cardH + 20));

            fontMedium.setColor(pe.color);
            fontMedium.draw(batch, pe.name, screenWidth/2 - cardW/2 + 40, cy - 30);
            fontSmall.setColor(TEXT_PARCHMENT);
            fontSmall.draw(batch, pe.description, screenWidth/2 - cardW/2 + 40, cy - 80);

            // Draw level indicator
            fontSmall.draw(batch, "Level: " + pe.currentLevel + "/" + pe.maxLevel,
                screenWidth/2 + cardW/2 - 100, cy - 30);
        }
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        hudCamera.setToOrtho(false, width, height); // HUD matches screen pixels 1:1

        screenWidth = width;
        screenHeight = height;

        // Reposition UI elements dynamically based on the new size
        float margin = height * 0.15f; // Dynamic margin based on height

        leftJoystickCenter.set(margin + 50, margin + 50);
        // Make sure right controls don't overlap with edge
        rightShootCenter.set(width - (margin + 50), margin + 50);

        // Center the special button, but anchor it to bottom
        specialButtonCenter.set(width - (margin + 180), margin + 50);

        pauseButtonCenter.set(width - 50, height - 50);
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        fontLarge.dispose();
        fontMedium.dispose();
        fontSmall.dispose();
    }
}
