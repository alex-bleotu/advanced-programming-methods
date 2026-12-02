package utils.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class that keeps the list of observers.
 *
 * @param <E> the type of the events
 */
public abstract class AbstractObservable<E extends Event> implements Observable<E> {

    private final List<Observer<E>> observers = new ArrayList<>();

    @Override
    public void addObserver(Observer<E> observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer<E> observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(E event) {
        new ArrayList<>(observers).forEach(observer -> observer.update(event));
    }
}
