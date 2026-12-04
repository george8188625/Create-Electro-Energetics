# Зонд для эталонного сервера (NeoForge 1.21.1)

Крошечный мод, который на живом старом сервере (NeoForge 21.1.268 + Create 6.0.10 + EE 1.21.1-1.1.4) повторяет сценарий
«батарея → лампа двумя проводами» и печатает `EE-PROBE ...`. Результат лежит в `src/test/resources/reference/old_live_circuit.txt`,
клиентский gametest порта сверяется с ним.

Сборка без NeoGradle: `javac --release 21 -cp "<libraries/**/*.jar>:ee.jar:create.jar" -d out Probe.java`, положить `neoforge.mods.toml`
в `META-INF`, собрать jar в `mods/` эталонного сервера и запустить `run.sh nogui`.
