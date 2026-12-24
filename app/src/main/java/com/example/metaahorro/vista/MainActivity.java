package com.example.metaahorro.vista;

import android.animation.ObjectAnimator;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.metaahorro.R;
import com.example.metaahorro.controlador.MetaControlador;
import com.example.metaahorro.modelo.DatabaseHelper;
import com.example.metaahorro.modelo.Meta;
import com.example.metaahorro.modelo.Modulo;
import com.example.metaahorro.modelo.Progreso;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements MetaVista, ModuloAdapter.OnModuloClickListener {

    private static final int BAR_MAX = 1000;

    private MetaControlador controlador;
    private ModuloAdapter adapter;
    private final NumberFormat dinero = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));

    private View layoutGoal, layoutNoGoal;
    private TextView tvGoalName, tvStatus, tvProgressText, tvRemaining, tvEmpty, tvModulesTitle;
    private ProgressBar progressGoal;

    private int ultimoProgreso = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        controlador = new MetaControlador(new DatabaseHelper(this), this);

        layoutGoal = findViewById(R.id.layoutGoal);
        layoutNoGoal = findViewById(R.id.layoutNoGoal);
        tvGoalName = findViewById(R.id.tvGoalName);
        tvStatus = findViewById(R.id.tvStatus);
        tvProgressText = findViewById(R.id.tvProgressText);
        tvRemaining = findViewById(R.id.tvRemaining);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvModulesTitle = findViewById(R.id.tvModulesTitle);
        progressGoal = findViewById(R.id.progressGoal);

        RecyclerView recycler = findViewById(R.id.recyclerModules);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ModuloAdapter(this);
        recycler.setAdapter(adapter);

        MaterialButton btnSetGoal = findViewById(R.id.btnSetGoal);
        MaterialButton btnEditGoal = findViewById(R.id.btnEditGoal);
        MaterialButton btnDeleteGoal = findViewById(R.id.btnDeleteGoal);
        FloatingActionButton fab = findViewById(R.id.fabAddModule);

        btnSetGoal.setOnClickListener(v -> controlador.editarMeta());
        btnEditGoal.setOnClickListener(v -> controlador.editarMeta());
        btnDeleteGoal.setOnClickListener(v -> confirmarEliminarMeta());
        fab.setOnClickListener(v -> controlador.agregarModulo());

        controlador.iniciar();
    }

    @Override
    public void mostrarSinMeta(List<Modulo> modulos) {
        adapter.setDatos(modulos);
        tvEmpty.setVisibility(View.GONE);
        tvModulesTitle.setVisibility(View.GONE);
        layoutGoal.setVisibility(View.GONE);
        layoutNoGoal.setVisibility(View.VISIBLE);
        ultimoProgreso = 0;
    }

    @Override
    public void mostrarMeta(Meta meta, Progreso progreso, List<Modulo> modulos, boolean animar) {
        adapter.setDatos(modulos);
        tvEmpty.setVisibility(modulos.isEmpty() ? View.VISIBLE : View.GONE);
        tvModulesTitle.setVisibility(View.VISIBLE);
        layoutGoal.setVisibility(View.VISIBLE);
        layoutNoGoal.setVisibility(View.GONE);

        double porcentaje = progreso.getPorcentaje();
        double excedente = progreso.getExcedente();
        boolean superada = progreso.isSuperada();

        tvGoalName.setText(meta.getNombre());
        tvStatus.setText(mensajeEstado(porcentaje, excedente));
        tvProgressText.setText(dinero.format(progreso.getGanado()) + " de " + dinero.format(progreso.getObjetivo())
                + "  (" + Math.round(porcentaje) + "%)");

        if (superada) {
            tvRemaining.setText(excedente > 0
                    ? "¡Te pasaste por " + dinero.format(excedente) + "!"
                    : "¡Justo en la meta!");
        } else {
            tvRemaining.setText("Te faltan " + dinero.format(progreso.getFaltante()));
        }

        int color = ContextCompat.getColor(this, superada ? R.color.green_bright : R.color.green_primary);
        progressGoal.setProgressTintList(ColorStateList.valueOf(color));
        tvStatus.setTextColor(ContextCompat.getColor(this, superada ? R.color.green_dark : R.color.green_primary));

        int destino = (int) Math.min(BAR_MAX, Math.round(porcentaje / 100.0 * BAR_MAX));
        if (animar) {
            ObjectAnimator anim = ObjectAnimator.ofInt(progressGoal, "progress", ultimoProgreso, destino);
            anim.setDuration(700);
            anim.setInterpolator(new DecelerateInterpolator());
            anim.start();
        } else {
            progressGoal.setProgress(destino);
        }
        ultimoProgreso = destino;
    }

    private String mensajeEstado(double pct, double excedente) {
        if (pct >= 100) {
            return excedente > 0 ? "🎉 ¡Meta superada!" : "🎉 ¡Meta alcanzada!";
        } else if (pct >= 75) {
            return "🔥 ¡Casi lo logras!";
        } else if (pct >= 50) {
            return "💪 Ya pasaste la mitad";
        } else if (pct >= 25) {
            return "🙂 Vas avanzando bien";
        } else if (pct > 0) {
            return "🌱 Buen comienzo";
        }
        return "🚀 Aún no empiezas, ¡ánimo!";
    }

    @Override
    public void mostrarFormularioMeta(Meta actual) {
        View vista = LayoutInflater.from(this).inflate(R.layout.dialog_goal, null);
        final TextInputLayout tilNombre = vista.findViewById(R.id.tilGoalName);
        final TextInputLayout tilMonto = vista.findViewById(R.id.tilGoalTarget);
        final TextInputEditText etNombre = vista.findViewById(R.id.etGoalName);
        final TextInputEditText etMonto = vista.findViewById(R.id.etGoalTarget);

        if (actual != null) {
            etNombre.setText(actual.getNombre());
            etMonto.setText(formatoEditable(actual.getObjetivo()));
        }

        final AlertDialog dialogo = mostrarDialogo(
                actual == null ? "Establecer meta" : "Editar meta", vista, "Guardar");

        final FormularioMeta formulario = new FormularioMeta() {
            @Override
            public void mostrarErrores(String errorNombre, String errorMonto) {
                tilNombre.setError(errorNombre);
                tilMonto.setError(errorMonto);
            }

            @Override
            public void cerrar() {
                dialogo.dismiss();
            }
        };

        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v ->
                controlador.guardarMeta(textoDe(etNombre), textoDe(etMonto), formulario));
    }

    private void confirmarEliminarMeta() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar meta")
                .setMessage("Se eliminará la meta y también todos sus módulos. ¿Continuar?")
                .setPositiveButton("Eliminar", (d, w) -> controlador.eliminarMeta())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onModuloClick(final Modulo modulo) {
        String[] opciones = {"Registrar dinero que dejó", "Editar módulo", "Eliminar módulo"};
        new AlertDialog.Builder(this)
                .setTitle(modulo.getNombre())
                .setItems(opciones, (d, which) -> {
                    if (which == 0) {
                        mostrarFormularioIngreso(modulo);
                    } else if (which == 1) {
                        mostrarFormularioModulo(modulo);
                    } else {
                        confirmarEliminarModulo(modulo);
                    }
                })
                .show();
    }

    @Override
    public void mostrarFormularioModulo(final Modulo existente) {
        View vista = LayoutInflater.from(this).inflate(R.layout.dialog_module, null);
        final TextInputLayout tilNombre = vista.findViewById(R.id.tilModuleName);
        final TextInputLayout tilPlaneado = vista.findViewById(R.id.tilModuleExpected);
        final TextInputLayout tilGanado = vista.findViewById(R.id.tilModuleEarned);
        final TextInputEditText etNombre = vista.findViewById(R.id.etModuleName);
        final TextInputEditText etPlaneado = vista.findViewById(R.id.etModuleExpected);
        final TextInputEditText etGanado = vista.findViewById(R.id.etModuleEarned);

        if (existente != null) {
            etNombre.setText(existente.getNombre());
            if (existente.getPlaneado() > 0) etPlaneado.setText(formatoEditable(existente.getPlaneado()));
            if (existente.getGanado() > 0) etGanado.setText(formatoEditable(existente.getGanado()));
        }

        final AlertDialog dialogo = mostrarDialogo(
                existente == null ? "Nuevo módulo" : "Editar módulo", vista, "Guardar");

        final FormularioModulo formulario = new FormularioModulo() {
            @Override
            public void mostrarErrores(String errorNombre, String errorPlaneado, String errorGanado) {
                tilNombre.setError(errorNombre);
                tilPlaneado.setError(errorPlaneado);
                tilGanado.setError(errorGanado);
            }

            @Override
            public void cerrar() {
                dialogo.dismiss();
            }
        };

        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v ->
                controlador.guardarModulo(existente, textoDe(etNombre), textoDe(etPlaneado), textoDe(etGanado),
                        formulario));
    }

    private void mostrarFormularioIngreso(final Modulo modulo) {
        View vista = LayoutInflater.from(this).inflate(R.layout.dialog_income, null);
        final TextInputLayout til = vista.findViewById(R.id.tilIncome);
        final TextInputEditText et = vista.findViewById(R.id.etIncome);

        final AlertDialog dialogo = mostrarDialogo(
                "¿Cuánto dejó \"" + modulo.getNombre() + "\"?", vista, "Agregar");

        final FormularioIngreso formulario = new FormularioIngreso() {
            @Override
            public void mostrarError(String error) {
                til.setError(error);
            }

            @Override
            public void cerrar() {
                dialogo.dismiss();
            }
        };

        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v ->
                controlador.registrarIngreso(modulo, textoDe(et), formulario));
    }

    private void confirmarEliminarModulo(final Modulo modulo) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar módulo")
                .setMessage("¿Eliminar \"" + modulo.getNombre() + "\"? El dinero registrado en él dejará de contar para la meta.")
                .setPositiveButton("Eliminar", (d, w) -> controlador.eliminarModulo(modulo))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private AlertDialog mostrarDialogo(String titulo, View contenido, String textoAceptar) {
        AlertDialog dialogo = new AlertDialog.Builder(this)
                .setTitle(titulo)
                .setView(contenido)
                .setPositiveButton(textoAceptar, null)
                .setNegativeButton("Cancelar", null)
                .create();
        dialogo.show();
        return dialogo;
    }

    private String textoDe(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString();
    }

    private String formatoEditable(double valor) {
        if (valor == Math.floor(valor)) {
            return String.valueOf((long) valor);
        }
        return String.format(Locale.US, "%.2f", valor);
    }

    @Override
    protected void onDestroy() {
        controlador.cerrar();
        super.onDestroy();
    }
}
