package dev.oxygenpopul;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;

public final class MekanismOxidizerSupport {
    private static final Set<ResourceLocation> ACCEPTED_OXIDIZER_IDS = Set.of(
            ResourceLocation.fromNamespaceAndPath("createpropulsion", "oxidizer"),
            ResourceLocation.fromNamespaceAndPath("createpropulsion", "flowing_oxidizer"),
            ResourceLocation.fromNamespaceAndPath("mekanism", "oxygen"),
            ResourceLocation.fromNamespaceAndPath("mekanism", "flowing_oxygen")
    );

    private static final Predicate<FluidStack> OXIDIZER_VALIDATOR = MekanismOxidizerSupport::isAcceptedOxidizer;

    private MekanismOxidizerSupport() {
    }

    public static boolean isAcceptedOxidizer(FluidStack stack) {
        return !stack.isEmpty()
                && ACCEPTED_OXIDIZER_IDS.contains(BuiltInRegistries.FLUID.getKey(stack.getFluid()));
    }

    /**
     * Installs the validator on the multiblock oxidizer tank's primary handler.
     * Called at the end of ThrusterBlockEntity#addBehaviours with that thruster as the argument.
     */
    public static void installOxidizerValidator(Object thrusterBlockEntity) {
        try {
            Field tankField = thrusterBlockEntity.getClass().getField("oxidizerTank");
            Object tankBehaviour = tankField.get(thrusterBlockEntity);
            if (tankBehaviour == null) {
                return;
            }

            Object tank = tankBehaviour.getClass().getMethod("getPrimaryHandler").invoke(tankBehaviour);
            Method setValidator = tank.getClass().getMethod("setValidator", Predicate.class);
            setValidator.invoke(tank, OXIDIZER_VALIDATOR);
        } catch (ReflectiveOperationException | SecurityException exception) {
            throw new IllegalStateException(
                    "oxygen_popul could not install its oxidizer validator; "
                            + "install Create Propulsion: Simulated 2.2 for Minecraft 1.21.1.",
                    exception
            );
        }
    }
}

