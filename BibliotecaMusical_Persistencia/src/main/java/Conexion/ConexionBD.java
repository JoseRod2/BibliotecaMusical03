/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Conexion;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import Entidades.ArtistaEntidad;
import Entidades.BandaEntidad;
import Entidades.SolistaEntidad;
import static org.bson.codecs.configuration.CodecRegistries.fromProviders;
import static org.bson.codecs.configuration.CodecRegistries.fromRegistries;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.PojoCodecProvider;

/**
 *
 * @author LABCISCO-PC183
 */
public class ConexionBD implements IConexionBD {

    private static final String URL = "mongodb://localhost:27017";
    private static final String BASE_DATOS = "bibliotecaMusical#03";

    private static MongoClient cliente;

    private static synchronized MongoClient obtenerCliente() {
        if (cliente == null) {
            CodecRegistry pojoCodecRegistry = fromProviders(PojoCodecProvider.builder()
                    .automatic(true)
                    .register(ArtistaEntidad.class, SolistaEntidad.class, BandaEntidad.class)
                    .build());

            CodecRegistry codecRegistry = fromRegistries(MongoClientSettings.getDefaultCodecRegistry(), pojoCodecRegistry);

            MongoClientSettings clientSettings = MongoClientSettings.builder()
                    .applyConnectionString(new ConnectionString(URL))
                    .codecRegistry(codecRegistry)
                    .build();

            cliente = MongoClients.create(clientSettings);
        }
        return cliente;
    }

    @Override
    public MongoDatabase crearConexion() {
        return obtenerCliente().getDatabase(BASE_DATOS);
    }
}
