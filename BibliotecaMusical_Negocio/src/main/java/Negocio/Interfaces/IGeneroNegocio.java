/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Negocio.Interfaces;

import Exception.NegocioException;
import java.util.List;

/**
 *
 * @author Pirown
 */

public interface IGeneroNegocio {

    List<String> obtenerGenerosArtistas() throws NegocioException;

    List<String> obtenerGenerosAlbumes() throws NegocioException;

}
