package mx.edu.utez.zancada

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import mx.edu.utez.zancada.navegacion.AppNavGraph
import mx.edu.utez.zancada.ui.theme.ZancadaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZancadaTheme {
                AppNavGraph()
            }
        }
    }
}