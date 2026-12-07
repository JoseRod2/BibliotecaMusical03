package Negocio;

import Conexion.ConexionBD;
import DTO.ArtistaDTO;
import DTO.IntegranteDTO;
import Daos.ArtistaDAO;
import Daos.Interfaces.IArtistaDAO;
import Entidades.ArtistaEntidad;
import Entidades.BandaEntidad;
import Entidades.IntegranteEntidad;
import Exception.NegocioException;
import Negocio.Interfaces.IArtistaNegocio;
import Validador.Validador;
import exception.PersistenciaException;
import java.util.ArrayList;
import java.util.List;
import org.bson.types.ObjectId;

/**
 *
- @author LABCISCO-PC183
 */
public class ArtistaNegocio implements IArtistaNegocio {

    private final IArtistaDAO artistaDAO;
    Validador val = new Validador();

    public ArtistaNegocio() {
        this.artistaDAO = new ArtistaDAO(new ConexionBD());
    }

    @Override
    public ArtistaDTO buscarPorId(String id) throws NegocioException {
        if (id == null) {
            throw new NegocioException("Falta el id del artista.");
        }
        ObjectId oid = aObjectId(id, "El id es invalido, debe tener 24 caracteres hexadecimales (numeros del 0 al 9 y letras de la a a la f).");
        try {
            ArtistaEntidad entidad = artistaDAO.buscarPorId(oid);
            if (entidad == null) {
                throw new NegocioException("No se encontro el artista.");
            }
            return EntidadADTO(entidad);
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo consultar el artista por: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ArtistaDTO> buscarPorNombre(String nombre) throws NegocioException {
        if (val.vacioANulo(nombre) == null) {
            throw new NegocioException("Escribe un nombre para buscar.");
        }
        try {
            return aLista(artistaDAO.buscarPorNombre(nombre));
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo consultar los artistas por: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ArtistaDTO> buscarPorGenero(String generoMusical) throws NegocioException {
        String genero = val.normalizarGenero(generoMusical);
        if (genero == null) {
            throw new NegocioException("El genero musical es invalido, no puede estar vacio ni tener solo espacios.");
        }
        try {
            return aLista(artistaDAO.buscarPorGenero(genero));
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo consultar los artistas por: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ArtistaDTO> obtenerTodos() throws NegocioException {
        try {
            return aLista(artistaDAO.obtenerTodos());
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo obtener la lista de artistas por: " + e.getMessage(), e);
        }
    }

    @Override
    public List<IntegranteDTO> obtenerIntegrantes(String idBanda, boolean incluirInactivos) throws NegocioException {
        ObjectId oid = aObjectId(idBanda, "El id de la banda es invalido, debe tener 24 caracteres hexadecimales (numeros del 0 al 9 y letras de la a a la f).");
        try {
            ArtistaEntidad entidad = artistaDAO.buscarPorId(oid);
            if (entidad == null) {
                throw new NegocioException("No se encontro el artista.");
            }
            if (!(entidad instanceof BandaEntidad)) {
                throw new NegocioException("El artista no es una banda.");
            }
            List<IntegranteDTO> lista = new ArrayList<>();
            for (IntegranteEntidad i : ((BandaEntidad) entidad).getIntegrantes()) {
                if (incluirInactivos || i.getFechaSalida() == null) {
                    lista.add(IntegranteADTO(i));
                }
            }
            return lista;
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo consultar los integrantes por: " + e.getMessage(), e);
        }
    }

    private ObjectId aObjectId(String id, String mensaje) throws NegocioException {
        if (!val.validarObjectId(id)) {
            throw new NegocioException(mensaje);
        }
        return new ObjectId(id.trim());
    }

    private List<ArtistaDTO> aLista(List<ArtistaEntidad> entidades) {
        List<ArtistaDTO> lista = new ArrayList<>();
        for (ArtistaEntidad e : entidades) {
            lista.add(EntidadADTO(e));
        }
        return lista;
    }

    private IntegranteDTO IntegranteADTO(IntegranteEntidad i) {
        return new IntegranteDTO(
                i.getNombreCompleto(),
                i.getRol(),
                val.fechaATexto(i.getFechaIngreso()),
                val.fechaATexto(i.getFechaSalida()));
    }

    private ArtistaDTO EntidadADTO(ArtistaEntidad e) {
        List<IntegranteDTO> integrantes = new ArrayList<>();
        if (e instanceof BandaEntidad) {
            BandaEntidad banda = (BandaEntidad) e;
            if (banda.getIntegrantes() != null) {
                for (IntegranteEntidad i : banda.getIntegrantes()) {
                    integrantes.add(IntegranteADTO(i));
                }
            }
        }
        return new ArtistaDTO(
                e.getId().toHexString(),
                e.getNombre(),
                e.getImagen(),
                e.getGeneroMusical(),
                e.getTipo().name(),
                integrantes);
    }

}