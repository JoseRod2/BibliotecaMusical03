/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Conexion;

/**
 *
 * @author LABCISCO-PC183
 */
import com.mongodb.client.MongoDatabase;

public interface IConexionBD {

    MongoDatabase crearConexion();
}
