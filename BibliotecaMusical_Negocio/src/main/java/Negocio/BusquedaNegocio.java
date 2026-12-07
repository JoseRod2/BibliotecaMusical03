package Negocio;

import Conexion.ConexionBD;
import DTO.CancionDetalleDTO;
import DTO.ResultadoBusquedaDTO;
import Daos.AlbumDAO;
import Daos.ArtistaDAO;
import Daos.Interfaces.IAlbumDAO;
import Daos.Interfaces.IArtistaDAO;
import Entidades.AlbumEntidad;
import Entidades.ArtistaEntidad;
import Entidades.TipoFavorito;
import Exception.NegocioException;
import Negocio.Interfaces.IBusquedaNegocio;
import Validador.Validador;
import exception.PersistenciaException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bson.types.ObjectId;

/**
 *
- @author Pirown
 */
public class BusquedaNegocio implements IBusquedaNegocio {

    private final IArtistaDAO artistaDAO;
    private final IAlbumDAO albumDAO;
    private final CancionNegocio cancionNegocio = new CancionNegocio();
    private final RestriccionGeneros restriccion = new RestriccionGeneros();
    Validador val = new Validador();

    public BusquedaNegocio() {
        this.artistaDAO = new ArtistaDAO(new ConexionBD());
        this.albumDAO = new AlbumDAO(new ConexionBD());
    }

    @Override
    public List<ResultadoBusquedaDTO> buscar(String texto, String tipo, String idUsuario) throws NegocioException {
        if (val.vacioANulo(texto) == null) {
            throw new NegocioException("Escribe un texto para buscar.");
        }
        TipoFavorito tipoBuscado = null;
        if (val.vacioANulo(tipo) != null) {
            try {
                tipoBuscado = TipoFavorito.valueOf(tipo.trim().toUpperCase());
            } catch (Exception e) {
                throw new NegocioException("El tipo de busqueda es invalido, debe ser ARTISTA, ALBUM o CANCION, o dejarse vacio para buscar en todos.");
            }
        }
        String buscado = texto.trim();
        List<String> excluidos = restriccion.obtener(idUsuario);
        List<ResultadoBusquedaDTO> resultados = new ArrayList<>();

        try {
            if (tipoBuscado == null || tipoBuscado == TipoFavorito.ARTISTA) {
                for (ArtistaEntidad a : artistaDAO.buscarPorTexto(buscado)) {
                    resultados.add(new ResultadoBusquedaDTO(
                            TipoFavorito.ARTISTA.name(),
                            a.getId().toHexString(),
                            a.getNombre(),
                            a.getImagen(),
                            a.getGeneroMusical(),
                            a.getTipo().name()));
                }
            }
            if (tipoBuscado == null || tipoBuscado == TipoFavorito.ALBUM) {
                Map<ObjectId, String> artistas = new HashMap<>();
                for (AlbumEntidad al : albumDAO.buscarPorTexto(buscado, excluidos)) {
                    resultados.add(new ResultadoBusquedaDTO(
                            TipoFavorito.ALBUM.name(),
                            al.getId().toHexString(),
                            al.getNombre(),
                            al.getImagenPortada(),
                            al.getGeneroMusical(),
                            nombreArtista(al.getIdArtista(), artistas)));
                }
            }
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo realizar la busqueda por: " + e.getMessage(), e);
        }

        if (tipoBuscado == null || tipoBuscado == TipoFavorito.CANCION) {
            for (CancionDetalleDTO c : cancionNegocio.buscarPorNombre(buscado, idUsuario)) {
                resultados.add(new ResultadoBusquedaDTO(
                        TipoFavorito.CANCION.name(),
                        c.getId(),
                        c.getNombre(),
                        c.getImagenPortada(),
                        c.getGeneroMusical(),
                        c.getNombreArtista() + " - " + c.getNombreAlbum()));
            }
        }
        return resultados;
    }

    private String nombreArtista(ObjectId id, Map<ObjectId, String> cache) throws PersistenciaException {
        if (!cache.containsKey(id)) {
            ArtistaEntidad artista = artistaDAO.buscarPorId(id);
            cache.put(id, artista == null ? null : artista.getNombre());
        }
        return cache.get(id);
    }

}