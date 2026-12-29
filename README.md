# Horde Music

Zombies are at your door and Minecraft is playing calm piano? With this mod your own songs play while a horde is after you, and they get louder as the mobs get closer.

Addon for [The Hordes](https://modrinth.com/mod/the-hordes). There's no music in the mod, you bring your own `.ogg` files.

This is the Forge 1.20.1 version. The NeoForge 1.21.1 version is in the [`main`](https://github.com/Reygestywar/HordeMusic/tree/main) branch. Downloads are on [Modrinth](https://modrinth.com/mod/horde-music).

## What it does
- The song starts with your horde and fades out when it ends, also with `/hordes stop`
- It gets louder as horde mobs get closer. You can change the distances or use a fixed volume
- One song loops, several songs play in order and start over
- Everyone uses their own songs and config, so two players can hear different music
- Vanilla music stays quiet during the horde, unless you turn that off
- If you want, you can add a start delay, a fade-in and a pause between songs
- Other mod sounds stay as they are, including the howl of The Hordes

## What you need
- Minecraft 1.20.1 with Forge 47.x (Java 17)
- The Hordes 1.6 or newer (tested with 1.6.3f)
- Atlas-Lib, the version The Hordes asks for (tested with 1.1.12)

In singleplayer you install it once. In multiplayer it has to be on the server or LAN host, and on every client that wants to hear music. Players without it can still join, they just don't hear anything. If only you have it and the server doesn't, there's no music.

Songs aren't sent to other players, so everyone needs their own files.

## Setup
1. Put The Hordes, Atlas-Lib and Horde Music into your `mods` folder
2. Start the game once, it creates `config/hordemusic/` and `config/hordemusic-client.toml`
3. Put your songs into `config/hordemusic/`:
   - one song: `Horde_Music.ogg`
   - several songs: `Horde_Music1.ogg`, `Horde_Music2.ogg`, `Horde_Music3.ogg` and so on. If `Horde_Music.ogg` is there too, it plays first
4. Restart the game, F3+T doesn't load new songs
5. Try it with `/hordes start <player> 6000` and stop it with `/hordes stop`

Files with other names are ignored. Upper and lower case don't matter.

Only `.ogg` (Vorbis) works. You can convert an mp3 with ffmpeg:

`ffmpeg -i song.mp3 -vn -c:a libvorbis -q:a 6 -ar 44100 Horde_Music1.ogg`

Leave the `.pack` folder inside `config/hordemusic/` alone, the mod updates it at every start.

## Config
Everything is in `config/hordemusic-client.toml`. Every player has their own file, there's no server config and no config screen. 20 ticks are 1 second.

| Option | Default | Range | What it does |
|---|---|---|---|
| `enabled` | `true` | true / false | Turns the music on or off for you |
| `maxVolume` | `100` | 1 to 100 | The loudest the song gets, in percent. Your Music slider still applies |
| `volumeByDistance` | `true` | true / false | Louder when horde mobs are close. With `false` the song always plays at `maxVolume` |
| `distances` | `[10.0, 25.0, 45.0, 70.0]` | numbers above 0 | Distance steps in blocks to the nearest horde mob. Mobs farther than about 160 blocks don't count |
| `muteVanillaMusic` | `true` | true / false | Keeps vanilla music quiet until the song has faded out |
| `startDelayTicks` | `0` | 0 to 2400 | Wait before the first song |
| `fadeInTicks` | `0` | 0 to 1200 | Fade-in for the first song of a horde. After another dimension it's always at least 2 seconds |
| `fadeOutTicks` | `100` | 0 to 1200 | Fade-out when the horde ends, `0` stops at once |
| `gapBetweenSongsTicks` | `0` | 0 to 2400 | Silence between songs, or between loops if you have one song |
| `continueQueueAcrossHordes` | `false` | true / false | With `true` the next horde goes on with the next song instead of song 1, until you close the game |

With the default distances the song plays at 100% within 10 blocks, 80% within 25, 60% within 45, 40% within 70 and 20% beyond that. Add or remove steps as you like, the volume is split evenly. An empty list `[]` means always 100%.

## Good to know
- You only hear music during your own horde, not a friend's
- Hordes only run in the Overworld, and The Hordes pauses yours while you're away, even for days. The music stops in other dimensions. If the horde is still going when you come back, the song you left on fades in and plays from its start
- The song often starts quiet because no mobs have spawned nearby yet
- Other horde mods, such as Undead Nights, don't start the music
- You can't pick different songs for different hordes, and songs don't blend into each other
- A very long single song uses more memory, because it's loaded all at once. Several songs are streamed
- There's no Fabric or Quilt version

## Tested

| Tested | Notes |
|---|---|
| One song and two songs | Start, volume by distance, fade-out, `/hordes stop` and a horde that ends by itself |
| Two players on a local server | Each player only gets music for their own horde |
| A player without the mod | Can join and have a horde, no music and no crash |
| Leaving and rejoining during a horde | The song starts again |
| Nether and back during a horde | No music outside the Overworld, the same song fades in after you return. Also on a local server, and after dying in the Nether |
| Without The Hordes | The game starts, one warning in the log |
| Performance | With about 350 mobs near one player the FPS stayed the same and the mod used well under 1% of a server tick |

The Nether and performance tests are from 1.0.2, the rest was done with 1.0.1.

| Not tested yet | Notes |
|---|---|
| A real playthrough with sound | The songs start and stop correctly, but nobody has listened to a whole horde yet |
| Big modpacks, and playing over Essential | Only the NeoForge version so far |
| Dimensions from other mods | |
| The Hordes newer than 1.6.3f, Forge older than 47.4.10 | |
| Start delay, the fade-in setting and pauses | Only the NeoForge version so far |
| Improved Mobs and Enhanced AI | Enhanced AI may change the same mob attribute that marks horde mobs |

## FAQ
**Can mobs from other mods count for the volume?**

Yes, if both of these are true:
1. The Hordes spawned the mob. Its id has to be in the spawn tables at `config/hordes/data/hordes/horde_data/tables/`, written as `"modid:mob-weight-minDay-maxDay"`, for example `"undead_revamp2:thehunter-20-0-0"` (0 as max day means no limit)
2. A horde is running

Mobs you summon yourself don't count.

**My horde doesn't start at all. Is that this mod?**

No, Horde Music never starts or stops hordes. Often a spawn table lists mobs from a mod you don't have. Then `latest.log` says `Spawntable is empty, canceling event start`, and you have to fix that table.

**The horde runs, but I hear nothing**

Check the file name and format, restart after adding songs, and make sure the Music slider isn't at 0 and `enabled` is `true`. The horde also has to be yours, and the server needs the mod. If it's still quiet, search `latest.log` for `[HordeMusic]`. You should see `song(s) found` and `Event source registered: The Hordes`.

**The log says "The song keeps stopping within 2 seconds, giving up"**

The file is broken, isn't real Ogg Vorbis, or is shorter than 2 seconds. The mod tries again at the next horde.

**There's a silent gap when my song loops**

If `gapBetweenSongsTicks` is 0, the silence is in the file itself. Trim the start and end in an audio editor.

**Can I hear the zombie howl before the music?**

Yes, set `startDelayTicks`. The howl belongs to The Hordes, you can replace it at `config/hordes/assets/hordes/sounds/horde_spawn.ogg`.

**What if The Hordes is missing?**

The game still starts, but there's no music and you get a warning in the log.

## Building
1. Install JDK 21 to run Gradle, it downloads JDK 17 by itself
2. Put the jars of The Hordes (1.20.1, 1.6.x) and Atlas-Lib (1.20.1) into a `libs/` folder in the project root, Gradle doesn't download them
3. Run `./gradlew build`, the jar ends up in `build/libs/`

## Bugs
Found a bug? [Tell me on GitHub](https://github.com/Reygestywar/HordeMusic/issues), a `latest.log` helps a lot.

## Credits and license
[The Hordes](https://modrinth.com/mod/the-hordes) is made by Smileycorp. Horde Music is a separate mod under the MIT license and doesn't include any code from The Hordes. The project setup is based on the NeoForged MDK template (MIT).
