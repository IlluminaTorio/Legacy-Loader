package forge.oredict;
import net.minecraft.src.*;
public class ShapedOreRecipe extends OreRecipe {
    public ShapedOreRecipe setMirrored(boolean enabled) {mirrored=enabled;return this;}
    public ShapedOreRecipe(ItemStack output,Object... inputs) {super(true,output,inputs);}
    public ShapedOreRecipe(Item output,Object... inputs) {this(new ItemStack(output),inputs);}
    public ShapedOreRecipe(Block output,Object... inputs) {this(new ItemStack(output),inputs);}
}
