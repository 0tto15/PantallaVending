import java.lang.reflect.Array;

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
 *   COMENTARIOS:
 *
 ****************************************************************************************************************************************/

public class PantallaVending {

    // Constantes de clase
    private static final int NUMERO_HILOS = 1;

    // Array de mensajes
    private static final String[] MENSAJES = {"Compra","Consume","Gasta"};

    // Valores de tiempo en segundos


    class LineaSuperior implements Runnable {

        @Override
        public void run(){

        } // run

    } // LineaSuperior

    class LineaInfeior implements Runnable {

        @Override
        public void run(){

        } // run
    } // LineaInferior


    class Impresor implements Runnable {

        @Override
        public void run(){

        } // run
    } // Impresor
} // PantallaVending
