package com.example.cutetodo

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private val Pink = Color(0xFFFF6F91)
private val PinkLight = Color(0xFFFFE4EC)
private val Cream = Color(0xFFFFF8FA)
private val Mint = Color(0xFFB8F0D8)
private val Ink = Color(0xFF5A3A45)

data class Todo(val id: Long, val text: String, val done: Boolean = false)

private fun load(ctx: Context): List<Todo> {
    val raw = ctx.getSharedPreferences("todo", Context.MODE_PRIVATE).getString("items", "[]") ?: "[]"
    val arr = JSONArray(raw)
    return (0 until arr.length()).map {
        val o = arr.getJSONObject(it)
        Todo(o.getLong("id"), o.getString("text"), o.getBoolean("done"))
    }
}

private fun save(ctx: Context, items: List<Todo>) {
    val arr = JSONArray()
    items.forEach {
        arr.put(JSONObject().put("id", it.id).put("text", it.text).put("done", it.done))
    }
    ctx.getSharedPreferences("todo", Context.MODE_PRIVATE).edit().putString("items", arr.toString()).apply()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Pink, background = Cream)) {
                TodoScreen()
            }
        }
    }
}

@Composable
fun TodoScreen() {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val items = remember { mutableStateListOf<Todo>().apply { addAll(load(ctx)) } }
    var input by remember { mutableStateOf("") }

    fun persist() = save(ctx, items.toList())
    fun add() {
        val t = input.trim()
        if (t.isNotEmpty()) {
            items.add(0, Todo(System.currentTimeMillis(), t))
            input = ""
            persist()
        }
    }

    val doneCount = items.count { it.done }

    Column(
        Modifier.fillMaxSize().background(Cream).statusBarsPadding().navigationBarsPadding().imePadding()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text("🌸 งานของฉัน", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text(
            if (items.isEmpty()) "ยังไม่มีงาน เพิ่มอันแรกเลย ✨"
            else "เสร็จแล้ว $doneCount / ${items.size} 💖",
            color = Ink.copy(alpha = 0.7f), modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )
        if (items.isNotEmpty()) {
            LinearProgressIndicator(
                progress = { doneCount.toFloat() / items.size },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = Pink, trackColor = PinkLight
            )
            Spacer(Modifier.height(12.dp))
        }

        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items, key = { it.id }) { todo ->
                val bg by animateColorAsState(if (todo.done) Mint else Color.White, label = "bg")
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(bg)
                        .clickable {
                            val i = items.indexOfFirst { it.id == todo.id }
                            if (i >= 0) { items[i] = todo.copy(done = !todo.done); persist() }
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(28.dp).clip(CircleShape)
                            .background(if (todo.done) Pink else PinkLight),
                        contentAlignment = Alignment.Center
                    ) {
                        if (todo.done) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Text(
                        todo.text, Modifier.weight(1f).padding(horizontal = 12.dp), color = Ink, fontSize = 17.sp,
                        textDecoration = if (todo.done) TextDecoration.LineThrough else null
                    )
                    IconButton(onClick = { items.removeAll { it.id == todo.id }; persist() }) {
                        Icon(Icons.Default.Delete, "ลบ", tint = Ink.copy(alpha = 0.5f))
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input, onValueChange = { input = it },
                placeholder = { Text("เพิ่มงานใหม่...") },
                modifier = Modifier.weight(1f), singleLine = true,
                shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { add() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Pink, unfocusedBorderColor = PinkLight,
                    focusedContainerColor = Color.White, unfocusedContainerColor = Color.White
                )
            )
            Spacer(Modifier.width(8.dp))
            FloatingActionButton(onClick = { add() }, containerColor = Pink, contentColor = Color.White, shape = CircleShape) {
                Icon(Icons.Default.Add, "เพิ่ม")
            }
        }
    }
}
