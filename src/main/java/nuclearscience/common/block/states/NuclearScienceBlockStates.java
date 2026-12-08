package nuclearscience.common.block.states;

import net.minecraft.world.level.block.state.properties.EnumProperty;
import nuclearscience.common.block.states.facing.FacingDirection;
import nuclearscience.common.block.states.facing.FacingDirectionProperty;

public class NuclearScienceBlockStates {

    public static void init() {

    }

    public static final EnumProperty<FacingDirection> FACINGDIRECTION = FacingDirectionProperty.create("side",
	    FacingDirection.values());

}
