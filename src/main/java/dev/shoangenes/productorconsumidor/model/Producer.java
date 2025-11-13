package dev.shoangenes.productorconsumidor.model;

/**
 * Productor que genera enteros y los inserta en el buffer compartido.
 * MODELO - Lógica pura sin dependencias de UI.
 */
public class Producer implements Runnable {
    private final int id;
    private final Buffer buffer;
    private volatile boolean running = true;
    private int nextItem = 1;
    private volatile long delay = 500; // ms entre producciones

    /**
     * Crea un productor.
     *
     * @param id     identificador único del productor
     * @param buffer buffer compartido donde producir
     */
    public Producer(int id, Buffer buffer) {
        this.id = id;
        this.buffer = buffer;
    }

    /**
     * Establece el delay entre producciones.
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
     * Detiene el productor de manera segura.
     */
    public void stop() {
        running = false;
    }

    /**
     * @return true si el productor está en ejecución
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * @return id del productor
     */
    public int getId() {
        return id;
    }

    @Override
    public void run() {
        try {
            while (running) {
                int item = nextItem++;
                buffer.put(item, id);
                Thread.sleep(delay);
            }
        } catch (InterruptedException e) {
            // Interrumpido: salir limpiamente
            Thread.currentThread().interrupt();
        }
    }
}
