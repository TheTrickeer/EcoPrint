package cl.duoc.ecoprint.repository;
import cl.duoc.ecoprint.dao.OrdenDAO;
import cl.duoc.ecoprint.model.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrdenRepository {
    private final OrdenDAO dao;
    public OrdenRepository(OrdenDAO dao) { this.dao = dao; }
    public List<OrdenImpresion> obtenerTodos() { return dao.obtenerTodos(); }
    public List<Cliente> obtenerClientes() { return dao.obtenerClientes(); }
    // Sobrecarga: buscar directamente en MySQL o filtrar una lista ya cargada.
    public List<OrdenImpresion> buscar(String texto) { return buscar(texto, obtenerTodos()); }
    public List<OrdenImpresion> buscar(String texto, List<OrdenImpresion> ordenes) {
        List<OrdenImpresion> resultado = new ArrayList<>();
        String filtro = texto == null ? "" : texto.strip().toLowerCase(Locale.ROOT);
        for (OrdenImpresion orden : ordenes) {
            if (orden.getCodigo().toLowerCase(Locale.ROOT).contains(filtro) ||
                orden.getCliente().getNombre().toLowerCase(Locale.ROOT).contains(filtro)) resultado.add(orden);
        }
        return resultado;
    }
    public long calcularTotal(List<OrdenImpresion> ordenes) {
        long total = 0;
        for (OrdenImpresion orden : ordenes) total += orden.calcularValor();
        return total;
    }
    private OrdenImpresion buscarExacta(String codigo) {
        for (OrdenImpresion orden : obtenerTodos()) if (orden.getCodigo().equals(codigo)) return orden;
        return null;
    }
    private void validarCliente(Cliente cliente, boolean nuevo) {
        boolean existe = false;
        for (Cliente registrado : obtenerClientes()) {
            if (registrado.getCodigo().equals(cliente.getCodigo())) { existe = true; break; }
        }
        if (nuevo && existe) throw new IllegalArgumentException("El código del cliente ya existe.");
        if (!nuevo && !existe) throw new IllegalArgumentException("El cliente seleccionado no existe.");
    }
    public void registrar(OrdenImpresion orden, boolean clienteNuevo) {
        if (!"PENDIENTE".equals(orden.getEstado())) throw new IllegalStateException("La orden nueva debe estar pendiente.");
        if (buscarExacta(orden.getCodigo()) != null) throw new IllegalArgumentException("El código de orden ya existe.");
        validarCliente(orden.getCliente(), clienteNuevo);
        dao.insertar(orden, clienteNuevo);
    }
    private OrdenImpresion verificarActual(OrdenImpresion seleccion) {
        OrdenImpresion actual = buscarExacta(seleccion.getCodigo());
        if (actual == null) throw new IllegalStateException("La orden ya no existe.");
        actual.verificarEditable();
        if (!actual.getEstado().equals(seleccion.getEstado())) throw new IllegalStateException("El estado cambió. Actualice la lista.");
        return actual;
    }
    public void editar(OrdenImpresion anterior, OrdenImpresion cambios, boolean clienteNuevo) {
        OrdenImpresion actual = verificarActual(anterior);
        if (!actual.getCodigo().equals(cambios.getCodigo())) throw new IllegalArgumentException("El código no se puede cambiar.");
        if (!actual.getEstado().equals(cambios.getEstado())) throw new IllegalStateException("Use Avanzar estado para cambiar el estado.");
        validarCliente(cambios.getCliente(), clienteNuevo);
        dao.actualizar(cambios, actual.getEstado(), clienteNuevo);
    }
    public void eliminar(OrdenImpresion orden) {
        OrdenImpresion actual = verificarActual(orden);
        dao.eliminar(actual.getCodigo(), actual.getEstado());
    }
    public void avanzarEstado(OrdenImpresion orden) {
        OrdenImpresion actual = verificarActual(orden);
        dao.avanzarEstado(actual.getCodigo(), actual.getEstado());
    }
}
