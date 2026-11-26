/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package RecursosCompartidos;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 *
 * @author david
 */

//Clase encargada de escribir eventos en el fichero de log

public class Logger 
{

    private final BlockingQueue<String> cola = new LinkedBlockingQueue<>(10000);
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private volatile boolean activo = true;

    public Logger(String nombre) 
    {
        Thread hilo = new Thread(() -> 
        {
            try (PrintWriter writer = new PrintWriter(new FileWriter(nombre + ".txt", false))) 
            {
                while (activo || !cola.isEmpty()) 
                {
                    String msg = cola.poll();

                    if (msg != null) 
                    {
                        writer.println(msg);
                        writer.flush();
                    } 
                    else 
                    {
                        Thread.sleep(50); // evitamos espera activa con esxto
                    }
                }

            } 
            catch (Exception e) 
            {
                e.printStackTrace();
            }
            
        }, "Logger-Thread");

        hilo.setDaemon(true); //no bloquea el cierre del programa
        hilo.start();
    }

    
    //añade el mensaje al log con el tiempo en el formato
     
    public void log(String msg) 
    {
        String tiempo = LocalDateTime.now().format(formatter);

        try 
        {
            cola.put("[" + tiempo + "] " + msg);
        } 
        catch (InterruptedException e) 
        {
            Thread.currentThread().interrupt();
        }
    }
    
    //MÉTODOS AUXILIARES

    public void logEventoGlobalInicio(String evento) 
    {
        log("EVENTO GLOBAL: " + evento + " iniciado");
    }

    public void logEventoGlobalFin(String evento) 
    {
        log("EVENTO GLOBAL: " + evento + " finalizado");
    }

    //buen cierre de forma segura
    public void cerrar() 
    {
        activo = false;
    }
}