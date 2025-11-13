package com.example.lr3_2.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.lr3_2.ui.navigation.AppNavigation
import com.example.lr3_2.ui.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Главная активность приложения.
 *
 * Отвечает за установку корневого содержимого Jetpack Compose
 * и инициализацию навигации через [AppNavigation].
 *
 * Аннотация [AndroidEntryPoint] позволяет Hilt внедрять зависимости
 * в эту активность и связанные ViewModel.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    /**
     * Создает активность и задает основное содержимое интерфейса с использованием Compose.
     *
     * @param savedInstanceState Состояние активности, сохранённое системой (если есть).
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}
