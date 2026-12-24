package com.legacybridge.client;

import net.minecraft.client.render.item.model.ItemModelDispatcher;
import net.minecraft.client.render.item.model.ItemModelStandard;
import org.useless.dragonfly.DisplayPos;

public final class LegacyItemModelPoses73 {
    private LegacyItemModelPoses73() {}

    public static ItemModelStandard handheld(ItemModelStandard model) {
        return model
                .setDisplayPos(DisplayPos.FIRST_PERSON_RIGHT_HAND, ItemModelDispatcher.HANDHELD_FIRST_PERSON_RIGHT_HAND)
                .setDisplayPos(DisplayPos.FIRST_PERSON_LEFT_HAND, ItemModelDispatcher.HANDHELD_FIRST_PERSON_LEFT_HAND)
                .setDisplayPos(DisplayPos.THIRD_PERSON_RIGHT_HAND, ItemModelDispatcher.HANDHELD_THIRD_PERSON_RIGHT_HAND)
                .setDisplayPos(DisplayPos.THIRD_PERSON_LEFT_HAND, ItemModelDispatcher.HANDHELD_THIRD_PERSON_LEFT_HAND);
    }

    public static ItemModelStandard fishingRod(ItemModelStandard model) {
        return model
                .setDisplayPos(DisplayPos.FIRST_PERSON_RIGHT_HAND, ItemModelDispatcher.HANDHELD_ROD_FIRST_PERSON_RIGHT_HAND)
                .setDisplayPos(DisplayPos.FIRST_PERSON_LEFT_HAND, ItemModelDispatcher.HANDHELD_ROD_FIRST_PERSON_LEFT_HAND)
                .setDisplayPos(DisplayPos.THIRD_PERSON_RIGHT_HAND, ItemModelDispatcher.HANDHELD_ROD_THIRD_PERSON_RIGHT_HAND)
                .setDisplayPos(DisplayPos.THIRD_PERSON_LEFT_HAND, ItemModelDispatcher.HANDHELD_ROD_THIRD_PERSON_LEFT_HAND);
    }
}
