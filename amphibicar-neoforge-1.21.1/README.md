# AmphibiCar 4WD (Minecraft 1.21.1 - NeoForge)

A Minecraft 1.21.1 NeoForge mod that adds a 2-seater **4WD Amphibious Car**:
- **4-Wheel Drive Off-Road Mode**: Climbs full 1-block hills, stairs, and riverbanks effortlessly (`maxUpStep = 1.1`), with steering front wheels, 4 spinning tires, and Spacebar boost.
- **Automatic Water-to-Paddle Transformation**: The moment it hits water, its 4 tires mechanically retract into paddle drums and deploy **16 spinning cyan-and-yellow paddle blades** (4 per wheel), transforming it into a **fast hydroplaning boat** with splash particles, wake bubbles, and pivot-in-place steering.
- **Seamless Shore Transitions**: Drive straight off land into oceans/rivers and straight back up onto riverbanks without ever stopping or dismounting.

## Controls
- **Right-click ground or water** with the *4WD Amphibious Car* item to place it.
- **Right-click the car** to hop in (seats 2 players: Driver + Passenger).
- **W / S**: Drive Forward / Brake & Reverse
- **A / D**: Steer Left / Right
- **Space**: Turbo / Hydroplane Boost
- **Shift**: Dismount

## Survival Crafting Recipe
```
[ Iron Ingot  ] [ Glass Pane     ] [ Iron Ingot  ]
[ Redstone Blk] [ Any Boat       ] [ Redstone Blk]
[ Coal Block  ] [ Piston         ] [ Coal Block  ]
```
Also available in the **Tools & Utilities** Creative tab.

## How to Build the Mod `.jar`
Requires **Java 21** and **Gradle 8.8+** (or IntelliJ IDEA).

### Option A: IntelliJ IDEA (Easiest)
1. Extract this folder and open `build.gradle` in IntelliJ IDEA as a Gradle project.
2. Wait for Gradle to download NeoForge 1.21.1 (`21.1.145`).
3. Run the `runClient` task to test in-game, or run the `build` Gradle task to compile your `.jar`.

### Option B: Command Line
1. Open a terminal in this folder.
2. Run:
   ```bash
   gradle build
   ```
   *(If you want the `./gradlew` wrapper scripts, run `gradle wrapper` once first.)*
3. Your compiled mod jar will be generated at:
   `build/libs/amphibicar-neoforge-1.21.1-1.0.0.jar`
4. Drop that `.jar` into your Minecraft 1.21.1 NeoForge `mods/` folder!
