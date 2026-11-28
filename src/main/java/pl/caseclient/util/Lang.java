package pl.caseclient.util;

import java.util.HashMap;
import java.util.Map;

/** Polskie nazwy do wyświetlania (identyfikatory w kodzie zostają angielskie). */
public final class Lang {
    private static final Map<String, String> M = new HashMap<>();

    private static void p(String k, String v) { M.put(k, v); }

    static {
        // kategorie
        p("All", "Wszystkie"); p("HUD", "HUD"); p("Visual", "Wizualne"); p("Performance", "Wydajność");
        p("Effects", "Efekty"); p("Gameplay", "Rozgrywka");
        // moduły
        p("Coordinates", "Koordynaty"); p("Armor Status", "Stan zbroi"); p("Potion Status", "Efekty mikstur");
        p("Keystrokes", "Klawisze"); p("Toggle Modifiers", "Status ruchu"); p("Server IP", "IP serwera");
        p("Speed", "Prędkość"); p("Real Time", "Godzina"); p("Memory", "Pamięć RAM"); p("Player Count", "Liczba graczy");
        p("Compass", "Kompas"); p("Biome", "Biom"); p("Arrow Count", "Strzały"); p("Held Item", "Przedmiot w ręce");
        p("Health", "Zdrowie"); p("Hunger", "Głód"); p("XP Level", "Poziom XP"); p("Light Level", "Poziom światła");
        p("Day Counter", "Licznik dni"); p("Entities", "Moby"); p("Gamemode", "Tryb gry"); p("Dimension", "Wymiar");
        p("Weather", "Pogoda"); p("World Time", "Czas gry"); p("Nick", "Nick");
        p("Low Fire", "Niski ogień"); p("Low Shield", "Niska tarcza"); p("Fullbright", "Pełna jasność");
        p("No Hurt Cam", "Bez drgań po ciosie"); p("Zoom", "Przybliżenie"); p("Time Changer", "Zmiana czasu");
        p("Limit FPS", "Limit FPS"); p("Toggle Sprint", "Auto sprint"); p("Friends", "Znajomi");
        p("Target Effects", "Efekty celu"); p("Hit Effects", "Efekty trafienia"); p("Kill Effects", "Efekty zabicia");
        p("Trail", "Smuga"); p("Jump Circle", "Krąg skoku");
        // ustawienia
        p("Show Max FPS", "Pokaż maks. FPS"); p("Auto Color", "Kolor automatyczny"); p("Color", "Kolor");
        p("Background", "Tło"); p("Shadow", "Cień"); p("Scale", "Skala");
        p("Show Held Item", "Pokaż przedmiot w ręce"); p("Color By Durability", "Kolor wg wytrzymałości");
        p("Show Mouse", "Pokaż myszkę"); p("Show Space", "Pokaż spację");
        p("Height", "Wysokość"); p("Zoom Level", "Siła przybliżenia"); p("Time", "Czas (ticki)");
        p("Protect Friends", "Chroń znajomych"); p("Mode", "Tryb"); p("Intensity", "Intensywność");
        p("Limit", "Limit (260 = brak)");
        // tryby efektów celu
        p("Arcs", "Łuki"); p("Cards", "Karty"); p("Comets", "Komety"); p("Crystals", "Kryształy"); p("Cubes", "Sześciany");
        p("Frost", "Mróz"); p("Halo", "Aureola"); p("Lightning", "Błyskawice"); p("Scan", "Skan"); p("Shards", "Odłamki");
        p("Spirit", "Duch"); p("Stardust", "Gwiezdny pył");
        // tryby cząsteczek
        p("Crit", "Krytyk"); p("Stars", "Gwiazdy"); p("Sparks", "Iskry"); p("Hearts", "Serca"); p("Flames", "Płomienie");
        p("Souls", "Dusze"); p("Snow", "Śnieg"); p("Totem", "Totem"); p("Notes", "Nuty"); p("Cloud", "Chmury");
    }

    private Lang() {}

    public static String t(String s) { return M.getOrDefault(s, s); }
}
