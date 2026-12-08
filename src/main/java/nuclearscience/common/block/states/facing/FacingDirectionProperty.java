package nuclearscience.common.block.states.facing;

import java.util.Arrays;
import java.util.Collection;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.google.common.collect.Lists;

import net.minecraft.world.level.block.state.properties.EnumProperty;

// 1.21.4: EnumProperty became final with a private constructor, so it can no longer be
// extended. These factories now delegate to EnumProperty.create(...) and hand back the
// vanilla property type directly.
public final class FacingDirectionProperty {

    private FacingDirectionProperty() {
    }

    public static EnumProperty<FacingDirection> create(String name, Predicate<FacingDirection> filter) {
	return create(name, Arrays.stream(FacingDirection.values()).filter(filter).collect(Collectors.toList()));
    }

    public static EnumProperty<FacingDirection> create(String name, FacingDirection... directions) {
	return create(name, Lists.newArrayList(directions));
    }

    public static EnumProperty<FacingDirection> create(String name, Collection<FacingDirection> values) {
	return EnumProperty.create(name, FacingDirection.class, Lists.newArrayList(values));
    }
}
