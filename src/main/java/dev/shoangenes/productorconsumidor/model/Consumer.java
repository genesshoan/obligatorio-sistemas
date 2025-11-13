package dev.shoangenes.productorconsumidor.model;

/**
 * Consumidor que extrae enteros del buffer compartido.
 * MODELO - Lógica pura sin dependencias de UI.
 */
public class Consumer implements Runnable {
    private final int id;
    private final Buffer buffer;
    private volatile boolean running = true;
    private volatile long delay = 700; // ms entre consumos

    /**
     * Crea un consumidor.
     *
     * @param id     identificador único del consumidor
     * @param buffer buffer compartido de donde consumir
     */
    public Consumer(int id, Buffer buffer) {
        this.id = id;
        this.buffer = buffer;
    }

    /**
     * Establece el delay entre consumos.
     *
     * @param delay tiempo en milisegundos
     */
    public void setDelay(long delay) {
        this.delay = delay;
    }

    /**
     * Obtiene el delay actual.
     *
     * @return delay en milisegundos
     */
    public long getDelay() {
        return delay;
    }

    /**
     * Detiene el consumidor de manera segura.
     */
    public void stop() {
        running = false;
    }

    /**
     * @return true si el consumidor está en ejecución
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * @return id del consumidor
     */
    public int getId() {
        return id;
    }

    @Override
    public void run() {
        try {
            while (running) {
                buffer.take(id);
                Thread.sleep(delay);
            }
        } catch (InterruptedException e) {
            // Interrumpido: salir limpiamente
            Thread.currentThread().interrupt();
        }
    }
}
