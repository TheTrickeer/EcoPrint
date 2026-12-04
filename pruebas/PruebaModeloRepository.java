import cl.duoc.ecoprint.model.*;
import cl.duoc.ecoprint.dao.*;
import cl.duoc.ecoprint.repository.OrdenRepository;
import java.util.ArrayList;
import java.util.List;

// Prueba local sin JavaFX ni MySQL. El DAO simulado existe SOLO para esta prueba.
public class PruebaModeloRepository {
    private static int pruebas = 0;
    static void comprobar(boolean correcto, String nombre) {
        if (!correcto) throw new AssertionError(nombre);
        System.out.println("OK: " + nombre);
        pruebas++;
    }
    static void rechazar(Runnable accion, String nombre) {
        try { accion.run(); } catch (IllegalArgumentException | IllegalStateException e) { comprobar(true, nombre); return; }
        throw new AssertionError("No rechazó: " + nombre);
    }
    static class DaoPrueba implements OrdenDAO {
        final List<OrdenImpresion> ordenes = new ArrayList<>();
        final List<Cliente> clientes = new ArrayList<>();
        public List<OrdenImpresion> obtenerTodos() { return new ArrayList<>(ordenes); }
        public List<Cliente> obtenerClientes() { return new ArrayList<>(clientes); }
        public void insertar(OrdenImpresion o, boolean nuevo) { if (nuevo) clientes.add(o.getCliente()); ordenes.add(o); }
        public void actualizar(OrdenImpresion o, String e, boolean nuevo) { if (nuevo) clientes.add(o.getCliente()); ordenes.removeIf(x -> x.getCodigo().equals(o.getCodigo())); ordenes.add(o); }
        public void eliminar(String codigo, String e) { ordenes.removeIf(x -> x.getCodigo().equals(codigo)); }
        public void avanzarEstado(String codigo, String e) { for (OrdenImpresion o : ordenes) if (o.getCodigo().equals(codigo)) o.avanzarEstado(); }
    }
    public static void main(String[] args) {
        Cliente c = new Cliente("CLI-0001", "Cliente Demo", "demo@example.com");
        Documento d = new Documento("IMP-0001", "Prueba documento", 2, c, 10, "COLOR");
        Afiche a = new Afiche("IMP-0002", "Prueba afiche", 3, c, "A2", "BRILLANTE");
        comprobar(d.calcularValor() == 3000, "Documento oficial $3.000");
        comprobar(a.calcularValor() == 12000, "Afiche oficial $12.000");
        comprobar("PENDIENTE".equals(d.getEstado()), "Estado inicial pendiente");
        comprobar(new Documento("IMP-0003", "BN", 1, c, 1, "BLANCO_Y_NEGRO").calcularValor() == 50, "Tarifa blanco y negro");
        comprobar(new Afiche("IMP-0003", "Mate", 1, c, "A3", "MATE").calcularValor() == 2000, "Tarifa A3 mate");
        rechazar(() -> new Cliente("CLI-0002", "Demo", "correo-invalido"), "Correo inválido");
        rechazar(() -> new Cliente("CLI-0002", " ", "demo@example.com"), "Nombre vacío");
        rechazar(() -> new Documento("ERROR", "x", 1, c, 1, "COLOR"), "Código inválido");
        rechazar(() -> d.setCantidadCopias(101), "Copias fuera de rango");
        rechazar(() -> d.setNumeroPaginas(0), "Páginas fuera de rango");
        rechazar(() -> d.setDescripcion(" "), "Descripción vacía");
        rechazar(() -> a.setAcabado(null), "Acabado obligatorio");
        rechazar(() -> a.setAcabado("INVALIDO"), "Acabado inválido");
        rechazar(() -> a.setTamano("A4"), "Tamaño inválido");
        rechazar(() -> d.setModalidad("SEPIA"), "Modalidad inválida");
        rechazar(() -> new Documento("IMP-0099", "Prueba", 1, c, 1, "COLOR", "CANCELADA"), "Estado inválido");
        comprobar(new Documento("IMP-0099", "Prueba", 2, c, 10, new String("COLOR")).calcularValor() == 3000, "Comparación por contenido de String");
        rechazar(() -> d.setCliente(null), "Cliente obligatorio");
        OrdenRepository repo = new OrdenRepository(new DaoPrueba());
        repo.registrar(d, true);
        repo.registrar(a, false);
        comprobar(repo.obtenerTodos().size() == 2, "Registrar los dos tipos con cliente nuevo y existente");
        comprobar(repo.calcularTotal(repo.obtenerTodos()) == 15000, "Total polimórfico");
        comprobar(repo.buscar("imp-0002").size() == 1 && repo.buscar("CLIENTE demo").size() == 2, "Buscar por código o nombre");
        comprobar(repo.buscar("").size() == 2, "Limpiar búsqueda");
        rechazar(() -> repo.registrar(new Afiche("IMP-0001", "Duplicada", 1, c, "A3", "MATE"), false), "Código duplicado entre tipos");
        rechazar(() -> repo.registrar(new Afiche("IMP-0004", "Cliente no existe", 1, new Cliente("CLI-0010", "Demo", "x@example.com"), "A3", "MATE"), false), "Cliente inexistente");
        rechazar(() -> repo.registrar(new Afiche("IMP-0004", "Cliente duplicado", 1, c, "A3", "MATE"), true), "Código cliente duplicado");
        rechazar(() -> repo.editar(d, new Documento("IMP-0004", "Código cambiado", 1, c, 1, "COLOR"), false), "Código inmutable");
        rechazar(() -> repo.editar(d, new Documento("IMP-0001", "Salto", 1, c, 1, "COLOR", "FINALIZADA"), false), "No saltar estados en edición");
        repo.avanzarEstado(d);
        comprobar("EN_PROCESO".equals(d.getEstado()), "Pendiente a En proceso");
        rechazar(() -> repo.editar(d, new Documento("IMP-0001", "Retroceso", 1, c, 1, "COLOR"), false), "No retroceder estado");
        Documento editado = new Documento("IMP-0001", "Editado", 3, c, 10, "COLOR", "EN_PROCESO");
        repo.editar(d, editado, false);
        comprobar(repo.buscar("IMP-0001").getFirst().calcularValor() == 4500, "Edición conserva código y recalcula");
        repo.avanzarEstado(editado);
        comprobar("FINALIZADA".equals(editado.getEstado()), "En proceso a Finalizada");
        rechazar(editado::avanzarEstado, "No avanzar desde Finalizada");
        rechazar(() -> editado.setNumeroPaginas(20), "Modelo impide editar finalizada");
        rechazar(() -> repo.editar(editado, d, false), "Repository impide editar finalizada");
        rechazar(() -> repo.eliminar(editado), "Repository impide eliminar finalizada");
        repo.eliminar(a);
        comprobar(repo.obtenerTodos().size() == 1 && repo.obtenerClientes().size() == 1, "Eliminar orden conserva cliente");
        System.out.println("TOTAL: " + pruebas + " pruebas correctas.");
    }
}
