package com.matteo.Utility;

/**
 * La classe {@code Locker} rappresenta uno strumento per gestire un lock semplice.
 * Permette a un thread di acquisire il lock e garantisce che altri thread
 * attendano finché il lock non viene rilasciato.
 * 
 * <p>Questa implementazione è thread-safe.</p>
 * 
 * @author Matteo Basso
 */
public final class Locker {
    private boolean locked = false;
    
    /**
     * Acquisisce il lock. Se il lock è già stato acquisito da un altro thread,
     * il thread corrente resta in attesa finché il lock non viene rilasciato.
     * 
     * @throws InterruptedException se il thread viene interrotto mentre è in attesa
     */
    public void acquireLock() throws InterruptedException {
        synchronized(this) {
            while(locked) {
                wait();
            }
            locked = true;
        }
    }

    /**
     * Rilascia il lock e notifica un thread in attesa, permettendogli di acquisirlo.
     * Questo metodo deve essere chiamato solo dal thread che ha acquisito il lock.
     */
    public void releaseLock() {
        synchronized(this) {
            if(locked) {
                locked = false;
                notify();
            }
        }
    }
}
