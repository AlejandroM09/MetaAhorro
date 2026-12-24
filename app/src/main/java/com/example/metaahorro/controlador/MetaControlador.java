package com.example.metaahorro.controlador;

import com.example.metaahorro.modelo.DatabaseHelper;
import com.example.metaahorro.modelo.Meta;
import com.example.metaahorro.modelo.Modulo;
import com.example.metaahorro.modelo.Progreso;
import com.example.metaahorro.vista.MetaVista;

import java.util.List;

public class MetaControlador {

    private final DatabaseHelper db;
    private final MetaVista vista;

    public MetaControlador(DatabaseHelper db, MetaVista vista) {
        this.db = db;
        this.vista = vista;
    }

    public void iniciar() {
        actualizarVista(false);
    }

    public void cerrar() {
        db.close();
    }

    public void editarMeta() {
        vista.mostrarFormularioMeta(db.obtenerMeta());
    }

    public void agregarModulo() {
        if (db.obtenerMeta() == null) {
            editarMeta();
        } else {
            vista.mostrarFormularioModulo(null);
        }
    }

    public void guardarMeta(String textoNombre, String textoMonto, MetaVista.FormularioMeta formulario) {
        String nombre = textoNombre.trim();
        double monto = convertirNumero(textoMonto);

        String errorNombre = validarNombre(nombre);
        String errorMonto = Double.isNaN(monto) || monto <= 0 ? "Ingresa una cantidad mayor a 0" : null;
        formulario.mostrarErrores(errorNombre, errorMonto);
        if (errorNombre != null || errorMonto != null) return;

        db.guardarMeta(nombre, monto);
        formulario.cerrar();
        actualizarVista(true);
    }

    public void eliminarMeta() {
        db.eliminarMetaYModulos();
        actualizarVista(false);
    }

    public void guardarModulo(Modulo existente, String textoNombre, String textoPlaneado, String textoGanado,
                              MetaVista.FormularioModulo formulario) {
        String nombre = textoNombre.trim();
        double planeado = convertirNumeroOpcional(textoPlaneado);
        double ganado = convertirNumeroOpcional(textoGanado);

        String errorNombre = validarNombre(nombre);
        String errorPlaneado = validarCantidad(planeado);
        String errorGanado = validarCantidad(ganado);
        formulario.mostrarErrores(errorNombre, errorPlaneado, errorGanado);
        if (errorNombre != null || errorPlaneado != null || errorGanado != null) return;

        if (existente == null) {
            db.crearModulo(nombre, planeado, ganado);
        } else {
            db.actualizarModulo(existente.getId(), nombre, planeado, ganado);
        }
        formulario.cerrar();
        actualizarVista(true);
    }

    public void registrarIngreso(Modulo modulo, String textoMonto, MetaVista.FormularioIngreso formulario) {
        double monto = convertirNumero(textoMonto);
        if (Double.isNaN(monto) || monto == 0) {
            formulario.mostrarError("Ingresa una cantidad válida");
            return;
        }
        db.registrarIngreso(modulo.getId(), monto);
        formulario.cerrar();
        actualizarVista(true);
    }

    public void eliminarModulo(Modulo modulo) {
        db.eliminarModulo(modulo.getId());
        actualizarVista(true);
    }

    private void actualizarVista(boolean animar) {
        Meta meta = db.obtenerMeta();
        List<Modulo> modulos = db.obtenerModulos();
        if (meta == null) {
            vista.mostrarSinMeta(modulos);
        } else {
            Progreso progreso = new Progreso(db.obtenerTotalGanado(), meta.getObjetivo());
            vista.mostrarMeta(meta, progreso, modulos, animar);
        }
    }

    private String validarNombre(String nombre) {
        return nombre.isEmpty() ? "Escribe un nombre" : null;
    }

    private String validarCantidad(double cantidad) {
        return Double.isNaN(cantidad) || cantidad < 0 ? "Cantidad no válida" : null;
    }

    private double convertirNumeroOpcional(String texto) {
        return texto.trim().isEmpty() ? 0 : convertirNumero(texto);
    }

    private double convertirNumero(String texto) {
        String s = texto.trim().replace(',', '.');
        if (s.isEmpty()) return Double.NaN;
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }
}
