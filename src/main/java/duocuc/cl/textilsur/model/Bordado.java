package duocuc.cl.textilsur.model;

import duocuc.cl.textilsur.exception.ValidacionNegocioException;

public class Bordado extends OrdenTextil {
    private int puntadasCentenas;
    private String tipoHilo;

    public Bordado(String codigo, String descripcion, int cantidadPrendas, String estado, Cliente cliente,
                   int puntadasCentenas, String tipoHilo) throws ValidacionNegocioException {
        super(codigo, descripcion, cantidadPrendas, estado, cliente);
        setPuntadasCentenas(puntadasCentenas);
        setTipoHilo(tipoHilo);
    }

    @Override
    public int calcularValor() {
        int tarifaHilo = tipoHilo.equalsIgnoreCase("especial") ? 150 : 50;
        return getCantidadPrendas() * puntadasCentenas * tarifaHilo;
    }

    @Override
    public String getTipo() {
        return "Bordado";
    }

    @Override
    public String obtenerResumen() {
        return String.format("[%s] Bordado - %s (%d prendas, %d centenas, hilo %s) | Cliente: %s | Valor: $%,d",
                getCodigo(), getDescripcion(), getCantidadPrendas(), puntadasCentenas, tipoHilo,
                getCliente().getNombre(), calcularValor());
    }

    public int getPuntadasCentenas() {
        return puntadasCentenas;
    }

    public void setPuntadasCentenas(int puntadasCentenas) throws ValidacionNegocioException {
        if (puntadasCentenas < 1 || puntadasCentenas > 500) {
            throw new ValidacionNegocioException("Las puntadas en centenas deben estar entre 1 y 500.");
        }
        this.puntadasCentenas = puntadasCentenas;
    }

    public String getTipoHilo() {
        return tipoHilo;
    }

    public void setTipoHilo(String tipoHilo) throws ValidacionNegocioException {
        if (tipoHilo == null || (!tipoHilo.equalsIgnoreCase("normal") && !tipoHilo.equalsIgnoreCase("especial"))) {
            throw new ValidacionNegocioException("El tipo de hilo debe ser 'normal' o 'especial'.");
        }
        this.tipoHilo = tipoHilo.toLowerCase();
    }
}