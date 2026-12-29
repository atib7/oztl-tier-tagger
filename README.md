# MobileTiers Tagger

Fabric client mod for Minecraft 1.21 to 1.21.11. It shows MobileTiers tiers next to player names
(name tags, tab list and chat). Needs Fabric API. Mod Menu is optional.

## Commands
- `/mt` : settings
- `/mt top` : leaderboard
- `/mtier <name>` : player profile and compare

## Website address
Tiers come from `<url>/api/data`. The address is `url` in `config/mobiletiers.json`
(default: https://mobiletiers.apps.bot-hosting.cloud). If the website moves, change it there.

## Build
Every push to the `mobiletiers` branch builds the jar and publishes it under Releases.
If it fails, the `ci-logs-mobiletiers` branch has `ERRORS.txt`.
