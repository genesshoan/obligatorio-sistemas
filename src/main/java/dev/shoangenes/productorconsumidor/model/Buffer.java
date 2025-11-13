package dev.shoangenes.productorconsumidor.model;

import java.util.Arrays;
import java.util.concurrent.Semaphore;

/**
 * Buffer compartido implementado como un arreglo circular.
 * Usa semáforos (mutex, empty, full) para sincronización entre productores y consumidores.
 * 
 * MODELO - Contiene la lógica pura del buffer sin dependencias de UI.
 */
public class Buffer {
    private final Integer[] buffer;
    private final int capacity;
    private int in = 0;  // Índice de inserción
    private int out = 0; // Índice de extracción

    // Semáforos clásicos para sincronización
    private final Semaphore mutex = new Semaphore(1); // Exclusión mutua
    private final Semaphore empty; // Espacios disponibles
    private final Semaphore full;  // Espacios ocupados

    private BufferListener listener;

    /**
     * Crea un buffer circular con la capacidad especificada.
     *
     * @param capacity tamaño del buffer
     */
    public Buffer(int capacity) {
        this.capacity = capacity;
        this.buffer = new Integer[capacity];
        this.empty = new Semaphore(capacity);
        this.full = new Semaphore(0);
    }

    /**
     * Establece el listener para notificar eventos del buffer.
     *
     * @param listener listener para eventos
     */
    public void setListener(BufferListener listener) {
        this.listener = listener;
    }

    /**
     * Inserta un item en el buffer (operación bloqueante).
     * Orden: empty.acquire() -> mutex.acquire() -> inserción -> mutex.release() -> full.release()
     *
     * @param item       valor a insertar
     * @param producerId id del productor
     * @throws InterruptedException si el hilo es interrumpido
     */
    public void put(int item, int producerId) throws InterruptedException {
        // Notificar que el productor está esperando si no hay espacio
        if (empty.availablePermits() == 0 && listener != null) {
            listener.onProducerWaiting(producerId, "buffer lleno");
        } else if (listener != null) {
            listener.onProducerActive(producerId);
        }

        empty.acquire(); // Esperar espacio disponible

        if (mutex.availablePermits() == 0 && listener != null) {
            listener.onProducerWaiting(producerId, "esperando mutex");
        }

        mutex.acquire(); // Entrar en sección crítica

        // Sección crítica: insertar elemento
        buffer[in] = item;
        in = (in + 1) % capacity;

        // Notificar cambios
        if (listener != null) {
            listener.onItemProduced(producerId, item);
            listener.onBufferStateChanged(getSnapshot(), getMutexPermits(), getEmptyPermits(), getFullPermits());
            listener.onProducerActive(producerId);
        }

        mutex.release(); // Salir de sección crítica
        full.release();  // Señalar que hay un elemento más
    }

    /**
     * Extrae un item del buffer (operación bloqueante).
     * Orden: full.acquire() -> mutex.acquire() -> extracción -> mutex.release() -> empty.release()
     *
     * @param consumerId id del consumidor
     * @return el valor extraído
     * @throws InterruptedException si el hilo es interrumpido
     */
    public int take(int consumerId) throws InterruptedException {
        // Notificar que el consumidor está esperando si no hay elementos
        if (full.availablePermits() == 0 && listener != null) {
            listener.onConsumerWaiting(consumerId, "buffer vacío");
        } else if (listener != null) {
            listener.onConsumerActive(consumerId);
        }

        full.acquire(); // Esperar elemento disponible

        if (mutex.availablePermits() == 0 && listener != null) {
            listener.onConsumerWaiting(consumerId, "esperando mutex");
        }

        mutex.acquire(); // Entrar en sección crítica

        // Sección crítica: extraer elemento
        Integer item = buffer[out];
        buffer[out] = null;
        out = (out + 1) % capacity;

        // Notificar cambios
        if (listener != null) {
            listener.onItemConsumed(consumerId, item);
            listener.onBufferStateChanged(getSnapshot(), getMutexPermits(), getEmptyPermits(), getFullPermits());
            listener.onConsumerActive(consumerId);
        }

        mutex.release(); // Salir de sección crítica
        empty.release(); // Señalar que hay un espacio más

        return item == null ? -1 : item;
    }

    /**
     * Obtiene una copia del estado actual del buffer.
     *
     * @return arreglo con el estado actual (null = vacío)
     */
    public Integer[] getSnapshot() {
        return Arrays.copyOf(buffer, buffer.length);
    }

    /**
     * @return permisos disponibles del semáforo mutex (0 o 1)
     */
    public int getMutexPermits() {
        return mutex.availablePermits();
    }

    /**
     * @return permisos disponibles del semáforo empty (espacios libres)
     */
    public int getEmptyPermits() {
        return empty.availablePermits();
    }

    /**
     * @return permisos disponibles del semáforo full (elementos ocupados)
     */
    public int getFullPermits() {
        return full.availablePermits();
    }

    /**
     * @return capacidad total del buffer
     */
    public int getCapacity() {
        return capacity;
    }
}
