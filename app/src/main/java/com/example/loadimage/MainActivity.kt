package com.example.firebaseproject

import android.os.Bundle
import android.content.Context
import android.widget.Toast
import android.text.TextUtils
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore

// Opt-in cho các API Material3 experimental (ví dụ TopAppBar)
@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Sử dụng Material3 theme (bạn có thể thay bằng theme riêng nếu có)
            MaterialTheme {
                Scaffold(
                    topBar = { TopAppBar(title = { Text("Quản lý khóa học") }) }
                ) { inner ->
                    Box(modifier = Modifier.padding(inner)) {
                        FirebaseUI(LocalContext.current)
                    }
                }
            }
        }
    }
}

@Composable
fun FirebaseUI(context: Context) {
    var courseID by remember { mutableStateOf("") } // có thể random id trước khi thêm
    var courseName by remember { mutableStateOf("") }
    var courseDuration by remember { mutableStateOf("") }
    var courseDescription by remember { mutableStateOf("") }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        OutlinedTextField(
            value = courseName,
            onValueChange = { courseName = it },
            label = { Text("Tên khóa") },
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

        Button(modifier = Modifier.fillMaxWidth(), onClick = {
            if (courseName.isBlank()) {
                Toast.makeText(context, "Vui lòng nhập tên khóa", Toast.LENGTH_SHORT).show()
            } else {
                addDataToFirebase(courseID, courseName, courseDuration, courseDescription, context)
            }
        }) {
            Text("Thêm dữ liệu")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(modifier = Modifier.fillMaxWidth(), onClick = {
            // chuyển sang màn xem danh sách (CourseDetailsActivity)
            context.startActivity(android.content.Intent(context, CourseDetailsActivity::class.java))
        }) {
            Text("Xem khóa học")
        }
    }
}

fun addDataToFirebase(courseID: String, courseName: String, courseDuration: String, courseDescription: String, context: Context) {
    val db = FirebaseFirestore.getInstance()
    val dbCourses: CollectionReference = db.collection("Courses")
    val courses = Course(courseID, courseName, courseDuration, courseDescription)
    dbCourses.add(courses)
        .addOnSuccessListener {
            Toast.makeText(context, "Đã thêm khóa học", Toast.LENGTH_SHORT).show()
        }
        .addOnFailureListener { e ->
            Toast.makeText(context, "Thêm thất bại: ${e.message}", Toast.LENGTH_LONG).show()
        }
}
