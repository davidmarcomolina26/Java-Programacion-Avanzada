/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package Main;

import InterfacesP1.Interfaz;
import RMI.SistemaRemoto;
import RMI.SistemaRemotoImpl;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import javax.swing.SwingUtilities;

/**
 *
 * @author david
 */

public class PECL_ProgAv_David_Marco 
{

    public static void main(String[] args) 
    {
        try 
        {
            System.out.println("Iniciando simulacion corerctamente");

            //CREAR SISTEMA
            Sistema sistema = new Sistema();

            //INICIAR SERVIDOR RMI
            SistemaRemoto sistemaRemoto = new SistemaRemotoImpl(sistema);

            Registry registro = LocateRegistry.createRegistry(1099);
            registro.rebind("Sistema", sistemaRemoto);

            System.out.println("Servidor RMI listo en puerto 1099");

            //LANZAR INTERFAZ P1
            SwingUtilities.invokeLater(() -> 
            {
                new Interfaz(sistema).setVisible(true);
            });

            //INICIAR SIMULACIÓN
            sistema.iniciar();

            System.out.println("Simulacion en ejecucion");

        } 
        catch (Exception e) 
        {
            System.err.println("Error al iniciar el sistema:");
            e.printStackTrace();
        }
    }
}