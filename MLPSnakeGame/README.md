
# 🦄 My Little Pony: Magic Collect Adventure

A Java Swing desktop game inspired by classic arcade collection mechanics, featuring 9 themed stages, dynamic asset loading, custom 3D crystal heart UI buttons, dual audio controls, a coin-based revive system, and persistent score history.

---

## ✨ Key Features

- **9 Progressive Themed Stages:** Play through unique stages featuring the Mane Six and the Royal Princesses (*Pinkie Pie, Fluttershy, Rarity, Applejack, Rainbow Dash, Twilight Sparkle, Princess Cadance, Princess Luna,* and *Princess Celestia*). Each stage includes its own custom background, collectible item, obstacles, and floating ambient decorations.
- **Balanced Difficulty Modes:**
  - **Beginner:** Collect 6 items per stage | 5 starting obstacles | Relaxed speed.
  - **Intermediate:** Collect 6 items per stage | 7 starting obstacles | Moderate speed.
  - **Advanced:** Collect 10 items per stage | 10 starting obstacles | Fast speed.
- **Crystal Heart UI & Polish:** Features custom-drawn 3D glossy crystal heart buttons on the main menu, dynamic background removal for sprites, proportional logo rendering, and interactive stage briefing banners showing what to **Collect** and what to **Avoid** (paused until the player clicks or presses a key).
- **Coin & Revive System:** Golden coins randomly spawn every 2–3 stages. Upon reaching Game Over, players can either restart or spend coins to **Continue** (starting at **10 coins** and increasing by **+5** for each subsequent revive in the same run).
- **Separate Audio Controls:** Independent toggles for background music (**Music ON/OFF** or `M`) and character voice lines / sound effects (**SFX ON/OFF** or `N`).
- **Score History (`Historique`):** Includes a dedicated menu button displaying the last 10 recorded scores persisted locally in `history.txt`, alongside an all-time high score saved in `highscore.txt`.
- **Dynamic Obstacles & Hazards:** Navigate around stage-specific hazards, villain obstacles, and sudden magical teleporting holes in the later princess stages.

---

## 📂 Project Structure

```text
MLPSnakeGame/
├── Background/             # Stage and menu background images (bg_*.png/.jpg)
├── collecting/             # Collectible item sprites (cupcake, bunny, gem, etc.)
├── ponies/                 # Character sprites and logo
├── sounds/                 # Background music and character/SFX .wav audio files
├── traps and obstacles/    # Hazard, trap, and villain sprites
├── highscore.txt           # Saved all-time high score (auto-generated)
├── history.txt             # Saved history of the last 10 scores (auto-generated)
└── MLPSnakeGame.java       # Main Java source file

```
 ## Screen shot
 <img width="2646" height="1712" alt="Capture d’écran 2026-12-19 021827" src="https://github.com/user-attachments/assets/a5cfafce-8883-44a6-aec5-23dfa61beb1c" />
<img width="2806" height="1784" alt="Capture d’écran 2026-12-19 021843" src="https://github.com/user-attachments/assets/ae2cf763-7abe-453e-bb9b-90edf28ce596" />
<img width="2694" height="1800" alt="Capture d’écran 2026-12-19 021900" src="https://github.com/user-attachments/assets/f3b72aa7-9752-44bd-8ebf-1d153c1dd4aa" />
<img width="2878" height="1796" alt="Capture d’écran 2026-12-19 021912" src="https://github.com/user-attachments/assets/996aeb9a-b6a2-4820-b7a2-e6f64ad52df4" />

---

## 🎮 Controls

| Key / Action | Function |
| --- | --- |
| **Arrow Keys / WASD** | Move character |
| **SPACE / P** | Pause or resume the game |
| **M** | Toggle background music (Music ON/OFF) |
| **N** | Toggle sound effects & voices (SFX ON/OFF) |
| **R** | Restart the current game |
| **ESC** | Return to the main menu |
| **Any Key / Click** | Start the stage from the Collect/Avoid briefing screen |

--- 
                                                                                                                                                              
                                                                                                                                                              

## 🚀 How to Run

### Prerequisites

* **Java Development Kit (JDK 8 or higher)** installed on your system.

### Running via Terminal / Command Prompt

1. Navigate to the project folder:
```bash
cd MLPSnakeGame

```


2. Compile the source code:
```bash
javac MLPSnakeGame.java

```


3. Run the game:
```bash
java MLPSnakeGame

```



*(Ensure the `Background/`, `collecting/`, `ponies/`, `sounds/`, and `traps and obstacles/` folders are kept in the same directory as `MLPSnakeGame.java` so all images and audio files load automatically.)*

```

```
