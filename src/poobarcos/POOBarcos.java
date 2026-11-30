package poobarcos;

import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Scanner;
import poobarcos.clases.ConexionBD;
import poobarcos.clases.GestorBarcos;
import poobarcos.clases.GestorPuertos;
import poobarcos.clases.GestorTransacciones;
import poobarcos.clases.GestorZonasPesca;
import poobarcos.clases.InicioSesion;
import poobarcos.clases.Validar;
import poobarcos.pojos.Atraco;
import poobarcos.pojos.Barco;
import poobarcos.pojos.BarcoCarga;
import poobarcos.pojos.BarcoPasajeros;
import poobarcos.pojos.BarcoPesquero;
import poobarcos.pojos.EspeciePez;
import poobarcos.pojos.Puerto;
import poobarcos.pojos.TransaccionMercantil;
import poobarcos.pojos.Usuario;
import poobarcos.pojos.ZonaPesca;

public class POOBarcos {

    private static final Scanner leer = new Scanner(System.in, "UTF-8");
    private static final InicioSesion inicioSesion = new InicioSesion();
    private static final GestorBarcos gestorBarcos = new GestorBarcos();
    private static final GestorPuertos gestorPuertos = new GestorPuertos();
    private static final GestorZonasPesca gestorZonasPesca = new GestorZonasPesca();
    private static final GestorTransacciones gestorTransacciones = new GestorTransacciones();

    public static void main(String[] args) {
        if (!ConexionBD.probarConexion()) {
            System.out.println("No se pudo conectar a la base de datos poobarcos.");
            return;
        }
        inicializarUsuarios();
        boolean continuar = true;
        while (continuar) {
            if (!autenticarUsuario()) {
                System.out.println("Saliendo del sistema...");
                break;
            }
            continuar = ejecutarMenuPrincipal();
        }
    }

    private static void inicializarUsuarios() {
        inicioSesion.cargarUsuariosDesdeBD();
    }

    private static boolean autenticarUsuario() {
        while (inicioSesion.getUsuarioActual() == null) {
            System.out.println("\n=== INICIO DE SESION ===");
            System.out.println("Ingresa tus credenciales (escribe 0 para salir)");
            System.out.print("Usuario: ");
            String nombre = leer.nextLine().trim();
            if ("0".equals(nombre)) {
                return false;
            }
            System.out.print("Contrasena: ");
            String contrasena = leer.nextLine().trim();
            if (inicioSesion.iniciarSesion(nombre, contrasena)) {
                System.out.println("Bienvenido, " + inicioSesion.getUsuarioActual().getNombreUsuario() + ".");
                return true;
            }
            System.out.println("Credenciales incorrectas.");
        }
        return true;
    }

    private static boolean ejecutarMenuPrincipal() {
        int opcion;
        do {
            System.out.println("\n=== SISTEMA DE GESTION DE BARCOS ===");
            System.out.println("1.- Gestionar Barcos");
            System.out.println("2.- Gestionar Puertos y Atracos");
            System.out.println("3.- Gestionar Zonas de Pesca");
            System.out.println("4.- Gestionar Transacciones Mercantiles");
            System.out.println("5.- Cerrar Sesion");
            System.out.println("6.- Salir");
            opcion = leerOpcion("Selecciona una opcion: ");
            switch (opcion) {
                case 1 -> menuBarcos();
                case 2 -> menuPuertos();
                case 3 -> menuZonasPesca();
                case 4 -> menuTransacciones();
                case 5 -> {
                    inicioSesion.cerrarSesion();
                    System.out.println("Sesion cerrada.");
                    return true;
                }
                case 6 -> {
                    inicioSesion.cerrarSesion();
                    System.out.println("Saliendo del sistema...");
                    return false;
                }
                default -> System.out.println("Opcion no valida.");
            }
        } while (true);
    }

    private static void menuBarcos() {
        int opcion;
        do {
            System.out.println("\n--- GESTION DE BARCOS ---");
            System.out.println("1.- Registrar barco");
            System.out.println("2.- Consultar barco por matricula");
            System.out.println("3.- Modificar barco");
            System.out.println("4.- Eliminar barco");
            System.out.println("5.- Listar barcos");
            System.out.println("6.- Asignar zona de pesca a barco pesquero");
            System.out.println("7.- Agregar especie de pez a barco pesquero");
            System.out.println("0.- Regresar");
            opcion = leerOpcion("Selecciona una opcion: ");
            switch (opcion) {
                case 1 -> registrarBarco();
                case 2 -> consultarBarco();
                case 3 -> modificarBarco();
                case 4 -> eliminarBarco();
                case 5 -> listarBarcos();
                case 6 -> asignarZonaABarcoPesquero();
                case 7 -> agregarEspecieABarcoPesquero();
                case 0 -> {
                }
                default -> System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);
    }

    private static Barco capturarDatosBarco(Integer matriculaFija) {
        System.out.println("Tipo de barco: 1.- Carga | 2.- Pasajeros | 3.- Pesquero");
        int tipo = leerOpcion("Selecciona el tipo: ");
        if (tipo < 1 || tipo > 3) {
            System.out.println("Tipo de barco no valido.");
            return null;
        }
        Integer matricula = matriculaFija != null ? matriculaFija : leerEnteroPositivo("Matricula: ");
        String bandera = leerTexto("Bandera: ");
        String nombre = leerTexto("Nombre: ");
        Integer pesoTon = leerEnteroPositivo("Peso en toneladas: ");
        Date fechaBotadura = leerFecha("Fecha de botadura (dd/MM/yyyy): ");
        if (tipo == 1) {
            Integer capacidadContenedor = leerEnteroPositivo("Capacidad de contenedores: ");
            return new BarcoCarga(matricula, bandera, nombre, pesoTon, fechaBotadura, capacidadContenedor);
        }
        if (tipo == 2) {
            Integer capacidadPasajeros = leerEnteroPositivo("Capacidad de pasajeros: ");
            Integer numeroPisos = leerEnteroPositivo("Numero de pisos: ");
            String claseViaje = leerTexto("Clase de viaje: ");
            return new BarcoPasajeros(matricula, bandera, nombre, pesoTon, fechaBotadura,
                    capacidadPasajeros, numeroPisos, claseViaje);
        }
        Double capacidadCargaTon = leerDecimalPositivo("Capacidad de carga en toneladas: ");
        return new BarcoPesquero(matricula, bandera, nombre, pesoTon, fechaBotadura, capacidadCargaTon);
    }

    private static void registrarBarco() {
        Barco barco = capturarDatosBarco(null);
        if (barco == null) {
            return;
        }
        if (gestorBarcos.registrar(barco)) {
            System.out.println("Barco registrado: " + barco);
        } else {
            System.out.println("No se pudo registrar el barco (datos invalidos o matricula duplicada).");
        }
    }

    private static void consultarBarco() {
        Integer matricula = leerEnteroPositivo("Matricula a consultar: ");
        Barco barco = gestorBarcos.consultarBarco(matricula);
        if (barco != null) {
            System.out.println("Barco encontrado: " + barco);
            mostrarAtracosDeBarco(matricula);
        } else {
            System.out.println("No se encontro un barco con esa matricula.");
        }
    }

    private static void modificarBarco() {
        Integer matricula = leerEnteroPositivo("Matricula del barco a modificar: ");
        Barco existente = gestorBarcos.consultarBarco(matricula);
        if (existente == null) {
            System.out.println("No existe un barco con esa matricula.");
            return;
        }
        Barco barcoModificado = capturarDatosBarco(matricula);
        if (barcoModificado == null) {
            return;
        }
        if (existente instanceof BarcoPesquero && barcoModificado instanceof BarcoPesquero) {
            BarcoPesquero pesqueroExistente = (BarcoPesquero) existente;
            BarcoPesquero pesqueroModificado = (BarcoPesquero) barcoModificado;
            pesqueroModificado.setZonasPesca(pesqueroExistente.getZonasPesca());
            pesqueroModificado.setEspecies(pesqueroExistente.getEspecies());
        }
        if (gestorBarcos.modificarBarco(barcoModificado)) {
            System.out.println("Barco modificado correctamente.");
        } else {
            System.out.println("No se pudo modificar el barco.");
        }
    }

    private static void eliminarBarco() {
        Integer matricula = leerEnteroPositivo("Matricula del barco a eliminar: ");
        Barco barco = gestorBarcos.consultarBarco(matricula);
        if (barco != null && gestorBarcos.eliminarBarco(barco)) {
            System.out.println("Barco eliminado correctamente.");
        } else {
            System.out.println("No se pudo eliminar el barco.");
        }
    }

    private static void listarBarcos() {
        List<Barco> barcos = gestorBarcos.getBarcos();
        if (barcos.isEmpty()) {
            System.out.println("No hay barcos registrados.");
            return;
        }
        for (Barco barco : barcos) {
            System.out.println(barco);
        }
    }

    private static void asignarZonaABarcoPesquero() {
        Integer matricula = leerEnteroPositivo("Matricula del barco pesquero: ");
        Barco barco = gestorBarcos.consultarBarco(matricula);
        if (!(barco instanceof BarcoPesquero)) {
            System.out.println("No se encontro un barco pesquero con esa matricula.");
            return;
        }
        Integer claveZona = leerEnteroPositivo("Clave de geolocalizacion de la zona de pesca: ");
        ZonaPesca zona = gestorZonasPesca.consultarZona(claveZona);
        if (zona == null) {
            System.out.println("No se encontro la zona de pesca.");
            return;
        }
        BarcoPesquero pesquero = (BarcoPesquero) barco;
        if (gestorBarcos.asignarZonaPesca(pesquero, zona)) {
            System.out.println("Zona de pesca agregada al barco pesquero.");
        } else {
            System.out.println("No se pudo asignar la zona de pesca.");
        }
    }

    private static void agregarEspecieABarcoPesquero() {
        Integer matricula = leerEnteroPositivo("Matricula del barco pesquero: ");
        Barco barco = gestorBarcos.consultarBarco(matricula);
        if (!(barco instanceof BarcoPesquero)) {
            System.out.println("No se encontro un barco pesquero con esa matricula.");
            return;
        }
        String nombreEspecie = leerTexto("Nombre de la especie de pez: ");
        EspeciePez especie = new EspeciePez(nombreEspecie);
        BarcoPesquero pesquero = (BarcoPesquero) barco;
        if (gestorBarcos.agregarEspecie(pesquero, especie)) {
            System.out.println("Especie agregada al barco pesquero: " + especie);
        } else {
            System.out.println("No se pudo agregar la especie al barco pesquero.");
        }
    }

    private static void menuPuertos() {
        int opcion;
        do {
            System.out.println("\n--- GESTION DE PUERTOS Y ATRACOS ---");
            System.out.println("1.- Registrar puerto");
            System.out.println("2.- Consultar puerto por codigo");
            System.out.println("3.- Modificar puerto");
            System.out.println("4.- Eliminar puerto");
            System.out.println("5.- Listar puertos");
            System.out.println("6.- Registrar atraco en puerto");
            System.out.println("7.- Consultar atracos por barco");
            System.out.println("0.- Regresar");
            opcion = leerOpcion("Selecciona una opcion: ");
            switch (opcion) {
                case 1 -> registrarPuerto();
                case 2 -> consultarPuerto();
                case 3 -> modificarPuerto();
                case 4 -> eliminarPuerto();
                case 5 -> listarPuertos();
                case 6 -> registrarAtraco();
                case 7 -> consultarAtracosPorBarco();
                case 0 -> {
                }
                default -> System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);
    }

    private static Puerto capturarDatosPuerto(Integer codigoFijo) {
        Integer codigo = codigoFijo != null ? codigoFijo : leerEnteroPositivo("Codigo del puerto: ");
        String nombre = leerTexto("Nombre del puerto: ");
        Integer capacidad = leerEnteroPositivo("Capacidad de barcos: ");
        String ciudad = leerTexto("Ciudad: ");
        String pais = leerTexto("Pais: ");
        return new Puerto(codigo, nombre, capacidad, ciudad, pais);
    }

    private static void registrarPuerto() {
        Puerto puerto = capturarDatosPuerto(null);
        if (gestorPuertos.registrar(puerto)) {
            System.out.println("Puerto registrado: " + puerto);
        } else {
            System.out.println("No se pudo registrar el puerto (datos invalidos o codigo duplicado).");
        }
    }

    private static void consultarPuerto() {
        Integer codigo = leerEnteroPositivo("Codigo del puerto a consultar: ");
        Puerto puerto = gestorPuertos.consultarPuerto(codigo);
        if (puerto != null) {
            System.out.println("Puerto encontrado: " + puerto);
            for (Atraco atraco : puerto.getAtracos()) {
                System.out.println("  - " + atraco);
            }
        } else {
            System.out.println("No se encontro un puerto con ese codigo.");
        }
    }

    private static void modificarPuerto() {
        Integer codigo = leerEnteroPositivo("Codigo del puerto a modificar: ");
        Puerto existente = gestorPuertos.consultarPuerto(codigo);
        if (existente == null) {
            System.out.println("No existe un puerto con ese codigo.");
            return;
        }
        Puerto modificado = capturarDatosPuerto(codigo);
        modificado.setAtracos(existente.getAtracos());
        if (gestorPuertos.modificarPuerto(modificado)) {
            System.out.println("Puerto modificado correctamente.");
        } else {
            System.out.println("No se pudo modificar el puerto.");
        }
    }

    private static void eliminarPuerto() {
        Integer codigo = leerEnteroPositivo("Codigo del puerto a eliminar: ");
        Puerto puerto = gestorPuertos.consultarPuerto(codigo);
        if (puerto != null && gestorPuertos.eliminarPuerto(puerto)) {
            System.out.println("Puerto eliminado correctamente.");
        } else {
            System.out.println("No se pudo eliminar el puerto.");
        }
    }

    private static void listarPuertos() {
        List<Puerto> puertos = gestorPuertos.getPuertos();
        if (puertos.isEmpty()) {
            System.out.println("No hay puertos registrados.");
            return;
        }
        for (Puerto puerto : puertos) {
            System.out.println(puerto);
        }
    }

    private static void registrarAtraco() {
        Integer codigoPuerto = leerEnteroPositivo("Codigo del puerto: ");
        Puerto puerto = gestorPuertos.consultarPuerto(codigoPuerto);
        if (puerto == null) {
            System.out.println("No se encontro el puerto.");
            return;
        }
        Integer matriculaBarco = leerEnteroPositivo("Matricula del barco: ");
        Barco barco = gestorBarcos.consultarBarco(matriculaBarco);
        if (barco == null) {
            System.out.println("No se encontro el barco.");
            return;
        }
        Integer horasEstancia = leerEnteroPositivo("Duracion estimada en horas: ");
        LocalDateTime entrada = LocalDateTime.now();
        LocalDateTime salida = entrada.plusHours(horasEstancia);
        Atraco atraco = new Atraco(barco, entrada, salida);
        if (gestorPuertos.registrarAtraco(puerto, atraco)) {
            System.out.println("Atraco registrado: " + atraco);
        } else {
            System.out.println("No se pudo registrar el atraco (capacidad simultanea del puerto llena o error en BD).");
        }
    }

    private static void consultarAtracosPorBarco() {
        Integer matricula = leerEnteroPositivo("Matricula del barco a consultar: ");
        Barco barco = gestorBarcos.consultarBarco(matricula);
        if (barco == null) {
            System.out.println("No se encontro un barco con esa matricula.");
            return;
        }
        System.out.println("Atracos del barco " + barco.getNombre() + " (matricula " + matricula + "):");
        mostrarAtracosDeBarco(matricula);
    }

    private static void mostrarAtracosDeBarco(Integer matricula) {
        boolean encontro = false;
        for (Puerto puerto : gestorPuertos.getPuertos()) {
            List<Atraco> atracosBarco = puerto.buscarAtracosPorBarco(matricula);
            for (Atraco atraco : atracosBarco) {
                encontro = true;
                System.out.println("  - Puerto: " + puerto.getNombre()
                        + " (codigo " + puerto.getCodigo() + ") | " + atraco);
            }
        }
        if (!encontro) {
            System.out.println("  Sin atracos registrados.");
        }
    }

    private static void menuZonasPesca() {
        int opcion;
        do {
            System.out.println("\n--- GESTION DE ZONAS DE PESCA ---");
            System.out.println("1.- Registrar zona de pesca");
            System.out.println("2.- Consultar zona por clave");
            System.out.println("3.- Modificar zona de pesca");
            System.out.println("4.- Eliminar zona de pesca");
            System.out.println("5.- Listar zonas de pesca");
            System.out.println("6.- Agregar especie de pez a zona");
            System.out.println("0.- Regresar");
            opcion = leerOpcion("Selecciona una opcion: ");
            switch (opcion) {
                case 1 -> registrarZonaPesca();
                case 2 -> consultarZonaPesca();
                case 3 -> modificarZonaPesca();
                case 4 -> eliminarZonaPesca();
                case 5 -> listarZonasPesca();
                case 6 -> agregarEspecieAZona();
                case 0 -> {
                }
                default -> System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);
    }

    private static ZonaPesca capturarDatosZona(Integer claveFija) {
        Integer clave = claveFija != null ? claveFija : leerEnteroPositivo("Clave de geolocalizacion: ");
        double latitud = leerDecimalEnRango("Latitud (-90 a 90): ", -90.0, 90.0);
        double longitud = leerDecimalEnRango("Longitud (-180 a 180): ", -180.0, 180.0);
        double radioKM = leerDecimalPositivo("Radio en KM: ");
        return new ZonaPesca(clave, latitud, longitud, radioKM);
    }

    private static void registrarZonaPesca() {
        ZonaPesca zona = capturarDatosZona(null);
        if (gestorZonasPesca.registrar(zona)) {
            System.out.println("Zona de pesca registrada: " + zona);
        } else {
            System.out.println("No se pudo registrar la zona de pesca.");
        }
    }

    private static void consultarZonaPesca() {
        Integer clave = leerEnteroPositivo("Clave de geolocalizacion a consultar: ");
        ZonaPesca zona = gestorZonasPesca.consultarZona(clave);
        if (zona != null) {
            System.out.println("Zona encontrada: " + zona);
            for (EspeciePez especie : zona.getEspecies()) {
                System.out.println("  - " + especie);
            }
        } else {
            System.out.println("No se encontro una zona con esa clave.");
        }
    }

    private static void modificarZonaPesca() {
        Integer clave = leerEnteroPositivo("Clave de la zona a modificar: ");
        ZonaPesca existente = gestorZonasPesca.consultarZona(clave);
        if (existente == null) {
            System.out.println("No existe una zona con esa clave.");
            return;
        }
        ZonaPesca modificada = capturarDatosZona(clave);
        modificada.setEspecies(existente.getEspecies());
        if (gestorZonasPesca.modificarZona(modificada)) {
            System.out.println("Zona modificada correctamente.");
        } else {
            System.out.println("No se pudo modificar la zona.");
        }
    }

    private static void eliminarZonaPesca() {
        Integer clave = leerEnteroPositivo("Clave de la zona a eliminar: ");
        ZonaPesca zona = gestorZonasPesca.consultarZona(clave);
        if (zona != null && gestorZonasPesca.eliminarZona(zona)) {
            System.out.println("Zona eliminada correctamente.");
        } else {
            System.out.println("No se pudo eliminar la zona.");
        }
    }

    private static void listarZonasPesca() {
        List<ZonaPesca> zonas = gestorZonasPesca.getZonasPesca();
        if (zonas.isEmpty()) {
            System.out.println("No hay zonas de pesca registradas.");
            return;
        }
        for (ZonaPesca zona : zonas) {
            System.out.println(zona);
        }
    }

    private static void agregarEspecieAZona() {
        Integer clave = leerEnteroPositivo("Clave de la zona de pesca: ");
        ZonaPesca zona = gestorZonasPesca.consultarZona(clave);
        if (zona == null) {
            System.out.println("No se encontro la zona de pesca.");
            return;
        }
        String nombreEspecie = leerTexto("Nombre de la especie de pez: ");
        EspeciePez especie = new EspeciePez(nombreEspecie);
        if (gestorZonasPesca.agregarEspecie(zona, especie)) {
            System.out.println("Especie agregada a la zona: " + especie);
        } else {
            System.out.println("No se pudo agregar la especie a la zona.");
        }
    }

    private static void menuTransacciones() {
        int opcion;
        do {
            System.out.println("\n--- GESTION DE TRANSACCIONES MERCANTILES ---");
            System.out.println("1.- Registrar transaccion");
            System.out.println("2.- Consultar transaccion por clave");
            System.out.println("3.- Eliminar transaccion");
            System.out.println("4.- Listar transacciones");
            System.out.println("0.- Regresar");
            opcion = leerOpcion("Selecciona una opcion: ");
            switch (opcion) {
                case 1 -> registrarTransaccion();
                case 2 -> consultarTransaccion();
                case 3 -> eliminarTransaccion();
                case 4 -> listarTransacciones();
                case 0 -> {
                }
                default -> System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);
    }

    private static void registrarTransaccion() {
        Integer clave = leerEnteroPositivo("Clave de la transaccion: ");
        Integer codigoPuerto = leerEnteroPositivo("Codigo del puerto donde atraco el barco: ");
        Puerto puerto = gestorPuertos.consultarPuerto(codigoPuerto);
        if (puerto == null) {
            System.out.println("No se encontro un puerto con ese codigo.");
            return;
        }
        Integer matriculaBarco = leerEnteroPositivo("Matricula del barco: ");
        Barco barco = gestorBarcos.consultarBarco(matriculaBarco);
        if (barco == null) {
            System.out.println("No se encontro un barco con esa matricula.");
            return;
        }
        Atraco atraco = puerto.buscarUltimoAtracoPorBarco(matriculaBarco);
        if (atraco == null) {
            System.out.println("El barco no tiene ningun atraco registrado en ese puerto.");
            return;
        }
        System.out.println("Tipo de transaccion: 1.- Carga | 2.- Descarga");
        int tipoOpcion = leerOpcion("Selecciona el tipo: ");
        if (tipoOpcion != 1 && tipoOpcion != 2) {
            System.out.println("Tipo de transaccion no valido.");
            return;
        }
        Boolean tipoTransaccion = tipoOpcion == 1;
        Double cantidad = leerDecimalPositivo("Cantidad: ");
        TransaccionMercantil transaccion = new TransaccionMercantil(
                clave, LocalDateTime.now(), barco, puerto, atraco, tipoTransaccion, cantidad);
        if (!Boolean.TRUE.equals(transaccion.validarCapacidad())) {
            System.out.println("La cantidad excede o no coincide con la capacidad del barco.");
            return;
        }
        if (gestorTransacciones.registrar(transaccion)) {
            System.out.println("Transaccion registrada: " + transaccion);
        } else {
            System.out.println("No se pudo registrar la transaccion (clave duplicada o datos invalidos).");
        }
    }

    private static void consultarTransaccion() {
        Integer clave = leerEnteroPositivo("Clave de transaccion a consultar: ");
        TransaccionMercantil transaccion = gestorTransacciones.consultarTransaccion(clave);
        if (transaccion != null) {
            System.out.println("Transaccion encontrada: " + transaccion);
        } else {
            System.out.println("No se encontro una transaccion con esa clave.");
        }
    }

    private static void eliminarTransaccion() {
        Integer clave = leerEnteroPositivo("Clave de transaccion a eliminar: ");
        TransaccionMercantil transaccion = gestorTransacciones.consultarTransaccion(clave);
        if (transaccion != null && gestorTransacciones.eliminarTransaccion(transaccion)) {
            System.out.println("Transaccion eliminada correctamente.");
        } else {
            System.out.println("No se pudo eliminar la transaccion.");
        }
    }

    private static void listarTransacciones() {
        List<TransaccionMercantil> transacciones = gestorTransacciones.getTransacciones();
        if (transacciones.isEmpty()) {
            System.out.println("No hay transacciones registradas.");
            return;
        }
        for (TransaccionMercantil transaccion : transacciones) {
            System.out.println(transaccion);
        }
    }

    private static int leerOpcion(String mensaje) {
        System.out.print(mensaje);
        String texto = leer.nextLine().trim();
        if (texto.matches("\\d{1,2}")) {
            return Integer.parseInt(texto);
        }
        return -1;
    }

    private static String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = leer.nextLine().trim();
            if (Validar.validarTexto(texto)) {
                return texto;
            }
            System.out.println("El valor no puede estar vacio.");
        }
    }

    private static Integer leerEnteroPositivo(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = leer.nextLine().trim();
            if (texto.matches("\\d{1,9}")) {
                int valor = Integer.parseInt(texto);
                if (Validar.numeroPositivo(valor) && Validar.numeroEntero(valor)) {
                    return valor;
                }
            }
            System.out.println("Ingresa un numero entero positivo valido.");
        }
    }

    private static Double leerDecimalPositivo(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = leer.nextLine().trim();
            if (texto.matches("\\d{1,9}(\\.\\d{1,6})?")) {
                double valor = Double.parseDouble(texto);
                if (Validar.numeroPositivo(valor)) {
                    return valor;
                }
            }
            System.out.println("Ingresa un numero decimal positivo valido.");
        }
    }

    private static double leerDecimalEnRango(String mensaje, double min, double max) {
        while (true) {
            System.out.print(mensaje);
            String texto = leer.nextLine().trim();
            if (texto.matches("-?\\d{1,9}(\\.\\d{1,6})?")) {
                double valor = Double.parseDouble(texto);
                if (valor >= min && valor <= max) {
                    return valor;
                }
            }
            System.out.println("Ingresa un valor numerico entre " + min + " y " + max + ".");
        }
    }

    private static Date leerFecha(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = leer.nextLine().trim();
            if (texto.matches("\\d{2}/\\d{2}/\\d{4}")) {
                String[] partes = texto.split("/");
                int dia = Integer.parseInt(partes[0]);
                int mes = Integer.parseInt(partes[1]);
                int anio = Integer.parseInt(partes[2]);
                if (mes >= 1 && mes <= 12 && dia >= 1 && dia <= 31 && anio >= 1900 && anio <= 2100) {
                    Calendar cal = Calendar.getInstance();
                    cal.set(anio, mes - 1, dia, 0, 0, 0);
                    cal.set(Calendar.MILLISECOND, 0);
                    return cal.getTime();
                }
            }
            System.out.println("Fecha no valida. Usa el formato dd/MM/yyyy.");
        }
    }
}
