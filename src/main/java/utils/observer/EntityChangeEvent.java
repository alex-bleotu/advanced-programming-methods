package utils.observer;

/**
 * Event sent by a service after it changed an entity.
 */
public class EntityChangeEvent implements Event {

    private final EventType type;

    private final Object data;

    /**
     * Creates an event.
     *
     * @param type the kind of change
     * @param data the entity that was changed
     */
    public EntityChangeEvent(EventType type, Object data) {
        this.type = type;
        this.data = data;
    }

    public EventType getType() {
        return type;
    }

    public Object getData() {
        return data;
    }
}
