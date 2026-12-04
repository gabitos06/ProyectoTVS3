package duocuc.cl.textilsur.model;

import duocuc.cl.textilsur.exception.ValidacionNegocioException;

public class Estampado extends OrdenTextil {
    private String tamano;
    private String acabado;

    public Estampado(String codigo, String descripcion, int cantidadPrendas, String estado, Cliente cliente,
                     String tamano, String acabado) throws ValidacionNegocioException {
        super(codigo, descripcion, cantidadPrendas, estado, cliente);
        setTamano(tamano);
        setAcabado(acabado);
    }

    @Override
    public int calcularValor() {
        int tarifaTamano = tamano.equalsIgnoreCase("grande") ? 3500 : 2000;
        int recargoAcabado = acabado.equalsIgnoreCase("brillante") ? 500 : 0;
        return getCantidadPrendas() * (tarifaTamano + recargoAcabado);
    }

    @Override
    public String getTipo() {
        return "Estampado";
    }

    @Override
    public String obtenerResumen() {
        return String.format("[%s] Estampado - %s (%d prendas, tamaño %s, acabado %s) | Cliente: %s | Valor: $%,d",
                getCodigo(), getDescripcion(), getCantidadPrendas(), tamano, acabado,
                getCliente().getNombre(), calcularValor());
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) throws ValidacionNegocioException {
        if (tamano == null || (!tamano.equalsIgnoreCase("pequeño") && !tamano.equalsIgnoreCase("grande"))) {
            throw new ValidacionNegocioException("El tamaño del estampado debe ser 'pequeño' o 'grande'.");
        }
        this.tamano = tamano.toLowerCase();
    }

    public String getAcabado() {
        return acabado;
    }

    public void setAcabado(String acabado) throws ValidacionNegocioException {
        if (acabado == null || (!acabado.equalsIgnoreCase("mate") && !acabado.equalsIgnoreCase("brillante"))) {
            throw new ValidacionNegocioException("El acabado del estampado debe ser 'mate' o 'brillante'.");
        }
        this.acabado = acabado.toLowerCase();
    }
}
