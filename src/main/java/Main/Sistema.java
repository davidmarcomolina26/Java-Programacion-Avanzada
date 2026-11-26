/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Main;

import Acciones.Demogorgon;
import Acciones.Nino;
import RecursosCompartidos.*;

import java.util.*;


/**
 *
 * @author david
 */

//clase principal del sistema. Aqui se gestiona practicamente todo 

/* aqui se gestiona:
 - zonas (antes tenia varias clases de cada zona en el paquete de RecursosCompartidos pero las he implementado aqui juntas)
 - portales
 - demogorgons
 - eventos globales (antes tenia una clase solo de esto igual que con zonas la elimine y la implemente aqui)
 - pausa global
 - comunicación con interfaces (P1 y P2)
 */

public class Sistema 
{
    // ESTRUCTURA DEL SISTEMA
    private List<Zona> zonas;
    private List<Portal> portales;
    private List<Demogorgon> demogorgons;

    private Logger logger;
    private Random random;
    
    // CONTADORES 
    private int contadorCapturas = 0;
    private int contadorDemogorgon = 0;
    
    // EVENTOS GLOBALES 
    private volatile boolean apagon = false;
    private volatile boolean tormenta = false;
    private volatile boolean eleven = false;
    private volatile boolean redMental = false;

    private volatile Zona zonaRedMental = null;

    // MECÁNICA ELEVEN 
    private int sangreRecolectada = 0;
    
    // CONTROL GLOBAL (RMI) 
    private volatile boolean pausado = false;
    private volatile long tiempoFinEvento = 0;
 
    // CONSTRUCTOR
    public Sistema() 
    {
        zonas = new ArrayList<>();
        portales = new ArrayList<>();
        demogorgons = new ArrayList<>();

        logger = new Logger("hawkins");
        random = new Random();

        //ZONAS SEGURAS (Hawkins)
        zonas.add(new Zona("CALLE", true));
        zonas.add(new Zona("sotano", true));
        zonas.add(new Zona("radio", true));

        //UPSIDE DOWN
        zonas.add(new Zona("bosque", false));
        zonas.add(new Zona("laboratorio", false));
        zonas.add(new Zona("centro_comercial", false));
        zonas.add(new Zona("alcantarillado", false));
        zonas.add(new Zona("colmena", false));

        //PORTALES
        portales.add(new Portal("bosque", getZona("bosque"), 2));
        portales.add(new Portal("laboratorio", getZona("laboratorio"), 3));
        portales.add(new Portal("centro_comercial", getZona("centro_comercial"), 4));
        portales.add(new Portal("alcantarillado", getZona("alcantarillado"), 2));
    }

    // INICIO DEL SISTEMA
    public void iniciar() 
    {
        crearDemogorgon();
        crearNinosEscalonados();
        iniciarEventos();
    }

    // GENERADOR DE NIÑOS (HILO)
    private void crearNinosEscalonados() 
    {
        new Thread(() -> 
        {
            Zona calle = getZona("CALLE");

            for (int i = 0; i < 1500; i++) 
            {
                try 
                {

                    comprobarPausa();

                    Nino n = new Nino(i, this, calle);
                    calle.addNino(n);
                    n.start();

                    dormirConPausa(500 + random.nextInt(1500));

                } 
                catch (InterruptedException e) 
                {
                    break;
                }
            }

        }).start();
    }

    // HILO DE EVENTOS GLOBALES
    private void iniciarEventos()
    {
        new Thread(() -> 
        {
            while (true) 
            {
                try 
                {
                    // Espera 30-60s entre eventos
                    dormirConPausa(30000 + random.nextInt(30000));

                    int tipo = random.nextInt(4);

                    long duracion = 5000 + random.nextInt(5000);
                    tiempoFinEvento = System.currentTimeMillis() + duracion;

                    switch (tipo) 
                    {

                        case 0:
                            apagon = true;
                            log("EVENTO: Apagón iniciado");
                            break;

                        case 1:
                            tormenta = true;
                            log("EVENTO: Tormenta iniciada");
                            break;

                        case 2:
                            eleven = true;
                            log("EVENTO: Eleven interviene");
                            liberarNinosColmena();
                            break;

                        case 3:
                            redMental = true;
                            zonaRedMental = getZonaConMasNinos();
                            log("EVENTO: Red mental activada");
                            break;
                    }

                    dormirConPausa(duracion);

                    // Reset eventos
                    apagon = false;
                    tormenta = false;
                    eleven = false;
                    redMental = false;
                    zonaRedMental = null;

                    tiempoFinEvento = 0;

                    log("EVENTO FINALIZADO");

                } 
                catch (InterruptedException e) 
                {
                    break;
                }
            }

        }).start();
    }

    // ELEVEN
    public synchronized void registrarSangre() 
    {
        sangreRecolectada++;
    }

    public synchronized void liberarNinosColmena() 
    {

        Zona colmena = getZona("colmena");
        Zona calle = getZona("CALLE");

        List<Nino> ninos = colmena.getNinos();

        int liberados = 0;

        for (Nino n : ninos) 
        {

            if (liberados >= sangreRecolectada) break;

            colmena.removeNino(n);
            n.liberar();
            calle.addNino(n);

            log("ELEVEN libera N" + String.format("%04d", n.getIdNino()));

            liberados++;
        }

        sangreRecolectada = 0;
    }

    // DEMOGORGONS
    public synchronized void registrarCaptura() 
    {

        contadorCapturas++;

        if (contadorCapturas % 8 == 0 && demogorgons.size() < 20 && !eleven) 
        {
            crearDemogorgon();
        }
    }

    public synchronized void crearDemogorgon() 
    {

        Zona zonaInicial = getZonaRandomSinCalle();

        Demogorgon d = new Demogorgon(
                contadorDemogorgon++,
                this,
                zonaInicial
        );

        demogorgons.add(d);
        d.start();

        log("Nuevo Demogorgon: D" + String.format("%04d", d.getIdDemogorgon()));
    }

    public void log(String msg) 
    {
        logger.log(msg);
    }

    // UTILIDADES
    public Zona getZona(String nombre) 
    {
        return zonas.stream()
                .filter(z -> z.getNombre().equals(nombre))
                .findFirst()
                .orElse(null);
    }

    public Zona getZonaRandomSinCalle() 
    {
        Zona z;
        do 
        {
            z = zonas.get(random.nextInt(zonas.size()));
        } 
        while (z.esSegura());
        return z;
    }

    public Zona getZonaConMasNinos() 
    {
        return zonas.stream()
                .filter(z -> !z.esSegura())
                .max(Comparator.comparingInt(Zona::getNumNinos))
                .orElse(null);
    }

    public Portal getPortalRandom() 
    {
        return portales.get(random.nextInt(portales.size()));
    }

    // INTERFAZ (P1)
    public String getInfoZona(String nombre) 
    {
        Zona z = getZona(nombre);
        return z != null ? z.getNinosTexto() : "";
    }

    public String getInfoDemogorgons(String nombre) 
    {
        Zona z = getZona(nombre);
        return z != null ? z.getDemogorgonsTexto() : "";
    }

    public synchronized int getSangreTotal() 
    {
        return sangreRecolectada;
    }

    public int getNumNinosColmena() 
    {
        return getZona("colmena").getNumNinos();
    }

    // EVENTOS (INTERFAZ)
    public String getEstadoEventos() 
    {

        if (eleven) return "ELEVEN";
        if (apagon) return "APAGÓN";
        if (tormenta) return "TORMENTA";
        if (redMental) return "RED MENTAL";

        return "SIN EVENTO";
    }

    public boolean isApagon() 
    { 
        return apagon; 
    }
    public boolean isTormenta() 
    { 
        return tormenta; 
    }
    public boolean isEleven() 
    { 
        return eleven; 
    }
    public boolean isRedMental() 
    { 
        return redMental; 
    }

    public Zona getZonaRedMental() 
    { 
        return zonaRedMental; 
    }

    // PORTALES (INTERFAZ P1)
    private Portal getPortal(String nombre) 
    {
        return portales.stream()
                .filter(p -> p.getNombre().equals(nombre))
                .findFirst()
                .orElse(null);
    }

    public String getEntradaPortal(String nombre) 
    {
        Portal p = getPortal(nombre);
        return p != null ? p.getEsperandoEntradaTexto() : "";
    }

    public String getSalidaPortal(String nombre) 
    {
        Portal p = getPortal(nombre);
        return p != null ? p.getEsperandoSalidaTexto() : "";
    }

    public String getPasoPortal(String nombre) 
    {
        Portal p = getPortal(nombre);
        return p != null ? p.getCruzandoTexto() : "";
    }

    // PAUSA GLOBAL
    public synchronized void pausar() 
    {
        pausado = true;
        log("SISTEMA PAUSADO");
    }

    public synchronized void reanudar() 
    {
        pausado = false;
        notifyAll();
        log("SISTEMA REANUDADO");
    }

    public boolean estaPausado() 
    {
        return pausado;
    }

    public synchronized void comprobarPausa() 
    {
        while (pausado) 
        {
            try 
            {
                wait();
            } 
            catch (InterruptedException e) 
            {
                Thread.currentThread().interrupt();
            }
        }
    }

    public void dormirConPausa(long ms) throws InterruptedException 
    {
        long fin = System.currentTimeMillis() + ms;

        while (System.currentTimeMillis() < fin)
        {
            comprobarPausa();
            Thread.sleep(100);
        }
    }

    // TIEMPO EVENTO
    public int getTiempoRestanteEvento() 
    {
        if (tiempoFinEvento == 0) return 0;
        long restante = tiempoFinEvento - System.currentTimeMillis();
        return (int) Math.max(0, restante / 1000);
    }

    // RANKING
    public synchronized List<String> getTop3Demogorgons() 
    {

        return demogorgons.stream()
                .sorted((d1, d2) -> Integer.compare(d2.getCapturas(), d1.getCapturas()))
                .limit(3)
                .map(d -> "D" + String.format("%04d", d.getIdDemogorgon())
                        + " (" + d.getCapturas() + ")")
                .toList();
    }

    // RMI (INTERFAZ P2)
    public synchronized int getNumNinosHawkins() 
    {
        return getZona("CALLE").getNumNinos()
             + getZona("sotano").getNumNinos()
             + getZona("radio").getNumNinos();
    }

    public int getNinosZona(String nombre) 
    {
        Zona z = getZona(nombre);
        return z != null ? z.getNumNinos() : 0;
    }

    public int getDemogorgonsZona(String nombre) 
    {
        Zona z = getZona(nombre);
        return z != null ? z.getDemogorgons().size() : 0;
    }

    public int getNumNinosEntradaPortal(String nombre) 
    {
        Portal p = getPortal(nombre);
        return p != null ? p.getNumEsperandoEntrada() : 0;
    }

    public int getNumNinosSalidaPortal(String nombre) 
    {
        Portal p = getPortal(nombre);
        return p != null ? p.getNumEsperandoSalida() : 0;
    }

    public int getNumNinosCruzandoPortal(String nombre) 
    {
        Portal p = getPortal(nombre);
        return p != null ? p.getNumCruzando() : 0;
    }
}