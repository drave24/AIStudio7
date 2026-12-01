package com.aistudio7.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val Bg = Color(0xFF10101A)
private val Panel = Color(0xFF1C1C2B)
private val Purple = Color(0xFF9B7BFF)
private val Muted = Color(0xFFB8B8C8)

 data class StudioProject(val title: String, val category: String, var script: String = "", var approved: Boolean = false, var tasks: Int = 0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StudioApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioApp() {
    var tab by remember { mutableStateOf("Home") }
    val staff = remember { mutableStateListOf("Research Director", "Script Master", "Video Director", "Audio Director", "Creative Designer", "Quality Manager", "Publishing Director") }
    val projects = remember { mutableStateListOf(StudioProject("How AI Will Change the World in the Next 10 Years", "Technology")) }
    var selected by remember { mutableStateOf<StudioProject?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("Technology") }
    var renameIndex by remember { mutableIntStateOf(-1) }
    var renameText by remember { mutableStateOf("") }

    MaterialTheme(colorScheme = darkColorScheme(primary = Purple, background = Bg, surface = Panel)) {
        Scaffold(containerColor = Bg, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("Home", "AI Staff", "Studio", "Approvals").forEach { item ->
                    NavigationBarItem(selected = tab == item, onClick = { tab = item }, icon = { Text(when(item){"Home"->"⌂";"AI Staff"->"◎";"Studio"->"▣";else->"✓"}, color = if(tab==item) Purple else Muted) }, label = { Text(item) })
                }
            }
        }) { pad ->
            Column(Modifier.fillMaxSize().padding(pad).padding(18.dp)) {
                Text("AI STUDIO 7", color = Purple, fontWeight = FontWeight.Bold)
                Text(when(tab){"Home"->"Your AI production company";"AI Staff"->"Meet your seven AI employees";"Studio"->"Production Studio";else->"Review before publishing"}, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                when(tab) {
                    "Home" -> {
                        PanelCard {
                            Text("Welcome back", color = Color.White, style = MaterialTheme.typography.titleLarge)
                            Text("Create content, coordinate your team, and approve every release.", color = Muted)
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = { tab = "Studio" }, modifier = Modifier.fillMaxWidth()) { Text("Open Production Studio") }
                        }
                        Spacer(Modifier.height(14.dp))
                        Text("Your projects", color = Color.White, fontWeight = FontWeight.Bold)
                        projects.forEach { p -> ProjectRow(p) { selected = p } }
                    }
                    "AI Staff" -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(staff.indices.toList()) { i ->
                            PanelCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Employee ${i+1}", color = Purple)
                                        Text(staff[i], color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(onClick = { renameIndex = i; renameText = staff[i] }) { Text("Rename") }
                                }
                                Text(listOf("Find topics and useful sources", "Write scripts and storyboards", "Plan scenes and editing", "Plan narration and sound", "Create titles and visual ideas", "Check accuracy and quality", "Prepare approved publishing steps")[i], color = Muted)
                            }
                        }
                    }
                    "Studio" -> {
                        Button(onClick = { showCreate = true }, modifier = Modifier.fillMaxWidth()) { Text("＋  Start a project") }
                        Spacer(Modifier.height(12.dp))
                        if (projects.isEmpty()) Text("No projects yet. Start your first project.", color = Muted)
                        projects.forEach { p -> ProjectRow(p) { selected = p } }
                        Text("Tip: Tap a project card to open its production workspace.", color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                    else -> {
                        if (projects.none { it.script.isNotBlank() }) Text("No scripts are waiting for approval yet. Create a script in Studio first.", color = Muted)
                        projects.filter { it.script.isNotBlank() }.forEach { p ->
                            PanelCard {
                                Text(p.title, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(if (p.approved) "Approved — publishing still requires a separate connection" else "Waiting for your approval", color = if(p.approved) Color(0xFF8BE0A5) else Muted)
                                Button(onClick = { selected = p }, modifier = Modifier.fillMaxWidth()) { Text("Review project") }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) AlertDialog(onDismissRequest = { showCreate = false }, title = { Text("Create a project") }, text = {
        Column {
            OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text("Project topic") })
            Spacer(Modifier.height(8.dp))
            Text("Category", color = Muted)
            var expanded by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(onClick = { expanded = true }) { Text(newCategory) }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    listOf("Technology", "Education", "Entertainment", "News", "Travel", "Business", "Other").forEach { c -> DropdownMenuItem(text = { Text(c) }, onClick = { newCategory = c; expanded = false }) }
                }
            }
        }
    }, confirmButton = { TextButton(onClick = { if(newTitle.isNotBlank()) { projects.add(StudioProject(newTitle.trim(), newCategory)); newTitle = ""; showCreate = false } }) { Text("Create") } }, dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } })

    if (renameIndex >= 0) AlertDialog(onDismissRequest = { renameIndex = -1 }, title = { Text("Rename employee") }, text = { OutlinedTextField(value = renameText, onValueChange = { renameText = it }, label = { Text("Employee name") }) }, confirmButton = { TextButton(onClick = { if(renameText.isNotBlank()) staff[renameIndex] = renameText.trim(); renameIndex = -1 }) { Text("Save") } }, dismissButton = { TextButton(onClick = { renameIndex = -1 }) { Text("Cancel") } })

    selected?.let { p ->
        AlertDialog(onDismissRequest = { selected = null }, title = { Text(p.title) }, text = {
            Column(Modifier.heightIn(max = 440.dp)) {
                Text("Category: ${p.category}", color = Muted)
                Spacer(Modifier.height(8.dp))
                Text("Production tasks", fontWeight = FontWeight.Bold)
                listOf("Research Director: find key facts and sources", "Script Master: write the video script", "Video Director: plan scenes", "Audio Director: plan voice and sound", "Creative Designer: suggest title and thumbnail", "Quality Manager: review the content", "Publishing Director: prepare release checklist").forEach { Text("• $it", color = Muted, style = MaterialTheme.typography.bodySmall) }
                Spacer(Modifier.height(12.dp))
                Text("Script", fontWeight = FontWeight.Bold)
                Text(if(p.script.isBlank()) "No script created yet." else p.script, color = Muted, style = MaterialTheme.typography.bodySmall)
                if(p.approved) Text("Status: Approved by you. This app does not publish to social platforms yet.", color = Color(0xFF8BE0A5))
            }
        }, confirmButton = {
            Column {
                TextButton(onClick = { p.script = makeOfflineScript(p.title, p.category); p.approved = false }) { Text("Create free sample script") }
                TextButton(onClick = { if(p.script.isNotBlank()) p.approved = true }) { Text("Approve script") }
                TextButton(onClick = { selected = null }) { Text("Close") }
            }
        })
    }
}


@Composable
private fun PanelCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().then(modifier)
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }

}

@Composable
private fun ProjectRow(
    project: StudioProject,
    onClick: () -> Unit
) {
    PanelCard(modifier = Modifier.clickable { onClick() }) {
        Text(
            project.category.uppercase(),
            color = Purple,
            style = MaterialTheme.typography.labelSmall
        )
        Text(
            project.title,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            if (project.script.isBlank()) "Project created · Tap to open"
            else if (project.approved) "Script approved"
            else "Script ready for review",
            color = Muted,
            style = MaterialTheme.typography.bodySmall
        )
    }

}

private fun makeOfflineScript(topic: String, category: String): String = """
TITLE: $topic
CATEGORY: $category

HOOK (first 5 seconds)
What if the way we live, work, and learn changes more than we ever expected?

INTRODUCTION
In this video, we explore $topic. We will look at the opportunities, the challenges, and the questions everyone should consider.

MAIN SECTION 1 — WHAT IS CHANGING?
Explain the topic in simple language. Introduce three important developments and give a clear, everyday example for each one.

MAIN SECTION 2 — WHY IT MATTERS
Describe how these developments could affect families, workers, students, and businesses. Separate confirmed facts from predictions and verify facts before publishing.

MAIN SECTION 3 — OPPORTUNITIES AND RISKS
Show the possible benefits, the limitations, and the risks. Include more than one point of view.

CONCLUSION
The future is not decided for us. The choices people make today will help shape what happens next.

CALL TO ACTION
What do you think? Share your thoughts and follow for more useful explainers.

PRODUCTION NOTE
This is an editable starter template, not AI-generated research. Verify every factual claim and add trusted sources before publishing.
""".trimIndent()
