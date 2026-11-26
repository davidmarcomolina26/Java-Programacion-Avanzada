/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Acciones;

import Main.Sistema;
import RecursosCompartidos.Zona;

import java.util.List;
import java.util.Random;

/**
 *
 * @author david
 */

//hilo que representa a un Demogorgon

public class Demogorgon extends Thread 
{
    // ATRIBUTOS
    private int id;
    private Sistema sistema;
    private Zona zonaActual;
    private Random random = new Random();

    private int capturas = 0;
    
    // CONSTRUCTOR
    public Demogorgon(int id, Sistema sistema, Zona zonaInicial) 
    {
        this.id = id;
        this.sistema = sistema;
        this.zonaActual = zonaInicial;
    }

    // GETTERS
    public int getIdDemogorgon() 
    {
        return id;
    }

    public int getCapturas() 
    {
        return capturas;
    }

    private String getNombre() 
    {
        return "D" + String.format("%04d", id);
    }

    //comportamiento
    @Override
    public void run() 
    {
        // se añade a su zona inicial
        zonaActual.addDemogorgon(this);

        while (true) 
        {
            try 
            {
                //PAUSA GLOBAL
                sistema.comprobarPausa();

                //EVENTO ELEVEN -> el demogorgon se queda "inactivo"
                while (sistema.isEleven()) 
                {
                    sistema.comprobarPausa();
                    Thread.sleep(200);
                }
                
                // MOVIMIENTO ENTRE ZONAS
                Zona nuevaZona;

                if (sistema.isRedMental()) 
                {
                    //se dirige a la zona con más niños
                    nuevaZona = sistema.getZonaRedMental();

                } 
                else if (!sistema.isApagon()) 
                {
                    //movimiento normal aleatorio
                    nuevaZona = sistema.getZonaRandomSinCalle();
                } 
                else 
                {
                    //en apagón no se mueve
                    nuevaZona = zonaActual;
                }

                //cambio de zona
                if (nuevaZona != zonaActual) 
                {
                    zonaActual.removeDemogorgon(this);
                    zonaActual = nuevaZona;
                    zonaActual.addDemogorgon(this);
                }
                
                // ATAQUE A NIÑOS
                List<Nino> ninos = zonaActual.getNinos();

                if (!ninos.isEmpty()) 
                {

                    //selección aleatoria de víctima
                    Nino objetivo = ninos.get(random.nextInt(ninos.size()));

                    //evita conflictos entre demogorgons
                    if (!objetivo.intentarSerAtacado()) continue;

                    sistema.log("El demogorgon " + getNombre() +
                            " ataca al niño N" +
                            String.format("%04d", objetivo.getIdNino()) +
                            " (capturas: " + capturas + ")");

                    //TIEMPO DE ATAQUE
                    int tiempoAtaque = 500 + random.nextInt(1000);

                    //Tormenta -> ataques más rápidos
                    if (sistema.isTormenta()) tiempoAtaque /= 2;

                    sistema.dormirConPausa(tiempoAtaque);

                    //PROBABILIDAD DE ÉXITO (2/3)
                    boolean exito = random.nextInt(3) < 2;

                    if (exito && objetivo.estaVivo()) 
                    {
                        if (objetivo.serCapturado()) 
                        {
                            capturas++;

                            sistema.log("El niño N" +
                                    String.format("%04d", objetivo.getIdNino()) +
                                    " ha sido capturado");

                            sistema.dormirConPausa(500 + random.nextInt(500));

                            // Notifica al sistema (posible spawn de demogorgon)
                            sistema.registrarCaptura();
                        }
                    } 
                    else 
                    {
                        sistema.log("El niño N" +
                                String.format("%04d", objetivo.getIdNino()) +
                                " resiste el ataque");
                    }
                    //libera al niño (estado ataque)
                    objetivo.finAtaque();
                } 
                else 
                {
                    // Si no hay niños -> espera
                    sistema.dormirConPausa(4000 + random.nextInt(1000));
                }
                // TIEMPO ENTRE ACCIONES
                int espera = 600 + random.nextInt(800);

                if (sistema.isTormenta()) espera /= 2;

                sistema.dormirConPausa(espera);
            } 
            catch (InterruptedException e) 
            {
                break;
            }
        }
    }
}