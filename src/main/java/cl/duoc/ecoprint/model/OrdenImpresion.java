package cl.duoc.ecoprint.model;

public abstract class OrdenImpresion implements Resumible {
    private final String codigo;
    private String descripcion;
    private int cantidadCopias;
    private String estado;
    private Cliente cliente;

    protected OrdenImpresion(String codigo, String descripcion, int cantidadCopias, Cliente cliente) {
        if (codigo == null || !codigo.matches("IMP-[0-9]{4}"))
            throw new IllegalArgumentException("Código de orden: use IMP- y cuatro dígitos.");
        this.codigo = codigo;
        this.estado = "PENDIENTE";
        setDescripcion(descripcion);
        setCantidadCopias(cantidadCopias);
        setCliente(cliente);
    }
    // Usado para reconstruir desde MySQL, nunca para saltar estados de una orden existente.
    protected final void restaurarEstado(String estado) {
        if (!"PENDIENTE".equals(estado) && !"EN_PROCESO".equals(estado) && !"FINALIZADA".equals(estado))
            throw new IllegalArgumentException("Estado no válido.");
        this.estado = estado;
    }
    public String getCodigo() { return codigo; }
    public String getDescripcion() { return descripcion; }
    public int getCantidadCopias() { return cantidadCopias; }
    public String getEstado() { return estado; }
    public Cliente getCliente() { return cliente; }
    public void verificarEditable() {
        if ("FINALIZADA".equals(estado)) throw new IllegalStateException("Una orden finalizada no se puede modificar ni eliminar.");
    }
    public void setDescripcion(String descripcion) {
        verificarEditable();
        if (descripcion == null || descripcion.isBlank() || descripcion.strip().length() > 250)
            throw new IllegalArgumentException("Ingrese una descripción de 1 a 250 caracteres.");
        this.descripcion = descripcion.strip();
    }
    public void setCantidadCopias(int cantidadCopias) {
        verificarEditable();
        if (cantidadCopias < 1 || cantidadCopias > 100)
            throw new IllegalArgumentException("Las copias deben estar entre 1 y 100.");
        this.cantidadCopias = cantidadCopias;
    }
    public void setCliente(Cliente cliente) {
        verificarEditable();
        if (cliente == null) throw new IllegalArgumentException("Seleccione o registre un cliente.");
        this.cliente = cliente;
    }
    public void avanzarEstado() { estado = siguienteEstado(estado); }
    public static String siguienteEstado(String estado) {
        if ("PENDIENTE".equals(estado)) {
            return "EN_PROCESO";
        } else if ("EN_PROCESO".equals(estado)) {
            return "FINALIZADA";
        }
        throw new IllegalStateException("No se puede avanzar el estado de la orden.");
    }
    public abstract int calcularValor();
    public abstract String getTipo();
}
