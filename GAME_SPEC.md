# GAME_SPEC.md
# PROJECT: ASHEN DEPTHS
## Complete 1:1 Game Design, Technical Architecture & Build Specification

**Version:** 1.0.0  
**Project type:** Native Android 2D Action-Adventure  
**Package name:** `com.ashendepths.game`  
**Language:** Kotlin  
**Rendering:** Android SurfaceView + Canvas  
**Audio:** Procedural PCM synthesis + AudioTrack  
**Target:** Android ARM64 and ARMv7  
**Target FPS:** 60 FPS  
**Orientation:** Landscape  
**Minimum Android:** API 26  
**Target Android:** API 35  
**Build system:** Gradle Kotlin DSL  
**External game engine:** Forbidden  
**WebView:** Forbidden  
**External graphical assets:** Forbidden  
**External audio files:** Forbidden  

---

# 0. ABSOLUTE IMPLEMENTATION RULES

Claude MUST implement the complete game described in this document. This document is authoritative. Do not reinterpret, simplify, replace or redesign mechanics.

## 0.1 Forbidden implementations

Strictly prohibited:

1. Generic AI-generated-looking graphics.
2. Generic neon cyberpunk aesthetics.
3. Empty rooms used to artificially increase playtime.
4. Placeholder enemies or decorative objects without functionality.
5. Buttons that merely increase numerical values.
6. Idle mechanics, clicker mechanics or spreadsheet gameplay.
7. Turn-based grid combat.
8. HTML, CSS, JavaScript or WebView rendering.
9. Unity, Unreal, Godot or other external game engines.
10. Downloading external assets during gameplay.
11. External MP3, WAV, OGG or other audio files.
12. Unimplemented features.
13. `TODO`, `FIXME`, empty methods or fake functionality.
14. Fake multiplayer or simulated online functionality.
15. Menus that substitute for actual gameplay.

Every implemented feature must work. Every enemy must have functioning AI. Every weapon must have functioning combat mechanics. Every collectible must have a real gameplay purpose. Every zone must be playable. Every boss must have a complete encounter.

## 0.2 Implementation priority

1. Gameplay correctness.
2. Responsiveness and game feel.
3. Performance.
4. Visual consistency.
5. Audio quality.
6. Code maintainability.

Do not sacrifice playable mechanics to add unnecessary visual effects.

---

# 1. GAME IDENTITY

## 1.1 Game title

**ASHEN DEPTHS**  
Subtitle: *The Last Ember*

## 1.2 Core concept

ASHEN DEPTHS is a compact top-down action-adventure set in a ruined underground civilization. The world was once powered by enormous artificial energy cores. After an unexplained catastrophe, the cores stopped functioning, the civilization collapsed, the remaining creatures became hostile, ancient machines malfunctioned and ash slowly covered the world.

The player controls a small explorer carrying the last functioning energy core. The objective is to descend through four interconnected underground regions, recover three lost core fragments and reactivate the central heart.

The player must explore interconnected environments, fight different enemy types, avoid attacks through precise movement, discover upgrades, collect resources, unlock new areas, defeat bosses and complete the final encounter.

This is a real-time action game. The player must continuously move, aim, attack, dodge and interact with the environment.

## 1.3 Main gameplay loop

1. Enter a zone.
2. Explore its connected rooms.
3. Encounter enemies and environmental obstacles.
4. Fight using direct movement and combat.
5. Collect ash shards and healing resources.
6. Find keys, switches and hidden paths.
7. Defeat elite enemies or room guardians.
8. Obtain a permanent upgrade or core fragment.
9. Unlock the next zone.
10. Continue toward the central heart.

Each room must contain a meaningful gameplay purpose. Do not generate rooms that only contain empty floor.

## 1.4 Game duration

Expected first playthrough:
- Initial tutorial: 2 minutes.
- First region: 8 minutes.
- Second region: 10 minutes.
- Third region: 12 minutes.
- Fourth region: 12 minutes.
- Final boss: 3–5 minutes.

Total target: approximately 45 minutes.

Replayability comes from different weapon combinations, permanent upgrades, optional rooms, hidden treasure, improved combat execution and faster completion times.

---

# 2. TECHNICAL STACK

## 2.1 Required technology

Use Kotlin, Android SDK, Android SurfaceView, Android Canvas, Android Paint, Android Path, Android MotionEvent, Android AudioTrack, Android SharedPreferences, Gradle Kotlin DSL and Java-compatible Android build tools.

No external game engine.

## 2.2 Why this stack

SurfaceView provides a dedicated drawing surface. Canvas provides sufficient 2D rendering capabilities. A custom fixed-timestep update loop provides deterministic gameplay physics. Kotlin provides native Android functionality without requiring a separate game engine. Gradle supports automated builds through GitHub Actions and local Android SDK installations.

The runtime must not require network access.

## 2.3 Rendering architecture

Use one dedicated game thread. The game thread handles fixed-timestep simulation, rendering, animation, particle updates, camera movement, enemy AI and collision detection.

Android UI callbacks handle touch input, application lifecycle, pause/resume and audio focus.

Do not update game state from multiple threads. Audio synthesis may use a separate audio thread.

## 2.4 Frame timing

- Target: `60 FPS`
- Fixed update: `1 / 60 seconds`
- Maximum accumulated frame time: `0.25 seconds`
- Maximum catch-up updates per frame: `5`

Use an accumulator. If rendering falls behind, simulation must remain stable. Use interpolation for rendering between simulation states. Never scale movement speed directly with rendering FPS.

## 2.5 Logical resolution

Use `960 × 540`.

- X increases rightward.
- Y increases downward.
- Center: `(480, 270)`.

Scale the logical resolution uniformly to fit the physical display. Fill unused space with the world background color. All gameplay positions and dimensions use logical coordinates. Transform touch coordinates into logical coordinates before processing.

---

# 3. WORLD STRUCTURE

## 3.1 World map

The game contains four main regions. Each region contains five playable rooms.

Total:
- 20 normal rooms.
- 4 boss arenas.
- 4 hidden treasure rooms.
- 1 final central chamber.

The world is interconnected through permanent passages.

## 3.2 Region 1: THE ASHEN ENTRY

Visual identity: an abandoned underground settlement.

Colors:
- Floor: `#292D2B`
- Dark floor: `#202522`
- Walls: `#555B53`
- Wall highlights: `#747A6C`
- Ash: `#85877C`
- Broken machinery: `#484E4A`

Environment: broken stone pillars, abandoned storage containers, dead energy lamps, small ash piles, cracked stone floors and rusted metal gates.

Gameplay introduces movement, attacking, dodging and healing.

Enemies: Ash Crawler and Hollow Guard.  
Boss: THE WARDEN.  
Reward: First Core Fragment.

## 3.3 Region 2: THE ROOTED HOLLOW

Visual identity: an underground forest that grew through ancient architecture.

Colors:
- Floor: `#26382D`
- Dark ground: `#1B2921`
- Roots: `#51483A`
- Leaves: `#647E50`
- Glowing plants: `#A2B875`

Environment: large tree roots, broken wooden bridges, underground plants, fallen trees, root-covered stone walls and poisonous plant patches.

Gameplay introduces environmental hazards and ranged enemies.

Enemies: Thorn Stalker, Spore Caster and Ash Crawler.  
Boss: THE ROOT MOTHER.  
Reward: Second Core Fragment.

## 3.4 Region 3: THE FORGOTTEN FOUNDRY

Visual identity: an ancient industrial production facility.

Colors:
- Floor: `#353331`
- Dark metal: `#242625`
- Metal: `#62615B`
- Hot metal: `#B66B3F`
- Heat: `#E5A45C`

Environment: furnace channels, mechanical pistons, metal platforms, broken conveyors, steam vents and industrial doors.

Gameplay introduces moving environmental hazards and stronger enemies.

Enemies: Iron Sentinel, Ember Drone and Spore Caster.  
Boss: THE FORGE TITAN.  
Reward: Third Core Fragment.

## 3.5 Region 4: THE HOLLOW CITADEL

Visual identity: the central remains of the ancient civilization.

Colors:
- Floor: `#292B38`
- Dark floor: `#1E202C`
- Walls: `#505268`
- Crystal: `#8D91C7`
- Energy: `#B6A8F0`

Environment: large stone arches, broken statues, crystal formations, ancient energy conduits, floating stone fragments and damaged ceremonial structures.

Gameplay combines all previously introduced enemy behaviors.

Boss: THE HOLLOW KING.  
Reward: Access to the central heart.

## 3.6 Final chamber

The central chamber is a circular arena, dimensions `800 × 800` logical units. Floor: `#292638`. A large suspended energy core occupies the center.

Final boss: THE LAST EMBER.

The player must use all acquired abilities. Victory activates the central heart and completes the main story.

---

# 4. PLAYER CHARACTER

## 4.1 Character identity

Name: THE WANDERER.

Appearance: a small explorer wearing a dark ash-colored cloak and carrying a glowing energy core. The character must be recognizable from a top-down perspective.

## 4.2 Geometry

- Base body: circle, radius 14 units.
- Cloak radius: 16 units.
- Core radius: 5 units.
- Core position relative to body: `(0, -8)`.

Cloak:
- Main: `#4A4D49`
- Shadow: `#292D2B`
- Highlight: `#777C70`

Core:
- Outer: `#D49A57`
- Inner: `#FFE1A6`

Shadow:
- Width: 30 units.
- Height: 12 units.
- Offset: `(0, 7)`.
- Alpha: 65.

## 4.3 Player statistics

| Property | Value |
|---|---:|
| Maximum health | 100 |
| Starting health | 100 |
| Maximum stamina | 100 |
| Walking speed | 175 units/s |
| Acceleration | 1100 units/s² |
| Deceleration | 1350 units/s² |
| Maximum speed | 175 units/s |
| Collision radius | 11 |
| Dodge speed | 410 units/s |
| Dodge duration | 180 ms |
| Dodge cooldown | 650 ms |
| Dodge stamina cost | 25 |
| Attack cooldown | 320 ms |
| Attack damage | 24 |
| Attack radius | 34 |
| Attack arc | 105 degrees |
| Damage invulnerability | 850 ms |

## 4.4 Movement physics

Movement is analog. Normalize the input vector if its magnitude exceeds 1. Apply acceleration in the direction of movement input at `1100 units/s²`. When input is released, apply deceleration at `1350 units/s²`. Do not instantly stop the player. Maximum movement speed is `175 units/s`. The player cannot move through walls. Collision must prevent corner clipping.

## 4.5 Dodge

- Duration: `180 ms`
- Initial velocity: `410 units/s`
- Velocity decay: `0.88 per 16.67 ms`
- Stamina cost: `25`
- Cooldown: `650 ms`
- Invulnerability: first `140 ms`

During dodge: character scale `0.9`, opacity `0.75`, emit 4 dust particles and apply camera shake of 1.5 units.

A dodge without directional input uses the last movement direction. If no direction exists, use the player's facing direction.

## 4.6 Basic attack

The player performs a fast melee strike using an energy blade.

- Animation duration: `220 ms`
- Damage window: `70–140 ms`
- Damage: `24`
- Attack range: `34 units`
- Attack arc: `105 degrees`
- Cooldown: `320 ms`

Hit detection is based on enemy position relative to attack direction. An enemy can receive damage only once per attack. The weapon must not hit through walls.

## 4.7 Player damage

When damaged, health decreases, the character flashes white, camera shakes, hitstop occurs, knockback is applied and damage sound plays.

- Knockback: `160 units/s`
- Duration: `100 ms`
- Additional damage is blocked during the invulnerability period.

---

# 5. TOUCH CONTROLS

## 5.1 General layout

Landscape orientation, logical screen `960 × 540`.

| Control | Position |
|---|---|
| Movement stick center | (115, 415) |
| Movement stick radius | 76 |
| Dodge button center | (825, 425) |
| Dodge button radius | 48 |
| Attack button center | (835, 310) |
| Attack button radius | 55 |
| Special button center | (720, 425) |
| Special button radius | 42 |

## 5.2 Movement stick

Dynamic joystick. When the player touches the left 45% of the screen, establish the stick center at the touch position.

- Maximum displacement: 76 units.
- Deadzone: 8 units.
- Normalize output vector.

Visual:
- Outer circle radius 76, white, alpha 28.
- Inner circle radius 29, `#E7D7B5`, alpha 180.

The joystick follows the finger without moving its center.

## 5.3 Attack button

Circular button, radius 55, background `#8C6C4A`, alpha 210. Draw a blade silhouette using Canvas paths.

When pressed, scale to 0.9, trigger attack immediately if cooldown permits and return to original scale over 100 ms.

## 5.4 Dodge button

Circular button, radius 48, background `#596D67`. On press, attempt dodge if stamina and cooldown permit.

## 5.5 Special ability

Activates the currently equipped special ability. Display a cooldown ring.

Unavailable: alpha 90, no activation.  
Available: alpha 230, outer ring `#D49A57`.

---

# 6. ENEMY SYSTEM

Every enemy must have health, movement speed, collision radius, aggro radius, attack range, attack cooldown, telegraphing animation, damage, knockback response, death animation and loot behavior.

Enemies must use actual AI state machines.

## 6.1 Ash Crawler

Role: fast melee enemy. Appearance: low quadrupedal ash creature.

Geometry:
- Body ellipse: 27 × 19.
- Head circle: radius 8.
- Four small legs.
- Orange eyes.

Colors: body `#66645A`, shadow `#34332F`, eyes `#E49B54`.

| Property | Value |
|---|---:|
| Health | 42 |
| Damage | 12 |
| Speed | 105 |
| Collision radius | 12 |
| Aggro radius | 230 |
| Attack range | 27 |
| Attack cooldown | 1400 ms |

AI states: Idle, Detect, Chase, Prepare attack, Lunge, Recover, Dead.

Telegraph duration: `450 ms`. During telegraph the body becomes redder, head moves backward and target direction is locked.

Lunge speed: `260 units/s`, duration `180 ms`. Lunge cannot pass through walls.

## 6.2 Hollow Guard

Role: slow defensive melee enemy. Appearance: humanoid ancient soldier with damaged shield.

Geometry: body 24 × 30, shield 15 × 22, helmet 18 × 14.

Colors: armor `#666D70`, shield `#41494D`, eye slit `#C68A55`.

| Property | Value |
|---|---:|
| Health | 100 |
| Damage | 18 |
| Speed | 65 |
| Collision radius | 15 |
| Aggro radius | 270 |
| Attack range | 34 |
| Attack cooldown | 1900 ms |

Behavior: walk toward player, face player, raise shield while preparing attack, strike after telegraph.

Telegraph: `650 ms`. Shield blocks attacks from the front and reduces damage by 65%. Attacks from behind deal full damage.

## 6.3 Thorn Stalker

Role: ambush enemy. Appearance: thin creature with four elongated limbs and thorn-covered back.

Geometry: body 23 × 18, limbs 12 units each, thorns radius 4.

Colors: body `#4C5B42`, thorns `#87945D`, eyes `#D7B86C`.

| Property | Value |
|---|---:|
| Health | 65 |
| Damage | 20 |
| Speed | 145 |
| Collision radius | 13 |
| Aggro radius | 250 |
| Attack range | 30 |
| Attack cooldown | 1700 ms |

Behavior: remain still outside aggro, move toward player, circle player, telegraph forward leap and leap toward player's last known position.

Telegraph: `550 ms`. Leap speed: `300 units/s`. Duration: `220 ms`.

## 6.4 Spore Caster

Role: ranged area-control enemy. Appearance: floating fungal creature with large mushroom-like head.

Geometry: body circle radius 14, head ellipse 30 × 19, three small floating spores.

Colors: body `#65764F`, head `#A2A96D`, spores `#D0CF91`.

| Property | Value |
|---|---:|
| Health | 55 |
| Damage | 14 |
| Speed | 48 |
| Collision radius | 12 |
| Aggro radius | 310 |
| Attack range | 220 |
| Attack cooldown | 2200 ms |

Behavior: maintain distance, retreat if player approaches, aim, charge and fire a slow spore projectile.

Telegraph: `800 ms`. Projectile speed `115 units/s`, radius 7, lifetime 3 seconds.

On impact create poisonous field: radius 42, duration 2500 ms, damage 5 per second.

## 6.5 Iron Sentinel

Role: heavy industrial enemy. Appearance: large mechanical guardian with two arms and central furnace.

Geometry: body 32 × 38, arms 13 × 20, core radius 8.

Colors: body `#555A5B`, metal highlights `#85877E`, furnace `#D97842`.

| Property | Value |
|---|---:|
| Health | 180 |
| Damage | 24 |
| Speed | 52 |
| Collision radius | 19 |
| Aggro radius | 300 |
| Attack range | 48 |
| Attack cooldown | 2600 ms |

Behavior: slowly approach, raise both arms, slam ground and generate circular shockwave.

Telegraph: `900 ms`. Shockwave radius 95, speed 260 units/s, damage 24. It can be dodged.

## 6.6 Ember Drone

Role: flying ranged enemy.

Geometry: central body circle radius 11, four rotating mechanical fins, central orange energy point.

Colors: body `#77746A`, fins `#4C4D49`, core `#F2A35C`.

| Property | Value |
|---|---:|
| Health | 45 |
| Damage | 13 |
| Speed | 85 |
| Collision radius | 11 |
| Aggro radius | 320 |
| Attack range | 240 |
| Attack cooldown | 1600 ms |

Behavior: hover around player, maintain medium distance, aim and fire two projectiles with a 120 ms interval.

Telegraph: `500 ms`. Projectile speed `175 units/s`.

## 6.7 Enemy spawning

Enemies spawn only at designated spawn locations.

Never spawn inside walls, hazards, player collision radius or existing enemies.

Minimum spawn distance from player: `180 units`.  
Maximum spawn distance: `330 units`.

Room encounters begin only when the player enters the room. Enemies do not respawn after defeat unless the room is explicitly marked as a repeatable challenge.

---

# 7. BOSSES

Each boss has a dedicated arena and multiple phases. Boss health must be visible at the top center of the screen.

## 7.1 The Warden

Region: Ashen Entry. Health: `900`. Appearance: large armored guardian, body 76 × 92, armor `#555D5A`, core `#E0A45D`.

Attacks:
1. Heavy ground slam.
2. Forward charge.
3. Three-part melee combo.

Phase 1 (100%–60%): slam and melee combo.  
Phase 2 (below 60%): movement speed increases by 20%, adds forward charge.  
Phase 3 (below 25%): attack cooldown decreases by 20%.

Reward: First Core Fragment.

## 7.2 The Root Mother

Region: Rooted Hollow. Health: `1300`. Appearance: large ancient plant creature with central flower and four roots.

Attacks: root eruption, poison spores and thorn sweep.

Root eruption telegraph: `700 ms`; four roots emerge at positions around the player. Poison spores: three projectiles.

Phase 2 below 50% health adds two additional root eruptions per cycle.

Reward: Second Core Fragment.

## 7.3 The Forge Titan

Region: Forgotten Foundry. Health: `1700`. Appearance: massive mechanical guardian.

Attacks: double arm slam, furnace projectile, moving shockwave and rotating flame sweep.

Phase 2 below 60% health activates two additional heat channels in the arena. The player must avoid them while attacking.

Reward: Third Core Fragment.

## 7.4 The Hollow King

Region: Hollow Citadel. Health: `2200`. Appearance: tall armored ruler with floating crystal crown.

Attacks: crystal projectile spread, teleport strike, energy wave and summon two Hollow Guards.

Phase 2 below 50%: attack patterns become faster.  
Phase 3 below 20%: alternates between teleport attacks and energy waves.

Reward: Access to the central heart.

## 7.5 The Last Ember

Final boss. Health: `3000`. Arena: circular central chamber.

Attacks:
1. Expanding radial energy wave.
2. Three aimed projectiles.
3. Ground-targeted energy explosion.
4. Rotating beam.
5. Summoned ash creatures.

Phase 1 (100%–65%): basic projectile and wave attacks.  
Phase 2 (65%–30%): adds rotating beam and targeted explosions.  
Phase 3 (below 30%): attack frequency increases by 25%.

Defeating the boss completes the game.

---

# 8. WEAPONS AND UPGRADES

## 8.1 Starting weapon: ASHEN BLADE

Damage 24, attack cooldown 320 ms, range 34, arc 105 degrees.

## 8.2 ROOT SPEAR

Unlocked in Region 2.

Damage 34, attack cooldown 520 ms, range 65, arc 65 degrees.

Special characteristic: can hit multiple enemies in a straight line.

## 8.3 FORGE HAMMER

Unlocked in Region 3.

Damage 52, attack cooldown 780 ms, range 42, arc 120 degrees.

Special characteristic: deals additional knockback.

## 8.4 Permanent upgrades

Six upgrades, each obtainable once:

| Upgrade | Effect |
|---|---|
| Reinforced Cloak | +20 maximum health |
| Swift Steps | +10% movement speed |
| Sharpened Edge | +15% damage |
| Deep Reserve | +20 maximum stamina |
| Ember Heart | +10% healing effectiveness |
| Quick Recovery | -15% dodge cooldown |

Acquisition must be saved permanently.

## 8.5 Special abilities

Starting ability: **EMBER BURST**. Circular energy explosion, radius 90, damage 40, cooldown 8000 ms. Core brightens, circular ring expands, eight particles emit and enemies are knocked backward.

After defeating The Root Mother, unlock **ROOT BIND**: slows enemies within radius 110 for 2500 ms, cooldown 10000 ms.

After defeating The Forge Titan, unlock **FORGE IMPACT**: heavy ground strike, radius 105, damage 65, cooldown 12000 ms.

Only one special ability can be equipped at a time.

---

# 9. PICKUPS AND RESOURCES

## 9.1 Ash shards

Appearance: small orange glowing crystals, radius 6, color `#D89A5A`. Purpose: upgrade currency.

Drop probability:
- Ash Crawler: 70%.
- Hollow Guard: 90%.
- Thorn Stalker: 80%.
- Spore Caster: 75%.
- Iron Sentinel: 100%.
- Ember Drone: 85%.

Drop quantity: 1–3.

## 9.2 Healing ember

Appearance: small glowing golden orb, radius 7, color `#F0C77B`. Effect: restores 25 health, without exceeding maximum health.

Drop chance: 15% from normal enemies. Bosses always drop one healing ember.

## 9.3 Core fragments

Large glowing objects, radius 15, color `#E4B66F`. Each fragment unlocks the next region. The three fragments are permanent progression items.

---

# 10. COLLISION SYSTEM

## 10.1 Collision shapes

Use circles for player, enemies, pickups and projectiles. Use axis-aligned rectangles for walls, pillars, crates and large obstacles. Use circles or polygons for hazards, boss attack areas and environmental effects.

## 10.2 Collision priority

1. World boundaries.
2. Static obstacles.
3. Player movement.
4. Enemy movement.
5. Enemy-player collision.
6. Projectiles.
7. Attack hit detection.
8. Pickups.

## 10.3 Fair hitboxes

Player visible radius: 14. Player collision radius: 11.

Standard enemy visible radius: 14–18. Standard enemy collision radius: 11–15.

Visible characters should have slightly larger visual geometry than their collision radius. Projectile hitboxes must closely match visible size.

## 10.4 Wall behavior

Player and enemies cannot pass through walls unless a specific movement behavior explicitly permits it. Projectiles collide with walls and disappear. Attacks cannot hit enemies through solid walls.

---

# 11. ROOM DESIGN

## 11.1 Standard room dimensions

Logical dimensions: `800 × 800`.

Each room contains floor, walls, four possible door positions, environmental objects, at least one gameplay objective and spawn positions.

## 11.2 Room connectivity

Use a predefined room graph. Do not randomly generate critical progression paths. Every mandatory room must be reachable. Locked doors require the corresponding progression item.

## 11.3 Room layout types

**Combat Room:** 3–5 enemies, 2–4 obstacles, one reward location.

**Hazard Room:** 2–3 moving hazards, 1–2 enemies and a safe route.

**Treasure Room:** one locked treasure chest, two environmental obstacles and one permanent upgrade or resource reward.

**Guardian Room:** one elite enemy, two standard enemies and an exit that unlocks after victory.

**Boss Room:** one boss and one arena. No standard enemies unless explicitly specified by the boss.

## 11.4 Room generation

Use deterministic predefined room layouts. Seeded procedural variation may change small decorative object positions, ash particle positions, minor pickup locations and background floor details.

Never randomly alter boss arenas, mandatory paths, door positions, critical object positions or required puzzle solutions.

---

# 12. ENVIRONMENT INTERACTION

## 12.1 Destructible crates

Health: `30`. Destroyed with player attacks. Drop one ash shard with 50% probability.

## 12.2 Ancient switches

Physical floor mechanisms. Player must stand within 25 units and press the interaction input. Switches open specific doors.

## 12.3 Energy gates

Remain closed until associated switch or core fragment is obtained. Opening animation: `500 ms`.

## 12.4 Furnace vents

Found in Forgotten Foundry.

- Warning duration: `700 ms`
- Active duration: `1200 ms`
- Cooldown: `1800 ms`
- Damage: `18`

## 12.5 Poison plants

Found in Rooted Hollow.

- Damage: `5 per second`
- Slow effect: `20%`

---

# 13. VISUAL ART DIRECTION

## 13.1 Overall appearance

The game must look like a carefully illustrated 2D action-adventure.

Visual direction: dark natural environments, warm orange light sources, muted earthy colors, strong silhouettes, hand-drawn-inspired geometry, layered shadows and subtle environmental animation.

Do not use generic neon gradients, random geometric clutter, excessive glowing outlines, flat monochrome rooms or excessive screen effects.

## 13.2 Global color palette

| Element | HEX |
|---|---|
| Background | `#171B19` |
| Default floor | `#292D2B` |
| Dark floor | `#202522` |
| Walls | `#555B53` |
| Wall highlights | `#747A6C` |
| Player | `#777C70` |
| Player cloak | `#4A4D49` |
| Player core | `#D49A57` |
| Healing | `#F0C77B` |
| Enemy | `#777064` |
| Enemy warning | `#D45D4D` |
| Player projectile | `#E6B36F` |
| Enemy projectile | `#B4A96C` |
| Poison | `#8FA76B` |
| UI background | `#222723` |
| UI border | `#77766B` |
| UI text | `#E9E0CF` |
| UI secondary | `#A7A394` |
| Health | `#C65F54` |
| Stamina | `#8FAE8A` |
| Progress | `#D49A57` |

## 13.3 Drawing order

1. Background.
2. Floor.
3. Floor decoration.
4. Environmental shadows.
5. Walls and obstacles.
6. Environmental objects.
7. Ground hazards.
8. Pickups.
9. Enemy shadows.
10. Player shadow.
11. Enemies.
12. Player.
13. Projectiles.
14. Attack effects.
15. Particle effects.
16. Damage flashes.
17. HUD.
18. Touch controls.
19. Pause overlay.

## 13.4 Lighting

Implement procedural lighting using translucent Canvas circles.

Player core light: radius 75, alpha 20.  
Boss core light: radius 120, alpha 28.  
Furnace lights: radius 95, alpha 25.

Lighting must be performance-conscious. Do not create expensive blur operations every frame. Cache static lighting where practical.

## 13.5 Floor texture

Each room receives a deterministic floor pattern: 40–70 small irregular floor marks, 8–15 darker cracks and 3–6 small debris pieces.

Floor marks remain stationary. Do not regenerate decorative geometry every frame.

## 13.6 Character animations

Player idle: duration 1200 ms, body vertical movement 2 units, core brightness variation 8%.

Walking: two alternating foot positions, duration 300 ms, body bounce 2 units, cloak movement 3 degrees.

Attacking: body rotates toward attack direction, blade arc appears, duration 220 ms.

Dodging: body scale 0.9, cloak stretches backward, dust particles emit.

Damage: white flash, duration 120 ms.

Death: body scale decreases to 0 over 450 ms, eight particles emitted.

## 13.7 Enemy animations

Every enemy requires idle, movement, attack telegraph, attack, hit and death animations. Enemy movement must visually correspond to actual movement. Never use static enemy sprites or circles without animated details.

---

# 14. CAMERA SYSTEM

## 14.1 Camera behavior

Camera follows player with smoothing `0.12`. Player is positioned slightly below screen center during exploration.

Camera target: `(480, 285)`.

Camera remains within room boundaries.

## 14.2 Camera shake

| Event | Strength | Duration |
|---|---:|---:|
| Light impact | 2 units | 80 ms |
| Player damage | 5 units | 150 ms |
| Heavy enemy attack | 7 units | 180 ms |
| Boss attack | 9 units | 220 ms |

Use decaying random directional offsets. Shake must not affect gameplay collision coordinates.

---

# 15. GAME FEEL AND JUICE

## 15.1 Hitstop

- Normal enemy hit: `25 ms`
- Heavy enemy hit: `45 ms`
- Boss hit: `55 ms`
- Player damage: `50 ms`

During hitstop, freeze gameplay simulation. Do not freeze audio or UI animations. Resume simulation afterward.

## 15.2 Particles

Normal attack hit: 6 particles, lifetime 180 ms, speed 45–110 units/s, colors `#D49A57` and `#E8C18B`.

Enemy death: 12 particles, lifetime 350 ms, speed 35–150 units/s.

Pickup: 8 particles, lifetime 300 ms, speed 30–80 units/s.

Boss death: 45 particles, lifetime 850 ms, speed 40–220 units/s.

## 15.3 Screen flashes

Player damage: `#FFFFFF`, alpha 35, duration 70 ms.

Boss defeat: `#D49A57`, alpha 55, duration 250 ms.

Core activation: `#F0C77B`, alpha 90, duration 500 ms.

## 15.4 Damage numbers

Display damage numbers above enemies. Bold sans-serif, size 14 logical units, duration 600 ms, rise 24 units and fade linearly.

Critical or special damage: size 18 logical units, color `#F0C77B`.

---

# 16. PROCEDURAL AUDIO SYSTEM

## 16.1 Audio architecture

Use Android AudioTrack.

- PCM 16-bit.
- Mono.
- 44100 Hz.
- Streaming mode.

All sound effects must be synthesized programmatically. No external audio files.

Use a dedicated audio thread. The game thread sends lightweight sound events through a thread-safe queue. Never perform waveform generation on the rendering thread.

## 16.2 Waveforms

Implement sine, square, triangle, sawtooth, white noise and filtered noise.

## 16.3 Envelope

Use ADSR-like envelopes with attack, decay, sustain and release. Amplitude range `0.0–1.0`. Apply a limiter to prevent clipping.

## 16.4 Sound definitions

**Player footsteps:** filtered noise + low sine, 85 Hz, duration 65 ms, attack 3 ms, decay 25 ms, release 37 ms, volume 0.13, playback interval 320 ms.

**Dodge:** noise sweep, 900 Hz → 180 Hz, duration 160 ms, attack 5 ms, decay 65 ms, release 90 ms, volume 0.22.

**Player attack:** sawtooth + noise, 420 Hz → 130 Hz, duration 180 ms, attack 5 ms, decay 60 ms, release 115 ms, volume 0.24.

**Enemy hit:** square + sine, 190 Hz, duration 110 ms, attack 2 ms, decay 35 ms, release 73 ms, volume 0.25.

**Player damage:** low sine + noise, 120 Hz, duration 250 ms, attack 4 ms, decay 80 ms, release 166 ms, volume 0.35.

**Pickup:** sine notes 660 Hz, 880 Hz and 1100 Hz, duration 320 ms, attack 8 ms, decay 80 ms, release 232 ms, volume 0.18.

**Boss attack warning:** triangle, 110 Hz → 220 Hz, duration 500 ms, attack 100 ms, decay 150 ms, release 250 ms, volume 0.25.

**Victory:** sine notes 523.25 Hz, 659.25 Hz and 783.99 Hz, duration 1200 ms, volume 0.24.

**Defeat:** descending sine notes 392 Hz, 293.66 Hz and 196 Hz, duration 1400 ms, volume 0.22.

## 16.5 Audio management

Limit simultaneous sound voices to `12`.

Priority:
1. Player damage.
2. Boss attacks.
3. Player attacks.
4. Enemy damage.
5. Pickups.
6. Footsteps.

Stop all audio cleanly when application is destroyed. Handle Android audio focus.

---

# 17. USER INTERFACE

## 17.1 Design principles

The UI must remain minimal. Gameplay occupies almost the entire screen. Do not cover important combat areas with unnecessary interface elements.

Font: Android sans-serif.

Primary text: `#E9E0CF`  
Secondary text: `#A7A394`  
Panel: `#222723`  
Border: `#77766B`

## 17.2 Title screen

The title screen displays a live game world behind the interface: a continuously animated section of Ashen Entry, moving environmental particles, a slowly animated player, two distant Ash Crawlers and subtle light from the central core.

```text
+------------------------------------------------+
|                                                |
|                                                |
|             ASHEN DEPTHS                       |
|              THE LAST EMBER                    |
|                                                |
|                   [ PLAY ]                     |
|                                                |
|                [ CONTINUE ]                    |
|                                                |
|                 [ SETTINGS ]                   |
|                                                |
|                                                |
|                 VERSION 1.0                    |
+------------------------------------------------+
```

Title position: X 50%, Y 23%.  
Play button: X 50%, Y 48%, width 240 units, height 58 units.

Continue appears only if a save exists.

## 17.3 In-game HUD

```text
+------------------------------------------------+
| HP [██████████]      ASHEN ENTRY      01 / 05  |
|                                                |
|                                                |
|                                                |
|                                                |
|                                                |
|                                                |
|                                                |
|                                                |
|                                                |
|                                                |
|                                                |
|                                                |
|                                                |
|                                                |
| [MOVEMENT]              [SPECIAL] [DODGE] [ATK] |
+------------------------------------------------+
```

Health: top-left, width 180 units, height 14 units.  
Stamina: below health, width 180 units, height 8 units.  
Room progress: top-right.  
Boss health: top center during boss fights.  
Special ability: bottom-right.

No permanent minimap.

## 17.4 Pause screen

Overlay `#171B19`, alpha 190.

Buttons: Resume, Restart Room, Settings, Main Menu.

Simulation must pause.

## 17.5 Victory screen

Display boss defeated, core activated, region completed, time taken, enemies defeated and ash shards collected.

Buttons: Continue, Main Menu.

## 17.6 Game-over screen

Display: **THE EMBER HAS FADED**.

Show current region, total enemies defeated and total time. Provide Retry.

Retry restarts the current region's initial checkpoint. Permanent upgrades remain saved.

---

# 18. GAME PROGRESSION AND SAVE SYSTEM

## 18.1 Progression

Fixed order: Ashen Entry → Rooted Hollow → Forgotten Foundry → Hollow Citadel → Central Heart.

## 18.2 Checkpoints

Each region contains one checkpoint.

Activating a checkpoint saves current region, current room, player health, unlocked abilities, permanent upgrades, collected core fragments, ash shard balance and defeated bosses.

## 18.3 Save format

Use SharedPreferences. Save version: `1`. Store structured JSON.

```json
{
  "saveVersion": 1,
  "currentRegion": 1,
  "currentRoom": 0,
  "health": 100,
  "ashShards": 0,
  "coreFragments": [],
  "unlockedWeapons": ["ASHEN_BLADE"],
  "unlockedAbilities": ["EMBER_BURST"],
  "upgrades": [],
  "defeatedBosses": [],
  "totalKills": 0,
  "totalPlayTime": 0
}
```

Validate saved data. If corrupted, preserve safe defaults, avoid crashing and display a recovery message.

Save after checkpoint activation, boss defeat, permanent upgrade acquisition, region transition and game completion. Do not write to storage every frame.

---

# 19. CAMERA AND WORLD COORDINATES

World coordinates remain independent of screen coordinates. Each room uses local coordinates. The world manager stores room connections.

`screenPosition = (worldPosition - cameraPosition) * scale`

Touch input uses the inverse transformation where world interaction is necessary. Camera must never modify player world coordinates.

---

# 20. GAME STATES

Implement these states:

1. BOOT.
2. TITLE.
3. PLAYING.
4. PAUSED.
5. ROOM_TRANSITION.
6. BOSS_INTRO.
7. BOSS_FIGHT.
8. VICTORY.
9. GAME_OVER.
10. ENDING.

Each state must have explicit update and render behavior. Invalid transitions must be rejected.

Example: `PAUSED → PLAYING` is allowed. `TITLE → BOSS_FIGHT` is not allowed.

---

# 21. PERFORMANCE REQUIREMENTS

Target devices: Android phones with 4 GB RAM or more, ARM64 and ARMv7 where supported by installed build tools.

Requirements:
- Stable 60 FPS on mid-range devices.
- No unnecessary object allocations inside render loop.
- Reuse Paint instances.
- Reuse particle objects through object pools.
- Limit particles to 350.
- Limit simultaneous enemies to 18.
- Limit projectiles to 80.
- Limit active audio voices to 12.
- Avoid per-frame bitmap generation.
- Avoid unnecessary filesystem operations.
- Avoid network requests.

When performance drops, reduce decorative particles, lighting calculations and background animation, in that order. Never reduce simulation accuracy or enemy collision correctness.

---

# 22. ACCESSIBILITY AND SETTINGS

Settings:
- Master volume.
- Sound effects volume.
- Music volume.
- Screen shake toggle.
- Vibration toggle.
- Control opacity.
- Left-handed control layout.

Defaults:

| Setting | Default |
|---|---|
| Master volume | 100% |
| Sound effects | 85% |
| Music | 65% |
| Screen shake | Enabled |
| Vibration | Enabled |
| Control opacity | 65% |
| Left-handed | Disabled |

Music must be procedurally generated on a separate low-priority audio channel.

Looping atmospheric soundscape:
- Low sine drone: 55 Hz.
- Secondary drone: 82.4 Hz.
- Sparse triangle tones: 220 Hz and 329.6 Hz.
- Filtered noise for environmental atmosphere.

No external music files.

---

# 23. ANDROID APPLICATION CONFIGURATION

## 23.1 Application metadata

- Application name: `Ashen Depths`
- Package: `com.ashendepths.game`
- Minimum SDK: `26`
- Target SDK: `35`
- Compile SDK: `35`
- Version code: `1`
- Version name: `1.0.0`
- Orientation: `landscape`

Disable unnecessary permissions.

Required permission: `VIBRATE`.

Do not request location, contacts, camera, microphone, internet or storage access. The application works entirely offline.

## 23.2 Android behavior

Keep screen awake during gameplay. Hide unnecessary system UI. Support Android back navigation. Pause gameplay when application loses foreground focus. Resume only after explicit user action. Handle screen destruction safely. Release SurfaceView and AudioTrack resources. Preserve saved progress.

---

# 24. COMPLETE PROJECT STRUCTURE

Generate this structure:

```text
AshenDepths/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── .gitignore
├── README.md
├── GAME_SPEC.md
├── app/
│   ├── build.gradle.kts
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/ashendepths/game/
│           │   ├── MainActivity.kt
│           │   ├── engine/
│           │   │   ├── GameView.kt
│           │   │   ├── GameLoop.kt
│           │   │   ├── GameEngine.kt
│           │   │   ├── GameState.kt
│           │   │   ├── GameClock.kt
│           │   │   └── Camera.kt
│           │   ├── core/
│           │   │   ├── Vector2.kt
│           │   │   ├── Rect.kt
│           │   │   ├── Circle.kt
│           │   │   ├── Collision.kt
│           │   │   ├── RandomUtils.kt
│           │   │   └── ObjectPool.kt
│           │   ├── entities/
│           │   │   ├── Entity.kt
│           │   │   ├── Player.kt
│           │   │   ├── Enemy.kt
│           │   │   ├── Projectile.kt
│           │   │   ├── Pickup.kt
│           │   │   └── Destructible.kt
│           │   ├── enemies/
│           │   │   ├── AshCrawler.kt
│           │   │   ├── HollowGuard.kt
│           │   │   ├── ThornStalker.kt
│           │   │   ├── SporeCaster.kt
│           │   │   ├── IronSentinel.kt
│           │   │   └── EmberDrone.kt
│           │   ├── bosses/
│           │   │   ├── Boss.kt
│           │   │   ├── Warden.kt
│           │   │   ├── RootMother.kt
│           │   │   ├── ForgeTitan.kt
│           │   │   ├── HollowKing.kt
│           │   │   └── LastEmber.kt
│           │   ├── world/
│           │   │   ├── World.kt
│           │   │   ├── Region.kt
│           │   │   ├── Room.kt
│           │   │   ├── RoomFactory.kt
│           │   │   ├── RoomGraph.kt
│           │   │   ├── Environment.kt
│           │   │   ├── Hazard.kt
│           │   │   └── Door.kt
│           │   ├── combat/
│           │   │   ├── CombatSystem.kt
│           │   │   ├── Weapon.kt
│           │   │   ├── Attack.kt
│           │   │   ├── DamageSystem.kt
│           │   │   └── AbilitySystem.kt
│           │   ├── input/
│           │   │   ├── InputManager.kt
│           │   │   ├── TouchController.kt
│           │   │   └── VirtualJoystick.kt
│           │   ├── rendering/
│           │   │   ├── Renderer.kt
│           │   │   ├── Palette.kt
│           │   │   ├── WorldRenderer.kt
│           │   │   ├── EntityRenderer.kt
│           │   │   ├── PlayerRenderer.kt
│           │   │   ├── EnemyRenderer.kt
│           │   │   ├── EffectRenderer.kt
│           │   │   ├── UIRenderer.kt
│           │   │   └── LightingRenderer.kt
│           │   ├── effects/
│           │   │   ├── Particle.kt
│           │   │   ├── ParticleSystem.kt
│           │   │   ├── ScreenShake.kt
│           │   │   ├── HitStop.kt
│           │   │   └── FlashEffect.kt
│           │   ├── audio/
│           │   │   ├── AudioEngine.kt
│           │   │   ├── AudioSynthesizer.kt
│           │   │   ├── AudioEvent.kt
│           │   │   ├── SoundEffect.kt
│           │   │   └── MusicGenerator.kt
│           │   ├── progression/
│           │   │   ├── ProgressionManager.kt
│           │   │   ├── UpgradeManager.kt
│           │   │   └── CheckpointManager.kt
│           │   ├── save/
│           │   │   ├── SaveManager.kt
│           │   │   └── SaveData.kt
│           │   └── ui/
│           │       ├── TitleScreen.kt
│           │       ├── PauseScreen.kt
│           │       ├── SettingsScreen.kt
│           │       ├── VictoryScreen.kt
│           │       └── GameOverScreen.kt
│           └── res/values/
│               ├── strings.xml
│               └── styles.xml
├── scripts/
│   ├── build.sh
│   ├── package.sh
│   └── clean.sh
├── .github/workflows/
│   └── build.yml
└── output/
```

All listed source files must be implemented. Files must not contain empty placeholder classes.

---

# 25. GRADLE CONFIGURATION

## 25.1 settings.gradle.kts

Use Google repository, Maven Central and Gradle Plugin Portal where required. Project name: `AshenDepths`. Include `:app`.

## 25.2 Root build.gradle.kts

Use stable Kotlin Android Gradle Plugin and Android Gradle Plugin versions compatible with the selected Gradle version. Pin all versions. Do not use dynamic versions such as `1.+`.

## 25.3 App configuration

- Application ID: `com.ashendepths.game`
- Compile SDK: `35`
- Minimum SDK: `26`
- Target SDK: `35`
- Kotlin JVM target: `17`
- Java compatibility: `17`

Build types: Debug and Release.

Release minification disabled for initial build. APK output named `AshenDepths-release.apk`.

Do not introduce unnecessary dependencies. Use Android SDK and Kotlin standard libraries only.

## 25.4 Gradle wrapper

Include a valid Gradle wrapper and pin its distribution version. Commit `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar` and `gradle/wrapper/gradle-wrapper.properties`. Make `gradlew` executable.

---

# 26. GITHUB ACTIONS BUILD PIPELINE

Create `.github/workflows/build.yml`.

Requirements:
- Trigger on push.
- Trigger on pull request.
- Trigger on manually initiated workflow.
- Use Ubuntu latest.
- Set up JDK 17.
- Install Android SDK.
- Install required Android build tools.
- Accept Android SDK licenses.
- Build debug APK.
- Build release APK.
- Run unit tests if present.
- Run Gradle validation.
- Package complete source code.
- Package APK and source into ZIP.
- Upload both APK and ZIP as GitHub Actions artifacts.

Use pinned major versions for third-party actions.

## 26.1 Required build commands

```bash
chmod +x gradlew
./gradlew --no-daemon clean
./gradlew --no-daemon assembleDebug
./gradlew --no-daemon assembleRelease
```

## 26.2 Output files

```text
app/build/outputs/apk/debug/app-debug.apk
app/build/outputs/apk/release/AshenDepths-release.apk
AshenDepths-Android.zip
```

The ZIP must contain:

```text
AshenDepths-Android/
├── source/
├── APK/
│   ├── AshenDepths-debug.apk
│   └── AshenDepths-release.apk
├── README.md
└── GAME_SPEC.md
```

Exclude `.git/`, `.gradle/`, temporary build caches and unnecessary intermediate build outputs.

## 26.3 Artifact uploads

Upload artifact `AshenDepths-APK` containing debug and release APKs.

Upload artifact `AshenDepths-Full-Package` containing source ZIP, APKs and documentation.

## 26.4 Release workflow

When a Git tag beginning with `v` is pushed:
- Build release APK.
- Generate ZIP.
- Create GitHub Release.
- Attach APK.
- Attach ZIP.

Never upload signing keys or passwords. The release APK may be unsigned for testing if no signing configuration is provided. Document how to configure release signing later.

---

# 27. TERMUX BUILD PIPELINE

The project must be buildable from Android using Termux. Instructions must be tested against a realistic ARM64 Termux environment. Do not assume standard Ubuntu Android SDK paths exist.

## 27.1 Install packages

```bash
pkg update && pkg upgrade -y
pkg install -y git openjdk-17 wget curl unzip zip nano findutils coreutils aapt apksigner
```

If a package is unavailable in configured Termux repositories, document the appropriate alternative.

## 27.2 Android SDK

Android SDK tools must be available locally.

Required components:
- Android platform 35.
- Android build tools 35.0.0.
- Android command-line tools.
- Accepted Android SDK licenses.

Do not assume Android Studio is installed.

Document the SDK installation method and exact required components. Use a user-writable SDK directory:

```bash
mkdir -p $HOME/android-sdk
```

Set:

```bash
export ANDROID_HOME=$HOME/android-sdk
export ANDROID_SDK_ROOT=$ANDROID_HOME
```

Add SDK paths to `.bashrc`.

## 27.3 Project setup

```bash
git clone YOUR_GITHUB_REPOSITORY_URL AshenDepths
cd AshenDepths
chmod +x gradlew
chmod +x scripts/*.sh
```

Create `local.properties`:

```properties
sdk.dir=/data/data/com.termux/files/home/android-sdk
```

The actual path must match the installed SDK location.

## 27.4 Build

```bash
./gradlew --no-daemon clean
./gradlew --no-daemon assembleDebug
./gradlew --no-daemon assembleRelease
```

## 27.5 Package

```bash
mkdir -p output

cp app/build/outputs/apk/debug/app-debug.apk \
output/AshenDepths-debug.apk

cp app/build/outputs/apk/release/app-release-unsigned.apk \
output/AshenDepths-release.apk
```

The script must detect the actual Gradle output filename and fail with a clear error if the APK does not exist.

Create ZIP:

```bash
zip -r output/AshenDepths-Android.zip \
app scripts .github \
settings.gradle.kts build.gradle.kts \
gradle.properties gradlew gradlew.bat \
README.md GAME_SPEC.md
```

Do not include local SDK configuration.

## 27.6 Copy to Downloads

Request storage access:

```bash
termux-setup-storage
```

Copy:

```bash
mkdir -p /sdcard/Download

cp output/AshenDepths-debug.apk /sdcard/Download/
cp output/AshenDepths-release.apk /sdcard/Download/
cp output/AshenDepths-Android.zip /sdcard/Download/
```

## 27.7 Verify outputs

```bash
ls -lh /sdcard/Download/AshenDepths*
aapt dump badging output/AshenDepths-debug.apk
```

If APK is unsigned, document that Android installation may require an appropriate debug signing step. Do not claim successful compilation unless the build command actually succeeds.

---

# 28. TESTING REQUIREMENTS

Include tests for important systems.

## 28.1 Physics tests

Test movement acceleration, movement deceleration, maximum speed, dodge duration, dodge cooldown, stamina consumption and wall collision.

## 28.2 Combat tests

Test attack damage, attack cooldown, damage invulnerability, knockback, shield damage reduction, projectile collision and boss phase transitions.

## 28.3 Progression tests

Test core fragment collection, door unlocking, boss rewards, permanent upgrades, save restoration and corrupted save recovery.

## 28.4 Room tests

Test room connectivity, valid spawn locations, wall collision, door state, hazard damage and boss arena initialization.

## 28.5 Audio tests

Test AudioTrack initialization, sound generation, voice limiting, audio shutdown and application pause/resume.

---

# 29. DEFINITION OF DONE

The project is NOT finished merely because the APK compiles.

## Gameplay

- [ ] Player moves smoothly.
- [ ] Movement joystick works.
- [ ] Attack button works.
- [ ] Dodge works.
- [ ] Stamina works.
- [ ] Enemies pursue the player.
- [ ] Enemies attack correctly.
- [ ] Telegraphing is visible.
- [ ] Projectiles collide correctly.
- [ ] Walls block movement.
- [ ] Pickups work.
- [ ] Weapons work.
- [ ] Special abilities work.
- [ ] Bosses have multiple phases.
- [ ] Room progression works.
- [ ] Core fragments unlock regions.
- [ ] Final boss is playable.
- [ ] Victory sequence works.
- [ ] Game-over sequence works.

## Graphics

- [ ] Every region has its own visual identity.
- [ ] Every enemy has distinct geometry.
- [ ] Player animations work.
- [ ] Enemy animations work.
- [ ] Particles work.
- [ ] Camera follows the player.
- [ ] Screen shake works.
- [ ] HUD displays correct values.
- [ ] Title screen shows a living environment.
- [ ] No placeholder graphics remain.

## Audio

- [ ] Footsteps work.
- [ ] Attacks produce sound.
- [ ] Damage produces sound.
- [ ] Pickups produce sound.
- [ ] Boss warnings produce sound.
- [ ] Victory produces sound.
- [ ] Defeat produces sound.
- [ ] Audio is generated procedurally.

## Persistence

- [ ] Save works.
- [ ] Load works.
- [ ] Checkpoints work.
- [ ] Permanent upgrades survive restarting.
- [ ] Boss progress survives restarting.

## Technical

- [ ] Native Android rendering.
- [ ] No WebView.
- [ ] No external game engine.
- [ ] No external assets.
- [ ] No runtime network requirement.
- [ ] No empty implementation stubs.
- [ ] No TODO comments.
- [ ] No critical runtime crashes.
- [ ] 60 FPS target.
- [ ] GitHub Actions build works.
- [ ] Termux build instructions are complete.
- [ ] APK generation works.
- [ ] ZIP generation works.

---

# 30. FINAL INSTRUCTIONS TO CLAUDE

You are responsible for delivering the entire finished project.

Do not respond with only an architecture explanation, pseudocode, a few example Kotlin files or an incomplete subset of the project.

Do not omit files because the project is large. Do not replace gameplay with mockups. Do not create an APK that only displays a title screen. Do not claim features exist unless implemented.

## Required deliverables

1. Complete Android Studio-compatible Gradle project.
2. All Kotlin source files.
3. Complete Android manifest.
4. Complete resource files.
5. Complete Gradle configuration.
6. Valid Gradle wrapper.
7. Complete GitHub Actions workflow.
8. Termux build scripts.
9. Packaging scripts.
10. README.md.
11. This GAME_SPEC.md.
12. Debug APK.
13. Release APK.
14. Complete source ZIP.

## Implementation order

**Phase 1 — Foundation:** Android application, SurfaceView, game thread, fixed timestep, Canvas rendering, camera and touch input.

**Phase 2 — Core gameplay:** player, physics, collision, attack, dodge, health and stamina.

**Phase 3 — World:** room system, room graph, walls, doors, environmental objects, pickups and hazards.

**Phase 4 — Enemies:** all six enemy types and their complete AI state machines.

**Phase 5 — Combat and progression:** weapons, special abilities, permanent upgrades, core fragments and checkpoints.

**Phase 6 — Bosses:** all five bosses, phases and attack patterns.

**Phase 7 — Visual polish:** complete region art direction, character animations, enemy animations, lighting, particles, screen shake, hitstop, HUD and menus.

**Phase 8 — Audio:** procedural sound synthesis and atmospheric procedural music.

**Phase 9 — Persistence:** saving, loading and recovery.

**Phase 10 — Build and verification:** GitHub Actions, Termux scripts, APK generation, ZIP generation and automated tests.

## Final quality requirement

The finished game must feel like a small but complete commercial-quality indie action-adventure.

It must have responsive controls, satisfying combat, recognizable enemies, meaningful exploration, interesting environments, clear progression, strong visual identity, responsive audio feedback, reliable saving and a complete beginning, middle and ending.

Do not optimize for the number of files or amount of generated code. Optimize for a genuinely playable, coherent and polished game.

**The final deliverable must be a working native Android game, not a demonstration of what such a game could look like.**
