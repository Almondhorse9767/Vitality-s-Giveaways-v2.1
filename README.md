# Vitality's Giveaways (Fabric, Minecraft 1.21.11)

## Build the jar
On GitHub: make a repository, upload the CONTENTS of this folder (keep the hidden
.github folder; if it is skipped, use "Add file > Create new file", name it
.github/workflows/build.yml and paste the contents). Open Actions, wait for the
build, download the "mod" artifact and unzip it.

Or locally: install JDK 21 and Gradle 9.2, then run `gradle build`.
The jar is in build/libs (use the one without "sources").

## Use
Put the jar and Fabric API in your mods folder. In game type /vg.
1. Setup: enter your Twitch channel name and/or YouTube video ID, then Save and connect.
2. Start: set duration, winners and prize, then Start giveaway. Viewers type !join.
3. The game runs when the timer ends (or pick one in Games).

YouTube also needs a YouTube Data API v3 key in config/vitality_giveaway.properties
(youtubeKey=...). Never show that file on stream. YouTube's daily API quota can run
out on long sessions, so connect only while collecting entries.

## Bots and claiming
A bot running on the same PC (for example Streamer.bot) can add viewers with
http://127.0.0.1:8765/join?token=TOKEN&name=NAME
TOKEN is botToken in the config file. Cloud bots cannot reach this address.
The winner has 60 seconds to type in Twitch or YouTube chat. If they do not,
press Reroll to remove them and run the same game again.

## Layout
/vg > Settings > Move / resize boxes. Drag to move, scroll over a box to resize.
