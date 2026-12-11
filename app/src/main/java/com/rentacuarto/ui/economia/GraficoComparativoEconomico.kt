package com.rentacuarto.ui.economia

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/** Gráfico comparativo real: gasto y resultado, con espacio visible para valores negativos. */
@Composable
fun GraficoComparativoEconomico(meses: List<ConsultasViewModel.MesComparado>) {
    val gastosColor = MaterialTheme.colorScheme.tertiary
    val resultadoColor = MaterialTheme.colorScheme.primary
    val ejeColor = MaterialTheme.colorScheme.outline
    if (meses.isEmpty()) {
        Text("No hay periodos para graficar.", style = MaterialTheme.typography.bodySmall)
        return
    }
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(Modifier.size(10.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) { drawRect(gastosColor) }
            }
            Text("Gastos", style = MaterialTheme.typography.bodySmall)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(Modifier.size(10.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) { drawRect(resultadoColor) }
            }
            Text("Resultado", style = MaterialTheme.typography.bodySmall)
        }
    }
    val anchoDp = (meses.size * 56).coerceAtLeast(280).dp
    Column(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
        Canvas(Modifier.width(anchoDp).height(178.dp)) {
            val margenSuperior = 8.dp.toPx()
            val margenInferior = 8.dp.toPx()
            val altoUtil = (size.height - margenSuperior - margenInferior).coerceAtLeast(1f)
            val positivoMaximo = meses.maxOf { maxOf(it.gastosCent.toDouble(), it.resultadoCent.coerceAtLeast(0L).toDouble()) }
            val negativoMaximo = meses.maxOf { abs(it.resultadoCent.coerceAtMost(0L).toDouble()) }
            val rangoTotal = positivoMaximo + negativoMaximo
            val proporcionPositiva = if (rangoTotal == 0.0) 0.72 else positivoMaximo / rangoTotal
            val lineaCero = margenSuperior + altoUtil * proporcionPositiva.toFloat()
            val espacioPositivo = (lineaCero - margenSuperior).coerceAtLeast(1f)
            val espacioNegativo = (size.height - margenInferior - lineaCero).coerceAtLeast(1f)
            val escalaPositiva = if (positivoMaximo > 0.0) espacioPositivo / positivoMaximo else 0.0
            val escalaNegativa = if (negativoMaximo > 0.0) espacioNegativo / negativoMaximo else 0.0
            val anchoGrupo = size.width / meses.size
            val anchoBarra = (anchoGrupo * 0.27f).coerceAtLeast(5f)
            drawLine(ejeColor, Offset(0f, lineaCero), Offset(size.width, lineaCero), strokeWidth = 1.dp.toPx())
            meses.forEachIndexed { index, mes ->
                val centro = anchoGrupo * (index + 0.5f)
                val altoGasto = (mes.gastosCent.toDouble() * escalaPositiva).toFloat()
                drawRect(gastosColor, Offset(centro - anchoBarra - 2.dp.toPx(), lineaCero - altoGasto),
                    Size(anchoBarra, altoGasto))
                val positivo = mes.resultadoCent.coerceAtLeast(0L).toDouble()
                val negativo = abs(mes.resultadoCent.coerceAtMost(0L).toDouble())
                if (positivo > 0.0) {
                    val altoResultado = (positivo * escalaPositiva).toFloat()
                    drawRect(resultadoColor, Offset(centro + 2.dp.toPx(), lineaCero - altoResultado),
                        Size(anchoBarra, altoResultado))
                } else if (negativo > 0.0) {
                    val altoResultado = (negativo * escalaNegativa).toFloat()
                    drawRect(resultadoColor, Offset(centro + 2.dp.toPx(), lineaCero),
                        Size(anchoBarra, altoResultado))
                }
            }
        }
        Row(Modifier.width(anchoDp), horizontalArrangement = Arrangement.SpaceEvenly) {
            meses.forEach { mes ->
                Text(mes.periodo, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        }
    }
    Text("La línea horizontal representa cero. Los resultados positivos se muestran arriba y las pérdidas debajo del eje.",
        style = MaterialTheme.typography.bodySmall)
}
