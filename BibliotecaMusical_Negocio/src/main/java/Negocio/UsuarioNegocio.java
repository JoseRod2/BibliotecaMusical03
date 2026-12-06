package Negocio;

import Conexion.ConexionBD;
import DTO.Crear.CrearUsuarioDTO;
import DTO.FavoritoDTO;
import DTO.FavoritoDetalleDTO;
import DTO.FiltroFavoritoDTO;
import DTO.UsuarioDTO;
import Daos.AlbumDAO;
import Daos.ArtistaDAO;
import Daos.Interfaces.IAlbumDAO;
import Daos.Interfaces.IArtistaDAO;
import Daos.Interfaces.IUsuarioDAO;
import Daos.UsuarioDAO;
import Entidades.AlbumEntidad;
import Entidades.ArtistaEntidad;
import Entidades.CancionEntidad;
import Entidades.FavoritoEntidad;
import Entidades.TipoFavorito;
import Entidades.UsuarioEntidad;
import Exception.NegocioException;
import Negocio.Interfaces.IUsuarioNegocio;
import Validador.Validador;
import exception.PersistenciaException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import org.bson.types.ObjectId;
import org.mindrot.jbcrypt.BCrypt;

public class UsuarioNegocio implements IUsuarioNegocio {

    private static final String CREDENCIALES_INVALIDAS = "Usuario o contrasena incorrectos.";

    private static final String NOMBRE_USUARIO_INVALIDO = "El nombre de usuario es invalido, debe tener de 3 a 30 caracteres: letras sin acentos ni enies, numeros, punto, guion o guion bajo, sin espacios.";
    private static final String CORREO_INVALIDO = "El correo es invalido, debe tener el formato usuario@dominio.com: falta el @, el dominio o una extension de al menos 2 letras.";
    private static final String CONTRASENA_INVALIDA = "La contrasena es invalida, debe tener al menos 8 caracteres.";
    private static final String ID_INVALIDO = "El id es invalido, debe tener 24 caracteres hexadecimales (numeros del 0 al 9 y letras de la a a la f).";
    private static final String ID_USUARIO_INVALIDO = "El id del usuario es invalido, debe tener 24 caracteres hexadecimales (numeros del 0 al 9 y letras de la a a la f).";
    private static final String ID_FAVORITO_INVALIDO = "El id del elemento favorito es invalido, debe tener 24 caracteres hexadecimales (numeros del 0 al 9 y letras de la a a la f).";
    private static final String GENERO_INVALIDO = "El genero es invalido, no puede estar vacio ni tener solo espacios.";
    private static final String TIPO_FAVORITO_INVALIDO = "El tipo de favorito es invalido, debe ser ARTISTA, ALBUM o CANCION.";
    private static final String FECHA_INICIAL_INVALIDA = "La fecha inicial es invalida, debe tener el formato aaaa-mm-dd y ser una fecha real del calendario.";
    private static final String FECHA_FINAL_INVALIDA = "La fecha final es invalida, debe tener el formato aaaa-mm-dd y ser una fecha real del calendario.";

    private final IUsuarioDAO usuarioDAO;
    private final IArtistaDAO artistaDAO;
    private final IAlbumDAO albumDAO;
    Validador val = new Validador();

    public UsuarioNegocio() {
        this.usuarioDAO = new UsuarioDAO(new ConexionBD());
        this.artistaDAO = new ArtistaDAO(new ConexionBD());
        this.albumDAO = new AlbumDAO(new ConexionBD());
    }

    @Override
    public UsuarioDTO registrar(CrearUsuarioDTO dto) throws NegocioException {
        if (dto == null) {
            throw new NegocioException("No se recibieron los datos del usuario.");
        }
        validar(dto.getNombreUsuario(), dto.getCorreo());
        if (!val.validarContrasena(dto.getContrasena())) {
            throw new NegocioException(CONTRASENA_INVALIDA);
        }

        String nombreUsuario = dto.getNombreUsuario().trim();
        String correo = dto.getCorreo().trim().toLowerCase();
        try {
            if (usuarioDAO.buscarPorNombreUsuario(nombreUsuario) != null) {
                throw new NegocioException("Ya existe un usuario con ese nombre de usuario.");
            }
            if (usuarioDAO.buscarPorCorreo(correo) != null) {
                throw new NegocioException("Ya existe un usuario con ese correo.");
            }
            String hash = BCrypt.hashpw(dto.getContrasena(), BCrypt.gensalt());
            UsuarioEntidad entidad = new UsuarioEntidad(nombreUsuario, correo, hash, val.vacioANulo(dto.getImagenPerfil()));
            return EntidadADTO(usuarioDAO.guardar(entidad));
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo registrar el usuario. Revisa la conexion con la base de datos.", e);
        }
    }

    @Override
    public UsuarioDTO iniciarSesion(String nombreUsuario, String contrasena) throws NegocioException {
        if (nombreUsuario == null || nombreUsuario.isBlank() || contrasena == null || contrasena.isEmpty()) {
            throw new NegocioException("Ingresa tu usuario y tu contrasena.");
        }
        try {
            UsuarioEntidad usuario = usuarioDAO.buscarPorNombreUsuario(nombreUsuario.trim());
            if (usuario == null || !contrasenaCorrecta(contrasena, usuario.getContrasena())) {
                throw new NegocioException(CREDENCIALES_INVALIDAS);
            }
            return EntidadADTO(usuario);
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo iniciar sesion. Revisa la conexion con la base de datos.", e);
        }
    }

    @Override
    public UsuarioDTO actualizar(UsuarioDTO dto) throws NegocioException {
        if (dto == null || dto.getId() == null) {
            throw new NegocioException("Falta el id del usuario a actualizar.");
        }
        ObjectId id = aObjectId(dto.getId(), ID_USUARIO_INVALIDO);
        validar(dto.getNombreUsuario(), dto.getCorreo());

        String nombreUsuario = dto.getNombreUsuario().trim();
        String correo = dto.getCorreo().trim().toLowerCase();
        try {
            if (usuarioDAO.buscarPorId(id) == null) {
                throw new NegocioException("El usuario que intentas actualizar no existe.");
            }
            UsuarioEntidad otroNombre = usuarioDAO.buscarPorNombreUsuario(nombreUsuario);
            if (otroNombre != null && !otroNombre.getId().equals(id)) {
                throw new NegocioException("Ya existe un usuario con ese nombre de usuario.");
            }
            UsuarioEntidad otroCorreo = usuarioDAO.buscarPorCorreo(correo);
            if (otroCorreo != null && !otroCorreo.getId().equals(id)) {
                throw new NegocioException("Ya existe un usuario con ese correo.");
            }
            usuarioDAO.actualizarPerfil(id, nombreUsuario, correo, val.vacioANulo(dto.getImagenPerfil()));
            return EntidadADTO(usuarioDAO.buscarPorId(id));
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo actualizar el usuario por: " + e.getMessage(), e);
        }
    }

    @Override
    public UsuarioDTO buscarPorId(String id) throws NegocioException {
        if (id == null) {
            throw new NegocioException("Falta el id del usuario.");
        }
        ObjectId oid = aObjectId(id, ID_INVALIDO);
        try {
            UsuarioEntidad entidad = usuarioDAO.buscarPorId(oid);
            if (entidad == null) {
                throw new NegocioException("No se encontro el usuario.");
            }
            return EntidadADTO(entidad);
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo consultar el usuario por: " + e.getMessage(), e);
        }
    }

    @Override
    public void agregarFavorito(String idUsuario, String idReferencia, String tipo) throws NegocioException {
        ObjectId oidUsuario = aObjectId(idUsuario, ID_USUARIO_INVALIDO);
        ObjectId oidReferencia = aObjectId(idReferencia, ID_FAVORITO_INVALIDO);
        TipoFavorito tipoFavorito = aTipoFavorito(tipo);
        try {
            UsuarioEntidad usuario = usuarioDAO.buscarPorId(oidUsuario);
            if (usuario == null) {
                throw new NegocioException("El usuario no existe.");
            }
            String genero = val.normalizarGenero(obtenerGenero(oidReferencia, tipoFavorito));
            if (genero != null && usuario.getGenerosExcluidos().contains(genero)) {
                throw new NegocioException("No puedes agregar a favoritos un elemento del genero excluido " + genero + ".");
            }
            for (FavoritoEntidad f : usuario.getFavoritos()) {
                if (f.getIdReferencia().equals(oidReferencia) && f.getTipo() == tipoFavorito) {
                    throw new NegocioException("El elemento ya esta en tus favoritos.");
                }
            }
            usuarioDAO.agregarFavorito(oidUsuario, new FavoritoEntidad(oidReferencia, tipoFavorito, genero, new Date()));
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo agregar el favorito por: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminarFavorito(String idUsuario, String idReferencia, String tipo) throws NegocioException {
        ObjectId oidUsuario = aObjectId(idUsuario, ID_USUARIO_INVALIDO);
        ObjectId oidReferencia = aObjectId(idReferencia, ID_FAVORITO_INVALIDO);
        TipoFavorito tipoFavorito = aTipoFavorito(tipo);
        try {
            if (usuarioDAO.buscarPorId(oidUsuario) == null) {
                throw new NegocioException("El usuario no existe.");
            }
            usuarioDAO.eliminarFavorito(oidUsuario, oidReferencia, tipoFavorito);
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo eliminar el favorito por: " + e.getMessage(), e);
        }
    }

    @Override
    public List<FavoritoDetalleDTO> consultarFavoritos(String idUsuario, FiltroFavoritoDTO filtro) throws NegocioException {
        ObjectId oidUsuario = aObjectId(idUsuario, ID_USUARIO_INVALIDO);

        TipoFavorito tipoFiltro = null;
        String generoFiltro = null;
        Date desde = null;
        Date hasta = null;
        if (filtro != null) {
            if (val.vacioANulo(filtro.getTipo()) != null) {
                tipoFiltro = aTipoFavorito(filtro.getTipo());
            }
            generoFiltro = val.normalizarGenero(filtro.getGeneroMusical());
            if (val.vacioANulo(filtro.getFechaDesde()) != null) {
                if (!val.validarFormatoFecha(filtro.getFechaDesde())) {
                    throw new NegocioException(FECHA_INICIAL_INVALIDA);
                }
                desde = val.textoAFecha(filtro.getFechaDesde());
            }
            if (val.vacioANulo(filtro.getFechaHasta()) != null) {
                if (!val.validarFormatoFecha(filtro.getFechaHasta())) {
                    throw new NegocioException(FECHA_FINAL_INVALIDA);
                }
                hasta = val.finDelDia(filtro.getFechaHasta());
            }
            if (desde != null && hasta != null && desde.after(hasta)) {
                throw new NegocioException("La fecha inicial no puede ser posterior a la final.");
            }
        }

        try {
            UsuarioEntidad usuario = usuarioDAO.buscarPorId(oidUsuario);
            if (usuario == null) {
                throw new NegocioException("El usuario no existe.");
            }
            List<FavoritoDetalleDTO> lista = new ArrayList<>();
            for (FavoritoEntidad f : usuario.getFavoritos()) {
                if (tipoFiltro != null && f.getTipo() != tipoFiltro) {
                    continue;
                }
                if (generoFiltro != null && !generoFiltro.equals(f.getGenero())) {
                    continue;
                }
                if (desde != null && f.getFechaAgregacion().before(desde)) {
                    continue;
                }
                if (hasta != null && f.getFechaAgregacion().after(hasta)) {
                    continue;
                }
                FavoritoDetalleDTO detalle = aDetalle(f);
                if (detalle != null) {
                    lista.add(detalle);
                }
            }
            lista.sort(Comparator.comparing(FavoritoDetalleDTO::getFechaAgregacion).reversed());
            return lista;
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo consultar los favoritos por: " + e.getMessage(), e);
        }
    }

    @Override
    public List<FavoritoDetalleDTO> obtenerFavoritosAfectados(String idUsuario, String genero) throws NegocioException {
        String generoLimpio = val.normalizarGenero(genero);
        if (generoLimpio == null) {
            throw new NegocioException(GENERO_INVALIDO);
        }
        return consultarFavoritos(idUsuario, new FiltroFavoritoDTO(null, generoLimpio, null, null));
    }

    @Override
    public void agregarGeneroExcluido(String idUsuario, String genero) throws NegocioException {
        ObjectId oidUsuario = aObjectId(idUsuario, ID_USUARIO_INVALIDO);
        String generoLimpio = val.normalizarGenero(genero);
        if (generoLimpio == null) {
            throw new NegocioException(GENERO_INVALIDO);
        }
        try {
            UsuarioEntidad usuario = usuarioDAO.buscarPorId(oidUsuario);
            if (usuario == null) {
                throw new NegocioException("El usuario no existe.");
            }
            if (usuario.getGenerosExcluidos().contains(generoLimpio)) {
                throw new NegocioException("El genero ya esta en tu lista de excluidos.");
            }
            usuarioDAO.agregarGeneroExcluidoYLimpiarFavoritos(oidUsuario, generoLimpio);
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo agregar el genero excluido por: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminarGeneroExcluido(String idUsuario, String genero) throws NegocioException {
        ObjectId oidUsuario = aObjectId(idUsuario, ID_USUARIO_INVALIDO);
        String generoLimpio = val.normalizarGenero(genero);
        if (generoLimpio == null) {
            throw new NegocioException(GENERO_INVALIDO);
        }
        try {
            UsuarioEntidad usuario = usuarioDAO.buscarPorId(oidUsuario);
            if (usuario == null) {
                throw new NegocioException("El usuario no existe.");
            }
            if (!usuario.getGenerosExcluidos().contains(generoLimpio)) {
                throw new NegocioException("El genero no esta en tu lista de excluidos.");
            }
            usuarioDAO.eliminarGeneroExcluido(oidUsuario, generoLimpio);
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo eliminar el genero excluido por: " + e.getMessage(), e);
        }
    }

    private void validar(String nombreUsuario, String correo) throws NegocioException {
        if (!val.validarNombreUsuario(nombreUsuario)) {
            throw new NegocioException(NOMBRE_USUARIO_INVALIDO);
        }
        if (!val.validarCorreo(correo)) {
            throw new NegocioException(CORREO_INVALIDO);
        }
    }

    private ObjectId aObjectId(String id, String mensaje) throws NegocioException {
        if (!val.validarObjectId(id)) {
            throw new NegocioException(mensaje);
        }
        return new ObjectId(id.trim());
    }

    private TipoFavorito aTipoFavorito(String tipo) throws NegocioException {
        try {
            return TipoFavorito.valueOf(tipo.trim().toUpperCase());
        } catch (Exception e) {
            throw new NegocioException(TIPO_FAVORITO_INVALIDO);
        }
    }

    private String obtenerGenero(ObjectId idReferencia, TipoFavorito tipo) throws PersistenciaException, NegocioException {
        if (tipo == TipoFavorito.ARTISTA) {
            ArtistaEntidad artista = artistaDAO.buscarPorId(idReferencia);
            if (artista == null) {
                throw new NegocioException("El artista no existe.");
            }
            return artista.getGeneroMusical();
        }
        if (tipo == TipoFavorito.ALBUM) {
            AlbumEntidad album = albumDAO.buscarPorId(idReferencia);
            if (album == null) {
                throw new NegocioException("El album no existe.");
            }
            return album.getGeneroMusical();
        }
        AlbumEntidad album = albumDAO.buscarPorIdCancion(idReferencia);
        if (album == null) {
            throw new NegocioException("La cancion no existe.");
        }
        return album.getGeneroMusical();
    }

    private FavoritoDetalleDTO aDetalle(FavoritoEntidad f) throws PersistenciaException {
        String fecha = val.fechaATexto(f.getFechaAgregacion());
        String id = f.getIdReferencia().toHexString();

        if (f.getTipo() == TipoFavorito.ARTISTA) {
            ArtistaEntidad artista = artistaDAO.buscarPorId(f.getIdReferencia());
            if (artista == null) {
                return null;
            }
            return new FavoritoDetalleDTO(id, f.getTipo().name(), artista.getNombre(), artista.getImagen(),
                    f.getGenero(), artista.getTipo().name(), fecha);
        }

        if (f.getTipo() == TipoFavorito.ALBUM) {
            AlbumEntidad album = albumDAO.buscarPorId(f.getIdReferencia());
            if (album == null) {
                return null;
            }
            ArtistaEntidad artista = artistaDAO.buscarPorId(album.getIdArtista());
            String nombreArtista = artista == null ? null : artista.getNombre();
            return new FavoritoDetalleDTO(id, f.getTipo().name(), album.getNombre(), album.getImagenPortada(),
                    f.getGenero(), nombreArtista, fecha);
        }

        AlbumEntidad album = albumDAO.buscarPorIdCancion(f.getIdReferencia());
        if (album == null) {
            return null;
        }
        for (CancionEntidad c : album.getCanciones()) {
            if (c.getId().equals(f.getIdReferencia())) {
                return new FavoritoDetalleDTO(id, f.getTipo().name(), c.getNombre(), album.getImagenPortada(),
                        f.getGenero(), album.getNombre(), fecha);
            }
        }
        return null;
    }

    private boolean contrasenaCorrecta(String contrasena, String hashGuardado) {
        try {
            return hashGuardado != null && BCrypt.checkpw(contrasena, hashGuardado);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private UsuarioDTO EntidadADTO(UsuarioEntidad e) {
        List<FavoritoDTO> favoritos = new ArrayList<>();
        if (e.getFavoritos() != null) {
            for (FavoritoEntidad f : e.getFavoritos()) {
                favoritos.add(new FavoritoDTO(
                        f.getIdReferencia().toHexString(),
                        f.getTipo().name(),
                        f.getGenero(),
                        val.fechaATexto(f.getFechaAgregacion())));
            }
        }
        List<String> generos = e.getGenerosExcluidos() == null ? new ArrayList<>() : new ArrayList<>(e.getGenerosExcluidos());
        return new UsuarioDTO(
                e.getId().toHexString(),
                e.getNombreUsuario(),
                e.getCorreo(),
                e.getImagenPerfil(),
                generos,
                favoritos);
    }

}