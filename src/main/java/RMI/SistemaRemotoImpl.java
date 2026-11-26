/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package RMI;

import Main.Sistema;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

/**
 *
 * @author david
 */

public class SistemaRemotoImpl extends UnicastRemoteObject implements SistemaRemoto 
{

    private Sistema sistema;

    public SistemaRemotoImpl(Sistema sistema) throws RemoteException 
    {
        super();
        this.sistema = sistema;
    }

    // HAWKINS
    @Override
    public int getNumNinosHawkins() throws RemoteException 
    {
        return sistema.getNumNinosHawkins();
    }

    //PORTALES 
    @Override
    public int getNumNinosEntradaPortal(String nombre) throws RemoteException 
    {
        return sistema.getNumNinosEntradaPortal(nombre);
    }

    // UPSIDE DOWN
    @Override
    public int getNinosZona(String nombre) throws RemoteException 
    {
        return sistema.getNinosZona(nombre);
    }
    
    //DEMOGORGONS
    @Override
    public int getDemogorgonsZona(String nombre) throws RemoteException 
    {
        return sistema.getDemogorgonsZona(nombre);
    }
    
    //NIÑOS
    @Override
    public int getNumNinosColmena() throws RemoteException 
    {
        return sistema.getNumNinosColmena();
    }

    
    // DEMOGORGONS MAS LETALES
    @Override
    public List<String> getTop3Demogorgons() throws RemoteException 
    {
        return sistema.getTop3Demogorgons();
    }

    // EVENTOS
    @Override
    public String getEstadoEventos() throws RemoteException 
    {
        return sistema.getEstadoEventos();
    }

    @Override
    public int getTiempoRestanteEvento() throws RemoteException 
    {
        return sistema.getTiempoRestanteEvento();
    }
    
    // CONTROL
    @Override
    public void pausar() throws RemoteException 
    {
        sistema.pausar();
    }

    @Override
    public void reanudar() throws RemoteException 
    {
        sistema.reanudar();
    }
}