package cz.pramcraft.pramfrost;

import net.minecraft.advancements.Advancement;
import net.minecraft.server.level.ServerPlayer;

/** Udělování achievementů, které nejdou vyjádřit čistě JSONem (kritérium "done" s triggerem impossible). */
public final class Adv {
    private Adv() {}

    static Advancement get(ServerPlayer p, String name) {
        return p.server.getAdvancements().getAdvancement(PramFrost.id(name));
    }

    public static boolean has(ServerPlayer p, String name) {
        Advancement a = get(p, name);
        return a == null || p.getAdvancements().getOrStartProgress(a).isDone();
    }

    public static void award(ServerPlayer p, String name) {
        Advancement a = get(p, name);
        if (a != null) p.getAdvancements().award(a, "done");
    }
}
