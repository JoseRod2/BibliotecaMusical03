package Negocio;

import Negocio.Interfaces.IAlbumNegocio;
import Negocio.Interfaces.IArtistaNegocio;
import Negocio.Interfaces.IBusquedaNegocio;
import Negocio.Interfaces.ICancionNegocio;
import Negocio.Interfaces.IGeneroNegocio;
import Negocio.Interfaces.IUsuarioNegocio;

/**
 *
 * @author Pirown
 */
public class FabricaNegocio {

    private FabricaNegocio() {
    }

    public static IUsuarioNegocio crearUsuarioNegocio() {
        return new UsuarioNegocio();
    }

    public static IArtistaNegocio crearArtistaNegocio() {
        return new ArtistaNegocio();
    }

    public static IAlbumNegocio crearAlbumNegocio() {
        return new AlbumNegocio();
    }

    public static ICancionNegocio crearCancionNegocio() {
        return new CancionNegocio();
    }

    public static IBusquedaNegocio crearBusquedaNegocio() {
        return new BusquedaNegocio();
    }

    public static IGeneroNegocio crearGeneroNegocio() {
        return new GeneroNegocio();
    }
}
