package ru.eventmap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import org.osmdroid.config.Configuration
import ru.eventmap.ui.EventMapApp
import ru.eventmap.ui.EventMapTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // OSM tile servers expect a descriptive User-Agent, not an anonymous default.
        Configuration.getInstance().userAgentValue = "$packageName/1.0.0"
        setContent {
            EventMapTheme {
                EventMapApp()
            }
        }
    }
}
