/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Entidades;

import java.util.ArrayList;
import java.util.List;
import org.bson.codecs.pojo.annotations.BsonDiscriminator;

/**
 *
 * @author LABCISCO-PC183
 */

@BsonDiscriminator(value = "BANDA")
public class BandaEntidad extends ArtistaEntidad {

    private List<IntegranteEntidad> integrantes = new ArrayList<>();

    public BandaEntidad() {
        super();
        setTipo(TipoArtista.BANDA);
    }

    public BandaEntidad(String nombre, String imagen, String generoMusical, List<IntegranteEntidad> integrantes) {
        super(nombre, imagen, generoMusical, TipoArtista.BANDA);
        this.integrantes = integrantes;
    }

    public List<IntegranteEntidad> getIntegrantes() {
        return integrantes;
    }

    public void setIntegrantes(List<IntegranteEntidad> integrantes) {
        this.integrantes = integrantes;
    }

    @Override
    public String toString() {
        return "BandaEntidad{" + super.toString() + ", integrantes=" + integrantes + '}';
    }

}
