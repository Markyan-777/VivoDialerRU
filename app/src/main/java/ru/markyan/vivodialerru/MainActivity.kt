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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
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

private val russianT9 = mapOf(
    'А' to '2', 'Б' to '2', 'В' to '2', 'Г' to '2',
    'Д' to '3', 'Е' to '3', 'Ё' to '3', 'Ж' to '3', 'З' to '3',
    'И' to '4', 'Й' to '4', 'К' to '4', 'Л' to '4',
    'М' to '5', 'Н' to '5', 'О' to '5', 'П' to '5',
    'Р' to '6', 'С' to '6', 'Т' to '6', 'У' to '6',
    'Ф' to '7', 'Х' to '7', 'Ц' to '7', 'Ч' to '7',
    'Ш' to '8', 'Щ' to '8', 'Ъ' to '8', 'Ы' to '8',
    'Ь' to '9', 'Э' to '9', 'Ю' to '9', 'Я' to '9'
)

private fun t9Code(value: String): String {
    return buildString {
        value.uppercase().forEach { letter ->
            russianT9[letter]?.let { append(it) }
        }
    }
}

private fun findT9Matches(
    contacts: List<PhoneContact>,
    query: String
): List<PhoneContact> {
    if (query.length < 2 || query.any { it !in '2'..'9' }) {
        return emptyList()
    }

    return contacts
        .filter { contact ->
            contact.name.split(Regex("\\s+")).any { word ->
                t9Code(word).contains(query)
            }
        }
        .sortedBy { contact ->
            if (contact.name.split(Regex("\\s+")).any { word ->
                    t9Code(word).startsWith(query)
                }) 0 else 1
        }
}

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

    val t9Matches = findT9Matches(contacts, number)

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
                Column(
                    Modifier.fillMaxWidth().weight(1f)
                ) {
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

                    if (number.length >= 2 &&
                        number.all { it in '2'..'9' }
                    ) {
                        if (t9Matches.isEmpty()) {
                            Text(
                                "Совпадений не найдено",
                                color = Muted,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(
                                    vertical = 12.dp,
                                    horizontal = 4.dp
                                )
                            )
                        } else {
                            LazyColumn(
                                Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 145.dp)
                            ) {
                                items(t9Matches.take(8)) { contact ->
                                    Column(
                                        Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                number = contact.number
                                            }
                                            .padding(vertical = 9.dp)
                                    ) {
                                        Text(
                                            contact.name,
                                            color = Color.White,
                                            fontSize = 16.sp
                                        )
                                        Text(
                                            contact.number,
                                            color = Muted,
                                            fontSize = 13.sp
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
                                        "Разрешите доступ к контактам в настройках приложения.",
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
