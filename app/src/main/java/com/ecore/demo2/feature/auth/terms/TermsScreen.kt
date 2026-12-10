
package com.ecore.demo2.feature.auth.terms

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
//Degradado
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape


@Composable
fun TermsScreen(
    onContinue: () -> Unit
) {
    var accepted by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFDCEBFA),
                        Color(0xFFEAF1F9),
                        Color(0xFFF5F6F9)
                    )
                )
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Términos y condiciones",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Casa Inteligente",
            style = MaterialTheme.typography.titleMedium
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = """
                    1. Aceptación de los términos

                    Al utilizar Casa Inteligente, el usuario acepta
                    cumplir con las condiciones establecidas.

                    2. Uso de la aplicación

                    La aplicación permite gestionar y monitorear
                    dispositivos inteligentes del hogar.

                    3. Responsabilidad del usuario

                    El usuario se compromete a utilizar la aplicación
                    de manera responsable y adecuada.

                    4. Privacidad

                    La información personal del usuario será tratada
                    conforme al aviso de privacidad de la aplicación.

                    5. Modificaciones

                    Casa Inteligente podrá actualizar estos términos.
                    
                """.trimIndent()
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = accepted,
                onCheckedChange = { accepted = it }
            )

            Text("He leído y acepto los términos y condiciones")
        }


        Button(
            onClick = onContinue,
            enabled = accepted,
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .align(Alignment.CenterHorizontally)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF1E5BD7),
                            Color(0xFF087F9B),
                            Color(0xFF079B78)
                        )
                    ),
                    shape = RoundedCornerShape(20.dp)
                ),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color.White,
                disabledContainerColor = Color(0xFFB7CDE8),
                disabledContentColor = Color.White
            )
        ) {
            Text("Continuar")
        }

    }
}
