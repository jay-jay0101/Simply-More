package net.rosemarythyme.simplymore.screen;

import dev.architectury.networking.NetworkManager;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.Registries;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.Identifier;
import net.rosemarythyme.simplymore.item.ReformingRemnantItem;
import net.rosemarythyme.simplymore.networking.c2s.C2STransformRemnantPacket;
import net.rosemarythyme.simplymore.registry.ScreenHandlerRegistry;

import java.util.List;

public class ReformingScreenHandler extends ScreenHandler {
    public final Identifier block;
    public final List<Identifier> choices;
    public final boolean isMainHand;
    public int index = 0;

    public ReformingScreenHandler(int syncId, PlayerInventory ignored, PacketByteBuf buf) {
        this(syncId, buf.readIdentifier(), buf.readBoolean());
    }

    public ReformingScreenHandler(int syncId, Identifier block, boolean isMainHand) {
        super(ScreenHandlerRegistry.REFORM.get(), syncId);
        this.block = block;
        this.choices = ReformingRemnantItem.getUniques(block);
        this.isMainHand = isMainHand;
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return true;
    }

    public void next(ButtonWidget ignored) {
        if(choices.isEmpty()) return;
        index = Math.abs(++index) % choices.size();
    }

    public void prev(ButtonWidget ignored) {
        if(choices.isEmpty()) return;
        index = Math.abs(--index) % choices.size();
    }

    public void accept() {
        if(choices.isEmpty()) return;

        Identifier item = choices.get(index);
        NetworkManager.sendToServer(new C2STransformRemnantPacket(item, isMainHand));
    }

    public ItemStack getStack() {
        if(this.index < 0) return ItemStack.EMPTY;
        if(this.index >= choices.size()) return ItemStack.EMPTY;

        Item item = Registries.ITEM.get(choices.get(index));
        return new ItemStack(item);
    }
}