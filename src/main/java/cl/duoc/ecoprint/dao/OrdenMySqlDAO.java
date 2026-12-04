package cl.duoc.ecoprint.dao;

import cl.duoc.ecoprint.database.DatabaseConnection;
import cl.duoc.ecoprint.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdenMySqlDAO implements OrdenDAO {
    @Override
    public List<OrdenImpresion> obtenerTodos() {
        List<OrdenImpresion> ordenes = new ArrayList<>();
        String sql = """
                SELECT o.*, t.nombre AS tipo, c.nombre AS cliente_nombre, c.correo
                FROM orden_impresion o
                INNER JOIN tipo_orden t ON o.tipo_id = t.id
                INNER JOIN cliente c ON o.cliente_codigo = c.codigo
                ORDER BY o.codigo
                """;
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getString("cliente_codigo"), rs.getString("cliente_nombre"), rs.getString("correo"));
                String codigo = rs.getString("codigo");
                String descripcion = rs.getString("descripcion");
                int copias = rs.getInt("copias");
                String estado = rs.getString("estado");
                String tipo = rs.getString("tipo");
                if (tipo.equals("Documento")) {
                    ordenes.add(new Documento(codigo, descripcion, copias, cliente, rs.getInt("paginas"),
                            rs.getString("modalidad"), estado));
                } else if (tipo.equals("Afiche")) {
                    ordenes.add(new Afiche(codigo, descripcion, copias, cliente,
                            rs.getString("tamano"), rs.getString("acabado"), estado));
                } else {
                    throw new PersistenciaException("Tipo de orden desconocido: " + tipo);
                }
            }
            return ordenes;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("Error al consultar órdenes: " + e.getMessage(), e);
        }
    }
    @Override
    public List<Cliente> obtenerClientes() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT codigo, nombre, correo FROM cliente ORDER BY nombre, codigo";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) clientes.add(new Cliente(rs.getString("codigo"), rs.getString("nombre"), rs.getString("correo")));
            return clientes;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("Error al consultar clientes: " + e.getMessage(), e);
        }
    }
    private void insertarCliente(Connection conexion, Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, cliente.getCodigo());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());
            verificarFilas(ps.executeUpdate());
        }
    }
    // Los primeros ocho parámetros se comparten entre INSERT y UPDATE.
    private void asignarDatos(PreparedStatement ps, OrdenImpresion orden) throws SQLException {
        ps.setString(2, orden.getDescripcion());
        ps.setInt(3, orden.getCantidadCopias());
        ps.setString(4, orden.getCliente().getCodigo());
        if (orden instanceof Documento) {
            Documento documento = (Documento) orden;
            ps.setInt(1, 1);
            ps.setInt(5, documento.getNumeroPaginas());
            ps.setString(6, documento.getModalidad());
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.VARCHAR);
        } else if (orden instanceof Afiche) {
            Afiche afiche = (Afiche) orden;
            ps.setInt(1, 2);
            ps.setNull(5, Types.INTEGER);
            ps.setNull(6, Types.VARCHAR);
            ps.setString(7, afiche.getTamano());
            ps.setString(8, afiche.getAcabado());
        } else throw new IllegalArgumentException("Tipo de orden no admitido.");
    }
    private void verificarFilas(int filas) {
        if (filas != 1) throw new PersistenciaException("La operación no afectó exactamente una fila. Actualice la lista e intente nuevamente.");
    }
    @Override
    public void insertar(OrdenImpresion orden, boolean clienteNuevo) {
        if (!"PENDIENTE".equals(orden.getEstado())) throw new IllegalStateException("Una orden nueva debe iniciar pendiente.");
        String sql = """
                INSERT INTO orden_impresion
                (tipo_id, descripcion, copias, cliente_codigo, paginas, modalidad, tamano, acabado, codigo, estado)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        guardar(orden, clienteNuevo, sql, null);
    }
    @Override
    public void actualizar(OrdenImpresion orden, String estadoEsperado, boolean clienteNuevo) {
        orden.verificarEditable();
        if ("FINALIZADA".equals(estadoEsperado) || !orden.getEstado().equals(estadoEsperado))
            throw new IllegalStateException("La edición no puede cambiar el estado ni modificar una orden finalizada.");
        String sql = """
                UPDATE orden_impresion SET tipo_id = ?, descripcion = ?, copias = ?, cliente_codigo = ?,
                    paginas = ?, modalidad = ?, tamano = ?, acabado = ?
                WHERE codigo = ? AND estado = ? AND estado <> 'FINALIZADA'
                """;
        guardar(orden, clienteNuevo, sql, estadoEsperado);
    }
    // Transacción: si falla la orden, tampoco queda registrado un cliente nuevo.
    private void guardar(OrdenImpresion orden, boolean clienteNuevo, String sql, String estadoEsperado) {
        try (Connection conexion = DatabaseConnection.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                if (clienteNuevo) insertarCliente(conexion, orden.getCliente());
                try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                    asignarDatos(ps, orden);
                    ps.setString(9, orden.getCodigo());
                    ps.setString(10, estadoEsperado == null ? "PENDIENTE" : estadoEsperado);
                    verificarFilas(ps.executeUpdate());
                }
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                try { conexion.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
                throw e;
            }
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState()))
                throw new PersistenciaException("No se guardó: código duplicado o referencia de cliente inválida.", e);
            throw new PersistenciaException("Error al guardar en MySQL: " + e.getMessage(), e);
        }
    }
    @Override
    public void eliminar(String codigo, String estadoEsperado) {
        if ("FINALIZADA".equals(estadoEsperado)) throw new IllegalStateException("No se puede eliminar una orden finalizada.");
        String sql = "DELETE FROM orden_impresion WHERE codigo = ? AND estado = ? AND estado <> 'FINALIZADA'";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.setString(2, estadoEsperado);
            verificarFilas(ps.executeUpdate());
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar: " + e.getMessage(), e);
        }
    }
    @Override
    public void avanzarEstado(String codigo, String estadoActual) {
        String siguiente = OrdenImpresion.siguienteEstado(estadoActual);
        String sql = "UPDATE orden_impresion SET estado = ? WHERE codigo = ? AND estado = ?";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, siguiente);
            ps.setString(2, codigo);
            ps.setString(3, estadoActual);
            verificarFilas(ps.executeUpdate());
        } catch (SQLException e) {
            throw new PersistenciaException("Error al avanzar estado: " + e.getMessage(), e);
        }
    }
}
