package brcomkassin.dungeonWeapons.ability;

import brcomkassin.dungeonWeapons.context.AbilityContext;

public abstract class WeaponAbility {

    public abstract void execute(AbilityContext abilityContext);

    public abstract String getId();

    public abstract String getDisplayName();

    public boolean requiresRightClick() {
        return true;
    }

    public boolean requiresTarget() {
        return false;
    }

    @Override
    public final String toString() {
        return getDisplayName();
    }

    public long cooldown() {
        return 3;
    }

    public double damage() {
        return 5;
    }

}
