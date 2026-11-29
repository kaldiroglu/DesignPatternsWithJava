package dev.kaldiroglu.dp.structural.decorator.hw.powerups;

/**
 * Ignores what is below it entirely and returns a fixed number.
 * <p>
 * This is a decorator that forwards <em>zero</em> times. GoF's Collaborations (p. 178) say
 * that a decorator forwards requests to its component, and "may optionally perform additional
 * operations before and after forwarding the request", so a decorator that never forwards is
 * outside what the book describes. It is worth arguing about: it has the structure of a
 * decorator, and it silently discards
 * every effect underneath it, so a player who drinks a potion and then goes berserk has
 * wasted the potion. The solution constrains the shape of the code, not the honesty of it.
 */
public final class Berserk extends PowerUp {

    private final int fixedDamage;

    public Berserk(Combatant component, int fixedDamage) {
        super(component);
        this.fixedDamage = fixedDamage;
    }

    @Override
    public int damage() {
        return fixedDamage;
    }
}
