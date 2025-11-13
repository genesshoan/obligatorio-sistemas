package dev.shoangenes.productorconsumidor.controller;

import dev.shoangenes.productorconsumidor.model.*;
import dev.shoangenes.productorconsumidor.view.ModernProducerConsumerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Controlador que coordina el modelo y la vista.
 * Implementa el patrón MVC.
 */
public class ProducerConsumerController implements BufferListener {
    private final ModernProducerConsumerView view;
    private Buffer buffer;
    private List<Producer> producers;
    private List<Thread> producerThreads;
    private List<Consumer> consumers;
    private List<Thread> consumerThreads;
    private boolean running = false;

    /**
     * Crea el controlador con la vista asociada.
     *
     * @param view vista a controlar
     */
    public ProducerConsumerController(ModernProducerConsumerView view) {
        this.view = view;
        this.producers = new ArrayList<>();
        this.producerThreads = new ArrayList<>();
        this.consumers = new ArrayList<>();
        this.consumerThreads = new ArrayList<>();
    }

    /**
     * Inicia la simulación.
     *
     * @param bufferSize      tamaño del buffer
     * @param producersCount  número de productores
     * @param consumersCount  número de consumidores
     * @param producerDelay   delay de productores (ms)
     * @param consumerDelay   delay de consumidores (ms)
     */
    public void startSimulation(int bufferSize, int producersCount, int consumersCount, 
                                long producerDelay, long consumerDelay) {
        if (running) return;
        running = true;

        // Crear el buffer
        buffer = new Buffer(bufferSize);
        buffer.setListener(this);

        // Inicializar listas
        producers = new ArrayList<>();
        producerThreads = new ArrayList<>();
        consumers = new ArrayList<>();
        consumerThreads = new ArrayList<>();

        // Crear y arrancar productores
        for (int i = 1; i <= producersCount; i++) {
            Producer p = new Producer(i, buffer);
            p.setDelay(producerDelay);
            Thread t = new Thread(p, "Producer-" + i);
            producers.add(p);
            producerThreads.add(t);
            t.start();
        }

        // Crear y arrancar consumidores
        for (int i = 1; i <= consumersCount; i++) {
            Consumer c = new Consumer(i, buffer);
            c.setDelay(consumerDelay);
            Thread t = new Thread(c, "Consumer-" + i);
            consumers.add(c);
            consumerThreads.add(t);
            t.start();
        }

        view.log("Simulación iniciada con " + producersCount + " productor(es) y " + 
                 consumersCount + " consumidor(es)");
        
        // Actualizar estado inicial
        onBufferStateChanged(buffer.getSnapshot(), buffer.getMutexPermits(), 
                            buffer.getEmptyPermits(), buffer.getFullPermits());
    }

    /**
     * Detiene la simulación.
     */
    public void stopSimulation() {
        if (!running) return;
        running = false;

        // Detener todos los productores
        for (Producer p : producers) {
            if (p != null) p.stop();
        }

        // Detener todos los consumidores
        for (Consumer c : consumers) {
            if (c != null) c.stop();
        }

        // Interrumpir hilos para desbloquear semáforos
        for (Thread t : producerThreads) {
            if (t != null) t.interrupt();
        }
        for (Thread t : consumerThreads) {
            if (t != null) t.interrupt();
        }

        // Esperar a que terminen (con timeout)
        for (Thread t : producerThreads) {
            if (t != null) {
                try {
                    t.join(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        for (Thread t : consumerThreads) {
            if (t != null) {
                try {
                    t.join(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        view.log("Simulación detenida");
    }

    /**
     * Agrega un productor dinámicamente.
     *
     * @param producerDelay delay del nuevo productor
     */
    public void addProducer(long producerDelay) {
        if (!running || buffer == null) {
            view.log("No se puede agregar productor: simulación no iniciada");
            return;
        }

        int id = producers.size() + 1;
        Producer p = new Producer(id, buffer);
        p.setDelay(producerDelay);
        Thread t = new Thread(p, "Producer-" + id);
        producers.add(p);
        producerThreads.add(t);
        t.start();

        view.log("Productor " + id + " agregado dinámicamente");
    }

    /**
     * Remueve el último productor.
     */
    public void removeProducer() {
        if (!running || producers.isEmpty()) return;

        int index = producers.size() - 1;
        Producer p = producers.get(index);
        Thread t = producerThreads.get(index);

        p.stop();
        t.interrupt();

        producers.remove(index);
        producerThreads.remove(index);

        view.log("Productor " + (index + 1) + " removido");
    }

    /**
     * Agrega un consumidor dinámicamente.
     *
     * @param consumerDelay delay del nuevo consumidor
     */
    public void addConsumer(long consumerDelay) {
        if (!running || buffer == null) {
            view.log("No se puede agregar consumidor: simulación no iniciada");
            return;
        }

        int id = consumers.size() + 1;
        Consumer c = new Consumer(id, buffer);
        c.setDelay(consumerDelay);
        Thread t = new Thread(c, "Consumer-" + id);
        consumers.add(c);
        consumerThreads.add(t);
        t.start();

        view.log("Consumidor " + id + " agregado dinámicamente");
    }

    /**
     * Remueve el último consumidor.
     */
    public void removeConsumer() {
        if (!running || consumers.isEmpty()) return;

        int index = consumers.size() - 1;
        Consumer c = consumers.get(index);
        Thread t = consumerThreads.get(index);

        c.stop();
        t.interrupt();

        consumers.remove(index);
        consumerThreads.remove(index);

        view.log("Consumidor " + (index + 1) + " removido");
    }

    /**
     * Actualiza el delay de todos los productores.
     *
     * @param delay nuevo delay en milisegundos
     */
    public void updateProducerDelay(long delay) {
        for (Producer p : producers) {
            p.setDelay(delay);
        }
    }

    /**
     * Actualiza el delay de todos los consumidores.
     *
     * @param delay nuevo delay en milisegundos
     */
    public void updateConsumerDelay(long delay) {
        for (Consumer c : consumers) {
            c.setDelay(delay);
        }
    }

    /**
     * @return true si la simulación está en ejecución
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * @return número actual de productores
     */
    public int getProducersCount() {
        return producers.size();
    }

    /**
     * @return número actual de consumidores
     */
    public int getConsumersCount() {
        return consumers.size();
    }

    // Implementación de BufferListener

    @Override
    public void onItemProduced(int producerId, int item) {
        view.onItemProduced(producerId, item);
    }

    @Override
    public void onItemConsumed(int consumerId, int item) {
        view.onItemConsumed(consumerId, item);
    }

    @Override
    public void onBufferStateChanged(Integer[] snapshot, int mutex, int empty, int full) {
        view.onBufferStateChanged(snapshot, mutex, empty, full);
    }

    @Override
    public void onProducerActive(int producerId) {
        view.onProducerActive(producerId);
    }

    @Override
    public void onProducerWaiting(int producerId, String reason) {
        view.onProducerWaiting(producerId, reason);
    }

    @Override
    public void onConsumerActive(int consumerId) {
        view.onConsumerActive(consumerId);
    }

    @Override
    public void onConsumerWaiting(int consumerId, String reason) {
        view.onConsumerWaiting(consumerId, reason);
    }
}
