/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package RMI;


import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 *
 * @author david
 */


public interface SistemaRemoto extends Remote 
{
    // HAWKINS
    int getNumNinosHawkins() throws RemoteException;

    // PORTALES (numérico)
    int getNumNinosEntradaPortal(String nombre) throws RemoteException;

    // UPSIDE DOWN
    int getNinosZona(String nombre) throws RemoteException;
    int getDemogorgonsZona(String nombre) throws RemoteException;
    int getNumNinosColmena() throws RemoteException;

    // DEMOGORGONS
    List<String> getTop3Demogorgons() throws RemoteException;

    // EVENTOS
    String getEstadoEventos() throws RemoteException;
    int getTiempoRestanteEvento() throws RemoteException;

    // CONTROL
    void pausar() throws RemoteException;
    void reanudar() throws RemoteException;
}