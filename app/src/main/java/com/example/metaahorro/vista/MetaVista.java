package com.example.metaahorro.vista;

import com.example.metaahorro.modelo.Meta;
import com.example.metaahorro.modelo.Modulo;
import com.example.metaahorro.modelo.Progreso;

import java.util.List;

public interface MetaVista {

    void mostrarSinMeta(List<Modulo> modulos);

    void mostrarMeta(Meta meta, Progreso progreso, List<Modulo> modulos, boolean animar);

    void mostrarFormularioMeta(Meta actual);

    void mostrarFormularioModulo(Modulo existente);

    interface FormularioMeta {
        void mostrarErrores(String errorNombre, String errorMonto);

        void cerrar();
    }

    interface FormularioModulo {
        void mostrarErrores(String errorNombre, String errorPlaneado, String errorGanado);

        void cerrar();
    }

    interface FormularioIngreso {
        void mostrarError(String error);

        void cerrar();
    }
}
