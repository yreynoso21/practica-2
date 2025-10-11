import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ArenaUSAC.java
 * Simulación de batallas por turnos usando hilos (threads).
 *
 * NOTAS:
 * - Ejecutar con Java 8+.
 * - Guarda/lee estado en archivos de texto simples (personajes.txt, historial.txt).
 */

public class ArenaUSAC {

    // Gestor principal
    private GestorPersonajes gestor;
    private Historial historial;
    private Scanner scanner;
    private static DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ArenaUSAC() {
        gestor = new GestorPersonajes();
        historial = new Historial();
        scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        ArenaUSAC app = new ArenaUSAC();
        app.cargarSiExiste();
        app.menuPrincipal();
    }

    private void menuPrincipal() {
        while (true) {
            System.out.println("\n--- ARENA USAC ---");
            System.out.println("1. Agregar personaje");
            System.out.println("2. Modificar personaje");
            System.out.println("3. Eliminar personaje");
            System.out.println("4. Visualizar personajes");
            System.out.println("5. Simular batalla automática");
            System.out.println("6. Ver historial de batallas");
            System.out.println("7. Buscar personaje por nombre/ID");
            System.out.println("8. Guardar estado en archivos");
            System.out.println("9. Cargar estado desde archivos");
            System.out.println("10. Ver datos del estudiante");
            System.out.println("0. Salir");
            System.out.print("Selecciona una opción: ");
            String opt = scanner.nextLine().trim();
            switch (opt) {
                case "1": agregarPersonaje(); break;
                case "2": modificarPersonaje(); break;
                case "3": eliminarPersonaje(); break;
                case "4": mostrarPersonajes(); break;
                case "5": simularBatalla(); break;
                case "6": historial.mostrarHistorial(); break;
                case "7": buscarPersonaje(); break;
                case "8": guardarEstado(); break;
                case "9": cargarEstado(); break;
                case "10": mostrarDatosEstudiante(); break;
                case "0": 
                    System.out.println("Saliendo... guardando automáticamente.");
                    guardarEstado();
                    return;
                default:
                    System.out.println("Opción inválida.");
            }
        }
    }

    /* ---------- Funciones del menú ---------- */

    private void agregarPersonaje() {
        System.out.println("\n--- Agregar Personaje ---");
        try {
            System.out.print("Nombre: ");
            String nombre = scanner.nextLine().trim();
            if (nombre.isEmpty()) { System.out.println("Nombre no puede estar vacío."); return; }
            if (gestor.nombreExiste(nombre)) { System.out.println("Ya existe un personaje con ese nombre."); return; }

            System.out.print("Arma: ");
            String arma = scanner.nextLine().trim();

            int hp = pedirEntero("Puntos de vida (HP) [100-500]: ", 100, 500);
            int ataque = pedirEntero("Nivel de ataque [10-100]: ", 10, 100);
            int velocidad = pedirEntero("Velocidad [1-10]: ", 1, 10);
            int agilidad = pedirEntero("Agilidad [1-10]: ", 1, 10);
            int defensa = pedirEntero("Defensa [1-50]: ", 1, 50);

            Personaje p = new Personaje(nombre, arma, hp, ataque, velocidad, agilidad, defensa);
            gestor.agregar(p);
            System.out.println("Personaje agregado con ID: " + p.getId());
        } catch (InputMismatchException e) {
            System.out.println("Entrada inválida. Operación cancelada.");
            scanner.nextLine();
        }
    }

    private void modificarPersonaje() {
        System.out.println("\n--- Modificar Personaje ---");
        Personaje p = pedirPersonajePorIdONombre();
        if (p == null) return;

        System.out.println("Datos actuales:");
        System.out.println(p);

        System.out.print("Nuevo arma (enter = mantener): ");
        String arma = scanner.nextLine().trim();
        if (!arma.isEmpty()) p.setArma(arma);

        Integer hp = pedirEnteroOpcional("Nuevo HP [100-500] (enter = mantener): ", 100, 500);
        Integer ataque = pedirEnteroOpcional("Nuevo ataque [10-100] (enter = mantener): ", 10, 100);
        Integer velocidad = pedirEnteroOpcional("Nueva velocidad [1-10] (enter = mantener): ", 1, 10);
        Integer agilidad = pedirEnteroOpcional("Nueva agilidad [1-10] (enter = mantener): ", 1, 10);
        Integer defensa = pedirEnteroOpcional("Nueva defensa [1-50] (enter = mantener): ", 1, 50);

        if (hp != null) p.setHpMax(hp);
        if (ataque != null) p.setAtaque(ataque);
        if (velocidad != null) p.setVelocidad(velocidad);
        if (agilidad != null) p.setAgilidad(agilidad);
        if (defensa != null) p.setDefensa(defensa);

        System.out.println("Personaje actualizado.");
    }

    private void eliminarPersonaje() {
        System.out.println("\n--- Eliminar Personaje ---");
        Personaje p = pedirPersonajePorIdONombre();
        if (p == null) return;
        System.out.println("¿Seguro que deseas eliminar a " + p.getNombre() + " (ID " + p.getId() + ")? (s/n)");
        String r = scanner.nextLine().trim().toLowerCase();
        if (r.equals("s") || r.equals("si")) {
            gestor.eliminar(p.getId());
            System.out.println("Personaje eliminado. Nota: su nombre permanecerá en el historial de batallas si aparece allí.");
        } else {
            System.out.println("Operación cancelada.");
        }
    }

    private void mostrarPersonajes() {
        System.out.println("\n--- Personajes Registrados ---");
        List<Personaje> lista = gestor.listar();
        if (lista.isEmpty()) {
            System.out.println("No hay personajes registrados.");
            return;
        }
        for (Personaje p : lista) {
            System.out.println(p.resumen());
        }
    }

    private void simularBatalla() {
        System.out.println("\n--- Simular Batalla Automática ---");
        System.out.println("Selecciona el primer personaje (por ID o nombre):");
        Personaje p1 = pedirPersonajePorIdONombre();
        if (p1 == null) return;
        System.out.println("Selecciona el segundo personaje (por ID o nombre):");
        Personaje p2 = pedirPersonajePorIdONombre();
        if (p2 == null) return;
        if (p1.getId() == p2.getId()) {
            System.out.println("Los personajes deben ser distintos.");
            return;
        }
        if (!p1.estaVivo() || !p2.estaVivo()) {
            System.out.println("Ambos personajes deben tener HP > 0 para iniciar la batalla.");
            return;
        }
        Batalla batalla = new Batalla(p1.copyForBattle(), p2.copyForBattle(), historial);
        batalla.iniciar(); // bloquea hasta que termina
    }

    private void buscarPersonaje() {
        System.out.println("\n--- Buscar Personaje ---");
        Personaje p = pedirPersonajePorIdONombre();
        if (p == null) return;
        System.out.println(p);
        int total = historial.cantidadParticipaciones(p.getNombre());
        System.out.println("Total de batallas en las que ha participado (según historial): " + total);
        System.out.println("Resultados en historial: " + historial.resumenResultadosPorNombre(p.getNombre()));
    }

    private void guardarEstado() {
        try {
            gestor.guardar("personajes.txt");
            historial.guardar("historial.txt");
            System.out.println("Estado guardado en archivos: personajes.txt, historial.txt");
        } catch (IOException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    private void cargarEstado() {
        try {
            gestor.cargar("personajes.txt");
            historial.cargar("historial.txt");
            System.out.println("Estado cargado desde archivos.");
        } catch (IOException e) {
            System.out.println("Error al cargar: " + e.getMessage());
        }
    }

    private void cargarSiExiste() {
        File f1 = new File("personajes.txt");
        File f2 = new File("historial.txt");
        if (f1.exists() || f2.exists()) {
            System.out.println("Se encontraron archivos de estado. ¿Deseas cargarlos? (s/n): ");
            String r = scanner.nextLine().trim().toLowerCase();
            if (r.equals("s") || r.equals("si")) {
                cargarEstado();
            } else {
                System.out.println("No se cargaron archivos.");
            }
        }
    }

    private void mostrarDatosEstudiante() {
        System.out.println("\n--- Datos del Estudiante ---");
        System.out.println("Nombre: [TU NOMBRE AQUÍ]");
        System.out.println("Carné: [TU CARNÉ AQUÍ]");
        System.out.println("Curso: Programación Estructurada (JAVA)");
        System.out.println("Fecha: " + LocalDateTime.now().format(dtf));
    }

    /* ---------- Utilidades de entrada ---------- */

    private int pedirEntero(String mensaje, int min, int max) {
        while (true) {
            System.out.print(mensaje);
            String line = scanner.nextLine().trim();
            try {
                int v = Integer.parseInt(line);
                if (v < min || v > max) {
                    System.out.println("Valor fuera de rango.");
                } else return v;
            } catch (NumberFormatException e) {
                System.out.println("Por favor ingresa un entero válido.");
            }
        }
    }

    private Integer pedirEnteroOpcional(String mensaje, int min, int max) {
        while (true) {
            System.out.print(mensaje);
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) return null;
            try {
                int v = Integer.parseInt(line);
                if (v < min || v > max) {
                    System.out.println("Valor fuera de rango.");
                } else return v;
            } catch (NumberFormatException e) {
                System.out.println("Por favor ingresa un entero válido o presiona Enter para mantener.");
            }
        }
    }

    private Personaje pedirPersonajePorIdONombre() {
        System.out.print("Ingresa ID o nombre: ");
        String in = scanner.nextLine().trim();
        if (in.isEmpty()) { System.out.println("Entrada vacía."); return null; }
        Personaje p = null;
        try {
            int id = Integer.parseInt(in);
            p = gestor.buscarPorId(id);
        } catch (NumberFormatException e) {
            p = gestor.buscarPorNombre(in);
        }
        if (p == null) {
            System.out.println("Personaje no encontrado.");
        }
        return p;
    }

    /* ---------- Clases internas / auxiliares (fuera podrían ir en archivos separados) ---------- */

}

/* ---------- Clase Personaje ---------- */
class Personaje {
    private static AtomicInteger ID_GENERATOR = new AtomicInteger(1);

    private final int id;
    private String nombre;
    private String arma;
    private int hpMax;
    private int hpActual;
    private int ataque;
    private int velocidad; // 1..10
    private int agilidad; // 1..10
    private int defensa; // 1..50

    public Personaje(String nombre, String arma, int hpMax, int ataque, int velocidad, int agilidad, int defensa) {
        this.id = ID_GENERATOR.getAndIncrement();
        this.nombre = nombre;
        this.arma = arma;
        this.hpMax = hpMax;
        this.hpActual = hpMax;
        this.ataque = ataque;
        this.velocidad = velocidad;
        this.agilidad = agilidad;
        this.defensa = defensa;
    }

    // Constructor para cargar con ID específico (usado en gestor)
    public Personaje(int id, String nombre, String arma, int hpMax, int ataque, int velocidad, int agilidad, int defensa) {
        this.id = id;
        this.nombre = nombre;
        this.arma = arma;
        this.hpMax = hpMax;
        this.hpActual = hpMax;
        this.ataque = ataque;
        this.velocidad = velocidad;
        this.agilidad = agilidad;
        this.defensa = defensa;
        // ajustar generador si el id es mayor
        synchronized (Personaje.class) {
            if (id >= ID_GENERATOR.get()) ID_GENERATOR.set(id + 1);
        }
    }

    // Copia preparada para batalla (con hpActual copiado)
    public Personaje copyForBattle() {
        Personaje p = new Personaje(this.id, this.nombre, this.arma, this.hpMax, this.ataque, this.velocidad, this.agilidad, this.defensa);
        p.hpActual = this.hpActual;
        return p;
    }

    // Synchronized para concurrencia
    public synchronized boolean recibirDaño(int daño) {
        if (!estaVivo()) return false;
        hpActual -= daño;
        if (hpActual < 0) hpActual = 0;
        return !estaVivo();
    }

    public synchronized int getHpActual() { return hpActual; }
    public synchronized void setHpActual(int val) { hpActual = val; }
    public int getHpMax() { return hpMax; }
    public void setHpMax(int hp) { this.hpMax = hp; if (hp < 1) hp = 1; if (hpActual > hp) hpActual = hp; }
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String n) { this.nombre = n; }
    public String getArma() { return arma; }
    public void setArma(String a) { this.arma = a; }
    public int getAtaque() { return ataque; }
    public void setAtaque(int a) { this.ataque = a; }
    public int getVelocidad() { return velocidad; }
    public void setVelocidad(int v) { this.velocidad = v; }
    public int getAgilidad() { return agilidad; }
    public void setAgilidad(int a) { this.agilidad = a; }
    public int getDefensa() { return defensa; }
    public void setDefensa(int d) { this.defensa = d; }

    public boolean estaVivo() { return hpActual > 0; }

    public String resumen() {
        return String.format("ID:%d | %s | Arma:%s | HP:%d/%d | ATQ:%d | DEF:%d | AGI:%d | VEL:%d",
                id, nombre, arma, hpActual, hpMax, ataque, defensa, agilidad, velocidad);
    }

    @Override
    public String toString() {
        return "Personaje{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", arma='" + arma + '\'' +
                ", hpActual=" + hpActual +
                ", hpMax=" + hpMax +
                ", ataque=" + ataque +
                ", velocidad=" + velocidad +
                ", agilidad=" + agilidad +
                ", defensa=" + defensa +
                '}';
    }
}

/* ---------- Gestor de Personajes (registro, guardar, cargar, buscar) ---------- */
class GestorPersonajes {
    private Map<Integer, Personaje> mapa;
    public GestorPersonajes() {
        mapa = new HashMap<>();
    }

    public void agregar(Personaje p) {
        mapa.put(p.getId(), p);
    }

    public void eliminar(int id) {
        mapa.remove(id);
    }

    public Personaje buscarPorId(int id) {
        Personaje p = mapa.get(id);
        if (p != null) return p;
        return null;
    }

    public Personaje buscarPorNombre(String nombre) {
        for (Personaje p : mapa.values()) {
            if (p.getNombre().equalsIgnoreCase(nombre)) return p;
        }
        return null;
    }

    public boolean nombreExiste(String nombre) {
        return buscarPorNombre(nombre) != null;
    }

    public List<Personaje> listar() {
        List<Personaje> l = new ArrayList<>(mapa.values());
        l.sort(Comparator.comparingInt(Personaje::getId));
        return l;
    }

    public void guardar(String archivo) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(archivo))) {
            for (Personaje p : listadoOrdenado()) {
                // Formato: id|nombre|arma|hpMax|ataque|velocidad|agilidad|defensa
                pw.printf("%d|%s|%s|%d|%d|%d|%d|%d%n",
                        p.getId(),
                        escapar(p.getNombre()),
                        escapar(p.getArma()),
                        p.getHpMax(),
                        p.getAtaque(),
                        p.getVelocidad(),
                        p.getAgilidad(),
                        p.getDefensa());
            }
        }
    }

    public void cargar(String archivo) throws IOException {
        File f = new File(archivo);
        if (!f.exists()) return;
        mapa.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|", -1);
                if (parts.length < 8) continue;
                int id = Integer.parseInt(parts[0]);
                String nombre = desEscapar(parts[1]);
                String arma = desEscapar(parts[2]);
                int hpMax = Integer.parseInt(parts[3]);
                int ataque = Integer.parseInt(parts[4]);
                int velocidad = Integer.parseInt(parts[5]);
                int agilidad = Integer.parseInt(parts[6]);
                int defensa = Integer.parseInt(parts[7]);
                Personaje p = new Personaje(id, nombre, arma, hpMax, ataque, velocidad, agilidad, defensa);
                mapa.put(p.getId(), p);
            }
        }
    }

    private List<Personaje> listadoOrdenado() {
        List<Personaje> l = new ArrayList<>(mapa.values());
        l.sort(Comparator.comparingInt(Personaje::getId));
        return l;
    }

    private String escapar(String s) {
        return s.replace("|", " ");
    }

    private String desEscapar(String s) {
        return s;
    }
}

/* ---------- Clase Batalla: gestiona dos hilos ---------- */
class Batalla {
    private Personaje a;
    private Personaje b;
    private Historial historial;
    private List<String> bitacora = Collections.synchronizedList(new ArrayList<>());
    private volatile boolean finalizada = false;

    public Batalla(Personaje a, Personaje b, Historial historial) {
        this.a = a;
        this.b = b;
        this.historial = historial;
    }

    public void iniciar() {
        System.out.println("\n--- Iniciando Batalla: " + a.getNombre() + " vs " + b.getNombre() + " ---");
        String inicio = "BATALLA: " + a.getNombre() + " vs " + b.getNombre() + " - Inicio: " + LocalDateTime.now().format(ArenaUSAC.dtf);
        bitacora.add(inicio);
        System.out.println(inicio);

        BatallaThread t1 = new BatallaThread(a, b, this);
        BatallaThread t2 = new BatallaThread(b, a, this);

        t1.start();
        t2.start();

        // esperar que termine la batalla
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            // ignorar
        }

        // Determinar ganador
        String resultado;
        if (a.estaVivo() && !b.estaVivo()) {
            resultado = a.getNombre() + " gana";
        } else if (b.estaVivo() && !a.estaVivo()) {
            resultado = b.getNombre() + " gana";
        } else {
            resultado = "Empate";
        }

        String fin = "FIN Batalla: " + resultado + " - " + LocalDateTime.now().format(ArenaUSAC.dtf);
        bitacora.add(fin);
        System.out.println(fin);

        // Imprimir bitacora completa en consola
        System.out.println("\n--- Bitácora de la pelea ---");
        for (String s : bitacora) System.out.println(s);

        // Registrar en historial (guardar snapshot)
        RegistroBatalla reg = new RegistroBatalla(LocalDateTime.now(), a.getNombre(), b.getNombre(), resultado, new ArrayList<>(bitacora));
        historial.agregarRegistro(reg);

        finalizada = true;
    }

    // llamado por los threads para anotar eventos en bitácora
    public void anotar(String evento) {
        String linea = "[" + LocalDateTime.now().format(ArenaUSAC.dtf) + "] " + evento;
        bitacora.add(linea);
        System.out.println(linea);
    }

    public boolean estaFinalizada() { return finalizada; }
}

/* ---------- Hilo que representa la acción de un personaje ---------- */
class BatallaThread extends Thread {
    private Personaje self;
    private Personaje enemigo;
    private Batalla contexto;
    private Random rnd = new Random();

    public BatallaThread(Personaje self, Personaje enemigo, Batalla ctx) {
        this.self = self;
        this.enemigo = enemigo;
        this.contexto = ctx;
    }

    @Override
    public void run() {
        // Sleep base: 1000/velocidad ms
        long sleepBase = Math.max(1, 1000 / Math.max(1, self.getVelocidad()));
        while (!contexto.estaFinalizada() && self.estaVivo() && enemigo.estaVivo()) {
            try {
                Thread.sleep(sleepBase);
            } catch (InterruptedException e) {
                break;
            }

            // Chequear de nuevo si batalla finalizó
            if (!self.estaVivo() || !enemigo.estaVivo() || contexto.estaFinalizada()) break;

            // Determinar si ataca o es esquivado
            double dodgeChance = Math.min(0.9, enemigo.getAgilidad() * 0.05); // 1..10 -> 0.05..0.5 (5%..50%)
            boolean enemigoEsquiva = rnd.nextDouble() < dodgeChance;
            String evento;
            if (enemigoEsquiva) {
                evento = String.format("%s ataca a %s - Falló (esquiva).", self.getNombre(), enemigo.getNombre());
                contexto.anotar(evento);
            } else {
                // Calcular daño: ataque - defensa (mínimo 1)
                int dañoBase = Math.max(1, self.getAtaque() - enemigo.getDefensa());
                // Añadir variación +-10%
                int variacion = (int) (dañoBase * 0.1);
                int dañoReal = dañoBase + rnd.nextInt(variacion * 2 + 1) - variacion;
                if (dañoReal < 1) dañoReal = 1;
                boolean muerto = enemigo.recibirDaño(dañoReal);
                evento = String.format("%s ataca a %s con %s causando %d daño. HP %s: %d/%d", 
                    self.getNombre(), enemigo.getNombre(), self.getArma(), dañoReal, 
                    enemigo.getNombre(), enemigo.getHpActual(), enemigo.getHpMax());
                contexto.anotar(evento);
                if (muerto) {
                    contexto.anotar(String.format("%s ha quedado fuera de combate.", enemigo.getNombre()));
                    break;
                }
            }
        }
    }
}

/* ---------- Historial de batallas ---------- */
class Historial {
    private List<RegistroBatalla> registros = new ArrayList<>();

    public synchronized void agregarRegistro(RegistroBatalla r) {
        registros.add(r);
    }

    public synchronized void mostrarHistorial() {
        System.out.println("\n--- Historial de Batallas ---");
        if (registros.isEmpty()) {
            System.out.println("No hay batallas registradas.");
            return;
        }
        int i = 1;
        for (RegistroBatalla r : registros) {
            System.out.println("Número de batalla: " + i++);
            System.out.println("Fecha: " + r.getFecha().format(ArenaUSAC.dtf));
            System.out.println("Participantes: " + r.getParticipanteA() + " vs " + r.getParticipanteB());
            System.out.println("Resultado: " + r.getResultado());
            System.out.println("Bitácora:");
            for (String s : r.getBitacora()) {
                System.out.println("  " + s);
            }
            System.out.println("-----");
        }
    }

    public synchronized int cantidadParticipaciones(String nombre) {
        int c = 0;
        for (RegistroBatalla r : registros) {
            if (r.getParticipanteA().equalsIgnoreCase(nombre) || r.getParticipanteB().equalsIgnoreCase(nombre)) c++;
        }
        return c;
    }

    public synchronized String resumenResultadosPorNombre(String nombre) {
        int ganadas = 0, perdidas = 0, empates = 0;
        for (RegistroBatalla r : registros) {
            String res = r.getResultado();
            if (res.toLowerCase().contains("empate")) empates++;
            else if (res.toLowerCase().contains(nombre.toLowerCase()) && res.toLowerCase().contains("gana")) ganadas++;
            else if ((r.getParticipanteA().equalsIgnoreCase(nombre) || r.getParticipanteB().equalsIgnoreCase(nombre)) && res.toLowerCase().contains("gana")) perdidas++;
        }
        return String.format("Ganadas: %d | Perdidas: %d | Empates: %d", ganadas, perdidas, empates);
    }

    public synchronized void guardar(String archivo) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(archivo))) {
            for (RegistroBatalla r : registros) {
                // Guardar en formato simple: fecha|A|B|resultado|bitacoraLine1~~bitacoraLine2~~...
                String joined = String.join("~~", r.getBitacora());
                pw.printf("%s|%s|%s|%s|%s%n",
                        r.getFecha().format(ArenaUSAC.dtf),
                        escapar(r.getParticipanteA()),
                        escapar(r.getParticipanteB()),
                        escapar(r.getResultado()),
                        escapar(joined));
            }
        }
    }

    public synchronized void cargar(String archivo) throws IOException {
        File f = new File(archivo);
        if (!f.exists()) return;
        registros.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|", -1);
                if (parts.length < 5) continue;
                LocalDateTime fecha = LocalDateTime.parse(parts[0], ArenaUSAC.dtf);
                String a = desEscapar(parts[1]);
                String b = desEscapar(parts[2]);
                String resultado = desEscapar(parts[3]);
                String joined = desEscapar(parts[4]);
                List<String> bitacora = new ArrayList<>();
                if (!joined.isEmpty()) {
                    String[] items = joined.split("~~");
                    Collections.addAll(bitacora, items);
                }
                RegistroBatalla r = new RegistroBatalla(fecha, a, b, resultado, bitacora);
                registros.add(r);
            }
        }
    }

    private String escapar(String s) {
        return s.replace("|", " ");
    }
    private String desEscapar(String s) { return s; }
}

/* ---------- Registro de una batalla (snapshot) ---------- */
class RegistroBatalla {
    private LocalDateTime fecha;
    private String participanteA;
    private String participanteB;
    private String resultado;
    private List<String> bitacora;

    public RegistroBatalla(LocalDateTime fecha, String a, String b, String resultado, List<String> bitacora) {
        this.fecha = fecha;
        this.participanteA = a;
        this.participanteB = b;
        this.resultado = resultado;
        this.bitacora = bitacora;
    }

    public LocalDateTime getFecha() { return fecha; }
    public String getParticipanteA() { return participanteA; }
    public String getParticipanteB() { return participanteB; }
    public String getResultado() { return resultado; }
    public List<String> getBitacora() { return bitacora; }
}
