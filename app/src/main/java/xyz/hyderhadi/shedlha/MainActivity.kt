package xyz.hyderhadi.shedlha

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import xyz.hyderhadi.shedlha.ui.AppNavigation
import xyz.hyderhadi.shedlha.ui.theme.SHEDLHATheme


class MainActivity : ComponentActivity() {
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
        SHEDLHATheme {
            AppNavigation()
            }
        }
    }
}