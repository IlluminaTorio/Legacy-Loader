package com.legacybridge.client;

import net.minecraft.client.render.item.model.ItemModelDispatcher;
import net.minecraft.client.render.item.model.ItemModelStandard;
import org.useless.dragonfly.DisplayPos;

public final class LegacyItemModelPoses73 {
    private LegacyItemModelPoses73() {}
    public interface State {
        void legacybridge$full3D73();
        void legacybridge$rotate73();
        boolean legacybridge$isFull3D73();
        boolean legacybridge$shouldRotate73();
    }
    public static ItemModelStandard legacyFull3D(ItemModelStandard model){
        State state=(State)model;state.legacybridge$full3D73();
        return state.legacybridge$shouldRotate73()?fishingRod(model):handheld(model);
    }
    public static ItemModelStandard legacyRotate(ItemModelStandard model){
        State state=(State)model;state.legacybridge$rotate73();
        return state.legacybridge$isFull3D73()?fishingRod(model):model;
    }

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
