package Negocio;

import Conexion.ConexionBD;
import Daos.AlbumDAO;
import Daos.ArtistaDAO;
import Daos.Interfaces.IAlbumDAO;
import Daos.Interfaces.IArtistaDAO;
import Exception.NegocioException;
import Negocio.Interfaces.IGeneroNegocio;
import exception.PersistenciaException;
import java.util.List;

/**
 *
 * @author LABCISCO-PC183
 */
public class GeneroNegocio implements IGeneroNegocio {

    private final IArtistaDAO artistaDAO;
    private final IAlbumDAO albumDAO;

    public GeneroNegocio() {
        this.artistaDAO = new ArtistaDAO(new ConexionBD());
        this.albumDAO = new AlbumDAO(new ConexionBD());
    }

    @Override
    public List<String> obtenerGenerosArtistas() throws NegocioException {
        try {
            return artistaDAO.obtenerGeneros();
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo obtener los generos de los artistas por: " + e.getMessage(), e);
        }
    }

    @Override
    public List<String> obtenerGenerosAlbumes() throws NegocioException {
        try {
            return albumDAO.obtenerGeneros();
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo obtener los generos de los albumes por: " + e.getMessage(), e);
        }
    }

}
