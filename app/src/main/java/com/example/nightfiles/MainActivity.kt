package com.example.nightfiles

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import java.text.DateFormat
import java.util.Date

private val Bg = Color(0xFF090B12)
private val Panel = Color(0xFF141824)
private val Panel2 = Color(0xFF1B2130)
private val Accent = Color(0xFF9B8CFF)
private val Muted = Color(0xFF929AAF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NightFilesApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NightFilesApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var rootUri by remember { mutableStateOf<Uri?>(null) }
    var current by remember { mutableStateOf<DocumentFile?>(null) }
    var refresh by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf("Name") }
    var grid by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<DocumentFile?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    var newFolder by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Choose a folder to begin browsing.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
                rootUri = uri
                current = DocumentFile.fromTreeUri(context, uri)
                message = "Folder access granted."
                refresh++
            } catch (e: Exception) { message = "Could not access that folder." }
        }
    }

    val root = rootUri?.let { DocumentFile.fromTreeUri(context, it) }
    val folder = current ?: root
    val children = remember(folder, refresh, query, sort) {
        (folder?.listFiles()?.toList() ?: emptyList())
            .filter { it.name?.contains(query, ignoreCase = true) == true || query.isBlank() }
            .sortedWith(when (sort) {
                "Newest" -> compareByDescending<DocumentFile> { it.lastModified() }
                "Largest" -> compareByDescending<DocumentFile> { it.length() }
                "Type" -> compareBy { if (it.isDirectory) "0" else it.name?.substringAfterLast('.', "")?.lowercase().orEmpty() }
                else -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.name ?: "" }
            })
    }
    val totalBytes = remember(root, refresh) { root?.let { walkSize(it) } ?: 0L }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, surfaceVariant = Panel2,
        primary = Accent, onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(containerColor = Bg, topBar = {
            TopAppBar(
                title = { Column {
                    Text("NightFiles", fontWeight = FontWeight.Bold)
                    Text("Your files, under control", color = Muted, style = MaterialTheme.typography.labelSmall)
                }},
                actions = {
                    IconButton(onClick = { grid = !grid }) { Icon(if (grid) Icons.Default.ViewList else Icons.Default.GridView, "Toggle layout") }
                    IconButton(onClick = { picker.launch(rootUri) }) { Icon(Icons.Default.FolderOpen, "Choose folder") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Bg)
            )
        }, floatingActionButton = {
            if (folder != null) FloatingActionButton(onClick = { showCreate = true }, containerColor = Accent, contentColor = Bg) {
                Icon(Icons.Default.CreateNewFolder, "New folder")
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("ITEMS", "${children.size}", Modifier.weight(1f))
                    StatCard("STORAGE USED", formatSize(totalBytes), Modifier.weight(1f))
                }
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    placeholder = { Text("Search this folder…", color = Muted) },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = Muted) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Accent, unfocusedBorderColor = Panel2,
                        focusedContainerColor = Panel, unfocusedContainerColor = Panel
                    )
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (folder == root) "ROOT FOLDER" else folder?.name ?: "NO FOLDER",
                        color = Muted, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                    var menu by remember { mutableStateOf(false) }
                    Box {
                        TextButton(onClick = { menu = true }) { Text("Sort: $sort"); Icon(Icons.Default.ArrowDropDown, null) }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            listOf("Name", "Newest", "Largest", "Type").forEach {
                                DropdownMenuItem(text = { Text(it) }, onClick = { sort = it; menu = false })
                            }
                        }
                    }
                }
                if (folder != null && folder != root) {
                    TextButton(onClick = { current = folder.parentFile; refresh++ }) {
                        Icon(Icons.Default.ArrowBack, null); Text(" Up one level")
                    }
                }
                if (root == null) {
                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(Icons.Default.FolderOpen, null, tint = Accent, modifier = Modifier.size(64.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("Welcome to NightFiles", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Grant access to a folder to manage its contents.", color = Muted)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { picker.launch(null) }) { Text("Choose a folder") }
                    }
                } else if (children.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(if (query.isBlank()) "This folder is empty." else "No matching files.", color = Muted)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 90.dp)) {
                        items(children, key = { it.uri.toString() }) { file ->
                            FileRow(file, onClick = {
                                if (file.isDirectory) { current = file; query = ""; refresh++ }
                                else openFile(context, file)
                            }, onMore = { selected = file })
                        }
                    }
                }
            }
        }
        if (showCreate) AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Create folder") },
            text = { OutlinedTextField(newFolder, { newFolder = it }, label = { Text("Folder name") }) },
            confirmButton = { TextButton(onClick = {
                if (newFolder.isNotBlank()) {
                    if (folder?.createDirectory(newFolder.trim()) != null) message = "Folder created."
                    else message = "Could not create folder."
                    newFolder = ""; showCreate = false; refresh++
                }
            }) { Text("Create") } },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } }
        )
        selected?.let { file ->
            FileActionsDialog(file, onDismiss = { selected = null }, onChanged = { message = it; selected = null; refresh++ })
        }
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.background(Panel, RoundedCornerShape(16.dp)).padding(14.dp)) {
        Text(label, color = Muted, style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.height(5.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun FileRow(file: DocumentFile, onClick: () -> Unit, onMore: () -> Unit) {
    val isDir = file.isDirectory
    Row(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(15.dp))
            .clickable { onClick() }.padding(horizontal = 13.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(43.dp).background(Panel2, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Icon(if (isDir) Icons.Default.Folder else iconFor(file.name), null, tint = if (isDir) Accent else Color(0xFFB7C4E8))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(file.name ?: "Unnamed", maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
            Text(if (isDir) "Folder • ${file.listFiles().size} items" else "${formatSize(file.length())} • ${DateFormat.getDateInstance().format(Date(file.lastModified()))}",
                color = Muted, style = MaterialTheme.typography.labelSmall)
        }
        IconButton(onClick = onMore) { Icon(Icons.Default.MoreVert, "File actions", tint = Muted) }
    }
}

@Composable
fun FileActionsDialog(file: DocumentFile, onDismiss: () -> Unit, onChanged: (String) -> Unit) {
    var rename by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf(file.name ?: "") }
    var confirmDelete by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(file.name ?: "File actions") },
        text = {
            if (rename) OutlinedTextField(name, { name = it }, label = { Text("New name") })
            else Column {
                Text("Type: ${if (file.isDirectory) "Folder" else "File"}")
                Text("Size: ${formatSize(file.length())}")
                Text("Modified: ${DateFormat.getDateTimeInstance().format(Date(file.lastModified()))}")
                Spacer(Modifier.height(8.dp))
                Text("Choose an action below.", color = Muted)
            }
        },
        confirmButton = {
            if (rename) TextButton(onClick = {
                val ok = name.isNotBlank() && file.renameTo(name.trim())
                onChanged(if (ok) "Renamed successfully." else "Rename failed.")
            }) { Text("Save name") }
            else TextButton(onClick = { rename = true }) { Text("Rename") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { confirmDelete = true }) { Text("Delete", color = Color(0xFFFF7B86)) }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text("Delete this item?") },
        text = { Text("This action cannot be undone.") },
        confirmButton = { TextButton(onClick = {
            val ok = file.delete()
            confirmDelete = false
            onChanged(if (ok) "Deleted." else "Delete failed.")
        }) { Text("Delete") } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
    )
}

private fun iconFor(name: String?): androidx.compose.ui.graphics.vector.ImageVector {
    val ext = name?.substringAfterLast('.', "")?.lowercase()
    return when (ext) {
        "jpg", "jpeg", "png", "webp", "gif" -> Icons.Default.Image
        "mp4", "mkv", "mov", "3gp" -> Icons.Default.Movie
        "mp3", "wav", "m4a", "ogg" -> Icons.Default.MusicNote
        "pdf" -> Icons.Default.PictureAsPdf
        "zip", "rar", "7z" -> Icons.Default.FolderZip
        "txt", "doc", "docx" -> Icons.Default.Description
        else -> Icons.Default.InsertDriveFile
    }
}

private fun openFile(context: android.content.Context, file: DocumentFile) {
    try {
        val mime = context.contentResolver.getType(file.uri) ?: "*/*"
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(file.uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    } catch (_: Exception) { }
}

private fun walkSize(file: DocumentFile): Long =
    if (file.isDirectory) file.listFiles().sumOf { walkSize(it) } else file.length()

private fun formatSize(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format("%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024) return String.format("%.1f MB", mb)
    return String.format("%.2f GB", mb / 1024.0)
}
