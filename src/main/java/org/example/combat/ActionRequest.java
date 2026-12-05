package org.example.combat;

/** One explicit action and one target, using battle instance IDs, not content IDs.
 * Malformed/null fields are rejected by BattleState.execute without mutation.
 */
public record ActionRequest(String actorId, ActionId action, String targetId) { }
