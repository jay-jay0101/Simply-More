package net.rosemarythyme.simplymore.client.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.rosemarythyme.simplymore.client.util.HudUtils;
import net.rosemarythyme.simplymore.entity.GemstoneEntity;
import net.rosemarythyme.simplymore.item.uniques.EarthshatterItem;
import net.rosemarythyme.simplymore.util.SummonUtils;

import java.util.List;

public class EarthshatterHud extends AbstractCounterHudOverlay<List<EarthshatterItem.GemType>> {

    public EarthshatterHud(String translationKey, int borderColor, int textColor) {
        super(translationKey, borderColor, 0x0, textColor);
    }

    @Override
    public void renderHudOverlay(DrawContext context, ItemStack stack, ClientPlayerEntity player, RenderTickCounter tickCounter) {
        List<EarthshatterItem.GemType> gems = HudUtils.getCache(this, stack, player);
        List<Integer> colours = gems.stream().map(gem -> gem.color).toList();

        HudUtils.renderMulticolouredSquares(context, EarthshatterItem.SETTINGS.maximumGemstones, borderColor, colours);

        TextRenderer renderer = MinecraftClient.getInstance().textRenderer;
        Text text = Text.translatable(translationKey);

        int width = renderer.getWidth(text);
        context.drawText(renderer, text, -width/2, -15, textColor, true);
    }

    @Override
    public List<EarthshatterItem.GemType> getHudData(ItemStack stack, ClientPlayerEntity player) {
        return SummonUtils.getOwnedAbilities(player, GemstoneEntity.class).stream().map(GemstoneEntity::getGemType).toList();
    }
}
