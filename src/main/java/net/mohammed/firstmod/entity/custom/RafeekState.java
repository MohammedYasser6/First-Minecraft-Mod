package net.mohammed.firstmod.entity.custom;

// The steps of the boss fight, in order
public enum RafeekState {
    ARMORED,   // Phase 1: stone armor and fists
    DRAWING,   // Short break: the armor shatters while he draws his staff. Can't be hurt
    MAGUS,     // Phase 2: staff powers
    SHIELDED,  // Phase 3: floats behind a shield until all crystals are broken
    STUNNED,   // The shield broke: he lies down and takes double damage
    FINAL;     // Last stand: faster, with combined powers

    public static RafeekState byId(int id) {
        return values()[Math.floorMod(id, values().length)];
    }
}
