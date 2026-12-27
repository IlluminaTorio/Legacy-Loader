package forge.oredict;
import net.minecraft.src.*;
public class ShapelessOreRecipe extends OreRecipe {
    public ShapelessOreRecipe(ItemStack output,Object... inputs) {super(false,output,inputs);}
    public ShapelessOreRecipe(Item output,Object... inputs) {this(new ItemStack(output),inputs);}
    public ShapelessOreRecipe(Block output,Object... inputs) {this(new ItemStack(output),inputs);}
}
