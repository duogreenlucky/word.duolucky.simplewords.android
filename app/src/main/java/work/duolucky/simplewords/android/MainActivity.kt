package work.duolucky.simplewords.android

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import work.duolucky.simplewords.android.R
import work.duolucky.simplewords.android.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        log("Activity Started.")

        checkLoginStatus()
    }

    fun checkLoginStatus() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            log("Can't find user.")
            Intent(this, LoginActivity::class.java).also {
                startActivity(it)
            }
        } else {
            initialize()
        }
    }

    fun initialize() {
        initializeBtn()
        initMenu()
    }

    fun initializeBtn() {
        binding.activityMainAddButton.setOnClickListener {
            Intent(this, AddWordActivity::class.java).also {
                startActivity(it)
            }
        }
    }

    fun initMenu() {
        val menuList = mutableListOf<String>()
        lifecycleScope.launch {
            val menuLocal = fbCDB
                .child("menu")
                .get().await()

            menuLocal.children.forEach { child ->
                menuList.add(child.key.toString())
            }

            withContext(Dispatchers.Main) {
                binding.activityMainMenuRecyclerView.adapter = TextAdapter(
                    menuList
                ) { text ->
                    log("Click: $text")
                }
            }
        }
    }

    fun log(msg: String) {
        Log.d("CustomLog-MainActivity.kt", msg)
    }
}