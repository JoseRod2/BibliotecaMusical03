/*
- Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
- Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Negocio;

import Conexion.ConexionBD;
import Daos.Interfaces.IUsuarioDAO;
import Daos.UsuarioDAO;
import Entidades.UsuarioEntidad;
import Exception.NegocioException;
import exception.PersistenciaException;
import java.util.ArrayList;
import java.util.List;
import org.bson.types.ObjectId;

/**
 *
- @author LABCISCO-PC183
 */
public class RestriccionGeneros {

    private final IUsuarioDAO usuarioDAO;

    public RestriccionGeneros() {
        this.usuarioDAO = new UsuarioDAO(new ConexionBD());
    }

    public List<String> obtener(String idUsuario) throws NegocioException {
        if (idUsuario == null) {
            return new ArrayList<>();
        }
        if (!ObjectId.isValid(idUsuario.trim())) {
            throw new NegocioException("El id del usuario es invalido, debe tener 24 caracteres hexadecimales (numeros del 0 al 9 y letras de la a a la f).");
        }
        try {
            UsuarioEntidad usuario = usuarioDAO.buscarPorId(new ObjectId(idUsuario.trim()));
            if (usuario == null || usuario.getGenerosExcluidos() == null) {
                return new ArrayList<>();
            }
            return new ArrayList<>(usuario.getGenerosExcluidos());
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo consultar las restricciones del usuario.", e);
        }
    }

}