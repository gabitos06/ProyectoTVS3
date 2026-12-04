package duocuc.cl.textilsur.model;

import duocuc.cl.textilsur.exception.ValidacionNegocioException;

public abstract class OrdenTextil implements Resumible {
    public static final String ESTADO_PENDIENTE = "Pendiente";
    public static final String ESTADO_EN_PROCESO = "En proceso";
    public static final String ESTADO_FINALIZADA = "Finalizada";

    private String codigo;
    private String descripcion;
    private int cantidadPrendas;
    private String estado;
    private Cliente cliente;

    protected OrdenTextil(String codigo, String descripcion, int cantidadPrendas, String estado, Cliente cliente)
            throws ValidacionNegocioException {
        setCodigo(codigo);
        setDescripcion(descripcion);
        setCantidadPrendas(cantidadPrendas);
        setEstado(estado == null || estado.isBlank() ? ESTADO_PENDIENTE : estado);
        setCliente(cliente);
    }

    public abstract int calcularValor();

    public abstract String getTipo();

    // Sobrecarga 1: búsqueda por criterio textual (código de orden o nombre de cliente)
    public boolean coincideCon(String criterioTexto) {
        if (criterioTexto == null || criterioTexto.isBlank()) {
            return true;
        }
        String filtro = criterioTexto.trim().toLowerCase();
        return codigo.toLowerCase().contains(filtro)
                || (cliente != null && cliente.getNombre().toLowerCase().contains(filtro));
    }

    // Sobrecarga 2: búsqueda por instancia exacta de Cliente
    public boolean coincideCon(Cliente clienteBuscado) {
        if (clienteBuscado == null || cliente == null) {
            return false;
        }
        return cliente.getCodigo().equalsIgnoreCase(clienteBuscado.getCodigo());
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) throws ValidacionNegocioException {
        if (codigo == null || !codigo.trim().matches("^TEX-\\d{4}$")) {
            throw new ValidacionNegocioException("El código de la solicitud debe tener formato TEX-0000.");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) throws ValidacionNegocioException {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new ValidacionNegocioException("La descripción de la solicitud no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidadPrendas() {
        return cantidadPrendas;
    }

    public void setCantidadPrendas(int cantidadPrendas) throws ValidacionNegocioException {
        if (cantidadPrendas < 1 || cantidadPrendas > 100) {
            throw new ValidacionNegocioException("La cantidad de prendas debe estar entre 1 y 100.");
        }
        this.cantidadPrendas = cantidadPrendas;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) throws ValidacionNegocioException {
        if (estado == null || (!estado.equals(ESTADO_PENDIENTE)
                && !estado.equals(ESTADO_EN_PROCESO)
                && !estado.equals(ESTADO_FINALIZADA))) {
            throw new ValidacionNegocioException("Estado inválido. Debe ser Pendiente, En proceso o Finalizada.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) throws ValidacionNegocioException {
        if (cliente == null) {
            throw new ValidacionNegocioException("Debe asociar un cliente válido a la solicitud.");
        }
        this.cliente = cliente;
    }

    public String getNombreCliente() {
        return cliente != null ? cliente.getNombre() : "";
    }

    public int getValorCalculado() {
        return calcularValor();
    }
}
