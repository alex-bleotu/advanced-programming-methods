package utils.observer;

/**
 * An object that notifies its observers when it changes.
 *
 * @param <E> the type of the events
 */
public interface Observable<E extends Event> {

    /**
     * Registers an observer.
     *
     * @param observer the observer to notify from now on
     */
    void addObserver(Observer<E> observer);

    /**
     * Unregisters an observer.
     *
     * @param observer the observer that no longer needs notifications
     */
    void removeObserver(Observer<E> observer);

    /**
     * Sends an event to all registered observers.
     *
     * @param event the event to send
     */
    void notifyObservers(E event);
}
