package cl.duoc.ecoprint.model;
public class Afiche extends OrdenImpresion {
    private String tamano;
    private String acabado;
    public Afiche(String codigo, String descripcion, int copias, Cliente cliente, String tamano, String acabado) {
        super(codigo, descripcion, copias, cliente);
        setTamano(tamano);
        setAcabado(acabado);
    }
    public Afiche(String codigo, String descripcion, int copias, Cliente cliente, String tamano, String acabado, String estado) {
        this(codigo, descripcion, copias, cliente, tamano, acabado);
        restaurarEstado(estado);
    }
    public String getTamano() { return tamano; }
    public String getAcabado() { return acabado; }
    public void setTamano(String tamano) {
        verificarEditable();
        if (!"A3".equals(tamano) && !"A2".equals(tamano))
            throw new IllegalArgumentException("Seleccione un tamaño válido.");
        this.tamano = tamano;
    }
    public void setAcabado(String acabado) {
        verificarEditable();
        if (!"MATE".equals(acabado) && !"BRILLANTE".equals(acabado))
            throw new IllegalArgumentException("Seleccione un acabado válido.");
        this.acabado = acabado;
    }
    @Override public String getTipo() { return "Afiche"; }
    @Override public int calcularValor() {
        int tarifa = 2000;
        if ("A2".equals(tamano)) {
            tarifa = 3500;
        }
        int recargo = 0;
        if ("BRILLANTE".equals(acabado)) {
            recargo = 500;
        }
        return getCantidadCopias() * (tarifa + recargo);
    }
    @Override public String obtenerResumen() {
        return getDescripcion() + " | " + getCantidadCopias() + " copias | " + tamano + " | " + acabado;
    }
}
