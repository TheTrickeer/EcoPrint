package cl.duoc.ecoprint.dao;
import cl.duoc.ecoprint.model.*;
import java.util.List;
public interface OrdenDAO {
    List<OrdenImpresion> obtenerTodos();
    List<Cliente> obtenerClientes();
    void insertar(OrdenImpresion orden, boolean clienteNuevo);
    void actualizar(OrdenImpresion orden, String estadoEsperado, boolean clienteNuevo);
    void eliminar(String codigo, String estadoEsperado);
    void avanzarEstado(String codigo, String estadoActual);
}
