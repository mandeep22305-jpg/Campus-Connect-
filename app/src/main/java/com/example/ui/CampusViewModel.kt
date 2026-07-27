package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

enum class CampusTab(val label: String, val iconName: String) {
    OVERVIEW("Overview", "Dashboard"),
    ATTENDANCE("Attendance", "Analytics"),
    NOTES("Notes", "Book"),
    ASSIGNMENTS("Assignments", "Task"),
    TIMETABLE("Timetable", "Schedule"),
    PROFILE("Profile", "Person"),
    AI_HELPER("AI Assistant", "AutoAwesome")
}

class CampusViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CampusRepository

    init {
        val database = CampusDatabase.getDatabase(application)
        repository = CampusRepository(database)
        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()
        }
    }

    // UI States
    private val _selectedTab = MutableStateFlow(CampusTab.OVERVIEW)
    val selectedTab: StateFlow<CampusTab> = _selectedTab.asStateFlow()

    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(true)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    // Data Flows from Room Repository
    val studentProfile: StateFlow<StudentProfile?> = repository.studentProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val attendanceList: StateFlow<List<AttendanceItem>> = repository.attendanceList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notesList: StateFlow<List<NoteItem>> = repository.notesList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val assignmentList: StateFlow<List<AssignmentItem>> = repository.assignmentList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val timetableList: StateFlow<List<TimetableSlot>> = repository.timetableList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Assistant state
    private val _aiResponse = MutableStateFlow<String>("")
    val aiResponse: StateFlow<String> = _aiResponse.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    fun selectTab(tab: CampusTab) {
        _selectedTab.value = tab
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun loginUser(email: String, name: String) {
        viewModelScope.launch {
            val current = studentProfile.value ?: StudentProfile()
            repository.updateProfile(current.copy(email = email, name = name))
            _isLoggedIn.value = true
        }
    }

    fun logout() {
        _isLoggedIn.value = false
    }

    fun markAttendance(item: AttendanceItem, isPresent: Boolean) {
        viewModelScope.launch {
            repository.markAttendance(item, if (isPresent) 1 else 0)
        }
    }

    fun addNote(title: String, subject: String) {
        viewModelScope.launch {
            repository.addNote(title, subject)
        }
    }

    fun toggleNoteDownload(note: NoteItem) {
        viewModelScope.launch {
            repository.toggleNoteDownloaded(note)
        }
    }

    fun addAssignment(title: String, subject: String, dueDate: String, priority: String) {
        viewModelScope.launch {
            repository.addAssignment(title, subject, dueDate, priority)
        }
    }

    fun toggleAssignmentCompleted(assignment: AssignmentItem) {
        viewModelScope.launch {
            repository.toggleAssignmentCompleted(assignment)
        }
    }

    fun deleteAssignment(assignment: AssignmentItem) {
        viewModelScope.launch {
            repository.deleteAssignment(assignment)
        }
    }

    fun updateProfile(name: String, email: String, dept: String, semester: String) {
        viewModelScope.launch {
            val current = studentProfile.value ?: StudentProfile()
            repository.updateProfile(current.copy(name = name, email = email, department = dept, semester = semester))
        }
    }

    fun askGeminiAi(prompt: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            _aiResponse.value = ""
            val result = withContext(Dispatchers.IO) {
                callGeminiApiRest(prompt)
            }
            _aiResponse.value = result
            _isAiLoading.value = false
        }
    }

    private fun callGeminiApiRest(userPrompt: String): String {
        return try {
            val apiKey = com.example.BuildConfig.GEMINI_API_KEY
            if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                return "AI Assistant Demo Note:\nConfigure your GEMINI_API_KEY in the AI Studio Secrets panel to perform live AI study advice!\n\nHere is an instant AI recommendation based on your prompt:\n\"For ${userPrompt.take(30)}..., break down complex concepts into visual mindmaps, solve previous exam questions, and maintain consistent daily 25-minute Pomodoro study sprints.\""
            }

            val urlString = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.connectTimeout = 30000
            connection.readTimeout = 30000
            connection.doOutput = true

            val jsonBody = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", "You are CampusConnect AI Study Buddy. Give clear, concise, highly structured academic advice for a college student: $userPrompt")
                            })
                        })
                    })
                })
            }

            connection.outputStream.use { os ->
                os.write(jsonBody.toString().toByteArray())
            }

            if (connection.responseCode == 200) {
                val responseString = connection.inputStream.bufferedReader().use { it.readText() }
                val root = JSONObject(responseString)
                val candidates = root.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val parts = candidates.getJSONObject(0)
                        .optJSONObject("content")
                        ?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        return parts.getJSONObject(0).optString("text", "No text generated.")
                    }
                }
                "Response parsed successfully, but no content text was found."
            } else {
                "API Request returned code ${connection.responseCode}. Please check your API Key settings."
            }
        } catch (e: Exception) {
            "Error contacting Gemini AI: ${e.localizedMessage ?: e.message}"
        }
    }
}
