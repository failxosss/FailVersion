# FailVersion 0.4.0 – testovací balíček
Java 21. Cíl: Paper/Purpur 1.20+ a Velocity. Nejde o sloučení tříd Via do jednoho classloaderu; originální distribuční JARy jsou vložené jako prostředky do FailVersion.jar a při prvním spuštění se rozbalí do plugins. Poté je nutný restart. Další pluginy nemusíte ručně stahovat. Licence a metadata originálních JARů zůstávají zachovány.

1. Rozbalte tento ZIP do kořene GitHub repozitáře včetně .github.
2. Actions → Build FailVersion → Run workflow (nebo push).
3. Stáhněte artifact FailVersion, rozbalte FailVersion.jar do plugins.
4. Spusťte server, zkontrolujte konzoli a restartujte. Na síti instalujte nejprve na proxy; konfigurace forwarding může omezit staré klienty.

config.yml: supported-versions obsahuje řady 1.8 až 1.21; další rozpoznané řady se doplní při připojení. auto-update: false vypíná aktualizace. Kontrola každých 15 minut, nahrazení spravovaných JARů atomicky, záloha předchozího JARu v updates. Restart aktivuje změnu. Aktualizace jednotlivých projektů nemusejí být vzájemně kompatibilní; pro produkci doporučeno vypnout auto-update a testovat aktualizace na kopii serveru. Existující ručně instalované JARy nejsou spravované.

Build stahuje nejnovější stabilní oficiální GitHub release tří projektů; pokud univerzální JAR není dostupný, build záměrně selže. Podpora nových klientů závisí na upstream. Není ověřen Maven build ani živé připojení. BungeeCord, Waterfall a Spigot nejsou ověřeny ani garantovány.

## Legacy attack speed (0.5.0)
On Paper-compatible 1.21+ backends edit plugins/FailVersion/pvp.yml. Default: enabled in world_pvp only. Use '*' for all worlds. /failversion reload reloads PvP settings (OP). The plugin removes only its own attack-speed modifier on leaving a selected world, quitting or disabling. This approximates 1.8 attack timing, not full 1.8 damage, blocking, knockback or hit immunity. PvP is not implemented on Velocity; install on each relevant backend. Build and live runtime not verified.

## 0.6.0 — classic combat engine
The GitHub build embeds OldCombatMechanics v2.6.0 (GPLv3 binary; source and licence: https://github.com/kernitus/BukkitOldCombatMechanics/tree/v2.6.0). FailVersion extracts it only on Bukkit/Paper. Restart after initial installation. FailVersion owns the OCM modeset configuration; an existing config is backed up once. Set pvp.yml and use /failversion reload or restart. Unlisted worlds use the empty modern modeset; '*' sets all worlds to classic. Crafting and brewing changes are intentionally disabled. Some upstream modules may have platform limitations or global side effects; verify both world modes on a staging server. This is emulation, not an identical 1.8 server. Newer items still exist. The existing Via updater remains unchanged. No live server or Maven build verification was performed here. Do not redistribute bundled upstream binaries without their applicable licences and corresponding source obligations.

## 0.7.1 — languages
Set `language: cs` (or en, sk, de, es, fr, pt, ru, pl, zh) in config.yml. Existing configs receive en if missing. Messages owned by FailVersion are localized on Paper and Velocity; upstream plugins and technical exceptions retain their own messages. Paper /failversion reload reloads PvP; language is read on demand on both platforms. Unsupported codes fall back to English.
