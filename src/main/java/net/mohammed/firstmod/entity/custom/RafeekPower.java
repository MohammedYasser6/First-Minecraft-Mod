package net.mohammed.firstmod.entity.custom;

// Every special attack. Times are in ticks (20 ticks = 1 second)
public enum RafeekPower {
    QUAKE(38),     // Leaps up and sends out a shockwave. Jump over it
    BOULDER(30),   // Rips a rock out of the ground and throws it
    BOLTS(44),     // Fires homing Magus Bolts. They can be hit back
    STORM(50),     // Marks circles on the ground, then lightning strikes them
    PRISON(32),    // Sends out a ring that freezes players. Jump over it
    BLINK(16);     // Teleports next to a target that tries to hide

    private final int duration;

    RafeekPower(int duration) {
        this.duration = duration;
    }

    public int getDuration() {
        return this.duration;
    }
}
