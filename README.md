# Sistema Productor-Consumidor con Semáforos 🔄

Una implementación moderna y visual del clásico problema de sincronización Productor-Consumidor usando semáforos en Java.

## ✨ Características

### 🎨 Interfaz Moderna
- **Diseño responsive** y profesional con paleta de colores moderna
- **Componentes personalizados** con bordes redondeados y efectos visuales
- **Animaciones sutiles** y transiciones suaves
- **Visualización en tiempo real** del estado del buffer y semáforos

### 🏗️ Arquitectura MVC
El proyecto sigue el patrón **Modelo-Vista-Controlador** para separación de responsabilidades:

```
src/main/java/dev/shoangenes/productorconsumidor/
├── model/              # Lógica de negocio
│   ├── Buffer.java
│   ├── BufferListener.java
│   ├── Producer.java
│   └── Consumer.java
├── view/               # Interfaz gráfica
│   └── ModernProducerConsumerView.java
├── controller/         # Coordinación
│   └── ProducerConsumerController.java
├── ui/                 # Componentes reutilizables
│   ├── ModernButton.java
│   ├── ModernPanel.java
│   ├── ModernSlider.java
│   ├── ModernColors.java
│   └── RoundedBorder.java
└── Main.java           # Punto de entrada
```

### ⚙️ Funcionalidades

#### Visualización
- 📦 **Buffer circular visual** con slots animados
- 🔒 **Semáforos** (mutex, empty, full) con indicadores de color
- 🏭 **Estado de productores** en tiempo real (activo, esperando, bloqueado)
- 🛒 **Estado de consumidores** en tiempo real
- 📊 **Gráfica de producción vs consumo** con historia deslizante
- 📝 **Log de eventos** con timestamps

#### Control Dinámico
- ▶️ **Iniciar/Detener** simulación
- ➕ **Agregar productores/consumidores** en tiempo de ejecución
- ➖ **Remover productores/consumidores** dinámicamente
- ⚡ **Ajustar velocidad** de producción/consumo con sliders
- ↻ **Resetear gráfica** de estadísticas

### 🔐 Sincronización

Implementa el algoritmo clásico con 3 semáforos:

- **mutex**: Exclusión mutua (1 permiso)
- **empty**: Espacios disponibles (N permisos, donde N = tamaño del buffer)
- **full**: Espacios ocupados (0 permisos inicialmente)

#### Productor
```
empty.acquire()    // Esperar espacio disponible
mutex.acquire()    // Entrar en sección crítica
// ... producir ...
mutex.release()    // Salir de sección crítica
full.release()     // Señalar elemento disponible
```

#### Consumidor
```
full.acquire()     // Esperar elemento disponible
mutex.acquire()    // Entrar en sección crítica
// ... consumir ...
mutex.release()    // Salir de sección crítica
empty.release()    // Señalar espacio disponible
```

## 🚀 Ejecución

### Requisitos
- Java 11 o superior
- Gradle (incluido con wrapper)

### Compilar y ejecutar

#### En Windows:
```bash
gradlew run
```

#### En Linux/Mac:
```bash
./gradlew run
```

### Generar JAR ejecutable:
```bash
gradlew build
java -jar build/libs/productor-consumidor-1.0-SNAPSHOT.jar
```

## 🎮 Uso

1. **Iniciar la simulación**: Click en "▶ Iniciar"
2. **Ajustar velocidad**: Usar los sliders de delay
3. **Agregar hilos**: Botones "+ Productor" / "+ Consumidor"
4. **Remover hilos**: Botones "- Productor" / "- Consumidor"
5. **Observar**: 
   - Buffer visual mostrando elementos
   - Estados de semáforos (verde = disponible, rojo = bloqueado)
   - Estados de hilos (verde = activo, amarillo = esperando, rojo = bloqueado)
   - Gráfica de rendimiento
6. **Detener**: Click en "■ Detener"

## 🎨 Paleta de Colores

- **Primario**: Azul cornflower (#6495ED)
- **Secundario**: Púrpura medio (#9370DB)
- **Éxito**: Verde (#4CAF50)
- **Advertencia**: Ámbar (#FFC107)
- **Error**: Rojo (#F44336)
- **Fondo**: Gris-azul claro (#F5F7FA)

## 📚 Conceptos Académicos

Este proyecto demuestra:

1. **Sincronización de hilos** usando semáforos
2. **Problema del productor-consumidor** (bounded buffer)
3. **Exclusión mutua** y secciones críticas
4. **Prevención de deadlocks** mediante orden consistente de adquisición
5. **Buffer circular** con punteros de lectura/escritura
6. **Patrón arquitectónico MVC**
7. **Programación concurrente** en Java
8. **Observer pattern** para desacoplamiento

## 🛠️ Extensiones Posibles

- [ ] Múltiples buffers interconectados
- [ ] Diferentes estrategias de scheduling
- [ ] Métricas avanzadas (throughput, latencia)
- [ ] Guardar/cargar configuraciones
- [ ] Modo paso a paso para debugging
- [ ] Visualización 3D del buffer
- [ ] Soporte para múltiples tipos de items

## 👨‍💻 Autor

**MiniMax Agent**

## 📄 Licencia

Este proyecto es de uso académico y educativo.
