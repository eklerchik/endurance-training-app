package com.trainwise.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val light = lightColorScheme(
    primary=Color(0xFF315B45), onPrimary=Color.White,
    primaryContainer=Color(0xFFDCE9D9), onPrimaryContainer=Color(0xFF183C29),
    secondary=Color(0xFF52665A), onSecondary=Color.White,
    secondaryContainer=Color(0xFFE3E9E1), onSecondaryContainer=Color(0xFF233C30),
    tertiary=Color(0xFF9B522C), onTertiary=Color.White,
    tertiaryContainer=Color(0xFFF7E2D3), onTertiaryContainer=Color(0xFF633B24),
    background=Color(0xFFF2F3EF), onBackground=Color(0xFF18221D),
    surface=Color(0xFFFFFFFF), onSurface=Color(0xFF18221D),
    surfaceVariant=Color(0xFFE7EBE4), onSurfaceVariant=Color(0xFF526158),
    outline=Color(0xFF7C897F), outlineVariant=Color(0xFFD8DED6)
)
private val dark = darkColorScheme(
    primary=Color(0xFFACD4AF), onPrimary=Color(0xFF183C29),
    primaryContainer=Color(0xFF294936), onPrimaryContainer=Color(0xFFD8ECD7),
    secondary=Color(0xFFB7CBB9), secondaryContainer=Color(0xFF303D34), onSecondaryContainer=Color(0xFFDDE8DC),
    tertiary=Color(0xFFF3B88F), tertiaryContainer=Color(0xFF573925), onTertiaryContainer=Color(0xFFFFDFC8),
    background=Color(0xFF131916), onBackground=Color(0xFFE8EEE7),
    surface=Color(0xFF202823), onSurface=Color(0xFFE8EEE7),
    surfaceVariant=Color(0xFF2D3830), onSurfaceVariant=Color(0xFFB9C7BB),
    outline=Color(0xFF829184), outlineVariant=Color(0xFF38463C)
)
private val type = Typography(
    displaySmall=TextStyle(fontSize=40.sp,lineHeight=44.sp,fontWeight=FontWeight.Bold,letterSpacing=(-1.5).sp),
    headlineLarge=TextStyle(fontSize=30.sp,lineHeight=36.sp,fontWeight=FontWeight.Bold,letterSpacing=(-0.8).sp),
    headlineMedium=TextStyle(fontSize=26.sp,lineHeight=32.sp,fontWeight=FontWeight.SemiBold),
    titleLarge=TextStyle(fontSize=20.sp,lineHeight=26.sp,fontWeight=FontWeight.SemiBold),
    titleMedium=TextStyle(fontSize=16.sp,lineHeight=22.sp,fontWeight=FontWeight.SemiBold),
    bodyLarge=TextStyle(fontSize=16.sp,lineHeight=24.sp),
    bodyMedium=TextStyle(fontSize=14.sp,lineHeight=21.sp),
    bodySmall=TextStyle(fontSize=12.sp,lineHeight=17.sp),
    labelMedium=TextStyle(fontSize=12.sp,lineHeight=16.sp,fontWeight=FontWeight.Medium),
    labelSmall=TextStyle(fontSize=11.sp,lineHeight=15.sp,fontWeight=FontWeight.Medium)
)
@Composable fun TrainwiseTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme=if(isSystemInDarkTheme()) dark else light, typography=type,
        shapes=Shapes(small=RoundedCornerShape(10.dp),medium=RoundedCornerShape(16.dp),large=RoundedCornerShape(22.dp)),content=content)
}
