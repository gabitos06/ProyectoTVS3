package duocuc.cl.textilsur.model;

import duocuc.cl.textilsur.exception.ValidacionNegocioException;

public class Cliente {
    private String codigo;
    private String nombre;
    private String correo;

    public Cliente(String codigo, String nombre, String correo) throws ValidacionNegocioException {
        setCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) throws ValidacionNegocioException {
        if (codigo == null || !codigo.trim().matches("^ENT-\\d{4}$")) {
            throw new ValidacionNegocioException("El código del cliente debe tener formato ENT-0000.");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidacionNegocioException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidacionNegocioException("El nombre del cliente es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) throws ValidacionNegocioException {
        if (correo == null || correo.trim().isEmpty()) {
            throw new ValidacionNegocioException("El correo del cliente es obligatorio.");
        }
        String limpio = correo.trim();
        int arroba = limpio.indexOf('@');
        int punto = limpio.lastIndexOf('.');

        if (arroba <= 0 || punto <= arroba + 1 || punto >= limpio.length() - 1) {
            throw new ValidacionNegocioException("El correo debe tener un formato válido (ejemplo@dominio.cl).");
        }
        this.correo = limpio;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}