package duocuc.cl.textilsur.model;

import java.util.ArrayList;
import java.util.List;

public class CalculadoraTaller {

    public int calcularTotalGeneral(List<OrdenTextil> ordenes) {
        int sumaTotal = 0;
        for (OrdenTextil orden : ordenes) {
            sumaTotal += orden.calcularValor();
        }
        return sumaTotal;
    }

    public int contarOrdenesActivasPorTipo(List<OrdenTextil> ordenes, String tipo) {
        int activas = 0;
        for (OrdenTextil orden : ordenes) {
            if (orden.getTipo().equalsIgnoreCase(tipo)
                    && !OrdenTextil.ESTADO_FINALIZADA.equalsIgnoreCase(orden.getEstado())) {
                activas++;
            }
        }
        return activas;
    }

    public List<String> generarResumenes(List<OrdenTextil> ordenes) {
        List<String> resumenes = new ArrayList<>();
        for (OrdenTextil orden : ordenes) {
            resumenes.add(orden.obtenerResumen());
        }
        return resumenes;
    }
}
