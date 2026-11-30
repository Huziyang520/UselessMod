package com.sorrowmist.useless.content.recipe;

import com.sorrowmist.useless.core.component.OmniversalPatternData;
import com.sorrowmist.useless.core.component.UComponents;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 造化样板里记录的模具显示名，供界面搜索与外部检索共用。
 *
 * <p>只依赖样板组件，不解码配方，因此可以在没有配方索引时调用。</p>
 */
public final class OmniversalPatternMoldTerms {

    private OmniversalPatternMoldTerms() {
    }

    /** 一个已编码样板所需的模具名候选；不需要模具时为空。 */
    public static List<String> of(ItemStack encodedPattern) {
        OmniversalPatternData data = encodedPattern.get(UComponents.OMNIVERSAL_PATTERN_DATA.get());
        return data == null ? List.of() : of(data);
    }

    /** 已解码的样板元数据对应的模具名候选；不需要模具时为空。 */
    public static List<String> of(OmniversalPatternData data) {
        if (!data.requiresMold()) {
            return List.of();
        }
        List<String> terms = new ArrayList<>();
        Set<Integer> tagMoldSlots = new HashSet<>();
        data.moldTagInputSlots().forEach(slot -> tagMoldSlots.add(slot.moldSlot()));
        if (!data.displayMolds().isEmpty()) {
            for (int moldSlot = 0; moldSlot < data.displayMolds().size(); moldSlot++) {
                if (tagMoldSlots.contains(moldSlot)) {
                    continue;
                }
                terms.add(data.displayMolds().get(moldSlot).getDisplayName().getString());
            }
        } else if (!tagMoldSlots.contains(0)) {
            data.displayMold().map(key -> key.getDisplayName().getString()).ifPresent(terms::add);
        }
        data.moldTagInputSlots().stream()
                .map(slot -> "#" + slot.tag().location())
                .forEach(terms::add);
        return terms.stream().distinct().toList();
    }
}
