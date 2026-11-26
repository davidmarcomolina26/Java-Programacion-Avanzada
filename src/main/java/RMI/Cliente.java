/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package RMI;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import javax.swing.SwingUtilities;

/**
 *
 * @author david
 */

public class Cliente 
{
    public static void main(String[] args) 
    {
        try 
        {
            //Conectar con el registro RMI
            Registry registro = LocateRegistry.getRegistry("localhost", 1099);

            //Obtener el objeto remoto
            SistemaRemoto sistemaRemoto = (SistemaRemoto) registro.lookup("Sistema");

            //Lanzar interfaz en el hilo grafico
            SwingUtilities.invokeLater(() -> 
            {
                new InterfazP2(sistemaRemoto).setVisible(true);
            });

        } 
        catch (Exception e) 
        {
            System.err.println("Error al iniciar el cliente RMI:");
            e.printStackTrace();
        }
    }
}