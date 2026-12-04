package com.george_vi.electroenergetics;

import com.google.gson.*;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

import static org.assertj.core.api.Assertions.assertThat;

/** У каждой страницы «Описание» в JEI есть текст на английском и русском. */
class JeiLangTest {
    private static JsonObject lang(String name) throws IOException {
        JsonObject out = new JsonObject();
        for (String root : List.of("src/main/resources", "src/generated/resources")) {
            Path p = Paths.get(root, "assets/electroenergetics/lang/" + name + ".json");
            if (Files.exists(p)) for (var e : JsonParser.parseString(Files.readString(p)).getAsJsonObject().entrySet()) out.add(e.getKey(), e.getValue());
        }
        return out;
    }

    @Test
    void everyJeiInfoPageIsTranslated() throws IOException {
        String src = Files.readString(Paths.get("src/main/java/com/george_vi/electroenergetics/compat/CEEJEI.java"));
        Set<String> keys = new TreeSet<>(List.of("ponder_hint"));
        Matcher m = Pattern.compile("info\\(registration, [^;]*?\"([a-z_0-9]+)\"\\);").matcher(src);
        while (m.find()) keys.add(m.group(1));
        assertThat(keys.size()).isGreaterThan(15);
        JsonObject en = lang("en_us"), ru = lang("ru_ru");
        List<String> missing = new ArrayList<>();
        for (String k : keys) for (var l : Map.of("en", en, "ru", ru).entrySet())
            if (!l.getValue().has("electroenergetics.jei.info." + k)) missing.add(l.getKey() + " " + k);
        assertThat(missing).isEmpty();
    }
}
