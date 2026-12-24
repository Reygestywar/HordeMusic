# Horde Music

**Requires The Hordes (and its library Atlas-Lib). This mod adds no music and no mobs by itself: you bring your own `.ogg` songs.**

Adds **your own songs** to the horde events of [The Hordes](https://modrinth.com/mod/the-hordes): a boss-fight soundtrack in metal, orchestral, lofi, or anything you like.

## What it does
- **Starts when your horde event starts and stops when it ends**, naturally or with `/hordes stop`, with a fade-out. It asks The Hordes directly, there are no timers and no guessing from mobs. The check runs twice per second, so start and stop can be up to half a second late.
- **Volume follows distance.** The closer the nearest horde mob, the louder the song. You define the distance steps, or turn this off for a fixed volume.
- **One song loops. Several songs play as a looping queue**, in order, until the horde is over. There is no limit on the number of songs.
- **Per player.** Every player hears the songs from their own `config/hordemusic/` folder and uses their own config.
- **Optional:** a start delay, a fade-in at the start of a horde, and a pause between songs or loops. All are off by default.
- **Vanilla music is muted** while a horde is active or the song is fading out. You can turn that off.
- It never changes the pitch and never touches sounds of other mods, including the howl of The Hordes. The song follows the **Music** volume slider.

## Requirements

| | NeoForge |
|---|---|
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1.x |
| Java | 21 |
| The Hordes | 1.6 or newer (tested with 1.6.3g) |
| Atlas-Lib | The version The Hordes asks for (tested with 1.1.14) |

This branch is the NeoForge 1.21.1 version. The Forge 1.20.1 version is in the [`1.20.1-forge`](https://github.com/Reygestywar/HordeMusic/tree/1.20.1-forge) branch. There is no Fabric or Quilt version. If The Hordes is missing the game still starts, but this mod writes one warning to the log and does nothing.

## Where to install it

| Server or LAN host | Your client | Result |
|---|---|---|
| Has Horde Music | Has Horde Music | You hear your songs |
| Has Horde Music | Does not have it | You can join and play normally, without the music. **The server or host needs 1.0.1 or newer** |
| Does not have it | Has Horde Music | No music, because the server has to report the horde |

In singleplayer one install is enough. The songs are never sent over the network, so every player needs their own files.

## Setup
1. Install NeoForge 1.21.1, The Hordes and Atlas-Lib, then put this mod's jar into your `mods` folder.
2. Start the game once. This creates `config/hordemusic/` and `config/hordemusic-client.toml`.
3. Put your songs into `config/hordemusic/`. **Only `.ogg` (Ogg Vorbis)**, Minecraft cannot play mp3:
   - one song: `Horde_Music.ogg`
   - several songs: `Horde_Music1.ogg`, `Horde_Music2.ogg`, `Horde_Music3.ogg`, and so on. If `Horde_Music.ogg` exists too, it plays first.
4. **Restart the game.** Songs are only searched while the game starts. Pressing F3+T does **not** find new or replaced songs.
5. Start a horde to test it: `/hordes start <player> 6000`. Stop it with `/hordes stop`.

The names must follow this pattern (upper or lower case does not matter). Any other file name is ignored. Songs play in number order, so 2 comes before 10.

Convert mp3 to ogg with ffmpeg:

`ffmpeg -i song.mp3 -vn -c:a libvorbis -q:a 6 -ar 44100 Horde_Music1.ogg`

The folder `config/hordemusic/.pack` is made by the mod from your songs. Do not edit it, it is rebuilt at every start.

## Config
The file is `config/hordemusic-client.toml`, section `music`. Every player has their own. There is no server config and no in-game config screen. 20 ticks are 1 second.

| Option | Default | Range | Effect |
|---|---|---|---|
| `enabled` | `true` | true / false | Turns the mod on or off for this player |
| `maxVolume` | `100` | 1 to 100 | The loudest the song ever gets, in percent. The Music slider still applies on top |
| `volumeByDistance` | `true` | true / false | `true`: louder when horde mobs are close, quieter when far. `false`: always `maxVolume` |
| `distances` | `[10.0, 25.0, 45.0, 70.0]` | list of numbers above 0 | Distance steps in blocks to the nearest horde mob. Only used with `volumeByDistance = true`. Mobs farther than 160 blocks are not seen, so larger steps have no use |
| `muteVanillaMusic` | `true` | true / false | Silences vanilla music while a horde is active and during the fade-out |
| `startDelayTicks` | `0` | 0 to 2400 | Wait between the start of the horde and the first song |
| `fadeInTicks` | `0` | 0 to 1200 | Fade-in of the first song of a horde. Not used between songs or loops |
| `fadeOutTicks` | `100` | 0 to 1200 | Fade-out when the horde ends. `0` stops at once |
| `gapBetweenSongsTicks` | `0` | 0 to 2400 | Silence between songs. With one song it is the pause between two loops |
| `continueQueueAcrossHordes` | `false` | true / false | `false`: every horde starts with song 1. `true`: it goes on with the song after the last one played. This is forgotten when you close the game |

### How `distances` works
N distances give N+1 equal volume levels, relative to `maxVolume`. With the default:

| Nearest horde mob | Volume |
|---|---|
| within 10 blocks | 100% |
| within 25 blocks | 80% |
| within 45 blocks | 60% |
| within 70 blocks | 40% |
| farther, or no horde mob yet | 20% |

- The volume does not jump. From the quietest to the loudest level takes about 1 second, the way back about 3 seconds.
- An empty list `[]` means always 100% of `maxVolume`.
- Right after the start there are often no horde mobs yet, so the song begins at the quietest level.
- Only mobs in your own dimension count.

## Multiplayer and LAN
- Horde events in The Hordes belong to a player. You hear music during **your own** event. When only your friend has a horde, only your friend hears music.
- The volume is calculated for every player from their own distance.
- Two players can hear different songs at the same time.
- If you join or rejoin while your horde is active, the music starts within about half a second.
- **Fixed in 1.0.1:** in 1.0.0 the server or LAN world could crash with `Payload hordemusic:state may not be sent to the client!` when a player with an active horde had no Horde Music on their client. The fix is on the server side, so the **server or LAN host must update**.

## Not supported
- Fabric, Quilt, and any Minecraft version other than 1.21.1 (Forge 1.20.1 has its own version).
- Other horde mods such as Undead Nights. Only events of The Hordes start the music.
- mp3, wav or flac files.
- Different songs for different kinds of hordes, and cross-fading from one song into the next.
- Loading new songs without restarting the game.

## Tested and not tested

| Tested | Notes |
|---|---|
| Start, loop, fade-out on `/hordes stop`, two-song queue | 1.0.0, singleplayer |
| Start delay, fade-in, pause between loops, `maxVolume`, `volumeByDistance = false` | 1.0.0, singleplayer |
| Volume follows mobs of another mod spawned by The Hordes (The Undead Revamped) | 1.0.0, singleplayer |
| 1.0.1 starts and a horde event runs without errors | 1.0.1, singleplayer, checked in the log |
| The LAN crash fix | 1.0.1. The crash was reproduced with 1.0.0 on a dedicated server and on a LAN-type host, then the same situation was repeated with 1.0.1 and nothing crashed |
| Dedicated server with two players | 1.0.1, local test server |
| Server or host with the mod, one client without it | 1.0.1. That player can join and play during a horde, without music. Tested on a local server and a LAN-type host |
| Music per player | 1.0.1. With two players, each one only gets music for their own horde. When one horde ends, the other player's song keeps playing |
| Leaving and rejoining during your own horde | 1.0.1. The song starts again. Tested on a local server and a LAN-type host |
| 1.0.1 host with a 1.0.0 client | Works, the client still hears its songs |
| Real two-player session over Essential in a large modpack | 1.0.1, both players had the mod and heard their songs, two hordes at once, no crash |

| Not tested yet | Notes |
|---|---|
| A client without the mod joining over Essential | Only tested on a local server and a LAN-type host |
| Performance with very many horde mobs | Not measured |
| Improved Mobs and Enhanced AI together with this mod | Enhanced AI may change the same mob attribute that marks horde mobs |

## FAQ
**Can mobs from other mods count for the distance volume?**
Yes, if **both** conditions are true:
1. **The mob is spawned by The Hordes.** Its id must be registered in The Hordes' spawn tables at `config/hordes/data/hordes/horde_data/tables/`. Entries look like `"modid:mob-weight-minDay-maxDay"`, for example `"undead_revamp2:thehunter-20-0-0"` (0 as max day means no limit).
2. **A horde event is actively running.**

It does not matter which mod the mob comes from. Every mob that The Hordes spawns for the event is recognized.

**Do mobs I `/summon` count?**
No. Only mobs spawned by the horde event count.

**My horde does not start at all. Is that this mod?**
No, Horde Music never starts or stops hordes. A common cause is a spawn table that lists mobs of a mod you do not have installed. Then `latest.log` says `Spawntable is empty, canceling event start`. Fix the table of The Hordes.

**The horde runs, but I hear nothing.**
Check these in order: (1) the file name and the `.ogg` format, (2) you restarted after adding the file, (3) the Music slider is not at 0, (4) `enabled = true`, (5) the horde is yours and not another player's, (6) the server has the mod. Then search `latest.log` for `[HordeMusic]`. It should say `N song(s) found` and `Event source registered: The Hordes`.

**The log says "The song keeps stopping within 2 seconds, giving up".**
The file is broken, not real Ogg Vorbis, or shorter than 2 seconds. After three quick failures in a row the mod stays silent until the next horde.

**There is a silent gap when the song loops.**
With `gapBetweenSongsTicks = 0` the mod adds no silence. The gap is inside your file, at its start or end. Trim it in an audio editor.

**What about the zombie howl at the start of a horde?**
That is a sound of The Hordes and this mod never touches it. To hear it first, set `startDelayTicks`. You can replace the howl itself in The Hordes' config: `config/hordes/assets/hordes/sounds/horde_spawn.ogg`.

**What happens when a new horde starts during the fade-out?**
The song comes back up, without start delay and without fade-in.

**Can I use any song?**
Use only songs you have the right to use. The mod includes none.

## Known limits
- A single song is loaded into memory completely. Several songs are streamed. A very long single song therefore needs more memory.
- The server looks for horde mobs within about 160 blocks of each player who has an active horde and can receive the music.

## Download
Releases are on [Modrinth](https://modrinth.com/mod/horde-music).

## Building from source
The Hordes and Atlas-Lib are not in this repository and are not downloaded by Gradle.

1. Install JDK 21.
2. Download **The Hordes** (1.21.1, 1.6.x) and **Atlas-Lib** (1.21.x) from Modrinth or CurseForge.
3. Create a `libs/` folder in the project root and put both jars into it.
4. Run `./gradlew build` (Windows PowerShell: `.\gradlew.bat build`).
5. The jar is in `build/libs/`.

The build works locally with JDK 21 and the Gradle wrapper. There is no CI.

## License
MIT. The mod only compiles against The Hordes and includes none of its code. It includes no music.

## Credits
- [The Hordes](https://modrinth.com/mod/the-hordes) by Smileycorp.
- Project scaffolding based on the NeoForged MDK template (MIT).
