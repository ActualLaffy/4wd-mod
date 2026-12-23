# AmphibiCar 4WD (Minecraft 1.21.1 - NeoForge)

A Minecraft 1.21.1 NeoForge mod that adds a 2-seater **4WD Amphibious Car**:
- **4-Wheel Drive Off-Road Mode**: Climbs full 1-block hills, stairs, and riverbanks effortlessly (`maxUpStep = 1.1`), with steering front wheels, 4 spinning tires, and Spacebar boost.
- **Automatic Water-to-Paddle Transformation**: The moment it hits water, its 4 tires mechanically retract into paddle drums and deploy **16 spinning cyan-and-yellow paddle blades** (4 per wheel), transforming it into a **fast hydroplaning boat** with splash particles, wake bubbles, and pivot-in-place steering.
- **Seamless Shore Transitions**: Drive straight off land into oceans/rivers and straight back up onto riverbanks without ever stopping or dismounting.

## How to Get Your Drag-and-Drop `.jar`

### Option 1: 1-Click Local Build (Windows)
1. Extract this ZIP folder.
2. Double-click **`build-jar.bat`**.
   - It automatically checks for Java 21 (and installs it via `winget` if missing), downloads portable Gradle 8.10.2, compiles the mod, and copies **`amphibicar-neoforge-1.21.1-1.0.0.jar`** right into this folder!
3. Drag and drop `amphibicar-neoforge-1.21.1-1.0.0.jar` into your Minecraft 1.21.1 NeoForge `mods/` folder.

*(On Linux/macOS, run `chmod +x build-jar.sh && ./build-jar.sh`.)*

### Option 2: Zero-Install Cloud Build (GitHub Actions)
1. Create a free repository on GitHub and upload the contents of this folder (including the hidden `.github` folder).
2. Open the **Actions** tab on GitHub — the **Build AmphibiCar 1.21.1 NeoForge JAR** workflow runs automatically.
3. Click the completed run and download **`amphibicar-neoforge-1.21.1-jar`** from Artifacts!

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
