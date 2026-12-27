package dev.huntsmp.pvp.gameplay.ability.activation;

/**
 * Outcome of a server-side ability execution.
 */
public enum AbilityExecutionResult {
    SUCCESS,
    CHARGING,
    ON_COOLDOWN,
    NO_VALID_TARGETS,
    NO_ENERGY,
    INVALID_STATE
}
