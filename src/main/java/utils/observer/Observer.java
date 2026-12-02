package utils.observer;

/**
 * Receives the events of an {@link Observable}.
 *
 * @param <E> the type of the events
 */
public interface Observer<E extends Event> {

    /**
     * Called after the observed object changed.
     *
     * @param event the description of the change
     */
    void update(E event);
}
