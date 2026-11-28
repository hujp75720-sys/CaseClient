# CaseClient (Fabric, Minecraft 1.20.1)

Wymagania w grze: Fabric Loader 0.15+ oraz Fabric API 0.92.2+1.20.1.

## Sterowanie
- **Prawy Shift** – GUI (wyszukiwarka, lista modułów z przewijaniem, ON/OFF, przycisk Boost FPS)
- **2x lewy Shift** – edytor HUD (przeciąganie FPS/Ping/itd. myszką)
- **C** (trzymaj) – Zoom
- Ustawienia zapisują się w `config/caseclient.json`

## Budowanie .jar
Opcja A (lokalnie): JDK 17 + Gradle 8.5 -> `gradle build` -> `build/libs/caseclient-1.0.0.jar`
Opcja B (bez instalacji): wrzuć folder na GitHub, zakładka Actions -> "build" -> pobierz artefakt CaseClient.

## Dodawanie własnego modułu HUD
W `ModuleManager.init()` dodaj linijkę:
`hud("Nazwa", "Kategoria", false, () -> "Tekst: " + cos);`
