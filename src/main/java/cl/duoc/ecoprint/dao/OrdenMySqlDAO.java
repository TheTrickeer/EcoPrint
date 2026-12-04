package cl.duoc.ecoprint.model;
public class Documento extends OrdenImpresion {
    private int numeroPaginas;
    private String modalidad;
    public Documento(String codigo, String descripcion, int copias, Cliente cliente, int paginas, String modalidad) {
        super(codigo, descripcion, copias, cliente);
        setNumeroPaginas(paginas);
        setModalidad(modalidad);
    }
    public Documento(String codigo, String descripcion, int copias, Cliente cliente, int paginas, String modalidad, String estado) {
        this(codigo, descripcion, copias, cliente, paginas, modalidad);
        restaurarEstado(estado);
    }
    public int getNumeroPaginas() { return numeroPaginas; }
    public String getModalidad() { return modalidad; }
    public void setNumeroPaginas(int paginas) {
        verificarEditable();
        if (paginas < 1 || paginas > 500) throw new IllegalArgumentException("Las páginas deben estar entre 1 y 500.");
        this.numeroPaginas = paginas;
    }
    public void setModalidad(String modalidad) {
        verificarEditable();
        if (!"BLANCO_Y_NEGRO".equals(modalidad) && !"COLOR".equals(modalidad))
            throw new IllegalArgumentException("Seleccione una modalidad válida.");
        this.modalidad = modalidad;
    }
    @Override public String getTipo() { return "Documento"; }
    @Override public int calcularValor() {
        int tarifa = 50;
        if ("COLOR".equals(modalidad)) {
            tarifa = 150;
        }
        return getCantidadCopias() * numeroPaginas * tarifa;
    }
    @Override public String obtenerResumen() {
        return getDescripcion() + " | " + getCantidadCopias() + " copias | " + numeroPaginas + " páginas | " + modalidad;
    }
}
