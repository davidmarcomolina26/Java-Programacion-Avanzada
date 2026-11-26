/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Acciones;

import Main.Sistema;
import RecursosCompartidos.Portal;
import RecursosCompartidos.Zona;

import java.util.Random;

/**
 *
 * @author david
 */

//hilo de niño con su flujo

public class Nino extends Thread 
{
    // ATRIBUTOS
    private int id;
    private Sistema sistema;
    private Zona zonaActual;

    private boolean vivo = true;

    //visibilidad entre hilos
    private volatile boolean capturado = false;

    private boolean siendoAtacado = false;

    private Random random = new Random();

    // CONSTRUCTOR
    public Nino(int id, Sistema sistema, Zona zonaInicial) 
    {
        this.id = id;
        this.sistema = sistema;
        this.zonaActual = zonaInicial;
    }
    
    // GETTERS
    public int getIdNino() 
    { 
        return id; 
    }

    public boolean estaVivo() 
    { 
        return vivo; 
    }
    
    private String getNombre() 
    {
        return "N" + String.format("%04d", id);
    }
    
    // CONTROL DE ATAQUE
    public synchronized boolean intentarSerAtacado() 
    {
        if (siendoAtacado || capturado || !vivo) return false;
        siendoAtacado = true;
        return true;
    }

    public synchronized void finAtaque() 
    {
        siendoAtacado = false;
    }
    
    // CAPTURA
    public synchronized boolean serCapturado() 
    {

        if (!vivo || capturado) return false;

        capturado = true;

        zonaActual.removeNino(this);

        Zona colmena = sistema.getZona("colmena");
        zonaActual = colmena;
        zonaActual.addNino(this);

        return true;
    }

    public synchronized void liberar() 
    {
        capturado = false;
    }
    
    //comportamiento del niño (runnable)
    @Override
    public void run() 
    {
        while (vivo) 
        {
            try 
            {
                //PAUSA GLOBAL
                sistema.comprobarPausa();

                //si esta capturado -> se queda en colmena
                if (capturado) 
                {
                    sistema.dormirConPausa(1000);
                    continue;
                }
                
                //SOTANO
                moverA("sotano");
                sistema.dormirConPausa(1000 + random.nextInt(1000));

                if (capturado) continue;

                //SELECCION DE PORTAL
                Portal portal = sistema.getPortalRandom();
                Zona destino = portal.getDestino();

                //APAGON -> no pueden entrar al portal
                while (sistema.isApagon()) 
                {
                    sistema.comprobarPausa();
                    Thread.sleep(200);
                }

                if (capturado) continue;

                String idStr = getNombre();

                // ENTRADA PORTAL
                portal.entrar(idStr);

                try 
                {
                    sistema.dormirConPausa(1000);

                    if (!capturado) 
                    {
                        moverA(destino.getNombre());
                    }

                } 
                finally 
                {
                    //liberar siempre el portal
                    portal.finCruceEntrada(idStr);
                }

                // UPSIDE DOWN
                int tiempo = 3000 + random.nextInt(2000);

                if (sistema.isTormenta()) tiempo *= 2;

                sistema.dormirConPausa(tiempo);

                if (capturado) continue;

                //genera sangre para Eleven
                sistema.registrarSangre();

                // SALIDA PORTAL
                portal.salir(idStr);

                try 
                {
                    sistema.dormirConPausa(1000);

                    if (!capturado) 
                    {
                        moverA("CALLE");
                    }

                } 
                finally 
                {
                    portal.finCruceSalida(idStr);
                }

                // RADIO
                moverA("radio");
                sistema.dormirConPausa(2000 + random.nextInt(2000));

                if (capturado) continue;

                // CALLE
                moverA("CALLE");
                sistema.dormirConPausa(3000 + random.nextInt(2000));

            } 
            catch (InterruptedException e) 
            {
                break;
            }
        }
    }
    // MOVIMIENTO ENTRE ZONAS
    private void moverA(String nombreZona) 
    {
        //no puede moverse si esta capturado
        if (capturado) return;

        Zona nueva = sistema.getZona(nombreZona);

        zonaActual.removeNino(this);
        zonaActual = nueva;
        zonaActual.addNino(this);
    }
}