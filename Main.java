import java.util.*;

/**
 * Tecnicatura Universitaria en Programación Full Stack
 * Proyecto consola: "Todo Servicios"
 * Requisitos: JDK 17, salida consola, un solo archivo (Main).
 * Estructuras: solo arreglos y matrices (sin colecciones persistentes).
 * Comentarios sobrios. Semillas de Córdoba, AR. Capacidades fijas.
 */
public class Main {

    // --- Configuración general ---
    static final int MAX_USUARIOS = 100;
    static final int MAX_CATEGORIAS = 20;
    static final int MAX_CIUDADES = 50;
    static final int MAX_PRESTADORES = 100;
    static final int MAX_SERVICIOS = 100;
    static final int MAX_RESEÑAS = 300; // tope 300 chars en comentario
    static final int MAX_CLIENTES = 100;
    static final int MAX_ROLES = 3; // ADMIN, PRESTADOR, CLIENTE
    static final int MAX_SEMILLAS = 25; // mínimo de semillas por entidad principal

    // --- Roles ---
    static final int ROL_ADMIN = 1;
    static final int ROL_PRESTADOR = 2;
    static final int ROL_CLIENTE = 3;

    // --- Usuarios ---
    static int[] usrId = new int[MAX_USUARIOS];
    static String[] usrNombre = new String[MAX_USUARIOS];
    static String[] usrEmail = new String[MAX_USUARIOS];
    static String[] usrTelefono = new String[MAX_USUARIOS];
    static String[] usrPassword = new String[MAX_USUARIOS];
    static int[] usrRol = new int[MAX_USUARIOS];
    static boolean[] usrActivo = new boolean[MAX_USUARIOS];
    static int usuariosCount = 0;
    static int autoUsrId = 1;

    // --- Categorías ---
    static int[] catId = new int[MAX_CATEGORIAS];
    static String[] catNombre = new String[MAX_CATEGORIAS];
    static boolean[] catActiva = new boolean[MAX_CATEGORIAS];
    static int categoriasCount = 0;
    static int autoCatId = 1;

    // --- Ciudades ---
    static int[] cddId = new int[MAX_CIUDADES];
    static String[] cddNombre = new String[MAX_CIUDADES];
    static boolean[] cddActiva = new boolean[MAX_CIUDADES];
    static int ciudadesCount = 0;
    static int autoCddId = 1;

    // --- Prestadores ---
    static int[] preId = new int[MAX_PRESTADORES];
    static String[] preNombre = new String[MAX_PRESTADORES];
    static String[] preEmail = new String[MAX_PRESTADORES];
    static String[] preTelefono = new String[MAX_PRESTADORES];
    static boolean[] preActivo = new boolean[MAX_PRESTADORES];
    static int prestadoresCount = 0;
    static int autoPreId = 1;

    // --- Servicios ---
    static int[] srvId = new int[MAX_SERVICIOS];
    static String[] srvTitulo = new String[MAX_SERVICIOS];
    static String[] srvDescripcion = new String[MAX_SERVICIOS];
    static int[] srvPrestadorId = new int[MAX_SERVICIOS];
    static int[] srvCategoriaId = new int[MAX_SERVICIOS];
    static int[] srvCiudadId = new int[MAX_SERVICIOS];
    static boolean[] srvActivo = new boolean[MAX_SERVICIOS];
    static int serviciosCount = 0;
    static int autoSrvId = 1;

    // --- Clientes (perfil de usuario con rol CLIENTE) ---
    static int[] cliId = new int[MAX_CLIENTES]; // mismo id que usuario
    static boolean[] cliActivo = new boolean[MAX_CLIENTES];
    static int clientesCount = 0;

    // --- Reseñas ---
    static int[] rvId = new int[MAX_RESEÑAS];
    static int[] rvServicioId = new int[MAX_RESEÑAS];
    static int[] rvClienteId = new int[MAX_RESEÑAS]; // id de usuario/cliente
    static int[] rvPuntaje = new int[MAX_RESEÑAS]; // 1..5
    static String[] rvComentario = new String[MAX_RESEÑAS]; // <= 300 chars
    static boolean[] rvActivo = new boolean[MAX_RESEÑAS];
    static int reseñasCount = 0;
    static int autoRvId = 1;

    // --- Matriz de puntuaciones (servicio x cliente), -1 sin reseña ---
    static int[][] puntajes = new int[MAX_SERVICIOS][MAX_CLIENTES];

    // --- Random para semillas ---
    static final Random rnd = new Random(2025);

    // --- Utiles de consola ---
    static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        inicializarMatrizPuntajes();
        sembrarDatos();

        boolean salir = false;
        while (!salir) {
            System.out.println("\n=== TODO SERVICIOS - Consola ===");
            System.out.println("1) Iniciar sesión");
            System.out.println("2) Registrarse (Cliente o Prestador)");
            System.out.println("3) Ayuda breve");
            System.out.println("0) Salir");
            System.out.print("Opción: ");
            int op = leerEntero();
            switch (op) {
                case 1 -> flujoLogin();
                case 2 -> registrarUsuarioPublico();
                case 3 -> ayuda();
                case 0 -> salir = true;
                default -> System.out.println("Opción inválida.");
            }
        }
        System.out.println("Fin.");
    }

    // --- Ayuda mínima ---
    static void ayuda() {
        System.out.println("""
                • Login por roles: ADMIN / PRESTADOR / CLIENTE (semillas incluidas).
                • ABM: usuarios, categorías, ciudades, prestadores, servicios, reseñas.
                • Bajas físicas y cascada (servicios y reseñas de entidades dadas de baja).
                • Reportes: Top-N prestadores por promedio, servicios por categoría+ciudad,
                  reseñas de un servicio (promedio).
                • Búsquedas: secuencial (varios), binaria (usuarios por email).
                • Ordenamiento: usuarios (selección), servicios (burbuja), prestadores (inserción).
                • Recursividad: binaria recursiva y utilidades.
                """);
    }

    // --- Login ---
    static void flujoLogin() {
        System.out.print("Email: ");
        String email = sc.nextLine().trim().toLowerCase();
        System.out.print("Password: ");
        String pass = sc.nextLine();

        int idx = buscarUsuarioPorEmailBinaria(email);
        if (idx == -1 || !usrActivo[idx] || !usrPassword[idx].equals(pass)) {
            System.out.println("Credenciales inválidas o usuario inactivo.");
            return;
        }
        int rol = usrRol[idx];
        System.out.println("Bienvenido, " + usrNombre[idx] + " (" + rolToString(rol) + ")");

        if (rol == ROL_ADMIN) menuAdmin(idx);
        else if (rol == ROL_PRESTADOR) menuPrestador(idx);
        else menuCliente(idx);
    }

    // --- Registro público (Cliente o Prestador) ---
    static void registrarUsuarioPublico() {
        if (usuariosCount >= MAX_USUARIOS) { System.out.println("No hay capacidad para más usuarios."); return; }

        System.out.println("\n== Registro de Usuario ==");
        System.out.print("Nombre completo: ");
        String nombre = leerNoVacio();
        System.out.print("Email (único): ");
        String email = leerEmailObligatorio();

        if (buscarUsuarioPorEmailSecuencial(email) != -1) {
            System.out.println("Ya existe una cuenta con ese email.");
            return;
        }

        System.out.print("Teléfono: ");
        String tel = leerNoVacio();
        System.out.print("Password: ");
        String pass = leerNoVacio();

        System.out.print("Rol (2=PRESTADOR, 3=CLIENTE): ");
        int rol = leerEnteroEnRango(2,3);

        int i = usuariosCount++;
        usrId[i] = autoUsrId++;
        usrNombre[i] = nombre;
        usrEmail[i] = email.toLowerCase();
        usrTelefono[i] = tel;
        usrPassword[i] = pass;
        usrRol[i] = rol;
        usrActivo[i] = true;

        if (rol == ROL_CLIENTE && clientesCount < MAX_CLIENTES) {
            cliId[clientesCount] = usrId[i];
            cliActivo[clientesCount] = true;
            clientesCount++;
        }
        if (rol == ROL_PRESTADOR && prestadoresCount < MAX_PRESTADORES) {
            int p = prestadoresCount++;
            preId[p] = autoPreId++;
            preNombre[p] = nombre;
            preEmail[p] = email;
            preTelefono[p] = tel;
            preActivo[p] = true;
        }

        ordenarUsuariosPorEmailSeleccion();
        System.out.println("Registro exitoso. Ya podés iniciar sesión con:");
        System.out.println("Email: " + email + " | Password: " + pass + " | Rol: " + rolToString(rol));
    }

    static String rolToString(int r) {
        return switch (r) {
            case ROL_ADMIN -> "ADMIN";
            case ROL_PRESTADOR -> "PRESTADOR";
            case ROL_CLIENTE -> "CLIENTE";
            default -> "DESCONOCIDO";
        };
    }

    // --- Menú ADMIN ---
    static void menuAdmin(int idxUsuario) {
        boolean salir = false;
        while (!salir) {
            System.out.println("""
                \n--- Menú ADMIN ---
                1) ABM Usuarios
                2) ABM Categorías
                3) ABM Ciudades
                4) ABM Prestadores
                5) ABM Servicios
                6) ABM Reseñas
                7) Reportes
                8) Utilidades (búsquedas)
                9) Mostrar semillas cortas
                0) Cerrar sesión
                """);
            System.out.print("Opción: ");
            int op = leerEntero();
            switch (op) {
                case 1 -> abmUsuarios();
                case 2 -> abmCategorias();
                case 3 -> abmCiudades();
                case 4 -> abmPrestadores();
                case 5 -> abmServicios();
                case 6 -> abmResenas(idxUsuario, true);
                case 7 -> menuReportes();
                case 8 -> menuUtilidades();
                case 9 -> mostrarResumenSemillas();
                case 0 -> salir = true;
                default -> System.out.println("Inválido.");
            }
        }
    }

    // --- Menú PRESTADOR ---
    static void menuPrestador(int idxUsuario) {
        int miPrestadorId = mapUsuarioToPrestador(usrId[idxUsuario]);
        boolean salir = false;
        while (!salir) {
            System.out.println("""
                \n--- Menú PRESTADOR ---
                1) Mis servicios (listar)
                2) Crear servicio
                3) Modificar servicio
                4) Eliminar servicio
                5) Ver reseñas de uno de mis servicios
                6) Reporte Top-N prestadores
                0) Cerrar sesión
                """);
            System.out.print("Opción: ");
            int op = leerEntero();
            switch (op) {
                case 1 -> listarServiciosPorPrestador(miPrestadorId);
                case 2 -> crearServicioComoPrestador(miPrestadorId);
                case 3 -> modificarServicioComoPrestador(miPrestadorId);
                case 4 -> eliminarServicioComoPrestador(miPrestadorId);
                case 5 -> reporteReseñasDeServicio();
                case 6 -> reporteTopNPrestadores();
                case 0 -> salir = true;
                default -> System.out.println("Inválido.");
            }
        }
    }

    // --- Menú CLIENTE ---
    static void menuCliente(int idxUsuario) {
        int clienteId = usrId[idxUsuario];
        boolean salir = false;
        while (!salir) {
            System.out.println("""
                \n--- Menú CLIENTE ---
                1) Buscar servicios por categoría + ciudad
                2) Crear reseña (una por cliente/servicio; luego modificar)
                3) Modificar mi reseña
                4) Eliminar mi reseña
                5) Ver reseñas de un servicio
                6) Reporte Top-N prestadores
                0) Cerrar sesión
                """);
            System.out.print("Opción: ");
            int op = leerEntero();
            switch (op) {
                case 1 -> buscarServiciosPorCatYCiudad();
                case 2 -> crearResena(clienteId);
                case 3 -> modificarMiResena(clienteId);
                case 4 -> eliminarMiResena(clienteId);
                case 5 -> reporteReseñasDeServicio();
                case 6 -> reporteTopNPrestadores();
                case 0 -> salir = true;
                default -> System.out.println("Inválido.");
            }
        }
    }

    // ============================================================
    // ====================== ABM USUARIOS ========================
    // ============================================================

    static void abmUsuarios() {
        boolean salir = false;
        while (!salir) {
            System.out.println("""
                \n[ABM USUARIOS]
                1) Alta
                2) Modificación
                3) Baja (física, con cascada conveniente)
                4) Listar
                5) Ordenar por email (selección)
                0) Volver
                """);
            System.out.print("Opción: ");
            int op = leerEntero();
            switch (op) {
                case 1 -> altaUsuario();
                case 2 -> modificarUsuario();
                case 3 -> bajaUsuarioCascada();
                case 4 -> listarUsuariosCompacto();
                case 5 -> ordenarUsuariosPorEmailSeleccion();
                case 0 -> salir = true;
                default -> System.out.println("Inválido.");
            }
        }
    }

    static void altaUsuario() {
        if (usuariosCount >= MAX_USUARIOS) { System.out.println("Capacidad completa."); return; }
        System.out.print("Nombre: ");
        String nombre = sc.nextLine().trim();
        System.out.print("Email: ");
        String email = leerEmailObligatorio();
        if (buscarUsuarioPorEmailSecuencial(email) != -1) {
            System.out.println("Ya existe usuario con ese email.");
            return;
        }
        System.out.print("Teléfono: ");
        String tel = leerNoVacio();
        System.out.print("Password: ");
        String pass = leerNoVacio();
        System.out.print("Rol (1=ADMIN,2=PRESTADOR,3=CLIENTE): ");
        int rol = leerEnteroEnRango(1,3);

        int i = usuariosCount++;
        usrId[i] = autoUsrId++;
        usrNombre[i] = nombre;
        usrEmail[i] = email.toLowerCase();
        usrTelefono[i] = tel;
        usrPassword[i] = pass;
        usrRol[i] = rol;
        usrActivo[i] = true;

        if (rol == ROL_CLIENTE && clientesCount < MAX_CLIENTES) {
            cliId[clientesCount] = usrId[i];
            cliActivo[clientesCount] = true;
            clientesCount++;
        }
        if (rol == ROL_PRESTADOR && prestadoresCount < MAX_PRESTADORES) {
            int p = prestadoresCount++;
            preId[p] = autoPreId++;
            preNombre[p] = nombre;
            preEmail[p] = email;
            preTelefono[p] = tel;
            preActivo[p] = true;
        }
        ordenarUsuariosPorEmailSeleccion();
        System.out.println("Usuario creado.");
    }

    static void modificarUsuario() {
        System.out.print("Email del usuario a modificar: ");
        String email = sc.nextLine().trim().toLowerCase();
        int pos = buscarUsuarioPorEmailBinaria(email);
        if (pos == -1) { System.out.println("No existe."); return; }
        if (!usrActivo[pos]) { System.out.println("Inactivo."); return; }

        System.out.print("Nuevo nombre (enter para dejar): ");
        String nombre = sc.nextLine().trim();
        if (!nombre.isEmpty()) usrNombre[pos] = nombre;

        System.out.print("Nuevo teléfono (enter para dejar): ");
        String tel = sc.nextLine().trim();
        if (!tel.isEmpty()) usrTelefono[pos] = tel;

        System.out.print("Nueva password (enter para dejar): ");
        String pass = sc.nextLine();
        if (!pass.isEmpty()) usrPassword[pos] = pass;

        System.out.println("Actualizado.");
    }

    static void bajaUsuarioCascada() {
        System.out.print("Email a dar de baja: ");
        String email = sc.nextLine().trim().toLowerCase();
        int pos = buscarUsuarioPorEmailBinaria(email);
        if (pos == -1) { System.out.println("No existe."); return; }
        if (!usrActivo[pos]) { System.out.println("Ya inactivo."); return; }

        int rol = usrRol[pos];
        usrActivo[pos] = false;

        if (rol == ROL_CLIENTE) {
            int cid = usrId[pos];
            for (int i = 0; i < reseñasCount; i++) {
                if (rvActivo[i] && rvClienteId[i] == cid) {
                    rvActivo[i] = false;
                    int sIdx = indexServicioById(rvServicioId[i]);
                    int cIdx = indexClienteArrayById(cid);
                    if (sIdx != -1 && cIdx != -1) puntajes[sIdx][cIdx] = -1;
                }
            }
        } else if (rol == ROL_PRESTADOR) {
            int pid = mapUsuarioToPrestador(usrId[pos]);
            if (pid != -1) {
                for (int s = 0; s < serviciosCount; s++) {
                    if (srvActivo[s] && srvPrestadorId[s] == pid) {
                        bajaFisicaServicioYReseñas(s);
                    }
                }
                int pIdx = indexPrestadorArrayById(pid);
                if (pIdx != -1) preActivo[pIdx] = false;
            }
        }
        System.out.println("Baja aplicada con cascada conveniente.");
    }

    static void listarUsuariosCompacto() {
        System.out.println("ID | Nombre | Email | Rol | Activo");
        for (int i = 0; i < usuariosCount; i++) {
            System.out.printf("%d | %s | %s | %s | %s%n",
                    usrId[i], safe(usrNombre[i]), safe(usrEmail[i]),
                    rolToString(usrRol[i]), usrActivo[i] ? "SI" : "NO");
        }
    }

    // Selección (fijo para usuarios)
    static void ordenarUsuariosPorEmailSeleccion() {
        for (int i = 0; i < usuariosCount - 1; i++) {
            int min = i;
            for (int j = i + 1; j < usuariosCount; j++) {
                if (usrEmail[j].compareTo(usrEmail[min]) < 0) min = j;
            }
            swapUsuario(i, min);
        }
    }

    static void swapUsuario(int a, int b) {
        if (a == b) return;
        int ti; String ts; boolean tb;
        ti = usrId[a]; usrId[a] = usrId[b]; usrId[b] = ti;
        ts = usrNombre[a]; usrNombre[a] = usrNombre[b]; usrNombre[b] = ts;
        ts = usrEmail[a]; usrEmail[a] = usrEmail[b]; usrEmail[b] = ts;
        ts = usrTelefono[a]; usrTelefono[a] = usrTelefono[b]; usrTelefono[b] = ts;
        ts = usrPassword[a]; usrPassword[a] = usrPassword[b]; usrPassword[b] = ts;
        ti = usrRol[a]; usrRol[a] = usrRol[b]; usrRol[b] = ti;
        tb = usrActivo[a]; usrActivo[a] = usrActivo[b]; usrActivo[b] = tb;
    }

    // Binaria recursiva
    static int buscarUsuarioPorEmailBinaria(String email) {
        return binariaRec(email, 0, usuariosCount - 1);
    }
    static int binariaRec(String email, int ini, int fin) {
        if (ini > fin) return -1;
        int mid = (ini + fin) >>> 1;
        int cmp = email.compareTo(usrEmail[mid]);
        if (cmp == 0) return mid;
        if (cmp < 0) return binariaRec(email, ini, mid - 1);
        return binariaRec(email, mid + 1, fin);
    }
    static int buscarUsuarioPorEmailSecuencial(String email) {
        for (int i = 0; i < usuariosCount; i++) if (usrEmail[i].equals(email)) return i;
        return -1;
    }

    // ============================================================
    // =================== ABM CATEGORÍAS / CIUDADES =============
    // ============================================================

    static void abmCategorias() {
        boolean salir = false;
        while (!salir) {
            System.out.println("""
                \n[ABM CATEGORÍAS]
                1) Alta
                2) Modificación
                3) Baja (física) con cascada en servicios
                4) Listar
                0) Volver
                """);
            System.out.print("Opción: ");
            int op = leerEntero();
            switch (op) {
                case 1 -> {
                    if (categoriasCount >= MAX_CATEGORIAS) { System.out.println("Capacidad completa."); break; }
                    System.out.print("Nombre categoría: ");
                    String nom = leerNoVacio();
                    int i = categoriasCount++;
                    catId[i] = autoCatId++;
                    catNombre[i] = nom;
                    catActiva[i] = true;
                    System.out.println("Categoría creada.");
                }
                case 2 -> {
                    System.out.print("ID categoría a modificar: ");
                    int id = leerEntero();
                    int idx = indexCategoriaArrayById(id);
                    if (idx == -1 || !catActiva[idx]) { System.out.println("No existe/activa."); break; }
                    System.out.print("Nuevo nombre (enter para dejar): ");
                    String n = sc.nextLine().trim();
                    if (!n.isEmpty()) catNombre[idx] = n;
                    System.out.println("Actualizada.");
                }
                case 3 -> {
                    System.out.print("ID categoría a borrar: ");
                    int id = leerEntero();
                    int idx = indexCategoriaArrayById(id);
                    if (idx == -1 || !catActiva[idx]) { System.out.println("No existe/activa."); break; }
                    catActiva[idx] = false;
                    for (int s = 0; s < serviciosCount; s++) {
                        if (srvActivo[s] && srvCategoriaId[s] == id) {
                            bajaFisicaServicioYReseñas(s);
                        }
                    }
                    System.out.println("Baja aplicada con cascada.");
                }
                case 4 -> listarCategorias();
                case 0 -> salir = true;
                default -> System.out.println("Inválido.");
            }
        }
    }

    static void listarCategorias() {
        for (int i = 0; i < categoriasCount; i++)
            System.out.printf("%d - %s (%s)%n", catId[i], safe(catNombre[i]), catActiva[i] ? "ACTIVA" : "INACTIVA");
    }

    static void abmCiudades() {
        boolean salir = false;
        while (!salir) {
            System.out.println("""
                \n[ABM CIUDADES]
                1) Alta
                2) Modificación
                3) Baja (física) con cascada en servicios
                4) Listar
                0) Volver
                """);
            System.out.print("Opción: ");
            int op = leerEntero();
            switch (op) {
                case 1 -> {
                    if (ciudadesCount >= MAX_CIUDADES) { System.out.println("Capacidad completa."); break; }
                    System.out.print("Nombre ciudad: ");
                    String nom = leerNoVacio();
                    int i = ciudadesCount++;
                    cddId[i] = autoCddId++;
                    cddNombre[i] = nom;
                    cddActiva[i] = true;
                    System.out.println("Ciudad creada.");
                }
                case 2 -> {
                    System.out.print("ID ciudad a modificar: ");
                    int id = leerEntero();
                    int idx = indexCiudadArrayById(id);
                    if (idx == -1 || !cddActiva[idx]) { System.out.println("No existe/activa."); break; }
                    System.out.print("Nuevo nombre (enter para dejar): ");
                    String n = sc.nextLine().trim();
                    if (!n.isEmpty()) cddNombre[idx] = n;
                    System.out.println("Actualizada.");
                }
                case 3 -> {
                    System.out.print("ID ciudad a borrar: ");
                    int id = leerEntero();
                    int idx = indexCiudadArrayById(id);
                    if (idx == -1 || !cddActiva[idx]) { System.out.println("No existe/activa."); break; }
                    cddActiva[idx] = false;
                    for (int s = 0; s < serviciosCount; s++) {
                        if (srvActivo[s] && srvCiudadId[s] == id) {
                            bajaFisicaServicioYReseñas(s);
                        }
                    }
                    System.out.println("Baja aplicada con cascada.");
                }
                case 4 -> listarCiudades();
                case 0 -> salir = true;
                default -> System.out.println("Inválido.");
            }
        }
    }

    static void listarCiudades() {
        for (int i = 0; i < ciudadesCount; i++)
            System.out.printf("%d - %s (%s)%n", cddId[i], safe(cddNombre[i]), cddActiva[i] ? "ACTIVA" : "INACTIVA");
    }

    // ============================================================
    // =================== ABM PRESTADORES / SERVICIOS ============
    // ============================================================

    static void abmPrestadores() {
        boolean salir = false;
        while (!salir) {
            System.out.println("""
                \n[ABM PRESTADORES]
                1) Alta
                2) Modificación
                3) Baja (física) con cascada en servicios
                4) Listar
                5) Ordenar por nombre (inserción)
                0) Volver
                """);
            System.out.print("Opción: ");
            int op = leerEntero();
            switch (op) {
                case 1 -> altaPrestador();
                case 2 -> modificarPrestador();
                case 3 -> bajaPrestadorCascada();
                case 4 -> listarPrestadores();
                case 5 -> ordenarPrestadoresPorNombreInsercion();
                case 0 -> salir = true;
                default -> System.out.println("Inválido.");
            }
        }
    }

    static void altaPrestador() {
        if (prestadoresCount >= MAX_PRESTADORES) { System.out.println("Capacidad completa."); return; }
        System.out.print("Nombre prestador: ");
        String nom = leerNoVacio();
        System.out.print("Email: ");
        String em = leerEmailObligatorio();
        System.out.print("Teléfono: ");
        String tel = leerNoVacio();
        int i = prestadoresCount++;
        preId[i] = autoPreId++;
        preNombre[i] = nom;
        preEmail[i] = em;
        preTelefono[i] = tel;
        preActivo[i] = true;
        System.out.println("Prestador creado.");
    }

    static void modificarPrestador() {
        System.out.print("ID prestador: ");
        int id = leerEntero();
        int idx = indexPrestadorArrayById(id);
        if (idx == -1 || !preActivo[idx]) { System.out.println("No existe/activo."); return; }
        System.out.print("Nuevo nombre (enter para dejar): ");
        String n = sc.nextLine().trim();
        if (!n.isEmpty()) preNombre[idx] = n;
        System.out.print("Nuevo email (enter para dejar): ");
        String e = sc.nextLine().trim();
        if (!e.isEmpty()) preEmail[idx] = e;
        System.out.print("Nuevo teléfono (enter para dejar): ");
        String t = sc.nextLine().trim();
        if (!t.isEmpty()) preTelefono[idx] = t;
        System.out.println("Actualizado.");
    }

    static void bajaPrestadorCascada() {
        System.out.print("ID prestador a borrar: ");
        int id = leerEntero();
        int idx = indexPrestadorArrayById(id);
        if (idx == -1 || !preActivo[idx]) { System.out.println("No existe/activo."); return; }
        preActivo[idx] = false;
        for (int s = 0; s < serviciosCount; s++) {
            if (srvActivo[s] && srvPrestadorId[s] == id) {
                bajaFisicaServicioYReseñas(s);
            }
        }
        System.out.println("Baja con cascada aplicada.");
    }

    static void listarPrestadores() {
        for (int i = 0; i < prestadoresCount; i++) {
            System.out.printf("%d - %s | %s | %s | %s%n",
                    preId[i], safe(preNombre[i]), safe(preEmail[i]), safe(preTelefono[i]),
                    preActivo[i] ? "ACTIVO" : "INACTIVO");
        }
    }

    // Inserción (fijo para prestadores)
    static void ordenarPrestadoresPorNombreInsercion() {
        for (int i = 1; i < prestadoresCount; i++) {
            String keyNom = preNombre[i];
            String keyEmail = preEmail[i];
            String keyTel = preTelefono[i];
            int keyId = preId[i];
            boolean keyAct = preActivo[i];
            int j = i - 1;
            while (j >= 0 && preNombre[j].compareToIgnoreCase(keyNom) > 0) {
                preNombre[j + 1] = preNombre[j];
                preEmail[j + 1] = preEmail[j];
                preTelefono[j + 1] = preTelefono[j];
                preId[j + 1] = preId[j];
                preActivo[j + 1] = preActivo[j];
                j--;
            }
            preNombre[j + 1] = keyNom;
            preEmail[j + 1] = keyEmail;
            preTelefono[j + 1] = keyTel;
            preId[j + 1] = keyId;
            preActivo[j + 1] = keyAct;
        }
        System.out.println("Prestadores ordenados (inserción).");
    }

    static void abmServicios() {
        boolean salir = false;
        while (!salir) {
            System.out.println("""
                \n[ABM SERVICIOS]
                1) Alta
                2) Modificación
                3) Baja (física) + cascada reseñas
                4) Listar
                5) Ordenar por título (burbuja)
                0) Volver
                """);
            System.out.print("Opción: ");
            int op = leerEntero();
            switch (op) {
                case 1 -> altaServicio();
                case 2 -> modificarServicio();
                case 3 -> bajaServicio();
                case 4 -> listarServicios();
                case 5 -> ordenarServiciosPorTituloBurbuja();
                case 0 -> salir = true;
                default -> System.out.println("Inválido.");
            }
        }
    }

    static void altaServicio() {
        if (serviciosCount >= MAX_SERVICIOS) { System.out.println("Capacidad completa."); return; }
        System.out.print("Título: ");
        String tit = leerNoVacio();
        System.out.print("Descripción: ");
        String desc = leerNoVacio();
        System.out.print("ID prestador: ");
        int pid = leerEntero();
        if (indexPrestadorArrayById(pid) == -1) { System.out.println("Prestador inválido."); return; }
        System.out.print("ID categoría: ");
        int cid = leerEntero();
        if (indexCategoriaArrayById(cid) == -1) { System.out.println("Categoría inválida."); return; }
        System.out.print("ID ciudad: ");
        int did = leerEntero();
        if (indexCiudadArrayById(did) == -1) { System.out.println("Ciudad inválida."); return; }

        int i = serviciosCount++;
        srvId[i] = autoSrvId++;
        srvTitulo[i] = tit;
        srvDescripcion[i] = desc;
        srvPrestadorId[i] = pid;
        srvCategoriaId[i] = cid;
        srvCiudadId[i] = did;
        srvActivo[i] = true;
        System.out.println("Servicio creado.");
    }

    static void modificarServicio() {
        System.out.print("ID servicio: ");
        int id = leerEntero();
        int idx = indexServicioArrayById(id);
        if (idx == -1 || !srvActivo[idx]) { System.out.println("No existe/activo."); return; }

        System.out.print("Nuevo título (enter para dejar): ");
        String t = sc.nextLine().trim();
        if (!t.isEmpty()) srvTitulo[idx] = t;

        System.out.print("Nueva descripción (enter para dejar): ");
        String d = sc.nextLine().trim();
        if (!d.isEmpty()) srvDescripcion[idx] = d;

        System.out.print("Nuevo ID categoría (0=dejar): ");
        int c = leerEntero();
        if (c != 0 && indexCategoriaArrayById(c) != -1) srvCategoriaId[idx] = c;

        System.out.print("Nuevo ID ciudad (0=dejar): ");
        int city = leerEntero();
        if (city != 0 && indexCiudadArrayById(city) != -1) srvCiudadId[idx] = city;

        System.out.println("Actualizado.");
    }

    static void bajaServicio() {
        System.out.print("ID servicio a borrar: ");
        int id = leerEntero();
        int idx = indexServicioArrayById(id);
        if (idx == -1 || !srvActivo[idx]) { System.out.println("No existe/activo."); return; }
        bajaFisicaServicioYReseñas(idx);
        System.out.println("Baja de servicio + reseñas asociadas.");
    }

    static void listarServicios() {
        for (int i = 0; i < serviciosCount; i++) {
            if (!srvActivo[i]) continue;
            System.out.printf("%d - %s | %s | Prestador:%s | Cat:%s | Ciudad:%s%n",
                    srvId[i], safe(srvTitulo[i]), recortar(safe(srvDescripcion[i]), 50),
                    nombrePrestadorPorId(srvPrestadorId[i]),
                    nombreCategoriaPorId(srvCategoriaId[i]),
                    nombreCiudadPorId(srvCiudadId[i]));
        }
    }

    // Burbuja (fijo para servicios)
    static void ordenarServiciosPorTituloBurbuja() {
        boolean huboCambios = true;
        for (int i = 0; i < serviciosCount - 1 && huboCambios; i++) {
            huboCambios = false;
            for (int j = 0; j < serviciosCount - i - 1; j++) {
                if (srvTitulo[j].compareToIgnoreCase(srvTitulo[j + 1]) > 0) {
                    swapServicio(j, j + 1);
                    huboCambios = true;
                }
            }
        }
        System.out.println("Servicios ordenados (burbuja).");
    }

    static void swapServicio(int a, int b) {
        if (a == b) return;
        int ti; String ts; boolean tb;
        ti = srvId[a]; srvId[a] = srvId[b]; srvId[b] = ti;
        ts = srvTitulo[a]; srvTitulo[a] = srvTitulo[b]; srvTitulo[b] = ts;
        ts = srvDescripcion[a]; srvDescripcion[a] = srvDescripcion[b]; srvDescripcion[b] = ts;
        ti = srvPrestadorId[a]; srvPrestadorId[a] = srvPrestadorId[b]; srvPrestadorId[b] = ti;
        ti = srvCategoriaId[a]; srvCategoriaId[a] = srvCategoriaId[b]; srvCategoriaId[b] = ti;
        ti = srvCiudadId[a]; srvCiudadId[a] = srvCiudadId[b]; srvCiudadId[b] = ti;
        tb = srvActivo[a]; srvActivo[a] = srvActivo[b]; srvActivo[b] = tb;
    }

    // --- Acceso rápido por ID ---
    static int indexPrestadorArrayById(int id) {
        for (int i = 0; i < prestadoresCount; i++) if (preId[i] == id) return i;
        return -1;
    }
    static int indexCategoriaArrayById(int id) {
        for (int i = 0; i < categoriasCount; i++) if (catId[i] == id) return i;
        return -1;
    }
    static int indexCiudadArrayById(int id) {
        for (int i = 0; i < ciudadesCount; i++) if (cddId[i] == id) return i;
        return -1;
    }
    static int indexServicioArrayById(int id) {
        for (int i = 0; i < serviciosCount; i++) if (srvId[i] == id) return i;
        return -1;
    }
    static int indexClienteArrayById(int clienteIdBuscado) {
        for (int i = 0; i < clientesCount; i++) if (cliId[i] == clienteIdBuscado) return i;
        return -1;
    }
    static int indexServicioById(int id) { return indexServicioArrayById(id); }

    // --- Vistas de PRESTADOR ---
    static int mapUsuarioToPrestador(int userId) {
        String email = null;
        for (int i = 0; i < usuariosCount; i++) if (usrId[i] == userId) email = usrEmail[i];
        if (email == null) return -1;
        for (int p = 0; p < prestadoresCount; p++) if (preEmail[p].equalsIgnoreCase(email)) return preId[p];
        return -1;
    }

    static void listarServiciosPorPrestador(int prestadorId) {
        for (int i = 0; i < serviciosCount; i++) {
            if (srvActivo[i] && srvPrestadorId[i] == prestadorId) {
                System.out.printf("%d - %s | %s | Cat:%s | Ciudad:%s%n",
                        srvId[i], safe(srvTitulo[i]),
                        recortar(safe(srvDescripcion[i]), 50),
                        nombreCategoriaPorId(srvCategoriaId[i]),
                        nombreCiudadPorId(srvCiudadId[i]));
            }
        }
    }

    static void crearServicioComoPrestador(int prestadorId) {
        if (serviciosCount >= MAX_SERVICIOS) { System.out.println("Capacidad completa."); return; }
        System.out.print("Título: ");
        String tit = leerNoVacio();
        System.out.print("Descripción: ");
        String desc = leerNoVacio();
        listarCategorias();
        System.out.print("ID categoría: ");
        int cid = leerEntero();
        if (indexCategoriaArrayById(cid) == -1) { System.out.println("Categoría inválida."); return; }
        listarCiudades();
        System.out.print("ID ciudad: ");
        int did = leerEntero();
        if (indexCiudadArrayById(did) == -1) { System.out.println("Ciudad inválida."); return; }
        int i = serviciosCount++;
        srvId[i] = autoSrvId++;
        srvTitulo[i] = tit;
        srvDescripcion[i] = desc;
        srvPrestadorId[i] = prestadorId;
        srvCategoriaId[i] = cid;
        srvCiudadId[i] = did;
        srvActivo[i] = true;
        System.out.println("Servicio creado.");
    }

    static void modificarServicioComoPrestador(int prestadorId) {
        System.out.print("ID servicio: ");
        int id = leerEntero();
        int idx = indexServicioArrayById(id);
        if (idx == -1 || !srvActivo[idx] || srvPrestadorId[idx] != prestadorId) { System.out.println("No válido."); return; }
        System.out.print("Nuevo título (enter para dejar): ");
        String t = sc.nextLine().trim();
        if (!t.isEmpty()) srvTitulo[idx] = t;
        System.out.print("Nueva descripción (enter para dejar): ");
        String d = sc.nextLine().trim();
        if (!d.isEmpty()) srvDescripcion[idx] = d;
        System.out.print("Nuevo ID categoría (0=dejar): ");
        int c = leerEntero();
        if (c != 0 && indexCategoriaArrayById(c) != -1) srvCategoriaId[idx] = c;
        System.out.print("Nuevo ID ciudad (0=dejar): ");
        int city = leerEntero();
        if (city != 0 && indexCiudadArrayById(city) != -1) srvCiudadId[idx] = city;
        System.out.println("Actualizado.");
    }

    static void eliminarServicioComoPrestador(int prestadorId) {
        System.out.print("ID servicio: ");
        int id = leerEntero();
        int idx = indexServicioArrayById(id);
        if (idx == -1 || !srvActivo[idx] || srvPrestadorId[idx] != prestadorId) { System.out.println("No válido."); return; }
        bajaFisicaServicioYReseñas(idx);
        System.out.println("Eliminado.");
    }

    static void bajaFisicaServicioYReseñas(int idxServicio) {
        int servicioId = srvId[idxServicio];
        for (int r = 0; r < reseñasCount; r++) {
            if (rvActivo[r] && rvServicioId[r] == servicioId) {
                rvActivo[r] = false;
                int sIdx = indexServicioById(servicioId);
                int cIdx = indexClienteArrayById(rvClienteId[r]);
                if (sIdx != -1 && cIdx != -1) puntajes[sIdx][cIdx] = -1;
            }
        }
        srvActivo[idxServicio] = false;
        int sIdx = indexServicioById(servicioId);
        if (sIdx != -1) Arrays.fill(puntajes[sIdx], -1);
    }

    // ============================================================
    // =========================== RESEÑAS ========================
    // ============================================================

    static void abmResenas(int idxUsuario, boolean admin) {
        boolean salir = false;
        while (!salir) {
            System.out.println("""
                \n[ABM RESEÑAS]
                1) Alta
                2) Modificación
                3) Baja (física)
                4) Listar por servicio
                0) Volver
                """);
            System.out.print("Opción: ");
            int op = leerEntero();
            switch (op) {
                case 1 -> crearResena(admin ? usrId[idxUsuario] : usrId[idxUsuario]);
                case 2 -> modificarMiResena(usrId[idxUsuario]);
                case 3 -> eliminarMiResena(usrId[idxUsuario]);
                case 4 -> reporteReseñasDeServicio();
                case 0 -> salir = true;
                default -> System.out.println("Inválido.");
            }
        }
    }

    static void crearResena(int clienteId) {
        if (reseñasCount >= MAX_RESEÑAS) { System.out.println("Capacidad completa."); return; }
        listarServicios();
        System.out.print("ID servicio a reseñar: ");
        int id = leerEntero();
        int sIdx = indexServicioArrayById(id);
        if (sIdx == -1 || !srvActivo[sIdx]) { System.out.println("Servicio inválido."); return; }
        if (existeResenaActiva(clienteId, id)) {
            System.out.println("Ya reseñaste este servicio. Usá 'Modificar mi reseña'.");
            return;
        }
        System.out.print("Puntaje (1..5): ");
        int punt = leerEnteroEnRango(1,5);
        System.out.print("Comentario (<=300 chars): ");
        String com = sc.nextLine();
        if (com.length() > 300) com = com.substring(0,300);

        int i = reseñasCount++;
        rvId[i] = autoRvId++;
        rvServicioId[i] = id;
        rvClienteId[i] = clienteId;
        rvPuntaje[i] = punt;
        rvComentario[i] = com;
        rvActivo[i] = true;

        int cIdx = indexClienteArrayById(clienteId);
        if (cIdx != -1) puntajes[sIdx][cIdx] = punt;

        System.out.println("Reseña creada.");
    }

    static void modificarMiResena(int clienteId) {
        System.out.print("ID servicio de mi reseña: ");
        int id = leerEntero();
        int rIdx = indexResenaActivaPorClienteServicio(clienteId, id);
        if (rIdx == -1) { System.out.println("No tenés reseña activa para ese servicio."); return; }
        System.out.print("Nuevo puntaje (1..5, 0=dejar): ");
        int p = leerEntero();
        if (p >= 1 && p <= 5) {
            rvPuntaje[rIdx] = p;
            int sIdx = indexServicioArrayById(id);
            int cIdx = indexClienteArrayById(clienteId);
            if (sIdx != -1 && cIdx != -1) puntajes[sIdx][cIdx] = p;
        }
        System.out.print("Nuevo comentario (enter=dejar, <=300): ");
        String c = sc.nextLine();
        if (!c.isEmpty()) rvComentario[rIdx] = c.length() > 300 ? c.substring(0,300) : c;
        System.out.println("Actualizada.");
    }

    static void eliminarMiResena(int clienteId) {
        System.out.print("ID servicio: ");
        int id = leerEntero();
        int rIdx = indexResenaActivaPorClienteServicio(clienteId, id);
        if (rIdx == -1) { System.out.println("No tenés reseña activa para ese servicio."); return; }
        rvActivo[rIdx] = false;
        int sIdx = indexServicioArrayById(id);
        int cIdx = indexClienteArrayById(clienteId);
        if (sIdx != -1 && cIdx != -1) puntajes[sIdx][cIdx] = -1;
        System.out.println("Eliminada.");
    }

    static boolean existeResenaActiva(int clienteId, int servicioId) {
        for (int i = 0; i < reseñasCount; i++)
            if (rvActivo[i] && rvClienteId[i] == clienteId && rvServicioId[i] == servicioId) return true;
        return false;
    }
    static int indexResenaActivaPorClienteServicio(int clienteId, int servicioId) {
        for (int i = 0; i < reseñasCount; i++)
            if (rvActivo[i] && rvClienteId[i] == clienteId && rvServicioId[i] == servicioId) return i;
        return -1;
    }

    // ============================================================
    // ===================== REPORTES OBLIGATORIOS ================
    // ============================================================

    static void menuReportes() {
        boolean salir = false;
        while (!salir) {
            System.out.println("""
                \n[REPORTES]
                1) Top-N prestadores por puntuación promedio
                2) Servicios por categoría + ciudad
                3) Reseñas de un servicio (promedio)
                0) Volver
                """);
            System.out.print("Opción: ");
            int op = leerEntero();
            switch (op) {
                case 1 -> reporteTopNPrestadores();
                case 2 -> buscarServiciosPorCatYCiudad();
                case 3 -> reporteReseñasDeServicio();
                case 0 -> salir = true;
                default -> System.out.println("Inválido.");
            }
        }
    }

    static void reporteTopNPrestadores() {
        System.out.print("N (Top N): ");
        int N = leerEntero();
        double[] proms = new double[prestadoresCount];
        int[] cant = new int[prestadoresCount];
        Arrays.fill(proms, 0);
        Arrays.fill(cant, 0);

        for (int s = 0; s < serviciosCount; s++) {
            if (!srvActivo[s]) continue;
            int pid = srvPrestadorId[s];
            int pIdx = indexPrestadorArrayById(pid);
            if (pIdx == -1 || !preActivo[pIdx]) continue;
            for (int r = 0; r < reseñasCount; r++) {
                if (rvActivo[r] && rvServicioId[r] == srvId[s]) {
                    proms[pIdx] += rvPuntaje[r];
                    cant[pIdx]++;
                }
            }
        }
        int len = prestadoresCount;
        int[] ids = new int[len];
        double[] avg = new double[len];
        for (int i = 0; i < len; i++) {
            ids[i] = preId[i];
            avg[i] = cant[i] > 0 ? proms[i] / cant[i] : 0.0;
        }
        for (int i = 0; i < len - 1; i++) {
            for (int j = 0; j < len - i - 1; j++) {
                if (avg[j] < avg[j + 1]) {
                    double td = avg[j]; avg[j] = avg[j + 1]; avg[j + 1] = td;
                    int ti = ids[j]; ids[j] = ids[j + 1]; ids[j + 1] = ti;
                }
            }
        }
        System.out.println("Top " + N + " prestadores:");
        for (int k = 0; k < Math.min(N, len); k++) {
            int pIdx = indexPrestadorArrayById(ids[k]);
            if (pIdx == -1 || !preActivo[pIdx]) continue;
            System.out.printf("%d) %s - Prom: %.2f (reseñas:%d)%n",
                    (k + 1), preNombre[pIdx], avg[k], cant[pIdx]);
        }
    }

    static void buscarServiciosPorCatYCiudad() {
        listarCategorias();
        System.out.print("ID categoría: ");
        int cid = leerEntero();
        listarCiudades();
        System.out.print("ID ciudad: ");
        int did = leerEntero();
        System.out.println("Servicios encontrados:");
        for (int i = 0; i < serviciosCount; i++) {
            if (srvActivo[i] && srvCategoriaId[i] == cid && srvCiudadId[i] == did) {
                System.out.printf("- [%d] %s | %s | Prestador:%s%n",
                        srvId[i], srvTitulo[i], nombreCategoriaPorId(cid), nombrePrestadorPorId(srvPrestadorId[i]));
            }
        }
    }

    static void reporteReseñasDeServicio() {
        System.out.print("ID servicio: ");
        int id = leerEntero();
        int sIdx = indexServicioArrayById(id);
        if (sIdx == -1 || !srvActivo[sIdx]) { System.out.println("Servicio inválido."); return; }
        int n = 0; double suma = 0;
        for (int r = 0; r < reseñasCount; r++) {
            if (rvActivo[r] && rvServicioId[r] == id) {
                n++; suma += rvPuntaje[r];
                System.out.printf("• (%d★) %s%n", rvPuntaje[r], recortar(rvComentario[r], 120));
            }
        }
        if (n == 0) { System.out.println("Sin reseñas."); return; }
        double prom = suma / n;
        System.out.printf("Promedio: %.2f | n=%d%n", prom, n);
    }

    // ============================================================
    // ========================= UTILIDADES =======================
    // ============================================================

    static void menuUtilidades() {
        boolean salir = false;
        while (!salir) {
            System.out.println("""
                \n[UTILIDADES]
                1) Búsqueda secuencial de servicio por título (contiene)
                0) Volver
                """);
            System.out.print("Opción: ");
            int op = leerEntero();
            switch (op) {
                case 1 -> busquedaSecuencialServicioPorTitulo();
                case 0 -> salir = true;
                default -> System.out.println("Inválido.");
            }
        }
    }

    static void busquedaSecuencialServicioPorTitulo() {
        System.out.print("Texto a buscar en el título: ");
        String q = sc.nextLine().trim().toLowerCase();
        int hallados = 0;
        for (int i = 0; i < serviciosCount; i++) {
            if (srvActivo[i] && srvTitulo[i].toLowerCase().contains(q)) {
                System.out.printf("- [%d] %s%n", srvId[i], srvTitulo[i]);
                hallados++;
            }
        }
        if (hallados == 0) System.out.println("Sin coincidencias.");
    }

    // ============================================================
    // =========================== SEMILLAS =======================
    // ============================================================

    static void inicializarMatrizPuntajes() {
        for (int i = 0; i < MAX_SERVICIOS; i++) Arrays.fill(puntajes[i], -1);
    }

    static void sembrarDatos() {
        String[] cats = {"Electricista", "Plomero", "Gasista", "Profe particular", "Cerrajero"};
        for (String c : cats) {
            int i = categoriasCount++;
            catId[i] = autoCatId++;
            catNombre[i] = c;
            catActiva[i] = true;
        }

        String[] ciudades = {
                "Córdoba Capital","Río Tercero","Villa María","Río Cuarto","Alta Gracia",
                "Jesús María","Villa Carlos Paz","Cosquín","Bell Ville","San Francisco",
                "Río Ceballos","La Calera","Oncativo","Villa Allende","Unquillo",
                "Mendiolaza","Arroyito","Embalse","Santa Rosa de Calamuchita","La Falda",
                "Deán Funes","Morteros","Marcos Juárez","Laboulaye","Leones"
        };
        for (String c : ciudades) {
            int i = ciudadesCount++;
            cddId[i] = autoCddId++;
            cddNombre[i] = c;
            cddActiva[i] = true;
        }

        crearUsuarioSemilla("Admin", "admin@todo.ar", "3511111111", "admin", ROL_ADMIN);
        for (int i = 1; i <= 10; i++) {
            int rol = ROL_PRESTADOR;
            String nombre = "Prestador " + i;
            String email = "p" + i + "@todo.ar";
            String tel = "3512" + (100000 + i);
            crearUsuarioSemilla(nombre, email, tel, "p" + i, rol);
        }
        for (int i = 1; i <= 15; i++) {
            int rol = ROL_CLIENTE;
            String nombre = "Cliente " + i;
            String email = "c" + i + "@todo.ar";
            String tel = "3513" + (100000 + i);
            crearUsuarioSemilla(nombre, email, tel, "c" + i, rol);
        }

        for (int i = 0; i < usuariosCount; i++) {
            if (usrRol[i] == ROL_PRESTADOR && prestadoresCount < MAX_PRESTADORES) {
                if (buscarPrestadorPorEmail(usrEmail[i]) == -1) {
                    int p = prestadoresCount++;
                    preId[p] = autoPreId++;
                    preNombre[p] = usrNombre[i];
                    preEmail[p] = usrEmail[i];
                    preTelefono[p] = usrTelefono[i];
                    preActivo[p] = true;
                }
            }
        }

        int creados = 0;
        String[] titulosBase = {"Instalación", "Reparación", "Mantenimiento", "Urgencias", "Asesoría"};
        for (int p = 0; p < prestadoresCount && creados < 25; p++) {
            if (!preActivo[p]) continue;
            int cat = catId[rnd.nextInt(categoriasCount)];
            int city = cddId[rnd.nextInt(ciudadesCount)];
            int cantServ = 2 + rnd.nextInt(3);
            for (int k = 0; k < cantServ && creados < 25; k++) {
                if (serviciosCount >= MAX_SERVICIOS) break;
                int i = serviciosCount++;
                srvId[i] = autoSrvId++;
                String titulo = titulosBase[rnd.nextInt(titulosBase.length)] + " " + catNombre[indexCategoriaArrayById(cat)];
                srvTitulo[i] = titulo;
                srvDescripcion[i] = "Trabajo profesional, materiales incluidos según presupuesto.";
                srvPrestadorId[i] = preId[p];
                srvCategoriaId[i] = cat;
                srvCiudadId[i] = city;
                srvActivo[i] = true;
                creados++;
            }
        }

        for (int i = 0; i < serviciosCount; i++) {
            int reseñasAInsertar = 3 + rnd.nextInt(4);
            for (int r = 0; r < reseñasAInsertar; r++) {
                if (reseñasCount >= MAX_RESEÑAS) break;
                int cliIdx = rnd.nextInt(clientesCount);
                int clienteId = cliId[cliIdx];
                if (existeResenaActiva(clienteId, srvId[i])) continue;
                int punt = 3 + rnd.nextInt(3);
                String com = switch (punt) {
                    case 5 -> "Excelente atención y resultado.";
                    case 4 -> "Muy bien. Lo recomendaría.";
                    default -> "Cumplió correctamente con lo solicitado.";
                };
                int x = reseñasCount++;
                rvId[x] = autoRvId++;
                rvServicioId[x] = srvId[i];
                rvClienteId[x] = clienteId;
                rvPuntaje[x] = punt;
                rvComentario[x] = com;
                rvActivo[x] = true;

                int sIdx = i;
                int cIdx = indexClienteArrayById(clienteId);
                if (cIdx != -1) puntajes[sIdx][cIdx] = punt;
            }
        }

        ordenarUsuariosPorEmailSeleccion();
    }

    static void crearUsuarioSemilla(String nombre, String email, String tel, String pass, int rol) {
        int i = usuariosCount++;
        usrId[i] = autoUsrId++;
        usrNombre[i] = nombre;
        usrEmail[i] = email.toLowerCase();
        usrTelefono[i] = tel;
        usrPassword[i] = pass;
        usrRol[i] = rol;
        usrActivo[i] = true;
        if (rol == ROL_CLIENTE && clientesCount < MAX_CLIENTES) {
            cliId[clientesCount] = usrId[i];
            cliActivo[clientesCount] = true;
            clientesCount++;
        }
        if (rol == ROL_PRESTADOR && prestadoresCount < MAX_PRESTADORES) {
            int p = prestadoresCount++;
            preId[p] = autoPreId++;
            preNombre[p] = nombre;
            preEmail[p] = email;
            preTelefono[p] = tel;
            preActivo[p] = true;
        }
    }

    static int buscarPrestadorPorEmail(String email) {
        for (int i = 0; i < prestadoresCount; i++) if (preEmail[i].equalsIgnoreCase(email)) return i;
        return -1;
    }

    static void mostrarResumenSemillas() {
        System.out.printf("Usuarios:%d | Prestadores:%d | Clientes:%d | Categorías:%d | Ciudades:%d | Servicios:%d | Reseñas:%d%n",
                usuariosCount, prestadoresCount, clientesCount, categoriasCount, ciudadesCount, serviciosCount, reseñasCount);
    }

    // ============================================================
    // ======================== BÚSQUEDAS ETC =====================
    // ============================================================

    static String nombrePrestadorPorId(int id) {
        int i = indexPrestadorArrayById(id);
        return i == -1 ? "?" : preNombre[i];
    }
    static String nombreCategoriaPorId(int id) {
        int i = indexCategoriaArrayById(id);
        return i == -1 ? "?" : catNombre[i];
    }
    static String nombreCiudadPorId(int id) {
        int i = indexCiudadArrayById(id);
        return i == -1 ? "?" : cddNombre[i];
    }
    static String tituloServicioPorId(int id) {
        int i = indexServicioArrayById(id);
        return i == -1 ? "?" : srvTitulo[i];
    }

    // ============================================================
    // ======================== VALIDACIONES ======================
    // ============================================================

    static int leerEntero() {
        while (true) {
            String s = sc.nextLine().trim();
            try { return Integer.parseInt(s); }
            catch (Exception e) { System.out.print("Número inválido. Reingrese: "); }
        }
    }
    static int leerEnteroEnRango(int min, int max) {
        while (true) {
            int n = leerEntero();
            if (n >= min && n <= max) return n;
            System.out.print("Fuera de rango. Reingrese: ");
        }
    }
    static String leerNoVacio() {
        while (true) {
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.print("Obligatorio. Reingrese: ");
        }
    }
    static String leerEmailObligatorio() {
        while (true) {
            String s = sc.nextLine().trim().toLowerCase();
            if (!s.isEmpty() && s.contains("@") && s.contains(".")) return s;
            System.out.print("Email inválido. Reingrese: ");
        }
    }
    static String recortar(String t, int n) {
        if (t == null) return "";
        return t.length() <= n ? t : t.substring(0, n - 3) + "...";
    }
    static String safe(String s) { return s == null ? "" : s; }

}
