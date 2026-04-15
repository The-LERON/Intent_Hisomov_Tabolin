package com.example.intent_hisomov_tabolin

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.intent_hisomov_tabolin.ui.theme.Intent_Hisomov_TabolinTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Intent_Hisomov_TabolinTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ContactBookScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun ContactBookScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Контактная книга",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        ContactButton(
            text = "📞 Позвонить",
            onClick = {
                val intent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:+74951234567")
                }
                launchIntent(context, intent)
            }
        )

        ContactButton(
            text = "📧 Написать email",
            onClick = {
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:contact@example.com")
                    putExtra(Intent.EXTRA_SUBJECT, "Обращение")
                }
                launchIntent(context, intent)
            }
        )

        ContactButton(
            text = "📍 Показать офис на карте",
            onClick = {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse("geo:60.0237,30.2289?q=Наш+офис")
                }
                launchIntent(context, intent)
            }
        )

        ContactButton(
            text = "📤 Поделиться контактом",
            onClick = {
                val shareText = "Контакт: +7(495)123-45-67, contact@example.com"
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                val chooser = Intent.createChooser(intent, "Поделиться через...")
                launchIntent(context, chooser)
            }
        )
    }
}

@Composable
fun ContactButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Text(text = text, fontSize = 18.sp)
    }
}

private fun launchIntent(context: Context, intent: Intent) {
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "Приложение не найдено", Toast.LENGTH_SHORT).show()
    }
}

@Preview(showBackground = true)
@Composable
fun ContactBookPreview() {
    Intent_Hisomov_TabolinTheme {
        ContactBookScreen()
    }
}
