/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Entidades;

import org.bson.codecs.pojo.annotations.BsonDiscriminator;

/**
 *
 * @author LABCISCO-PC183
 */
@BsonDiscriminator(value = "SOLISTA")
public class SolistaEntidad extends ArtistaEntidad {

    public SolistaEntidad() {
        super();
        setTipo(TipoArtista.SOLISTA);
    }

    public SolistaEntidad(String nombre, String imagen, String generoMusical) {
        super(nombre, imagen, generoMusical, TipoArtista.SOLISTA);
    }

    @Override
    public String toString() {
        return "SolistaEntidad{" + super.toString() + '}';
    }

}
