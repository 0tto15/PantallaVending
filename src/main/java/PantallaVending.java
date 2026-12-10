import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/****************************************************************************************************************************************
 *   APLICACIÓN: "PantallaVending"                                                                                                      *
 ****************************************************************************************************************************************
 *   PROGRAMACIÓN DE SERVICIOS Y PROCESOS 2DAM  -  Intellij IDEA.                                                                       *
 ****************************************************************************************************************************************
 *   @author  Daniel C.                                                                                                                 *
 *   @version 1.1 - Terminado                                                                                                           *
 *            1.0 - Versión inicial del algoritmo.                                                                                      *
 *   @since   04/12/26                                                                                                                  *
 ****************************************************************************************************************************************
 *   COMENTARIOS:                                                                                                                       *
 *        - Simula la pantalla LCD de dos líneas de una máquina de vending usando ScheduledExecutorService y Runnable.                  *
 *        - LineaSuperior desplaza los mensajes en scroll infinito (1 carácter cada 500 ms).                                            *
 *        - LineaInferior actualiza la fecha y hora actuales (cada 1000 ms).                                                            *
 *        - Impresor vuelca el contenido del Buzon a la consola (cada 250 ms).                                                          *
 ****************************************************************************************************************************************/

public class PantallaVending {

    // Constantes de clase
    private static final int NUMERO_HILOS = 3;
    private static final int ANCHO_PANTALLA = 20;
    private static final String SEPARADOR_MENSAJES = " ";

    // Array de mensajes
    private static final String[] MENSAJES = {"Compra", "Consume", "Gasta"};

    // Valores de tiempo en milisegundos
    private static final int RETRASO_INICIAL = 0;
    private static final int CADENCIA_LINEA_SUPERIOR = 500;   // 1/2 segundo
    private static final int CADENCIA_LINEA_INFERIOR = 1_000; // 1 segundo
    private static final int CADENCIA_IMPRESOR = 250;         // 1/4 de segundo
    private static final int DURACION_EJECUTOR = 20_000;      // 20 segundos de ejecución

    // Atributo de clase volatile para el intercambio seguro entre hilos
    private volatile Buzon a_Buzon = new Buzon();


    public static void main(final String... args) {

        PantallaVending l_Aplicacion = new PantallaVending();

        System.out.println("- Inicio Pantalla Vending (Duración: " + (DURACION_EJECUTOR / 1_000) + " segundos) -");

        // Pool planificado con tantos hilos como tareas diferentes
        final ScheduledExecutorService l_EjecutorPlan = Executors.newScheduledThreadPool(NUMERO_HILOS);

        // Creamos las tareas como clases internas evitando el estatismo
        final Runnable l_TareaSuperior = l_Aplicacion.new LineaSuperior(l_Aplicacion.a_Buzon);
        final Runnable l_TareaInferior = l_Aplicacion.new LineaInferior(l_Aplicacion.a_Buzon);
        final Runnable l_TareaImpresor = l_Aplicacion.new Impresor(l_Aplicacion.a_Buzon);

        // Programamos las 3 tareas con sus respectivas cadencias
        l_EjecutorPlan.scheduleWithFixedDelay(l_TareaSuperior, RETRASO_INICIAL, CADENCIA_LINEA_SUPERIOR, TimeUnit.MILLISECONDS);
        l_EjecutorPlan.scheduleWithFixedDelay(l_TareaInferior, RETRASO_INICIAL, CADENCIA_LINEA_INFERIOR, TimeUnit.MILLISECONDS);
        l_EjecutorPlan.scheduleWithFixedDelay(l_TareaImpresor, RETRASO_INICIAL, CADENCIA_IMPRESOR, TimeUnit.MILLISECONDS);

        // Esperamos el tiempo fijado antes de apagar el ejecutor
        try {
            l_EjecutorPlan.awaitTermination(DURACION_EJECUTOR, TimeUnit.MILLISECONDS);
        } catch (InterruptedException p_Excepcion) {
            System.out.println("ERROR: Ha fallado el awaitTermination() del main(): " + p_Excepcion);
        }

        // Apagado inmediato de todas las tareas periódicas
        l_EjecutorPlan.shutdownNow();

        System.out.println("\n- Fin Pantalla Vending -");

    } // main()


    // Clases

    class LineaSuperior implements Runnable {

        private Buzon a_Buzon = null;
        private String a_TextoCompleto = "";
        private int a_PosicionActual = 0;

        public LineaSuperior(Buzon p_Buzon) {
            this.a_Buzon = p_Buzon;

            // Unimos todos los mensajes en una sola cadena separados por un espacio
            StringBuilder l_ConstructorTexto = new StringBuilder();
            for (int l_Indice = 0; l_Indice < MENSAJES.length; l_Indice++) {
                l_ConstructorTexto.append(MENSAJES[l_Indice]);
                l_ConstructorTexto.append(SEPARADOR_MENSAJES);
            }
            this.a_TextoCompleto = l_ConstructorTexto.toString();
        } // LineaSuperior()

        @Override
        public void run() {
            StringBuilder l_VentanaVisible = new StringBuilder();
            int l_LongitudTotal = a_TextoCompleto.length();

            // Extraemos la porción visible de forma circular usando el %
            for (int l_Indice = 0; l_Indice < ANCHO_PANTALLA; l_Indice++) {
                int l_IndiceCircular = (a_PosicionActual + l_Indice) % l_LongitudTotal;
                l_VentanaVisible.append(a_TextoCompleto.charAt(l_IndiceCircular));
            }

            // Guardamos el texto en el buzón y avanzamos 1 carácter para la siguiente vuelta
            a_Buzon.setLineaSuperior(l_VentanaVisible.toString());
            a_PosicionActual = (a_PosicionActual + 1) % l_LongitudTotal;
        } // run()

    } // LineaSuperior


    class LineaInferior implements Runnable {

        private Buzon a_Buzon = null;

        public LineaInferior(Buzon p_Buzon) {
            this.a_Buzon = p_Buzon;
        } // LineaInferior()

        @Override
        public void run() {
            Calendar l_Calendario = new GregorianCalendar();

            int l_Dia = l_Calendario.get(Calendar.DAY_OF_MONTH);
            int l_Mes = l_Calendario.get(Calendar.MONTH) + 1; // En Calendar enero es 0
            int l_Anio = l_Calendario.get(Calendar.YEAR);
            int l_Hora = l_Calendario.get(Calendar.HOUR_OF_DAY);
            int l_Minuto = l_Calendario.get(Calendar.MINUTE);
            int l_Segundo = l_Calendario.get(Calendar.SECOND);

            // Formateamos a 2 dígitos cada valor para que el ancho sea siempre fijo
            String l_FechaHora = String.format("%02d/%02d/%04d %02d:%02d:%02d",
                    l_Dia, l_Mes, l_Anio, l_Hora, l_Minuto, l_Segundo);

            a_Buzon.setLineaInferior(l_FechaHora);
        } // run()

    } // LineaInferior


    class Impresor implements Runnable {

        private Buzon a_Buzon = null;

        public Impresor(Buzon p_Buzon) {
            this.a_Buzon = p_Buzon;
        } // Impresor()

        @Override
        public void run() {
            String l_Linea1 = a_Buzon.getLineaSuperior();
            String l_Linea2 = a_Buzon.getLineaInferior();

            // Volcado directo de las dos líneas a consola
            System.out.println("\n" + l_Linea1);
            System.out.println(l_Linea2);
        } // run()

    } // Impresor


    class Buzon {

        // Atributos atómicos para evitar colisiones
        private AtomicReference<String> a_LineaSuperior = new AtomicReference<String>("");
        private AtomicReference<String> a_LineaInferior = new AtomicReference<String>("");

        public void setLineaSuperior(String p_Texto) {
            this.a_LineaSuperior.set(p_Texto);
        } // setLineaSuperior()

        public void setLineaInferior(String p_Texto) {
            this.a_LineaInferior.set(p_Texto);
        } // setLineaInferior()

        public String getLineaSuperior() {
            return this.a_LineaSuperior.get();
        } // getLineaSuperior()

        public String getLineaInferior() {
            return this.a_LineaInferior.get();
        } // getLineaInferior()

    } // Buzon

} // PantallaVending