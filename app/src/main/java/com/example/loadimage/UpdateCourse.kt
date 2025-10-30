package com.example.firebaseproject

import android.os.Bundle
import android.content.Context
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore

// Opt-in để dùng TopAppBar (Material3 experimental)
@OptIn(ExperimentalMaterial3Api::class)
class UpdateCourse : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val courseID = intent.getStringExtra("courseID")
        val name = intent.getStringExtra("courseName")
        val duration = intent.getStringExtra("courseDuration")
        val description = intent.getStringExtra("courseDescription")

        setContent {
            MaterialTheme {
                Scaffold(
                    topBar = { TopAppBar(title = { Text("Cập nhật khóa học") }) }
                ) { inner ->
                    Box(modifier = Modifier.padding(inner)) {
                        UpdateUI(LocalContext.current, courseID, name, duration, description)
                    }
                }
            }
        }
    }
}

@Composable
fun UpdateUI(context: Context, id: String?, name: String?, duration: String?, description: String?) {
    var courseName by remember { mutableStateOf(name ?: "") }
    var courseDuration by remember { mutableStateOf(duration ?: "") }
    var courseDescription by remember { mutableStateOf(description ?: "") }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)
    ) {
        OutlinedTextField(
            value = courseName,
            onValueChange = { courseName = it },
            label = { Text("Tên") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = courseDuration,
            onValueChange = { courseDuration = it },
            label = { Text("Thời lượng") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = courseDescription,
            onValueChange = { courseDescription = it },
            label = { Text("Mô tả") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            if (id != null) {
                val db = FirebaseFirestore.getInstance()
                val updated = Course(id, courseName, courseDuration, courseDescription)
                db.collection("Courses").document(id).set(updated)
                    .addOnSuccessListener {
                        Toast.makeText(context, "Cập nhật thành công", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, "Cập nhật thất bại", Toast.LENGTH_SHORT).show()
                    }
            } else {
                Toast.makeText(context, "ID khóa học không tồn tại", Toast.LENGTH_SHORT).show()
            }
        }) {
            Text("Cập nhật")
        }
    }
}
