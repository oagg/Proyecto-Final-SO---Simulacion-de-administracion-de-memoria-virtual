================================================================================
PROYECTO FINAL - SIMULACION DE ADMINISTRACION DE MEMORIA VIRTUAL
Sistemas Operativos
================================================================================

INTEGRANTES DEL GRUPO:
- Omar Andres Gordillo G.

================================================================================
DESCRIPCION GENERAL
================================================================================

Este proyecto simula un sistema de Administracion de Memoria Virtual en Java.
Se considera un solo proceso y unicamente sus accesos a memoria (no se simula
la ejecucion real del proceso). La simulacion utiliza un paquete llamado
vmsimulation que contiene la infraestructura base de la simulacion.

El paquete vmsimulation (proporcionado por el profesor, no se modifica) contiene:
  - MainMemory.java     : Abstraccion de la RAM (memoria principal)
  - BackingStore.java   : Abstraccion del disco (almacenamiento secundario)
  - BitwiseToolbox.java : Clase utilitaria para manipulacion de bits
  - MemoryException.java: Clase de excepcion para errores de memoria
  - Simulator.java      : El simulador que usa carga dinamica de clases para
                          probar cada version del administrador de memoria

================================================================================
COMO COMPILAR Y EJECUTAR
================================================================================

Desde el directorio Final-Proj (donde esta vmsimulation.jar):

  1. Extraer el JAR:
       jar -xf vmsimulation.jar

  2. Compilar todas las versiones:
       javac -cp vmsimulation.jar src/vmmanager/*.java

  3. Ejecutar una version especifica:
       java -cp "src:vmsimulation.jar:." vmsimulation/Simulator V0 <args>
       java -cp "src:vmsimulation.jar:." vmsimulation/Simulator V1 <args>

================================================================================
DESCRIPCION DE CADA VERSION
================================================================================

--------------------------------------------------------------------------------
V0 - VirtualMemoryManagerV0.java
Solo Direcciones Fisicas (sin disco, sin traduccion de direcciones)
--------------------------------------------------------------------------------

QUE HACE:
  Simula un sistema con solo RAM y direccionamiento fisico directo. No hay disco,
  no hay memoria virtual, no hay tabla de paginas. Es el caso mas simple, similar
  a como funcionaban las computadoras en los anos 60. El simulador inicializa
  toda la RAM en cero y luego realiza transacciones aleatorias de lectura y
  escritura usando direcciones fisicas directamente.

COMO FUNCIONA:
  - readByte(address): extrae los N bits bajos de la direccion fisica de 32 bits
    (donde N = log2(tamano de RAM)), lee el byte de la RAM e imprime el resultado.
  - writeByte(address, value): mismo proceso de extraccion de bits, escribe el
    byte en RAM e imprime la operacion.
  - printMemoryContent(): imprime cada direccion y su valor en formato binario.

  La clave es que la RAM simulada es mucho menor que 2^32 bytes, por lo que se
  usa BitwiseToolbox.extractBits() para extraer solo los bits relevantes de la
  direccion de 32 bits.

COMO EJECUTAR:
  java -cp "src:vmsimulation.jar:." vmsimulation/Simulator V0 <tamano RAM> <num transacciones> <semilla>

EJEMPLO:
  java -cp "src:vmsimulation.jar:." vmsimulation/Simulator V0 16 5 0

LO QUE HICE:
  - Implemente los tres metodos: writeByte, readByte y printMemoryContent.
  - Agregue la variable numBits calculada como log2(ram.size()) en el constructor.
  - Agregue el metodo privado toBinaryString() para formatear las direcciones
    en binario con ceros a la izquierda.
  - Corregi las firmas de los metodos de Integer/Byte (objetos) a int/byte
    (tipos primitivos) para que el Simulator pueda cargar la clase correctamente.

--------------------------------------------------------------------------------
V1 - VirtualMemoryManagerV1.java
Traduccion de Direcciones Virtuales con Tabla de Paginas (RAM = disco)
--------------------------------------------------------------------------------

QUE HACE:
  Introduce memoria virtual con paginacion bajo demanda. El espacio de
  direcciones del proceso vive en disco, y las paginas se cargan a RAM
  cuando se acceden por primera vez (fallo de pagina). En esta version el
  tamano de la RAM es igual al tamano del disco, por lo que nunca es necesario
  desalojar paginas: todo el espacio de direcciones cabe en RAM a la vez.

COMO FUNCIONA:
  - La direccion virtual se divide en dos partes:
      * VPN (Numero de Pagina Virtual): los bits altos, indice en la tabla de paginas
      * Offset: los bits bajos, posicion dentro de la pagina
  - Un arreglo pageTable[] mapea cada VPN a un numero de frame en RAM (-1 si
    la pagina no esta cargada).
  - Al acceder a memoria, si la pagina no esta en RAM ocurre un fallo de pagina:
    se carga desde disco al siguiente frame libre y se actualiza la tabla.
  - La direccion fisica se calcula como: frame * pageSize + offset.
  - Se lleva conteo de fallos de pagina y bytes transferidos entre RAM y disco.
  - writeBackAllPagesToDisk(): escribe todas las paginas cargadas de vuelta al disco.
  - printDiskContent(): imprime el contenido actual de todas las paginas en disco.

VARIABLES AGREGADAS:
  - pageTable[]: mapea VPN -> numero de frame (-1 = no esta en RAM)
  - pageFaultCount: numero de fallos de pagina ocurridos
  - transferedByteCount: total de bytes movidos entre RAM y disco
  - nextFreeFrame: siguiente frame disponible en RAM

COMO EJECUTAR:
  java -cp "src:vmsimulation.jar:." vmsimulation/Simulator V1 <RAM> <disco> <pagina> <transacciones> <semilla>

EJEMPLO:
  java -cp "src:vmsimulation.jar:." vmsimulation/Simulator V1 32 32 4 4 1

LO QUE HICE:
  - Implemente todos los metodos: writeByte, readByte, printMemoryContent,
    printDiskContent, writeBackAllPagesToDisk, getPageFaultCount,
    getTransferedByteCount.
  - Agregue el metodo privado translate() que maneja la logica de traduccion
    de direccion virtual a fisica, incluyendo el manejo de fallos de pagina.
  - Inicialice la tabla de paginas en el constructor con -1 en todas las entradas.

================================================================================
LO QUE FALTA POR IMPLEMENTAR
================================================================================

  V2 - Reemplazo de Paginas FIFO
       La RAM es mas pequena que el disco. Cuando la RAM esta llena y se necesita
       cargar una nueva pagina, se desaloja la pagina mas antigua en memoria
       (la primera que fue cargada) de vuelta al disco.

  V3 - Bit de Suciedad (Dirty Bit)
       Se agrega un bit de suciedad a cada entrada de la tabla de paginas. Una
       pagina solo se escribe de vuelta al disco al desalojarla si fue modificada
       (esta sucia). Las paginas limpias se descartan sin escribir al disco.

  V4 - Reemplazo de Paginas LRU
       En lugar de desalojar la pagina mas antigua (FIFO), se desaloja la pagina
       menos recientemente usada (LRU). Se combina con el dirty bit de V3.

================================================================================
