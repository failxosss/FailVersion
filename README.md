# FailVersion 0.8.2 – experimental single JAR (Paper/Purpur)
This is a new integration approach, not the installer from 0.7.2. GitHub Actions downloads the three official Via release binaries at BUILD TIME and merges their classes/resources into a single JAR. The Bukkit entrypoint subclasses ViaVersion's Bukkit platform and initializes both add-on APIs in the same classloader. No nested JARs or runtime installer/updater are included. Upstream may still check for updates or retrieve non-plugin data.

## Install on a test server
1. Extract the source archive into your GitHub repository, including .github; remove outdated project files from prior versions.
2. Actions → Build FailVersion. Download the artifact if successful.
3. Stop the test server. Back up and move any previously installed ViaVersion, ViaBackwards, ViaRewind, OldCombatMechanics and old FailVersion JARs OUT of the plugins folder. Do not delete their data. Keep a backup of the old FailVersion data folder; rename it before starting this version.
4. Install only the new FailVersion.jar, start the server, inspect console and test connections from 1.8.9, 1.21.1, 1.21.11 and a recent supported client. No restart for extracting dependencies should be needed.

FailVersion settings are in plugins/FailVersion/settings/config.yml (language and version switches). The root config.yml belongs to ViaVersion. pvp.yml remains in the root. /failversion reload reloads settings and PvP. All ten prior language files are retained.

## Limitations
This is an experimental Paper/Purpur 1.21+ Java 21 build, not a tested release. Velocity and full OldCombatMechanics emulation are NOT included; the PvP module is the earlier attack-speed-only implementation, selectable by world. Some ViaBackwards Bukkit-specific listener/provider adaptations are not included. Latest upstream releases may require API adjustments; Maven and live-server compatibility were not verified here. GitHub builds every six hours when scheduled workflows are enabled, but does not deploy to your server. Updating requires replacing the single FailVersion.jar manually. No claim of support for unreleased or not yet supported Minecraft versions. Preserve upstream license notices and comply with applicable licenses (including corresponding source for GPL components) before redistribution; upstream source references are embedded in upstream-versions.json.

## Compatibility patch
The final Bukkit descriptor reports the actual embedded ViaVersion release version, because PacketEvents resolves the ViaVersion alias to FailVersion and reads its descriptor. The FailVersion project release remains 0.8.2; /plugins may display the embedded ViaVersion version. This addresses the observed version check, not all potential runtime compatibility issues. Test GrimAC and OldCombatMechanics before production.

## 0.8.2 regression checks
GitHub Actions now checks startup on Paper 1.21.11, status/pong for three client protocol numbers, and startup with GrimAC 2.3.73. The JAR artifact is published only if these checks pass. These are status tests, not actual player login or gameplay tests. OldCombatMechanics is not tested by default; optional TEST_OCM=1 uses the Modrinth release if available. The metadata fix remains from 0.8.1. No runtime plugin download. Local execution was blocked by network/DNS and missing Maven; CI tests are not yet run. If CI fails, inspect FailVersion-test-logs. Do not deploy to a public server until GrimAC and login tests pass.
