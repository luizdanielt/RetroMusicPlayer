package code.name.monkey.retromusic.util.theme

import android.content.Context
import androidx.annotation.StyleRes
import androidx.appcompat.app.AppCompatDelegate
import code.name.monkey.retromusic.R

// Lado B: tema oficial unico, preto total, sem Material You e sem
// claro/escuro/automatico configuravel. Preferencias antigas de tema
// (general_theme, black_theme, material_you) sao ignoradas na leitura.
@StyleRes
fun Context.getThemeResValue(): Int = R.style.Theme_RetroMusic_Black

fun Context.getNightMode(): Int = AppCompatDelegate.MODE_NIGHT_YES
