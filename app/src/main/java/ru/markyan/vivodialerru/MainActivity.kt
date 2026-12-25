package ru.markyan.vivodialerru

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Black = Color(0xFF000000)
private val Panel = Color(0xFF171717)
private val Muted = Color(0xFF858585)
private val VivoGreen = Color(0xFF35C76F)

private data class PhoneContact(
    val name: String,
    val number: String
)

private fun readPhoneContacts(context: Context): List<PhoneContact> {
    val result = mutableListOf<PhoneContact>()

    val projection = arrayOf(
        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
        ContactsContract.CommonDataKinds.Phone.NUMBER
    )

    val sortOrder =
        "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} COLLATE LOCALIZED ASC"

    context.contentResolver.query(
        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
        projection,
        null,
        null,
        sortOrder
    )?.use { cursor ->
        val nameIndex = cursor.getColumnIndexOrThrow(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME
        )
        val numberIndex = cursor.getColumnIndexOrThrow(
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )

        while (cursor.moveToNext()) {
            val name = cursor.getString(nameIndex).orEmpty()
            val number = cursor.getString(numberIndex).orEmpty()

            if (number.isNotBlank()) {
                result.add(PhoneContact(name, number))
            }
        }
    }

    return result
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DialerScreen() }
    }
}

@Composable
fun DialerScreen() {
    val context = LocalContext.current

    var number by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf("Клавиатура") }
    var contacts by remember {
        mutableStateOf<List<PhoneContact>>(emptyList())
    }
    var permissionDenied by remember { mutableStateOf(false) }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                permissionDenied = false
                contacts = readPhoneContacts(context)
            } else {
                permissionDenied = true
            }
        }

    fun selectTab(selected: String) {
        tab = selected

        if (selected == "Контакты") {
            if (context.checkSelfPermission(
                    Manifest.permission.READ_CONTACTS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                permissionDenied = false
                contacts = readPhoneContacts(context)
            } else {
                permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
            }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Black,
            surface = Panel,
            primary = VivoGreen
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Black)
                .padding(horizontal = 22.dp)
        ) {
            Spacer(Modifier.height(24.dp))

            Text(
                "Телефон",
                color = Color.White,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(22.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("Избранное", "Недавние", "Контакты").forEach {
                    Text(
                        it,
                        color = if (tab == it) VivoGreen else Muted,
                        fontSize = 14.sp,
                        modifier = Modifier.clickable {
                            selectTab(it)
                        }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            if (tab == "Клавиатура") {
                Box(
                    Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (number.isEmpty()) "Введите номер" else number,
                        color = Color.White,
                        fontSize = 30.sp,
                        textAlign = TextAlign.Center
                    )
                }

                val keys = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("*", "0", "#")
                )

                keys.forEach { line ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        line.forEach { key ->
                            Column(
                                modifier = Modifier
                                    .size(82.dp)
                                    .clickable { number += key },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    key,
                                    color = Color.White,
                                    fontSize = 29.sp
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(Modifier.size(58.dp))

                    Box(
                        Modifier
                            .size(66.dp)
                            .background(VivoGreen, CircleShape)
                            .clickable { },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("☎", color = Color.White, fontSize = 30.sp)
                    }

                    Box(
                        Modifier.size(58.dp).clickable {
                            if (number.isNotEmpty()) {
                                number = number.dropLast(1)
                            }
                        },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⌫", color = Color.White, fontSize = 25.sp)
                    }
                }
            } else {
                Box(
                    Modifier.fillMaxWidth().weight(1f)
                ) {
                    when (tab) {
                        "Контакты" -> {
                            when {
                                permissionDenied -> {
                                    Text(
                                        "Для просмотра контактов разрешите доступ в настройках приложения.",
                                        color = Muted,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }

                                contacts.isEmpty() -> {
                                    Text(
                                        "Контакты не найдены",
                                        color = Muted,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }

                                else -> {
                                    LazyColumn {
                                        items(contacts) { contact ->
                                            Column(
                                                Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        number = contact.number
                                                        tab = "Клавиатура"
                                                    }
                                                    .padding(vertical = 13.dp)
                                            ) {
                                                Text(
                                                    contact.name,
                                                    color = Color.White,
                                                    fontSize = 17.sp
                                                )
                                                Text(
                                                    contact.number,
                                                    color = Muted,
                                                    fontSize = 14.sp
                                                )
                                            }
                                            HorizontalDivider(
                                                color = Muted.copy(alpha = 0.25f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        "Недавние" -> {
                            Text(
                                "История звонков появится в следующих версиях",
                                color = Muted,
                                modifier = Modifier.padding(16.dp)
                            )
                        }

                        else -> {
                            Text(
                                "Избранные контакты появятся в следующих версиях",
                                color = Muted,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("Клавиатура", "Недавние", "Контакты").forEach {
                    Text(
                        it,
                        color = if (tab == it) VivoGreen else Muted,
                        modifier = Modifier.clickable {
                            selectTab(it)
                        },
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
