package com.sorrowmist.useless.content.blockentities;

import com.sorrowmist.useless.init.ModTags;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.function.IntConsumer;

/**
 * 支持高堆叠数量的 ItemStackHandler
 * 允许槽位堆叠数量达到 Integer.MAX_VALUE（约21亿）
 */
public class HighStackItemStackHandler extends ItemStackHandler {
    // NBT常量
    private static final String TAG_ITEMS = "Items";
    private static final String TAG_SLOT = "Slot";
    private static final String TAG_COUNT = "RealCount";
    private static final String TAG_STACK = "Stack";

    // 槽位常量
    private final int moldSlot;
    private final int catalystSlot;
    private final int inputSlotsStart;
    private final int inputSlotsCount;
    private final int patternSlotsStart;
    private final int patternSlotsEnd;

    // 回调接口
    private final Runnable onChangedCallback;
    private final IntConsumer onMoldSlotChanged;
    private final IntConsumer onInputOrCatalystChanged;
    private final IntConsumer onPatternSlotChanged;

    /**
     * 创建高堆叠物品处理器
     *
     * @param size                   槽位数量
     * @param moldSlot               模具槽位索引
     * @param catalystSlot           催化剂槽位索引
     * @param inputSlotsStart        输入槽位起始索引
     * @param inputSlotsCount        输入槽位数量
     * @param patternSlotsStart      样板槽位起始索引
     * @param patternSlotsEnd        样板槽位结束索引
     * @param onChangedCallback      数据变化回调
     * @param onMoldSlotChanged      模具槽位变化回调
     * @param onInputOrCatalystChanged 输入或催化剂槽位变化回调
     * @param onPatternSlotChanged   样板槽位变化回调
     */
    public HighStackItemStackHandler(int size, int moldSlot, int catalystSlot,
                                     int inputSlotsStart, int inputSlotsCount,
                                     int patternSlotsStart, int patternSlotsEnd,
                                     Runnable onChangedCallback,
                                     IntConsumer onMoldSlotChanged,
                                     IntConsumer onInputOrCatalystChanged,
                                     IntConsumer onPatternSlotChanged) {
        super(size);
        this.moldSlot = moldSlot;
        this.catalystSlot = catalystSlot;
        this.inputSlotsStart = inputSlotsStart;
        this.inputSlotsCount = inputSlotsCount;
        this.patternSlotsStart = patternSlotsStart;
        this.patternSlotsEnd = patternSlotsEnd;
        this.onChangedCallback = onChangedCallback;
        this.onMoldSlotChanged = onMoldSlotChanged;
        this.onInputOrCatalystChanged = onInputOrCatalystChanged;
        this.onPatternSlotChanged = onPatternSlotChanged;
    }

    @Override
    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        // 处理模具重定向
        if (stack.is(ModTags.MOLDS) && slot != moldSlot) {
            ItemStack moldSlotStack = this.getStackInSlot(moldSlot);
            if (moldSlotStack.isEmpty()) {
                return this.insertItem(moldSlot, stack, simulate);
            }
        }

        // 验证槽位和物品有效性
        if (slot < 0 || slot >= this.stacks.size() || !this.isItemValid(slot, stack)) {
            return stack;
        }

        ItemStack existing = this.stacks.get(slot);
        int limit = this.getSlotLimit(slot);

        // 检查是否可以合并
        if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(existing, stack)) {
            return stack;
        }

        // 计算可以插入的数量（不受物品默认maxStackSize限制）
        int currentCount = existing.isEmpty() ? 0 : existing.getCount();
        int canInsert = limit - currentCount;

        if (canInsert <= 0) {
            return stack;
        }

        int toInsert = Math.min(stack.getCount(), canInsert);

        if (!simulate) {
            if (existing.isEmpty()) {
                this.stacks.set(slot, stack.copyWithCount(currentCount + toInsert));
            } else {
                existing.grow(toInsert);
            }
            this.onContentsChanged(slot);
        }

        if (toInsert >= stack.getCount()) {
            return ItemStack.EMPTY;
        }

        return stack.copyWithCount(stack.getCount() - toInsert);
    }

    @Override
    public int getSlotLimit(int slot) {
        return slot == moldSlot ? 1 : Integer.MAX_VALUE;
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return slot == catalystSlot ? stack.is(ModTags.CATALYSTS) : super.isItemValid(slot, stack);
    }

    /**
     * 自定义序列化方法，支持超过99的堆叠数量
     */
    @Override
    public void serialize(ValueOutput out) {
        ValueOutput.ValueOutputList itemsTag = out.childrenList(TAG_ITEMS);

        for (int i = 0; i < this.stacks.size(); i++) {
            ItemStack stack = this.stacks.get(i);
            if (!stack.isEmpty()) {
                ValueOutput itemTag = itemsTag.addChild();
                itemTag.putByte(TAG_SLOT, (byte) i);
                itemTag.store(TAG_STACK, ItemStack.CODEC, stack.copyWithCount(1));
                itemTag.putInt(TAG_COUNT, stack.getCount());
            }
        }
    }

    /**
     * 自定义反序列化方法，支持超过99的堆叠数量
     */
    @Override
    public void deserialize(ValueInput in) {
        // 清空当前槽位
        Collections.fill(this.stacks, ItemStack.EMPTY);

        for (ValueInput itemTag : in.childrenListOrEmpty(TAG_ITEMS)) {
            int slot = itemTag.getByteOr(TAG_SLOT, (byte) 0) & 255;

            if (slot >= 0 && slot < this.stacks.size()) {
                ItemStack stack = this.deserializeStack(itemTag);
                if (!stack.isEmpty()) {
                    this.stacks.set(slot, stack);
                }
            }
        }

        this.onLoad();
    }

    private ItemStack deserializeStack(ValueInput itemTag) {
        ItemStack stack = itemTag.read(TAG_STACK, ItemStack.CODEC).orElse(ItemStack.EMPTY);
        if (stack.isEmpty()) {
            // 旧存档是扁平写法（id / components 直接挂在条目上）
            String itemId = itemTag.getStringOr("id", "");
            if (!itemId.isEmpty()) {
                Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(itemId));
                if (item != Items.AIR) {
                    stack = new ItemStack(item);
                    itemTag.read("components", DataComponentPatch.CODEC).ifPresent(stack::applyComponents);
                }
            }
        }

        if (!stack.isEmpty()) {
            stack.setCount(itemTag.getIntOr(TAG_COUNT, 1));
        }
        return stack;
    }

    @Override
    protected void onContentsChanged(int slot) {
        if (onChangedCallback != null) {
            onChangedCallback.run();
        }
        
        if (slot == moldSlot && onMoldSlotChanged != null) {
            onMoldSlotChanged.accept(slot);
        }
        
        boolean isInputSlot = slot >= inputSlotsStart && slot < inputSlotsStart + inputSlotsCount;
        boolean isRecipeAffectingSlot = isInputSlot || slot == moldSlot || slot == catalystSlot;
        if (isRecipeAffectingSlot && onInputOrCatalystChanged != null) {
            onInputOrCatalystChanged.accept(slot);
        }
        
        // 当样板槽位变化时，更新样板列表
        if (slot >= patternSlotsStart && slot <= patternSlotsEnd && onPatternSlotChanged != null) {
            onPatternSlotChanged.accept(slot);
        }
    }
}
