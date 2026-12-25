package fr.frostbreker.twentysix.common.compat;

import net.minecraft.tileentity.TileEntity;

import java.lang.reflect.Method;

/** The glowing signs of Caves and Cliffs Backport, when that mod is there. */
public final class GlowingSigns {
    private static final Method IS_GLOWING = find();

    private GlowingSigns() {
    }

    private static Method find() {
        try {
            return Class.forName("fr.frostbreker.cavesandcliffs.block.GlowingSign").getMethod("cavesandcliffs$isGlowing");
        } catch (ReflectiveOperationException absent) {
            return null; // the mod is not there, or has no such signs
        }
    }

    public static boolean isGlowing(TileEntity sign) {
        try {
            return IS_GLOWING != null && IS_GLOWING.getDeclaringClass().isInstance(sign) && (Boolean) IS_GLOWING.invoke(sign);
        } catch (ReflectiveOperationException broken) {
            return false;
        }
    }
}
