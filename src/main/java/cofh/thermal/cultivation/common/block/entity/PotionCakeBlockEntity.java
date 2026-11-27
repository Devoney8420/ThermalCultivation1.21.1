package cofh.thermal.cultivation.common.block.entity;

import cofh.lib.util.helpers.StackData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

import static cofh.lib.util.constants.NBTTags.TAG_POTION;
import static cofh.thermal.cultivation.init.registries.TCulBlockEntities.POTION_CAKE_TILE;

public class PotionCakeBlockEntity extends BlockEntity {

    private static final String POTION_CONTENTS_TAG = "PotionContents";
    private PotionContents contents = PotionContents.EMPTY;

    public PotionCakeBlockEntity(BlockPos pos, BlockState state) {

        super(POTION_CAKE_TILE.get(), pos, state);
    }

    public void setPotionContents(PotionContents contents) {

        this.contents = contents;
        setChanged();
        if (level != null && !level.isClientSide()) {
            var state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, 3);
        }
    }

    public void applyEffects(Player player) {

        for (MobEffectInstance effect : contents.getAllEffects()) {
            if (effect.getEffect().value().isInstantenous()) {
                effect.getEffect().value().applyInstantenousEffect(null, null, player, effect.getAmplifier(), 0.5D);
            } else {
                int duration = effect.isInfiniteDuration() ? effect.getDuration() : Math.max(1, effect.getDuration() / 4);
                MobEffectInstance potion = new MobEffectInstance(effect.getEffect(), duration, effect.getAmplifier(), effect.isAmbient(), effect.isVisible(), effect.showIcon());
                player.addEffect(potion);
            }
        }
    }

    public int getColor() {

        return contents.hasEffects() || contents.customColor().isPresent() ? contents.getColor() : 0xF800F8;
    }

    public ItemStack createItemStackTag(ItemStack stack) {

        if (!PotionContents.EMPTY.equals(contents)) {
            stack.set(DataComponents.POTION_CONTENTS, contents);
        }

        return stack;
    }

    // region NETWORK
    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {

        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {

        return saveWithoutMetadata(registries);
    }
    // endregion

    // region NBT
    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {

        super.loadAdditional(nbt, registries);

        contents = PotionContents.EMPTY;
        if (nbt.contains(POTION_CONTENTS_TAG)) {
            contents = PotionContents.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE),
                    nbt.get(POTION_CONTENTS_TAG)).result().orElse(PotionContents.EMPTY);
        } else if (nbt.contains(TAG_POTION, CompoundTag.TAG_COMPOUND)) {
            CompoundTag legacyPotion = new CompoundTag();
            legacyPotion.putString("id", "minecraft:potion");
            legacyPotion.putByte("Count", (byte) 1);
            legacyPotion.put("tag", nbt.getCompound(TAG_POTION));
            contents = StackData.readItem(registries, legacyPotion).getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {

        super.saveAdditional(nbt, registries);

        if (!PotionContents.EMPTY.equals(contents)) {
            nbt.put(POTION_CONTENTS_TAG, PotionContents.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), contents).getOrThrow());
        }
    }
    // endregion
}
