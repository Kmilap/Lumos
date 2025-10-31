package me.camilanino.lumos.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import me.camilanino.lumos.R
import me.camilanino.lumos.viewmodel.QuoteViewModel
import java.text.SimpleDateFormat
import java.util.*

// ===========================
// 🎨 PALETA LUMOS NOCTURNO
// ===========================
private val GoldAccent     = Color(0xFFFFD166)
private val VioletPrimary  = Color(0xFF7B61FF)
private val SurfaceDark    = Color(0xFF121214)
private val CardDark       = Color(0xFF1A1A1D)
private val BorderGray     = Color(0xFF2A2A2D)

// Tonos emocionales
private val ToneBlue   = Color(0xFF3A506B)
private val ToneGold   = Color(0xFFFFD166)
private val ToneGreen  = Color(0xFF6AA84F)
private val ToneRed    = Color(0xFFE63946)
private val ToneViolet = Color(0xFF7B61FF)

// Lista vertical (color + significado)
private val ToneData: List<Pair<Color, String>> = listOf(
    ToneBlue   to "Azul — calma, introspección, serenidad.",
    ToneGold   to "Dorado — energía, inspiración, brillo interior.",
    ToneGreen  to "Verde — equilibrio, esperanza, armonía.",
    ToneRed    to "Rojo — pasión, fuerza, impulso vital.",
    ToneViolet to "Violeta — misterio, creatividad, transformación."
)

// ===========================
// 🔤 FUENTES PERSONALIZADAS
// ===========================
@Composable
fun LumosFonts(): Pair<FontFamily, FontFamily> {
    val playfair = FontFamily(
        Font(R.font.playfairdisplay_regular),
        Font(R.font.playfairdisplay_bold, FontWeight.Bold)
    )
    val poppins = FontFamily(
        Font(R.font.poppins_regular),
        Font(R.font.poppins_semibold, FontWeight.SemiBold)
    )
    return Pair(playfair, poppins)
}

// ===========================
// 🎨 FUNCIONES AUXILIARES
// ===========================
private fun colorNameOf(color: Color): String = when (color) {
    ToneBlue   -> "Azul"
    ToneGold   -> "Dorado"
    ToneGreen  -> "Verde"
    ToneRed    -> "Rojo"
    ToneViolet -> "Violeta"
    else       -> "Sin color"
}

private fun colorForTag(tag: String): Color = when (tag.lowercase()) {
    "azul"    -> ToneBlue
    "dorado"  -> ToneGold
    "verde"   -> ToneGreen
    "rojo"    -> ToneRed
    "violeta" -> ToneViolet
    else      -> CardDark
}

@Composable
private fun MutableInteractionSource.collectIsHoveredAsState(): State<Boolean> {
    val hovered = remember { mutableStateOf(false) }
    LaunchedEffect(this) {
        interactions.collect { inter ->
            when (inter) {
                is HoverInteraction.Enter -> hovered.value = true
                is HoverInteraction.Exit  -> hovered.value = false
            }
        }
    }
    return hovered
}

// ===========================
// 🌙 MAIN SCREEN (UI)
// ===========================
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainScreen(viewModel: QuoteViewModel) {
    val quotes by viewModel.quotes.collectAsState()
    val (playfair, poppins) = LumosFonts()

    var newQuoteText by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(ToneViolet) }
    var buttonPressed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SurfaceDark, CardDark)))
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ✨ Título (logo en lugar de texto)
            Image(
                painter = painterResource(id = R.drawable.logo_lumos),
                contentDescription = "Logo Lumos",
                modifier = Modifier
                    .width(210.dp) // ancho recomendado para mantener proporción y visibilidad
                    .padding(bottom = 32.dp)
            )


            // 📝 Campo de entrada
            OutlinedTextField(
                value = newQuoteText,
                onValueChange = { newQuoteText = it },
                label = {
                    Text(
                        "Escribe un pensamiento...",
                        color = Color(0xFFBDBDBD),
                        fontFamily = poppins,
                        fontSize = 14.sp
                    )
                },
                textStyle = TextStyle(color = Color.White, fontFamily = poppins),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(14.dp))
                    .background(CardDark, RoundedCornerShape(14.dp)),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = selectedColor,
                    unfocusedBorderColor = BorderGray,
                    cursorColor = selectedColor,
                    focusedContainerColor = CardDark,
                    unfocusedContainerColor = CardDark
                )
            )

            Spacer(modifier = Modifier.height(22.dp))

            // 🎨 Selector vertical tipo tabla
            ToneSelectorVertical(
                selectedColor = selectedColor,
                onColorSelected = { selectedColor = it },
                fontFamily = poppins
            )

            Spacer(modifier = Modifier.height(26.dp))


            // 🔘 Botón principal
            Button(
                onClick = {
                    if (newQuoteText.isNotBlank()) {
                        // 🔹 Corrección de fecha con zona horaria Colombia
                        val colombiaTimeZone = TimeZone.getTimeZone("America/Bogota")
                        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        formatter.timeZone = colombiaTimeZone
                        val date = formatter.format(Date())

                        viewModel.addQuote(newQuoteText, colorNameOf(selectedColor), date)
                        newQuoteText = ""
                        buttonPressed = true
                    }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (buttonPressed) selectedColor.copy(alpha = 0.78f) else selectedColor,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(26.dp)
            ) {
                Text(
                    text = "Agregar destello",
                    fontFamily = poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp
                )
            }

            LaunchedEffect(buttonPressed) {
                if (buttonPressed) {
                    delay(170)
                    buttonPressed = false
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            // 🪞 Lista con scroll + fading
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 100.dp, max = 420.dp)
            ) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    items(quotes, key = { it.id }) { quote ->
                        Box(
                            modifier = Modifier
                                .animateItemPlacement()
                                .animateContentSize()
                        ) {
                            QuoteCard(
                                text = quote.text,
                                tone = quote.colorTag,
                                date = quote.date,
                                onDelete = { viewModel.deleteQuote(quote.id) },
                                fontFamily = poppins
                            )
                        }
                    }
                }

                // 🌫 Fading inferior
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(30.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, CardDark.copy(alpha = 0.9f))
                            )
                        )
                )
            }
        }
    }
}

// ========================================
// 🎨 Selector vertical con efecto hover
// ========================================
@Composable
private fun ToneSelectorVertical(
    selectedColor: Color,
    onColorSelected: (Color) -> Unit,
    fontFamily: FontFamily
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardDark, RoundedCornerShape(16.dp))
            .border(1.dp, BorderGray, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "Selecciona el tono emocional:",
            color = Color(0xFFBDBDBD),
            fontSize = 15.sp,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        ToneData.forEachIndexed { index, (color, meaning) ->
            val interaction = remember { MutableInteractionSource() }
            val isHovered by interaction.collectIsHoveredAsState()

            val rowBg = when {
                selectedColor == color -> color.copy(alpha = 0.12f)
                isHovered              -> Color.White.copy(alpha = 0.06f)
                else                   -> Color.Transparent
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(rowBg, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .clickable(interactionSource = interaction, indication = null) {
                        onColorSelected(color)
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (selectedColor == color) 3.dp else 0.dp,
                            color = if (selectedColor == color) Color.White else Color.Transparent,
                            shape = CircleShape
                        )
                )

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = meaning,
                    color = if (selectedColor == color) Color.White else Color(0xFFBBBBBB),
                    fontSize = 14.sp,
                    fontFamily = fontFamily,
                    modifier = Modifier.weight(1f)
                )
            }

            if (index != ToneData.lastIndex) {
                Divider(
                    color = Color(0xFF2C2C2C),
                    thickness = 0.6.dp,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
        }
    }
}

// ==============================
// 💫 Tarjeta con borde luminoso
// ==============================
@Composable
private fun QuoteCard(
    text: String,
    tone: String,
    date: String,
    onDelete: () -> Unit,
    fontFamily: FontFamily
) {
    val toneColor = colorForTag(tone)
    val isGold    = tone.lowercase() == "dorado"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Box(
            modifier = Modifier
                .border(2.dp, toneColor.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    "Tono: $tone",
                    color = if (isGold) Color.White else Color(0xFFCCCCCC),
                    fontSize = 13.sp,
                    fontFamily = fontFamily
                )
                Text(
                    date,
                    color = if (isGold) Color.White else Color(0xFF999999),
                    fontSize = 12.sp,
                    fontFamily = fontFamily
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.align(Alignment.TopEnd).size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = if (isGold) Color.White else Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}
