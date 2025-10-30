package com.example.firebaseproject

import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject

// Cho phép dùng TopAppBar (vì nó là Experimental trong Material3)
@OptIn(ExperimentalMaterial3Api::class)
class CourseDetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Scaffold(
                    topBar = { TopAppBar(title = { Text("Danh sách khóa học") }) }
                ) { inner ->
                    Box(modifier = Modifier.padding(inner)) {
                        CourseListUI(LocalContext.current)
                    }
                }
            }
        }
    }
}

@Composable
fun CourseListUI(context: Context) {
    var courseList by remember { mutableStateOf(listOf<Course>()) }
    val db = FirebaseFirestore.getInstance()

    // Lấy dữ liệu Firestore khi composable được khởi tạo
    LaunchedEffect(Unit) {
        db.collection("Courses").get()
            .addOnSuccessListener { snapshots ->
                val list = snapshots.documents.mapNotNull {
                    it.toObject<Course>()?.apply { courseID = it.id }
                }
                courseList = list
            }
            .addOnFailureListener {
                Toast.makeText(context, "Lấy dữ liệu thất bại", Toast.LENGTH_SHORT).show()
            }
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)
    ) {
        LazyColumn {
            items(courseList) { course ->
                Card(modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = course.courseName ?: "")
                        Text(text = "Thời lượng: ${course.courseDuration ?: ""}")
                        Text(text = course.courseDescription ?: "")
                        Spacer(modifier = Modifier.height(8.dp))
                        Row {
                            Button(onClick = {
                                // mở UpdateCourse activity với dữ liệu
                                val i = Intent(context, UpdateCourse::class.java)
                                i.putExtra("courseName", course.courseName)
                                i.putExtra("courseDuration", course.courseDuration)
                                i.putExtra("courseDescription", course.courseDescription)
                                i.putExtra("courseID", course.courseID)
                                context.startActivity(i)
                            }) {
                                Text("Sửa")
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Button(onClick = {
                                // xóa khóa học
                                FirebaseFirestore.getInstance()
                                    .collection("Courses")
                                    .document(course.courseID ?: "")
                                    .delete()
                                    .addOnSuccessListener {
                                        Toast.makeText(context, "Đã xóa", Toast.LENGTH_SHORT).show()
                                    }
                                    .addOnFailureListener {
                                        Toast.makeText(context, "Xóa thất bại", Toast.LENGTH_SHORT).show()
                                    }
                            }) {
                                Text("Xóa")
                            }
                        }
                    }
                }
            }
        }
    }
}
