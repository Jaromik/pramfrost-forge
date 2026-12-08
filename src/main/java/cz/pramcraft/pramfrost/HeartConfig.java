package cz.pramcraft.pramfrost;

import com.google.gson.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/** Jednoduchý JSON config pro Jarní srdce: config/pramfrost-heart.json (načte se při startu). */
public final class HeartConfig {
    private static final Logger LOG = LoggerFactory.getLogger("pramfrost");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    public static int[] tierRadius = {16, 32, 48};
    public static int warmthStrength = 10;     // 1–10, jako „Hearth Effect Strength“ v Cold Sweat
    public static boolean meltSnow = true;
    public static int columnsPerTick = 64;
    public static List<String> corner = List.of("minecraft:diamond_block");
    public static List<String> edge = List.of("pramfrost:ember_block");
    public static List<String> inner = List.of("pramfrost:ice_crystal_block");

    private static Set<Block> cornerB, edgeB, innerB;

    public static void load() {
        Path p = FMLPaths.CONFIGDIR.get().resolve("pramfrost-heart.json");
        try {
            if (Files.exists(p)) {
                JsonObject o = JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
                if (o.has("tierRadius")) {
                    JsonArray a = o.getAsJsonArray("tierRadius");
                    int[] r = new int[a.size()];
                    for (int i = 0; i < r.length; i++) r[i] = Math.max(1, Math.min(256, a.get(i).getAsInt()));
                    if (r.length > 0) tierRadius = r;
                }
                if (o.has("warmthStrength")) warmthStrength = Math.max(0, Math.min(10, o.get("warmthStrength").getAsInt()));
                if (o.has("meltSnow")) meltSnow = o.get("meltSnow").getAsBoolean();
                if (o.has("columnsPerTick")) columnsPerTick = Math.max(1, Math.min(4096, o.get("columnsPerTick").getAsInt()));
                if (o.has("pattern")) {
                    JsonObject pt = o.getAsJsonObject("pattern");
                    if (pt.has("corner")) corner = list(pt.get("corner"));
                    if (pt.has("edge")) edge = list(pt.get("edge"));
                    if (pt.has("inner")) inner = list(pt.get("inner"));
                }
            }
            write(p); // doplní chybějící klíče a komentář
        } catch (Exception e) {
            LOG.error("[pramfrost] Nelze načíst {}: {} – používám výchozí hodnoty", p, e.toString());
        }
        cornerB = null;
    }

    private static List<String> list(JsonElement e) {
        List<String> l = new ArrayList<>();
        if (e.isJsonArray()) e.getAsJsonArray().forEach(x -> l.add(x.getAsString()));
        else l.add(e.getAsString());
        return l;
    }

    private static void write(Path p) throws Exception {
        JsonObject o = new JsonObject();
        o.addProperty("_info", "Jarni srdce (Heart of Spring). tierRadius = okruh pro 1., 2., 3. ... vrstvu pyramidy (pridanim cisla pribude dalsi vrstva). "
            + "warmthStrength 0-10 (sila tepla, 10 = jako plne rozehraty hearth). columnsPerTick = rychlost rozpousteni snehu. "
            + "pattern = jake bloky musi byt v rozich, na okrajich a uvnitr kazde vrstvy. Zmeny plati po restartu serveru.");
        JsonArray r = new JsonArray(); for (int v : tierRadius) r.add(v); o.add("tierRadius", r);
        o.addProperty("warmthStrength", warmthStrength);
        o.addProperty("meltSnow", meltSnow);
        o.addProperty("columnsPerTick", columnsPerTick);
        JsonObject pt = new JsonObject();
        pt.add("corner", arr(corner)); pt.add("edge", arr(edge)); pt.add("inner", arr(inner));
        o.add("pattern", pt);
        Files.createDirectories(p.getParent());
        Files.writeString(p, GSON.toJson(o), StandardCharsets.UTF_8);
    }
    private static JsonArray arr(List<String> l) { JsonArray a = new JsonArray(); l.forEach(a::add); return a; }

    private static Set<Block> resolve(List<String> ids) {
        Set<Block> s = new HashSet<>();
        for (String id : ids) {
            ResourceLocation rl = ResourceLocation.tryParse(id);
            if (rl != null && BuiltInRegistries.BLOCK.containsKey(rl)) s.add(BuiltInRegistries.BLOCK.get(rl));
            else LOG.warn("[pramfrost] Neznámý blok v pramfrost-heart.json: {}", id);
        }
        return s;
    }
    private static void ensure() {
        if (cornerB == null) { cornerB = resolve(corner); edgeB = resolve(edge); innerB = resolve(inner); }
    }
    public static boolean isCorner(BlockState s) { ensure(); return cornerB.contains(s.getBlock()); }
    public static boolean isEdge(BlockState s) { ensure(); return edgeB.contains(s.getBlock()); }
    public static boolean isInner(BlockState s) { ensure(); return innerB.contains(s.getBlock()); }
}
