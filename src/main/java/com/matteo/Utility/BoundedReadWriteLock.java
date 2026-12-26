package com.matteo.Utility;

/**
 * La classe {@code BoundedReadWriteLock} rappresenta una variante di un lock
 * di lettura/scrittura (read-write lock) che limita il numero massimo di scrittori
 * che possono essere in attesa contemporaneamente.
 * <p>
 * Questo lock consente:
 * <ul>
 *   <li>Più lettori simultanei quando non ci sono scrittori attivi.</li>
 *   <li>Un solo scrittore alla volta.</li>
 *   <li>Un numero massimo di scrittori in attesa, specificato nel costruttore.</li>
 * </ul>
 * Se il numero di scrittori in attesa supera {@code maxPendingWriters},
 * ulteriori lettori non potranno acquisire il lock fino a quando il numero
 * di scrittori in attesa non scenderà al di sotto di tale soglia.
 * </p>
 * 
 * <p>
 * L'implementazione si basa su un monitor Java (blocchi {@code synchronized})
 * e utilizza i metodi {@code wait()} e {@code notifyAll()} per la sincronizzazione.
 * </p>
 * 
 * <p><b>Nota:</b> questa implementazione non è equa e non garantisce l'ordine
 * di acquisizione tra lettori e scrittori.</p>
 * 
 * @author Matteo Basso
 */
public class BoundedReadWriteLock {
    private boolean writing = false;
    private int readers = 0;
    private int pendingWriters = 0;
    private final int maxPendingWriters;

    /**
     * Costruttore
     * 
     * @param maxPendingWriters il numero massimo di scrittori che possono essere in attesa prima che le nuove richieste di lettura vengano bloccate
     * @throws IllegalArgumentException se {@code maxPendingWriters} è negativo
     */
    public BoundedReadWriteLock(int maxPendingWriters) {
        if (maxPendingWriters < 0) {
            throw new IllegalArgumentException("maxPendingWriters non può essere negativo");
        }
        this.maxPendingWriters = maxPendingWriters;
    }

    /**
     * Acquisice il lock in scrittura
     * <p>
     * Se ci sono lettori attivi o un altro scrittore, il thread chiamante
     * attende fino a quando il lock non diventa disponibile.
     * </p>
     * 
     * @throws InterruptedException nel caso in cui venga interrotto il thread
     */
    public void acquireWriteLock() throws InterruptedException {
        synchronized(this) {
            pendingWriters++;
            while(readers > 0 || writing) {
                wait();
            }
            writing = true;
            pendingWriters--;
        }
    }

    /**
     * Rilascia il lock in scrittura
     */
    public void releaseWriteLock() {
        synchronized(this) {
            writing = false;
            notifyAll();
        }
    }

    /**
     * Acquisice il lock in lettura
     * <p>
     * Se c'è uno scrittore attivo o se il numero di scrittori in attesa
     * supera {@code maxPendingWriters}, il thread chiamante attende fino a
     * quando il lock non diventa disponibile.
     * </p>
     * 
     * @throws InterruptedException nel caso in cui venga interrotto il thread
     */
    public void acquireReaderLock() throws InterruptedException {
        synchronized(this) {
            while(writing || pendingWriters > maxPendingWriters) {
                wait();
            }
            readers++;
        }
    }

    /**
     * Rilascia il lock in scrittura
     */
    public void releaseReaderLock() {
        synchronized(this) {
            if(readers > 0) {
                readers--;
                if(readers == 0) {
                    notifyAll();
                }
            }
        }
    }
}
