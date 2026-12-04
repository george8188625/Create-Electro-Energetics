package com.george_vi.electroenergetics;

import com.google.gson.*;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.stream.*;

import static org.assertj.core.api.Assertions.assertThat;

/** Для каждой сцены Ponder есть заголовок и тексты на английском и русском; у тегов есть название и описание. */
class PonderLangTest {
    private static JsonObject lang(String name) throws IOException {
        JsonObject out = new JsonObject();
        for (String root : List.of("src/main/resources", "src/generated/resources")) {
            Path p = Paths.get(root, "assets/electroenergetics/lang/" + name + ".json");
            if (Files.exists(p)) for (var e : JsonParser.parseString(Files.readString(p)).getAsJsonObject().entrySet()) out.add(e.getKey(), e.getValue());
        }
        return out;
    }

    private static Map<String, Integer> scenesWithTextCount() throws IOException {
        Map<String, Integer> result = new TreeMap<>();
        Pattern title = Pattern.compile("scene\\.title\\(\"([a-z0-9_]+)\"");
        try (Stream<Path> s = Files.list(Paths.get("src/main/java/com/george_vi/electroenergetics/ponder"))) {
            for (Path p : s.filter(x -> x.toString().endsWith("Scenes.java")).toList()) {
                String src = Files.readString(p);
                Matcher m = title.matcher(src);
                List<int[]> spans = new ArrayList<>();
                List<String> ids = new ArrayList<>();
                while (m.find()) { spans.add(new int[]{m.start()}); ids.add(m.group(1)); }
                for (int i = 0; i < ids.size(); i++) {
                    int end = i + 1 < ids.size() ? spans.get(i + 1)[0] : src.length();
                    String body = src.substring(spans.get(i)[0], end);
                    int texts = (int) Pattern.compile("\\.text\\(").matcher(body).results().count();
                    result.put(ids.get(i), texts);
                }
            }
        }
        return result;
    }

    @Test
    void everySceneHasHeaderInEnglishAndRussian() throws IOException {
        JsonObject en = lang("en_us"), ru = lang("ru_ru");
        List<String> missing = new ArrayList<>();
        for (String id : scenesWithTextCount().keySet()) {
            String key = "electroenergetics.ponder." + id + ".header";
            if (!en.has(key)) missing.add("en " + key);
            if (!ru.has(key)) missing.add("ru " + key);
        }
        assertThat(missing).isEmpty();
    }

    @Test
    void everySceneHasAllTextsInEnglishAndRussian() throws IOException {
        JsonObject en = lang("en_us"), ru = lang("ru_ru");
        List<String> missing = new ArrayList<>();
        for (var e : scenesWithTextCount().entrySet())
            for (int i = 1; i <= e.getValue(); i++) {
                String key = "electroenergetics.ponder." + e.getKey() + ".text_" + i;
                if (!en.has(key)) missing.add("en " + key);
                if (!ru.has(key)) missing.add("ru " + key);
            }
        assertThat(missing).as("тексты сцен без перевода").isEmpty();
    }

    @Test
    void everyPonderTagHasTitleAndDescription() throws IOException {
        JsonObject en = lang("en_us"), ru = lang("ru_ru");
        String src = Files.readString(Paths.get("src/main/java/com/george_vi/electroenergetics/ponder/CEEPonderPlugin.java"));
        Matcher m = Pattern.compile("registerTag\\(CreateElectroEnergetics\\.rl\\(\"([a-z_]+)\"\\)").matcher(src);
        List<String> missing = new ArrayList<>();
        while (m.find()) for (String suffix : List.of("", ".description"))
            for (var l : Map.of("en", en, "ru", ru).entrySet()) {
                String key = "electroenergetics.ponder.tag." + m.group(1) + suffix;
                if (!l.getValue().has(key)) missing.add(l.getKey() + " " + key);
            }
        assertThat(missing).isEmpty();
    }
}
