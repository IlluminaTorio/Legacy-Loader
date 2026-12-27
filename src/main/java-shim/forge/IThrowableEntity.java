package forge;
import net.minecraft.core.entity.Entity;

public interface IThrowableEntity {
    Entity getThrower();
    void setThrower(Entity thrower);
}
