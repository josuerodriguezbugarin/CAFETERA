package com.example.basicscodelab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.basicscodelab.ui.theme.BasicsCodelabTheme
import java.util.Locale

// Estados de la máquina de café
enum class EstadoCafetera {
    IDLE,
    ADDS,
    PAGAR,
    SIRVIENDO
}

// Modelo de datos para asociar cada bebida con su precio
data class Bebida(
    val nombre: String,
    val precio: Double
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BasicsCodelabTheme {
                MyApp(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
fun MyApp(modifier: Modifier = Modifier) {
    // Estados principales elevados (State Hoisting)
    var estadoActual by remember { mutableStateOf(EstadoCafetera.IDLE) }
    var bebidaSeleccionada by remember { mutableStateOf<Bebida?>(null) }
    var extraSeleccionado by remember { mutableStateOf("Sin extras") }

    // Monedero: acumula las monedas introducidas y guarda el cambio
    var saldo by remember { mutableStateOf(0.0) }
    var cambioDevuelto by remember { mutableStateOf(0.0) }

    Surface(modifier = modifier) {
        when (estadoActual) {
            EstadoCafetera.IDLE -> {
                PantallaIdle(
                    saldoActual = saldo,
                    onBebidaElegida = { bebida ->
                        bebidaSeleccionada = bebida
                        extraSeleccionado = "Sin extras"
                        if (bebida.nombre == "Café con leche") {
                            estadoActual = EstadoCafetera.ADDS
                        } else {
                            estadoActual = EstadoCafetera.PAGAR
                        }
                    }
                )
            }

            EstadoCafetera.ADDS -> {
                PantallaAdds(
                    bebida = bebidaSeleccionada!!,
                    onExtraElegido = { extra ->
                        extraSeleccionado = extra
                        estadoActual = EstadoCafetera.PAGAR
                    }
                )
            }

            EstadoCafetera.PAGAR -> {
                val bebida = bebidaSeleccionada!!
                PantallaPagar(
                    bebida = bebida,
                    extra = extraSeleccionado,
                    saldo = saldo,
                    onInsertarMoneda = { valorMoneda ->
                        saldo += valorMoneda
                    },
                    onCancelar = {
                        // Devuelve las monedas introducidas si el usuario cancela
                        saldo = 0.0
                        estadoActual = EstadoCafetera.IDLE
                    },
                    onPagoRealizado = {
                        cambioDevuelto = saldo - bebida.precio
                        saldo = 0.0
                        estadoActual = EstadoCafetera.SIRVIENDO
                    }
                )
            }

            EstadoCafetera.SIRVIENDO -> {
                PantallaSirviendo(
                    bebida = bebidaSeleccionada!!,
                    extra = extraSeleccionado,
                    cambio = cambioDevuelto,
                    onReiniciar = {
                        bebidaSeleccionada = null
                        extraSeleccionado = "Sin extras"
                        cambioDevuelto = 0.0
                        estadoActual = EstadoCafetera.IDLE
                    }
                )
            }
        }
    }
}

// =========================================================================
// ESTADO 1: IDLE (Selección de bebida con precios)
// =========================================================================
@Composable
fun PantallaIdle(
    saldoActual: Double,
    onBebidaElegida: (Bebida) -> Unit,
    modifier: Modifier = Modifier
) {
    val menuBebidas = listOf(
        Bebida("Solo", 1.20),
        Bebida("Capuccino", 1.80),
        Bebida("Agua", 1.00),
        Bebida("Café con leche", 1.50)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Selecciona tu bebida",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        for (bebida in menuBebidas) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bebida.nombre,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = String.format(Locale.getDefault(), "%.2f €", bebida.precio),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    ElevatedButton(
                        onClick = { onBebidaElegida(bebida) }
                    ) {
                        Text("Elegir")
                    }
                }
            }
        }
    }
}

// =========================================================================
// ESTADO 2: ADDS (Añadir extras al café con leche)
// =========================================================================
@Composable
fun PantallaAdds(
    bebida: Bebida,
    onExtraElegido: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val opcionesExtras = listOf("Con azúcar", "Con más leche", "Sin extras")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Has elegido: ${bebida.nombre}",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = "¿Quieres añadir algún extra?",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        for (extra in opcionesExtras) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = extra,
                        modifier = Modifier.weight(1f)
                    )
                    ElevatedButton(
                        onClick = { onExtraElegido(extra) }
                    ) {
                        Text("Seleccionar")
                    }
                }
            }
        }
    }
}

// =========================================================================
// ESTADO 3: PAGAR (Botonera de monedas y validación de saldo)
// =========================================================================
@Composable
fun PantallaPagar(
    bebida: Bebida,
    extra: String,
    saldo: Double,
    onInsertarMoneda: (Double) -> Unit,
    onCancelar: () -> Unit,
    onPagoRealizado: () -> Unit,
    modifier: Modifier = Modifier
) {
    val monedasDisponibles = listOf(0.20, 0.50, 1.00, 2.00)
    val dineroSuficiente = saldo >= bebida.precio

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Resumen del pedido",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "Bebida: ${bebida.nombre} ($extra)")
                Text(
                    text = String.format(Locale.getDefault(), "Precio: %.2f €", bebida.precio),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = String.format(Locale.getDefault(), "Saldo introducido: %.2f €", saldo),
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(text = "Introduce monedas:", style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(8.dp))

        // Fila de botones para insertar monedas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            for (moneda in monedasDisponibles) {
                ElevatedButton(
                    onClick = { onInsertarMoneda(moneda) }
                ) {
                    Text(String.format(Locale.getDefault(), "+%.2f€", moneda))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ElevatedButton(onClick = onCancelar) {
                Text("Cancelar")
            }

            // El botón solo se activa cuando el saldo cubre el precio
            Button(
                onClick = onPagoRealizado,
                enabled = dineroSuficiente
            ) {
                Text(if (dineroSuficiente) "Pagar" else "Saldo insuficiente")
            }
        }
    }
}

// =========================================================================
// ESTADO 4: SIRVIENDO (Entrega de producto y devolución de cambio)
// =========================================================================
@Composable
fun PantallaSirviendo(
    bebida: Bebida,
    extra: String,
    cambio: Double,
    onReiniciar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "¡Su ${bebida.nombre} ($extra) está listo!",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Disfrute su café",
                    style = MaterialTheme.typography.headlineMedium
                )
                if (cambio > 0.009) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = String.format(Locale.getDefault(), "Recoja su cambio: %.2f €", cambio),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        ElevatedButton(
            onClick = onReiniciar
        ) {
            Text("Pedir otro café")
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun CafeteraPreview() {
    BasicsCodelabTheme {
        MyApp()
    }
}