/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package RecursosCompartidos;

import Acciones.Nino;
import Acciones.Demogorgon;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author david
 */

//Representa una zona del sistema (Hawkins o Upside Down). Es un recurso compartido asiq todos los metodos estan sincronizados

public class Zona 
{
    private String nombre;
    private boolean segura;

    private List<Nino> ninos;
    private List<Demogorgon> demogorgons;

    public Zona(String nombre, boolean segura) 
    {
        this.nombre = nombre;
        this.segura = segura;
        this.ninos = new ArrayList<>();
        this.demogorgons = new ArrayList<>();
    }

    //GETTERS 
    public String getNombre() 
    {
        return nombre;
    }

    public boolean esSegura() 
    {
        return segura;
    }

    //GESTION DE NIÑOS: Añade un niño a la zona
    
    public synchronized void addNino(Nino n) 
    {
        if (n != null && n.estaVivo() && !ninos.contains(n)) 
        {
            ninos.add(n);
        }
    }

    //Elimina un niño de la zona
    public synchronized void removeNino(Nino n) 
    {
        ninos.remove(n);
    }
    
    //devuelve copia segura de la lista de niños
    public synchronized List<Nino> getNinos() 
    {
        return new ArrayList<>(ninos);
    }

    //numero total de niños en la zona     
    public synchronized int getNumNinos() 
    {
        return ninos.size();
    }

    //Texto para interfaz (N0001, N0002, etc)     
    public synchronized String getNinosTexto() 
    {

        List<Nino> copia = new ArrayList<>(ninos);

        return copia.stream()
                .filter(Nino::estaVivo)
                .map(n -> "N" + String.format("%04d", n.getIdNino()))
                .collect(Collectors.joining(", "));
    }

    //GESTION DE DEMOGORGONS. Añade un demogorgon evitando duplicados
    
    public synchronized void addDemogorgon(Demogorgon d) 
    {
        if (d != null && !demogorgons.contains(d)) 
        {
            demogorgons.add(d);
        }
    }

    //Elimina un demogorgon
    public synchronized void removeDemogorgon(Demogorgon d) 
    {
        demogorgons.remove(d);
    }

    //devuelve copia segura de demogorgons
    public synchronized List<Demogorgon> getDemogorgons() 
    {
        return new ArrayList<>(demogorgons);
    }

    //texto para interfaz
    public synchronized String getDemogorgonsTexto() 
    {

        List<Demogorgon> copia = new ArrayList<>(demogorgons);

        return copia.stream()
                .map(d -> "D" + String.format("%04d", d.getIdDemogorgon()))
                .collect(Collectors.joining(", "));
    }

    //Indica si hay niños en la zona

    public synchronized boolean hayNinos() 
    {
        return !ninos.isEmpty();
    }
}