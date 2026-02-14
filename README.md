🎮 Block Game Mod
A fun multiplayer minigame for Minecraft where players race to stand on randomly selected blocks before time runs out!

📖 Overview
Block Game is a server-side Fabric mod that challenges players to find and stand on specific blocks within a time limit. Perfect for friendly competitions with friends or solo practice against an AI opponent!

How to Play
Start a game - Choose single player vs AI or 2-player mode

Get your target - Each player receives a unique block to find

Race against time - You have 900 seconds to stand on your block

Score points - Successfully standing on your block earns a win!

Repeat - New rounds continue with different blocks

✨ Features
Single Player Mode - Play against an AI opponent

Two Player Mode - Challenge a friend on the same server

Unique Blocks - Each round gives different blocks to find

No Repeats - Blocks won't repeat until you've cycled through all available options

900-Second Rounds - Plenty of time to search, but not too much!

10-Second Countdown - Exciting finish with visible timer

Statistics Tracking - Keep track of wins, losses, and draws

Overworld Only - Only includes common, standable Overworld blocks (no Nether, End, or rare biome blocks)

📋 Commands
Command	Description	Who Can Use
/startgame	Start a single player game vs AI	Host only
/assignplayers	Start a 2-player game	Host only
/checkblock	Check what block you're standing on	Anyone
/stats	View current game statistics	Anyone
/resetgame	Reset the current game	Host only
/blockcount	Show how many blocks are available	Anyone
/excludedblocks	Show how many blocks are excluded	Anyone
🎯 Game Rules
Single Player Mode
You are Player 1, AI is Player 2

Successfully stand on your target block to win the round

Game continues until you fail to find a block in time

Final score shows total wins

Two Player Mode
Both players receive different target blocks

If both succeed → Draw, new round starts

If both fail → Draw, game ends

If one succeeds → That player wins the round, game ends

🚀 Installation
For Players (Everyone needs this!)
Install Fabric Loader for Minecraft 1.20.1

Download Fabric API for 1.20.1

Download the Block Game Mod JAR file

Place both mods in your mods folder

Launch Minecraft with the Fabric profile

For Server Hosts
Install Fabric on your server

Add Fabric API to the server's mods folder

Add Block Game Mod to the server's mods folder

Start the server

🎮 How to Play - Step by Step
Single Player
Join your world

Type /startgame

You'll see: "Game started! You are Player 1"

You'll receive a message: "Stand on: [BLOCK NAME]"

Find that block and stand on it

Success message appears when you find it

New round starts automatically!

Game ends if time runs out

Two Player
Both players join the world/server

Host types /assignplayers

Each player receives their own target block

Both players search for their blocks

Round ends after 70 seconds or when both succeed

Winner is announced!

🔧 Configuration
The mod has these default settings:

Round Time: 900 seconds

Blocks: Only solid, standable Overworld blocks

Excluded: All Nether blocks, End blocks, rare biome blocks, non-standable blocks, and unobtainable blocks

📊 Statistics Display
The /stats command shows:

Player 1 wins

Player 2 wins

Number of draws

Blocks found / Total blocks available

🚫 Excluded Blocks
The mod automatically excludes:

❌ Non-standable blocks (flowers, torches, carpets, signs, etc.)

❌ Nether blocks (all netherrack, blackstone, crimson/warped, etc.)

❌ End blocks (end stone, purpur, chorus, etc.)

❌ Rare biome blocks (mangrove, cherry, deep dark, etc.)

❌ Ocean monuments blocks (prismarine, sea lanterns, sponges)

❌ All coral blocks (live and dead variants)

❌ All shulker boxes (all 17 colors)

❌ All waxed copper variants (every oxidation stage, waxed and unwaxed)

❌ Unobtainable blocks (command blocks, bedrock, spawners, etc.)

Only common, easily accessible Overworld blocks remain!

🔍 Tips & Tricks
Use /checkblock to identify unknown blocks

Remember where you've seen rare blocks for future rounds

In multiplayer, coordinate with your teammate

The 1-minute warning gives you time to plan

Last 10 seconds are announced every second!

🐛 Troubleshooting
Commands don't work
Make sure you're OP/have permissions

In singleplayer you're automatically OP

In multiplayer, host needs to be OP

Can't join multiplayer
All players must have the exact same mods (Fabric API + Block Game Mod)

All players must use the Fabric profile

Server must have the mods installed

Game won't start
Check server logs for errors

Verify Fabric API is installed

Make sure Minecraft version is 1.20.1

📝 Notes
This is a server-side mod but requires clients to have it installed too

Works in both singleplayer and multiplayer

No configuration files needed - just install and play!

All messages are color-coded for easy reading

🎨 Message Colors
Gold (§6) - Game announcements, round starts

Green (§a) - Success messages

Red (§c) - Warnings, failures, countdown

Yellow (§e) - Information, tips

Light Blue (§b) - Block names

Gray (§7) - Statistics

📦 Building from Source
bash
git clone [repository-url]
cd block-game-mod
./gradlew build
The compiled JAR will be in build/libs/

📜 License
This mod is open source and free to use. Feel free to modify and share!

Credits
Created as a fun minigame for Minecraft players. Special thanks to the Fabric team for their amazing modding tools.

