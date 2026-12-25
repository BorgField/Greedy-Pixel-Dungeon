package com.shatteredpixel.shatteredpixeldungeon.events;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageResult;

/**
 * Notification that a damage operation has completed.
 * Cancelling this notification cannot undo the completed operation.
 */
public final class DamageResolvedEvent extends GameEvent {
    public final DamageResult result;

    public DamageResolvedEvent(DamageResult result) {
        this.result = result;
    }
}
