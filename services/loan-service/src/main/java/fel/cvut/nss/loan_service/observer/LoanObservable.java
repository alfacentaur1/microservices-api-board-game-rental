package fel.cvut.nss.loan_service.observer;

/**
 * Observable interface for loan state changes.
 * Provides methods to register, unregister, and notify observers of loan events.
 * This is part of the Observer design pattern implementation.
 *
 * @author System
 */
public interface LoanObservable {
    /**
     * Registers an observer to receive notifications about loan state changes.
     *
     * @param observer the observer to register
     */
    void addObserver(LoanObserver observer);

    /**
     * Unregisters an observer from receiving notifications.
     *
     * @param observer the observer to unregister
     */
    void removeObserver(LoanObserver observer);

    /**
     * Notifies all registered observers of a loan state change.
     *
     * @param eventType the type of event that occurred
     */
    void notifyObservers(String eventType);
}

