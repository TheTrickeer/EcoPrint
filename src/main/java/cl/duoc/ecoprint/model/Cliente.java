package cl.duoc.ecoprint.model;

public class Cliente {
    private final String codigo;
    private String nombre;
    private String correo;

    public Cliente(String codigo, String nombre, String correo) {
        if (codigo == null || !codigo.matches("CLI-[0-9]{4}"))
            throw new IllegalArgumentException("Código de cliente: use CLI- y cuatro dígitos.");
        this.codigo = codigo;
        setNombre(nombre);
        setCorreo(correo);
    }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.strip().length() > 100)
            throw new IllegalArgumentException("Ingrese un nombre de cliente de 1 a 100 caracteres.");
        this.nombre = nombre.strip();
    }
    public void setCorreo(String correo) {
        if (correo == null || correo.length() > 150 || !correo.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new IllegalArgumentException("Ingrese un correo válido, de máximo 150 caracteres.");
        this.correo = correo;
    }
    @Override public String toString() { return codigo + " - " + nombre; }
}
