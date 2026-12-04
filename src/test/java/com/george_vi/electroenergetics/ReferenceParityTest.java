package com.george_vi.electroenergetics;

import com.google.gson.*;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Дифференциальный тест против эталона: снимок ресурсов оригинального мода (NeoForge 1.21.1, EE 1.1.4)
 * лежит в src/test/resources/reference. Порт обязан сохранить весь контент, кроме явно перечисленных исключений.
 */
class ReferenceParityTest {
    private static final Path ROOT = Paths.get("").toAbsolutePath();
    private static final List<Path> RESOURCE_ROOTS = List.of(ROOT.resolve("src/main/resources"), ROOT.resolve("src/generated/resources"));

    /** Намеренные отличия порта (см. PORT_26_2.md). */
    private static final Set<String> INTENTIONAL_REMOVALS = Set.of(
            "data/electroenergetics/recipe/compacting/plant_oil.json" // заменено на crushing seed_meal + mixing
    );

    private static List<String> ref(String name) throws IOException {
        return Files.readAllLines(Paths.get("src/test/resources/reference/" + name)).stream().filter(s -> !s.isBlank()).toList();
    }

    private static boolean existsInPort(String rel) {
        return RESOURCE_ROOTS.stream().anyMatch(r -> Files.exists(r.resolve(rel)));
    }

    @Test
    void everyOldResourceFileStillExists() throws IOException {
        List<String> missing = ref("old_1_21_1_files.txt").stream()
                .filter(f -> !INTENTIONAL_REMOVALS.contains(f))
                .filter(f -> !f.endsWith("/lang/en_us.json")) // ключи сверяются отдельно ниже
                .filter(f -> !existsInPort(f)).toList();
        assertThat(missing).as("ресурсы оригинала, потерянные при порте").isEmpty();
    }

    @Test
    void everyOldLangKeyIsTranslated() throws IOException {
        JsonObject lang = new JsonObject();
        for (Path r : RESOURCE_ROOTS) {
            Path p = r.resolve("assets/electroenergetics/lang/en_us.json");
            if (Files.exists(p)) {
                JsonObject o = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
                for (var e : o.entrySet()) lang.add(e.getKey(), e.getValue());
            }
        }
        JsonObject finalLang = lang;
        List<String> missing = ref("old_en_us_keys.txt").stream().filter(k -> !finalLang.has(k)).toList();
        assertThat(missing).as("ключи перевода оригинала, отсутствующие в порте").isEmpty();
    }

    @Test
    void craftingRecipesProduceSameResults() throws IOException {
        List<String> diffs = new ArrayList<>();
        for (String line : ref("old_crafting_results.txt")) {
            String name = line.substring(0, line.indexOf('='));
            String expect = line.substring(line.indexOf('=') + 1);
            Path found = null;
            for (Path r : RESOURCE_ROOTS) {
                Path p = r.resolve("data/electroenergetics/recipe/crafting/" + name + ".json");
                if (Files.exists(p)) { found = p; break; }
            }
            if (found == null) { diffs.add(name + ": нет рецепта"); continue; }
            JsonObject o = JsonParser.parseString(Files.readString(found)).getAsJsonObject();
            JsonElement res = o.get("result");
            String id; int count = 1;
            if (res.isJsonObject()) {
                JsonObject ro = res.getAsJsonObject();
                id = ro.has("id") ? ro.get("id").getAsString() : ro.get("item").getAsString();
                if (ro.has("count")) count = ro.get("count").getAsInt();
            } else id = res.getAsString();
            String actual = id + "x" + count;
            if (!actual.equals(expect)) diffs.add(name + ": ожидалось " + expect + ", получено " + actual);
        }
        assertThat(diffs).as("рецепты, чей результат отличается от оригинала").isEmpty();
    }

    /** Блоки, реально размещённые на живом эталонном сервере 1.21.1 (96 шт.): у каждого должен быть blockstate в порте. */
    @Test
    void everyLivePlaceableOldBlockHasBlockstate() throws IOException {
        List<String> missing = ref("old_live_placeable_blocks.txt").stream()
                .filter(b -> !existsInPort("assets/electroenergetics/blockstates/" + b + ".json")).toList();
        assertThat(missing).isEmpty();
    }

    @Test
    void everyJsonResourceParses() throws IOException {
        List<String> bad = new ArrayList<>();
        for (Path r : RESOURCE_ROOTS) {
            if (!Files.exists(r)) continue;
            try (Stream<Path> s = Files.walk(r)) {
                for (Path p : s.filter(x -> x.toString().endsWith(".json") || x.toString().endsWith(".mcmeta")).toList()) {
                    try { JsonParser.parseString(Files.readString(p)); } catch (Exception e) { bad.add(r.relativize(p) + ": " + e.getMessage()); }
                }
            }
        }
        assertThat(bad).isEmpty();
    }
}
