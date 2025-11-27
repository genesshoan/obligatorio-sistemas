package dev.shoangenes.productorconsumidor.view;

import dev.shoangenes.productorconsumidor.controller.ProducerConsumerController;
import dev.shoangenes.productorconsumidor.ui.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

/**
 * Vista moderna del sistema Productor-Consumidor.
 * Implementa una interfaz gráfica atractiva y responsive.
 */
public class ModernProducerConsumerView extends JFrame {
    // Configuración por defecto
    private static final int DEFAULT_BUFFER_SIZE = 5;
    private static final int DEFAULT_PRODUCERS = 1;
    private static final int DEFAULT_CONSUMERS = 1;
    private static final long DEFAULT_PRODUCER_DELAY = 500;
    private static final long DEFAULT_CONSUMER_DELAY = 700;

    // Controlador
    private ProducerConsumerController controller;

    // Componentes del buffer
    private JPanel bufferPanel;
    private List<BufferSlot> bufferSlots;

    // Componentes de semáforos
    private SemaphoreDisplay mutexDisplay;
    private SemaphoreDisplay emptyDisplay;
    private SemaphoreDisplay fullDisplay;

    // Componentes de hilos
    private JPanel producersPanel;
    private JPanel consumersPanel;
    private Map<Integer, ThreadStatusLabel> producerLabels = new HashMap<>();
    private Map<Integer, ThreadStatusLabel> consumerLabels = new HashMap<>();

    // Controles
    private ModernSlider producerDelaySlider;
    private ModernSlider consumerDelaySlider;
    private JLabel producerDelayLabel;
    private JLabel consumerDelayLabel;
    private ModernButton startButton;
    private ModernButton stopButton;
    private ModernButton addProducerButton;
    private ModernButton removeProducerButton;
    private ModernButton addConsumerButton;
    private ModernButton removeConsumerButton;
    private ModernButton resetChartButton;

    // Log y gráfica
    private JTextArea logArea;
    private ModernChartPanel chartPanel;

    // Estadísticas
    private int producedTotal = 0;
    private int consumedTotal = 0;
    private final Deque<Integer> producedHistory = new LinkedList<>();
    private final Deque<Integer> consumedHistory = new LinkedList<>();
    private static final int CHART_POINTS = 100;

    public ModernProducerConsumerView() {
        super("Sistema Productor-Consumidor con Semáforos");
        setupFrame();
        initializeComponents();
        layoutComponents();
        setupEventHandlers();
    }

    /**
     * Establece el controlador.
     */
    public void setController(ProducerConsumerController controller) {
        this.controller = controller;
    }

    /**
     * Configura la ventana principal.
     */
    private void setupFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 900);
        setLocationRelativeTo(null);
        getContentPane().setBackground(ModernColors.BACKGROUND);
    }

    /**
     * Inicializa todos los componentes.
     */
    private void initializeComponents() {
        // Slots del buffer
        bufferSlots = new ArrayList<>();
        for (int i = 0; i < DEFAULT_BUFFER_SIZE; i++) {
            bufferSlots.add(new BufferSlot());
        }

        // Displays de semáforos
        mutexDisplay = new SemaphoreDisplay("Mutex", 1);
        emptyDisplay = new SemaphoreDisplay("Empty", DEFAULT_BUFFER_SIZE);
        fullDisplay = new SemaphoreDisplay("Full", 0);

        // Sliders
        producerDelaySlider = new ModernSlider(100, 2000, (int) DEFAULT_PRODUCER_DELAY);
        consumerDelaySlider = new ModernSlider(100, 2000, (int) DEFAULT_CONSUMER_DELAY);
        
        producerDelayLabel = new JLabel(DEFAULT_PRODUCER_DELAY + " ms");
        consumerDelayLabel = new JLabel(DEFAULT_CONSUMER_DELAY + " ms");

        // Botones
        startButton = new ModernButton("▶ Iniciar", ModernColors.SUCCESS, ModernColors.SUCCESS.darker());
        stopButton = new ModernButton("■ Detener", ModernColors.ERROR, ModernColors.ERROR.darker());
        stopButton.setEnabled(false);

        addProducerButton = new ModernButton("+ Productor", ModernColors.PRIMARY, ModernColors.PRIMARY_DARK);
        removeProducerButton = new ModernButton("- Productor", ModernColors.SECONDARY, ModernColors.SECONDARY_DARK);
        addConsumerButton = new ModernButton("+ Consumidor", ModernColors.PRIMARY, ModernColors.PRIMARY_DARK);
        removeConsumerButton = new ModernButton("- Consumidor", ModernColors.SECONDARY, ModernColors.SECONDARY_DARK);
        resetChartButton = new ModernButton("↻ Reset Gráfica", ModernColors.INFO, ModernColors.INFO.darker());

        // Log
        logArea = new JTextArea(10, 40);
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 11));
        logArea.setBackground(new Color(250, 250, 250));
        logArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Gráfica
        chartPanel = new ModernChartPanel();

        // Inicializar labels de hilos
        for (int i = 1; i <= DEFAULT_PRODUCERS; i++) {
            producerLabels.put(i, new ThreadStatusLabel("P" + i, ThreadStatusLabel.ThreadType.PRODUCER));
        }
        for (int i = 1; i <= DEFAULT_CONSUMERS; i++) {
            consumerLabels.put(i, new ThreadStatusLabel("C" + i, ThreadStatusLabel.ThreadType.CONSUMER));
        }
    }

    /**
     * Organiza los componentes en el layout.
     */
    private void layoutComponents() {
        setLayout(new BorderLayout(15, 15));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(15, 15, 15, 15));

        // Panel superior: Buffer y Semáforos
        JPanel topPanel = createTopPanel();

        // Panel central: Controles y Estado de Hilos
        JPanel centerPanel = createCenterPanel();

        // Panel inferior: Gráfica y Log
        JPanel bottomPanel = createBottomPanel();

        // Envolver los tres paneles en un contenedor vertical y añadir un JScrollPane
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.add(topPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        contentPanel.add(centerPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        contentPanel.add(bottomPanel);

        JScrollPane scrollPane = new JScrollPane(contentPanel,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);

        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Crea el panel superior con buffer y semáforos.
     */
    private JPanel createTopPanel() {
        ModernPanel panel = new ModernPanel(ModernColors.SURFACE);
        panel.setLayout(new BorderLayout(20, 20));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Buffer visual
        bufferPanel = new JPanel(new GridLayout(1, bufferSlots.size(), 15, 0));
        bufferPanel.setOpaque(false);
        for (BufferSlot slot : bufferSlots) {
            bufferPanel.add(slot);
        }

        JPanel bufferContainer = new JPanel(new BorderLayout(10, 10));
        bufferContainer.setOpaque(false);
        JLabel bufferTitle = createSectionTitle("📦 Buffer Compartido");
        bufferContainer.add(bufferTitle, BorderLayout.NORTH);
        bufferContainer.add(bufferPanel, BorderLayout.CENTER);

        // Semáforos
        JPanel semaphoresPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        semaphoresPanel.setOpaque(false);
        semaphoresPanel.add(mutexDisplay);
        semaphoresPanel.add(emptyDisplay);
        semaphoresPanel.add(fullDisplay);

        JPanel semaphoresContainer = new JPanel(new BorderLayout(10, 10));
        semaphoresContainer.setOpaque(false);
        JLabel semTitle = createSectionTitle("🔒 Semáforos");
        semaphoresContainer.add(semTitle, BorderLayout.NORTH);
        semaphoresContainer.add(semaphoresPanel, BorderLayout.CENTER);

        panel.add(bufferContainer, BorderLayout.CENTER);
        panel.add(semaphoresContainer, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Crea el panel central con controles y estado de hilos.
     */
    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setOpaque(false);

        // Panel de controles
        JPanel controlsPanel = createControlsPanel();

        // Panel de estado de hilos
        JPanel threadsPanel = createThreadsPanel();

        panel.add(controlsPanel, BorderLayout.NORTH);
        panel.add(threadsPanel, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Crea el panel de controles.
     */
    private JPanel createControlsPanel() {
        ModernPanel panel = new ModernPanel(ModernColors.SURFACE);
        panel.setLayout(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = createSectionTitle("⚙️ Controles");
        
        // Panel de sliders
        JPanel slidersPanel = new JPanel(new GridLayout(2, 1, 10, 15));
        slidersPanel.setOpaque(false);

        // Slider de productores
        JPanel producerSliderPanel = createSliderPanel("Delay Productores:", 
                                                        producerDelaySlider, producerDelayLabel);
        // Slider de consumidores
        JPanel consumerSliderPanel = createSliderPanel("Delay Consumidores:", 
                                                        consumerDelaySlider, consumerDelayLabel);

        slidersPanel.add(producerSliderPanel);
        slidersPanel.add(consumerSliderPanel);

        // Panel de botones
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        buttonsPanel.setOpaque(false);
        
        startButton.setPreferredSize(new Dimension(120, 35));
        stopButton.setPreferredSize(new Dimension(120, 35));
        addProducerButton.setPreferredSize(new Dimension(140, 35));
        removeProducerButton.setPreferredSize(new Dimension(140, 35));
        addConsumerButton.setPreferredSize(new Dimension(150, 35));
        removeConsumerButton.setPreferredSize(new Dimension(150, 35));
        resetChartButton.setPreferredSize(new Dimension(140, 35));

        buttonsPanel.add(startButton);
        buttonsPanel.add(stopButton);
        buttonsPanel.add(new JSeparator(SwingConstants.VERTICAL));
        buttonsPanel.add(addProducerButton);
        buttonsPanel.add(removeProducerButton);
        buttonsPanel.add(addConsumerButton);
        buttonsPanel.add(removeConsumerButton);
        buttonsPanel.add(new JSeparator(SwingConstants.VERTICAL));
        buttonsPanel.add(resetChartButton);

        panel.add(title, BorderLayout.NORTH);
        panel.add(slidersPanel, BorderLayout.CENTER);
        panel.add(buttonsPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Crea un panel para un slider con su etiqueta.
     */
    private JPanel createSliderPanel(String labelText, ModernSlider slider, JLabel valueLabel) {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(ModernColors.TEXT_PRIMARY);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        valueLabel.setForeground(ModernColors.PRIMARY);
        valueLabel.setPreferredSize(new Dimension(60, 20));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(label, BorderLayout.WEST);
        topPanel.add(valueLabel, BorderLayout.EAST);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(slider, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Crea el panel de estado de hilos.
     */
    private JPanel createThreadsPanel() {
        ModernPanel panel = new ModernPanel(ModernColors.SURFACE);
        panel.setLayout(new GridLayout(1, 2, 15, 0));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Panel de productores
        JPanel producerContainer = new JPanel(new BorderLayout(10, 10));
        producerContainer.setOpaque(false);
        JLabel producerTitle = createSectionTitle("🏭 Productores");
        
        producersPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        producersPanel.setOpaque(false);
        for (ThreadStatusLabel label : producerLabels.values()) {
            producersPanel.add(label);
        }

        producerContainer.add(producerTitle, BorderLayout.NORTH);
        producerContainer.add(producersPanel, BorderLayout.CENTER);

        // Panel de consumidores
        JPanel consumerContainer = new JPanel(new BorderLayout(10, 10));
        consumerContainer.setOpaque(false);
        JLabel consumerTitle = createSectionTitle("🛒 Consumidores");
        
        consumersPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        consumersPanel.setOpaque(false);
        for (ThreadStatusLabel label : consumerLabels.values()) {
            consumersPanel.add(label);
        }

        consumerContainer.add(consumerTitle, BorderLayout.NORTH);
        consumerContainer.add(consumersPanel, BorderLayout.CENTER);

        panel.add(producerContainer);
        panel.add(consumerContainer);

        return panel;
    }

    /**
     * Crea el panel inferior con gráfica y log.
     */
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 0));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(0, 300));

        // Gráfica
        ModernPanel chartContainer = new ModernPanel(ModernColors.SURFACE);
        chartContainer.setLayout(new BorderLayout(10, 10));
        chartContainer.setBorder(new EmptyBorder(15, 15, 15, 15));
        JLabel chartTitle = createSectionTitle("📊 Producción vs Consumo");
        chartContainer.add(chartTitle, BorderLayout.NORTH);
        chartContainer.add(chartPanel, BorderLayout.CENTER);

        // Log
        ModernPanel logContainer = new ModernPanel(ModernColors.SURFACE);
        logContainer.setLayout(new BorderLayout(10, 10));
        logContainer.setBorder(new EmptyBorder(15, 15, 15, 15));
        JLabel logTitle = createSectionTitle("📝 Registro de Eventos");
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(new RoundedBorder(ModernColors.BORDER));
        logContainer.add(logTitle, BorderLayout.NORTH);
        logContainer.add(logScroll, BorderLayout.CENTER);

        panel.add(chartContainer);
        panel.add(logContainer);

        return panel;
    }

    /**
     * Crea un título de sección con estilo.
     */
    private JLabel createSectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        label.setForeground(ModernColors.TEXT_PRIMARY);
        return label;
    }

    /**
     * Configura los manejadores de eventos.
     */
    private void setupEventHandlers() {
        // Slider de productores
        producerDelaySlider.addChangeListener(e -> {
            int value = producerDelaySlider.getValue();
            producerDelayLabel.setText(value + " ms");
            if (controller != null && controller.isRunning()) {
                controller.updateProducerDelay(value);
            }
        });

        // Slider de consumidores
        consumerDelaySlider.addChangeListener(e -> {
            int value = consumerDelaySlider.getValue();
            consumerDelayLabel.setText(value + " ms");
            if (controller != null && controller.isRunning()) {
                controller.updateConsumerDelay(value);
            }
        });

        // Botón iniciar
        startButton.addActionListener(e -> {
            if (controller != null) {
                controller.startSimulation(
                    DEFAULT_BUFFER_SIZE,
                    producerLabels.size(),
                    consumerLabels.size(),
                    producerDelaySlider.getValue(),
                    consumerDelaySlider.getValue()
                );
                startButton.setEnabled(false);
                stopButton.setEnabled(true);
            }
        });

        // Botón detener
        stopButton.addActionListener(e -> {
            if (controller != null) {
                controller.stopSimulation();
                startButton.setEnabled(true);
                stopButton.setEnabled(false);
                
                // Resetear estados visuales
                for (ThreadStatusLabel label : producerLabels.values()) {
                    label.setStatus(ThreadStatusLabel.ThreadStatus.INACTIVE);
                }
                for (ThreadStatusLabel label : consumerLabels.values()) {
                    label.setStatus(ThreadStatusLabel.ThreadStatus.INACTIVE);
                }
            }
        });

        // Botón agregar productor
        addProducerButton.addActionListener(e -> {
            int newId = producerLabels.size() + 1;
            ThreadStatusLabel newLabel = new ThreadStatusLabel("P" + newId, 
                                                              ThreadStatusLabel.ThreadType.PRODUCER);
            producerLabels.put(newId, newLabel);
            producersPanel.add(newLabel);
            producersPanel.revalidate();
            producersPanel.repaint();

            if (controller != null && controller.isRunning()) {
                controller.addProducer(producerDelaySlider.getValue());
            }
        });

        // Botón remover productor
        removeProducerButton.addActionListener(e -> {
            if (producerLabels.isEmpty()) return;
            
            int lastId = producerLabels.size();
            ThreadStatusLabel label = producerLabels.remove(lastId);
            producersPanel.remove(label);
            producersPanel.revalidate();
            producersPanel.repaint();

            if (controller != null && controller.isRunning()) {
                controller.removeProducer();
            }
        });

        // Botón agregar consumidor
        addConsumerButton.addActionListener(e -> {
            int newId = consumerLabels.size() + 1;
            ThreadStatusLabel newLabel = new ThreadStatusLabel("C" + newId, 
                                                              ThreadStatusLabel.ThreadType.CONSUMER);
            consumerLabels.put(newId, newLabel);
            consumersPanel.add(newLabel);
            consumersPanel.revalidate();
            consumersPanel.repaint();

            if (controller != null && controller.isRunning()) {
                controller.addConsumer(consumerDelaySlider.getValue());
            }
        });

        // Botón remover consumidor
        removeConsumerButton.addActionListener(e -> {
            if (consumerLabels.isEmpty()) return;
            
            int lastId = consumerLabels.size();
            ThreadStatusLabel label = consumerLabels.remove(lastId);
            consumersPanel.remove(label);
            consumersPanel.revalidate();
            consumersPanel.repaint();

            if (controller != null && controller.isRunning()) {
                controller.removeConsumer();
            }
        });

        // Botón reset gráfica
        resetChartButton.addActionListener(e -> {
            synchronized (producedHistory) {
                producedTotal = 0;
                producedHistory.clear();
            }
            synchronized (consumedHistory) {
                consumedTotal = 0;
                consumedHistory.clear();
            }
            chartPanel.repaint();
            log("Gráfica reseteada");
        });
    }

    // Métodos públicos para actualizar la vista desde el controlador

    public void log(String message) {
        String timestamp = new SimpleDateFormat("HH:mm:ss.SSS").format(new Date());
        SwingUtilities.invokeLater(() -> {
            logArea.append(String.format("[%s] %s\n", timestamp, message));
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    public void onItemProduced(int producerId, int item) {
        log("Productor " + producerId + " produce: " + item);
        
        synchronized (producedHistory) {
            producedTotal++;
            producedHistory.addLast(producedTotal);
            if (producedHistory.size() > CHART_POINTS) producedHistory.removeFirst();
        }
        synchronized (consumedHistory) {
            while (consumedHistory.size() < producedHistory.size()) {
                consumedHistory.addLast(consumedTotal);
            }
            if (consumedHistory.size() > CHART_POINTS) consumedHistory.removeFirst();
        }
        SwingUtilities.invokeLater(() -> chartPanel.repaint());
    }

    public void onItemConsumed(int consumerId, int item) {
        log("Consumidor " + consumerId + " consume: " + item);
        
        synchronized (consumedHistory) {
            consumedTotal++;
            consumedHistory.addLast(consumedTotal);
            if (consumedHistory.size() > CHART_POINTS) consumedHistory.removeFirst();
        }
        synchronized (producedHistory) {
            while (producedHistory.size() < consumedHistory.size()) {
                producedHistory.addLast(producedTotal);
            }
            if (producedHistory.size() > CHART_POINTS) producedHistory.removeFirst();
        }
        SwingUtilities.invokeLater(() -> chartPanel.repaint());
    }

    public void onBufferStateChanged(Integer[] snapshot, int mutex, int empty, int full) {
        SwingUtilities.invokeLater(() -> {
            // Actualizar slots del buffer
            for (int i = 0; i < snapshot.length && i < bufferSlots.size(); i++) {
                bufferSlots.get(i).setValue(snapshot[i]);
            }

            // Actualizar semáforos
            mutexDisplay.setValue(mutex);
            emptyDisplay.setValue(empty);
            fullDisplay.setValue(full);
        });
    }

    public void onProducerActive(int producerId) {
        SwingUtilities.invokeLater(() -> {
            ThreadStatusLabel label = producerLabels.get(producerId);
            if (label != null) {
                label.setStatus(ThreadStatusLabel.ThreadStatus.ACTIVE);
            }
        });
    }

    public void onProducerWaiting(int producerId, String reason) {
        SwingUtilities.invokeLater(() -> {
            ThreadStatusLabel label = producerLabels.get(producerId);
            if (label != null) {
                if (reason.contains("mutex")) {
                    label.setStatus(ThreadStatusLabel.ThreadStatus.BLOCKED);
                } else {
                    label.setStatus(ThreadStatusLabel.ThreadStatus.WAITING);
                }
            }
        });
    }

    public void onConsumerActive(int consumerId) {
        SwingUtilities.invokeLater(() -> {
            ThreadStatusLabel label = consumerLabels.get(consumerId);
            if (label != null) {
                label.setStatus(ThreadStatusLabel.ThreadStatus.ACTIVE);
            }
        });
    }

    public void onConsumerWaiting(int consumerId, String reason) {
        SwingUtilities.invokeLater(() -> {
            ThreadStatusLabel label = consumerLabels.get(consumerId);
            if (label != null) {
                if (reason.contains("mutex")) {
                    label.setStatus(ThreadStatusLabel.ThreadStatus.BLOCKED);
                } else {
                    label.setStatus(ThreadStatusLabel.ThreadStatus.WAITING);
                }
            }
        });
    }

    // Clases internas para componentes visuales personalizados

    /**
     * Slot individual del buffer.
     */
    private static class BufferSlot extends JPanel {
        private Integer value = null;
        private static final int SIZE = 80;

        public BufferSlot() {
            setPreferredSize(new Dimension(SIZE, SIZE));
            setOpaque(false);
        }

        public void setValue(Integer value) {
            this.value = value;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Sombra
            g2.setColor(new Color(0, 0, 0, 20));
            g2.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, 15, 15);

            // Fondo
            if (value != null) {
                // Degradado cuando está lleno
                GradientPaint gradient = new GradientPaint(
                    0, 0, ModernColors.PRIMARY_LIGHT,
                    0, getHeight(), ModernColors.PRIMARY
                );
                g2.setPaint(gradient);
            } else {
                g2.setColor(ModernColors.BUFFER_EMPTY);
            }
            g2.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 3, 15, 15);

            // Borde
            g2.setColor(ModernColors.BORDER);
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 3, 15, 15);

            // Valor
            if (value != null) {
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 24));
                FontMetrics fm = g2.getFontMetrics();
                String text = String.valueOf(value);
                int x = (getWidth() - fm.stringWidth(text)) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(text, x, y);
            }

            g2.dispose();
        }
    }

    /**
     * Display de semáforo.
     */
    private static class SemaphoreDisplay extends JPanel {
        private final String name;
        private int value;
        private int maxValue;

        public SemaphoreDisplay(String name, int initialValue) {
            this.name = name;
            this.value = initialValue;
            this.maxValue = initialValue > 0 ? initialValue : 1;
            setPreferredSize(new Dimension(150, 80));
            setOpaque(false);
        }

        public void setValue(int value) {
            this.value = value;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Fondo
            g2.setColor(ModernColors.SURFACE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

            // Borde
            g2.setColor(ModernColors.BORDER);
            g2.setStroke(new BasicStroke(1));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

            // Color según valor
            Color indicatorColor;
            if (value == 0) {
                indicatorColor = ModernColors.SEMAPHORE_UNAVAILABLE;
            } else if (value == maxValue) {
                indicatorColor = ModernColors.SEMAPHORE_AVAILABLE;
            } else {
                indicatorColor = ModernColors.SEMAPHORE_PARTIAL;
            }

            // Indicador circular
            g2.setColor(indicatorColor);
            g2.fillOval(15, 20, 30, 30);

            // Nombre
            g2.setColor(ModernColors.TEXT_PRIMARY);
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString(name, 55, 30);

            // Valor
            g2.setFont(new Font("SansSerif", Font.BOLD, 18));
            g2.drawString(String.valueOf(value), 55, 50);

            g2.dispose();
        }
    }

    /**
     * Label de estado de hilo.
     */
    private static class ThreadStatusLabel extends JPanel {
        enum ThreadType { PRODUCER, CONSUMER }
        enum ThreadStatus { INACTIVE, ACTIVE, WAITING, BLOCKED }

        private final String id;
        private final ThreadType type;
        private ThreadStatus status = ThreadStatus.INACTIVE;

        public ThreadStatusLabel(String id, ThreadType type) {
            this.id = id;
            this.type = type;
            setPreferredSize(new Dimension(100, 50));
            setOpaque(false);
        }

        public void setStatus(ThreadStatus status) {
            this.status = status;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Color según estado
            Color bgColor;
            switch (status) {
                case ACTIVE:
                    bgColor = ModernColors.THREAD_ACTIVE;
                    break;
                case WAITING:
                    bgColor = ModernColors.THREAD_WAITING;
                    break;
                case BLOCKED:
                    bgColor = ModernColors.THREAD_BLOCKED;
                    break;
                default:
                    bgColor = ModernColors.THREAD_INACTIVE;
            }

            // Fondo
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

            // Borde
            g2.setColor(bgColor.darker());
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

            // Texto
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            FontMetrics fm = g2.getFontMetrics();
            
            int x = (getWidth() - fm.stringWidth(id)) / 2;
            int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent() - 5;
            g2.drawString(id, x, y);

            // Estado
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            String statusText = status.toString().toLowerCase();
            fm = g2.getFontMetrics();
            x = (getWidth() - fm.stringWidth(statusText)) / 2;
            y = getHeight() - 10;
            g2.drawString(statusText, x, y);

            g2.dispose();
        }
    }

    /**
     * Panel de gráfica mejorado.
     */
    private class ModernChartPanel extends JPanel {
        public ModernChartPanel() {
            setBackground(ModernColors.CHART_BACKGROUND);
            setBorder(new RoundedBorder(ModernColors.BORDER));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int padding = 50;
            int plotW = w - 2 * padding;
            int plotH = h - 2 * padding;

            // Dibujar cuadrícula
            g2.setColor(ModernColors.CHART_GRID);
            g2.setStroke(new BasicStroke(1));
            for (int i = 0; i <= 10; i++) {
                int y = padding + (plotH * i / 10);
                g2.drawLine(padding, y, w - padding, y);
            }
            for (int i = 0; i <= 10; i++) {
                int x = padding + (plotW * i / 10);
                g2.drawLine(x, padding, x, h - padding);
            }

            // Ejes
            g2.setColor(ModernColors.TEXT_SECONDARY);
            g2.setStroke(new BasicStroke(2));
            g2.drawLine(padding, h - padding, w - padding, h - padding); // X
            g2.drawLine(padding, padding, padding, h - padding); // Y

            // Obtener datos
            Integer[] pData, cData;
            synchronized (producedHistory) {
                pData = producedHistory.toArray(new Integer[0]);
            }
            synchronized (consumedHistory) {
                cData = consumedHistory.toArray(new Integer[0]);
            }

            int points = Math.max(pData.length, cData.length);
            if (points < 2) {
                // Dibujar leyenda solamente
                drawLegend(g2, w, padding);
                g2.dispose();
                return;
            }

            // Escala
            int maxVal = 1;
            for (Integer v : pData) if (v != null) maxVal = Math.max(maxVal, v);
            for (Integer v : cData) if (v != null) maxVal = Math.max(maxVal, v);

            // Dibujar líneas
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Línea de producción
            g2.setColor(ModernColors.CHART_PRODUCED);
            for (int i = 1; i < pData.length; i++) {
                int x1 = padding + ((i - 1) * plotW / (points - 1));
                int x2 = padding + (i * plotW / (points - 1));
                int y1 = (h - padding) - (pData[i - 1] * plotH / maxVal);
                int y2 = (h - padding) - (pData[i] * plotH / maxVal);
                g2.drawLine(x1, y1, x2, y2);
            }

            // Línea de consumo
            g2.setColor(ModernColors.CHART_CONSUMED);
            for (int i = 1; i < cData.length; i++) {
                int x1 = padding + ((i - 1) * plotW / (points - 1));
                int x2 = padding + (i * plotW / (points - 1));
                int y1 = (h - padding) - (cData[i - 1] * plotH / maxVal);
                int y2 = (h - padding) - (cData[i] * plotH / maxVal);
                g2.drawLine(x1, y1, x2, y2);
            }

            // Leyenda
            drawLegend(g2, w, padding);

            g2.dispose();
        }

        private void drawLegend(Graphics2D g2, int w, int padding) {
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            
            // Producidos
            g2.setColor(ModernColors.CHART_PRODUCED);
            g2.fillOval(w - 200, 15, 12, 12);
            g2.setColor(ModernColors.TEXT_PRIMARY);
            g2.drawString("Producidos: " + producedTotal, w - 180, 25);

            // Consumidos
            g2.setColor(ModernColors.CHART_CONSUMED);
            g2.fillOval(w - 200, 35, 12, 12);
            g2.setColor(ModernColors.TEXT_PRIMARY);
            g2.drawString("Consumidos: " + consumedTotal, w - 180, 45);
        }
    }
}
