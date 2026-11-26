/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package RecursosCompartidos;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author david
 */

//Gestiona el cruce de niños entre Hawkins y el Upside Down.

public class Portal 
{
    private String nombre;
    private Zona destino;
    private int capacidad;

    //ESTADO DEL PORTAL
    
    private int esperandoEntrada = 0;
    private int esperandoSalida = 0;

    private int cruzando = 0;
    private boolean enUso = false;

    //listas oara la intergfaz
    
    private List<String> listaEntrada = new ArrayList<>();
    private List<String> listaSalida = new ArrayList<>();
    private List<String> listaCruzando = new ArrayList<>();

    public Portal(String nombre, Zona destino, int capacidad) 
    {
        this.nombre = nombre;
        this.destino = destino;
        this.capacidad = capacidad;
    }

    public Zona getDestino() 
    {
        return destino;
    }

    public String getNombre() 
    {
        return nombre;
    }

    //entrada a la zona peligrosa por grupors
    public synchronized void entrar(String idNino) 
    {
        esperandoEntrada++;

        if (!listaEntrada.contains(idNino)) 
        {
            listaEntrada.add(idNino);
        }

        try 
        {
            while (true) 
            {
                //PRIORIDAD A LS SALIDA
                if (esperandoSalida > 0) 
                {
                    wait();
                    continue;
                }

                //FORMAR GRUPO
                if (!enUso && esperandoEntrada >= capacidad) 
                {
                    enUso = true;
                    cruzando = capacidad;
                    esperandoEntrada -= capacidad;
                    notifyAll();
                }

                //CRUCE
                if (enUso && cruzando > 0) 
                {
                    cruzando--;

                    listaEntrada.remove(idNino);
                    listaCruzando.add(idNino);

                    break;
                }

                wait();
            }

        } 
        catch (InterruptedException e) 
        {
            Thread.currentThread().interrupt();
        }
    }

    public synchronized void finCruceEntrada(String idNino) 
    {

        listaCruzando.remove(idNino);

        //ultimo del grupo libera el portal
        if (cruzando == 0) 
        {
            enUso = false;
            notifyAll();
        }
    }

    //SALIDA HACIA HAWKINS ++PRIORIDAD
    public synchronized void salir(String idNino) 
    {
        esperandoSalida++;

        if (!listaSalida.contains(idNino)) 
        {
            listaSalida.add(idNino);
        }

        try 
        {
            while (true) 
            {
                //SOLO 1 A LA VEZ Y BLOQUEA LA ENTRADA
                if (!enUso && cruzando == 0) 
                {
                    enUso = true;
                    cruzando = 1;
                }

                if (enUso && cruzando > 0) 
                {
                    cruzando--;
                    esperandoSalida--;

                    listaSalida.remove(idNino);
                    listaCruzando.add(idNino);

                    break;
                }

                wait();
            }

        } 
        catch (InterruptedException e) 
        {
            Thread.currentThread().interrupt();
        }
    }

    public synchronized void finCruceSalida(String idNino) 
    {

        listaCruzando.remove(idNino);

        if (cruzando == 0) 
        {
            enUso = false;
            notifyAll();
        }
    }

    //TEXTO INTERFAZ
    public synchronized String getEsperandoEntradaTexto() 
    {
        return String.join(", ", listaEntrada);
    }

    public synchronized String getEsperandoSalidaTexto() 
    {
        return String.join(", ", listaSalida);
    }

    public synchronized String getCruzandoTexto() 
    {
        return String.join(", ", listaCruzando);
    }

    //INTERFAZ RMI
    public synchronized int getNumEsperandoEntrada() 
    {
        return esperandoEntrada;
    }

    public synchronized int getNumEsperandoSalida() 
    {
        return esperandoSalida;
    }

    public synchronized int getNumCruzando() 
    {
        return cruzando;
    }
}