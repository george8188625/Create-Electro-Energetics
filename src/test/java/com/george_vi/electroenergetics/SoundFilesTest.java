package com.george_vi.electroenergetics;

import com.google.gson.*;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

/** Все звуки из sounds.json имеют файлы. Исключение — два файла, которых нет и в оригинале 1.21.1. */
class SoundFilesTest {
    private static final Set<String> MISSING_IN_ORIGINAL = Set.of("train/gto/p7", "train/gto/p11");
    private static final List<Path> ROOTS = List.of(Paths.get("src/main/resources"), Paths.get("src/generated/resources"));

    @Test
    void everySoundFileExistsExceptKnownOriginalGaps() throws IOException {
        JsonObject sounds = JsonParser.parseString(Files.readString(Paths.get("src/main/resources/assets/electroenergetics/sounds.json"))).getAsJsonObject();
        List<String> missing = new ArrayList<>();
        for (var ev : sounds.entrySet())
            for (JsonElement s : ev.getValue().getAsJsonObject().getAsJsonArray("sounds")) {
                String name = s.isJsonObject() ? s.getAsJsonObject().get("name").getAsString() : s.getAsString();
                if (name.contains(":") && !name.startsWith("electroenergetics:")) continue;
                String n = name.replace("electroenergetics:", "");
                boolean exists = ROOTS.stream().anyMatch(r -> Files.exists(r.resolve("assets/electroenergetics/sounds/" + n + ".ogg")));
                if (!exists && !MISSING_IN_ORIGINAL.contains(n)) missing.add(ev.getKey() + " -> " + n);
            }
        assertThat(missing).isEmpty();
    }

    @Test
    void knownGapsAreAlsoMissingInTheOriginalMod() throws IOException {
        List<String> old = Files.readAllLines(Paths.get("src/test/resources/reference/old_1_21_1_files.txt"));
        for (String gap : MISSING_IN_ORIGINAL)
            assertThat(old).as("в оригинале есть файл " + gap + ", значит это потеря порта").doesNotContain("assets/electroenergetics/sounds/" + gap + ".ogg");
    }
}
