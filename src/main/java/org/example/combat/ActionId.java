package org.example.combat;

/** Shared action metadata; costs are provisional prototype balance. */
public enum ActionId {
    SWORD_SWING("Sword Swing", "Physical damage to one opponent.", Targeting.LIVING_OPPONENT, 0),
    FIRST_AID("First Aid", "Heal 12 HP, or 24 below half HP.", Targeting.LIVING_ALLY, 0),
    BASIC_ATTACK("Basic Attack", "Physical damage to one opponent.", Targeting.LIVING_OPPONENT, 0),
    PYROCLASM("Pyroclasm", "Arts damage. Ifrit may Ignite a surviving opponent on a damaging hit.", Targeting.LIVING_OPPONENT, 2),
    SHIELDING("Shielding", "Self: halve physical damage after DEF (round down) until start of next own turn.", Targeting.SELF, 1),
    STRIKE("Strike", "Physical damage to one opponent.", Targeting.LIVING_OPPONENT, 0),
    HEAVY_STRIKE("Heavy Strike", "Physical damage with +16 ATK for this hit.", Targeting.LIVING_OPPONENT, 2);

    private final String displayName;
    private final String description;
    private final Targeting targeting;
    private final int spCost;
    ActionId(String displayName, String description, Targeting targeting, int spCost) {
        this.displayName = displayName; this.description = description;
        this.targeting = targeting; this.spCost = spCost;
    }
    public String displayName() { return displayName; }
    public String description() { return description; }
    public Targeting targeting() { return targeting; }
    public int spCost() { return spCost; }
}

