package dev.shoangenes.productorconsumidor.model;

/**
 * Interfaz de eventos del Buffer.
 * Permite desacoplar el modelo de la vista mediante el patrón Observer.
 */
public interface BufferListener {
    /**
     * Notifica que un productor ha producido un item.
     */
    void onItemProduced(int producerId, int item);

    /**
     * Notifica que un consumidor ha consumido un item.
     */
    void onItemConsumed(int consumerId, int item);

    /**
     * Notifica que el estado del buffer ha cambiado.
     */
    void onBufferStateChanged(Integer[] snapshot, int mutex, int empty, int full);

    /**
     * Notifica que un productor está activo.
     */
    void onProducerActive(int producerId);

    /**
     * Notifica que un productor está esperando.
     */
    void onProducerWaiting(int producerId, String reason);

    /**
     * Notifica que un consumidor está activo.
     */
    void onConsumerActive(int consumerId);

    /**
     * Notifica que un consumidor está esperando.
     */
    void onConsumerWaiting(int consumerId, String reason);
}
