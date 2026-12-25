package work.duolucky.simplewords.android

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import work.duolucky.simplewords.android.databinding.ActivityAddWordBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import work.duolucky.simplewords.android.dialog.LoadingDialog

class AddWordActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddWordBinding
    private var fbFS = Firebase.firestore
    private var userID = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddWordBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        log("Activity Started.")
        fbFS = Firebase.firestore
        userID = FirebaseAuth.getInstance().currentUser?.uid.toString()

        binding.activityAddWordSaveBtn.setOnClickListener {
            if (binding.activityAddWordTypeRadioBtnWord.isChecked) {
                saveWord()
            } else if (binding.activityAddWordTypeRadioBtnWordlist.isChecked) {
                createWordlist()
            } else if (binding.activityAddWordTypeRadioBtnWordUpdate.isChecked) {
                updateWord()
            } else {
                Toast.makeText(
                    this,
                    "未選擇新增類別",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    //to upload word to cloud
    fun saveWord() {
        var wordID = binding.activityAddWordWordIDInput.editText?.text.toString()
        val word = binding.activityAddWordWordInput.editText?.text.toString()
        val wordPronunciation = binding.activityAddWordWordPronunciationInput.editText?.text.toString()
        val translate = binding.activityAddWordTranslateInput.editText?.text.toString()
        val dir = binding.activityAddWordDirInput.editText?.text.toString()
        val category = binding.activityAddWordCategoryInput.editText?.text.toString()
        val wordlistID = binding.activityAddWordWordlistIDInput.editText?.text.toString()

        //show Loading Dialog
        var loadingDL = LoadingDialog(
            this,
            "檢查中...")
        loadingDL.show()

        lifecycleScope.launch {
            //Get dir
            var clDir = fbCDB
                .child("menu-private")
                .child(userID)
                .child(wordlistID)
                .child("wordMenu")
            var caDirN = ""
            val dirLength = dir.length
            val count = dir.count { it == '/' }
            var nowC = 0.toInt()
            dir.forEachIndexed { index, ch -> //逐字搜尋
                if (ch != '/' && index != dirLength - 1) {
                    //因為這不是'/'，所以把這個字元放進dir裡
                    caDirN += ch
                } else {
                    //搜尋到'/'或者是最後一個字元了，所以建立一個Dir到雲端資料庫
                    log("before count: $count, nowCount: $nowC, if same: ${count==nowC}.")
                    nowC += 1
                    clDir = clDir.child(caDirN)
                    lifecycleScope.launch {
                        clDir
                            .child("type")
                            .setValue(if (count == nowC) {
                                log("type is set 'word'.")
                                "word"
                            } else {
                                log("type is set 'dir'.")
                                "dir"
                            })
                            .await()
                    }
                    caDirN = ""
                    log("after count: $count, nowCount: $nowC, if same: ${count == nowC}.")
                }
            }

            //set WordID
            if (wordID != "") {
                val checkIsIn = fbFS
                    .collection("Words")
                    .document(wordID)
                    .get().await()
                log("wordID: $wordID")
                if (!checkIsIn.exists()) {
                    withContext(Dispatchers.Main) {
                        loadingDL.dismiss()

                        Toast.makeText(
                            this@AddWordActivity,
                            "找不到這個單字ID",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    return@launch
                }
            } else {
                //update loadingDialog Text
                withContext(Dispatchers.Main) {
                    loadingDL.dismiss()
                    loadingDL = LoadingDialog(
                        this@AddWordActivity,
                        "上傳中..."
                    )
                    loadingDL.show()
                }

                val timeStamp = System.currentTimeMillis()
                val uidBack5 = userID.takeLast(5)
                wordID = "$uidBack5-$timeStamp"
                //write word to Firestore
                fbFS
                    .collection("Words")
                    .document(wordID)
                    .set(
                        hashMapOf(
                            "word" to word,
                            "pronunciation" to wordPronunciation,
                            "tl" to translate,
                            "category" to category,
                            "addUser" to userID
                        )
                    ).await()
            }

            //write word dir to realtime database
            //get this dir all amount
            val amount = clDir.get().await().childrenCount
            //write
            clDir
                .child("$amount")
                .setValue(wordID).await()

            //update UI
            withContext(Dispatchers.Main) {
                binding.activityAddWordWordIDInput.editText?.setText("")
                binding.activityAddWordWordInput.editText?.setText("")
                binding.activityAddWordWordPronunciationInput.editText?.setText("")
                binding.activityAddWordTranslateInput.editText?.setText("")

                loadingDL.dismiss()

                Toast.makeText(
                    this@AddWordActivity,
                    "單字新增成功",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun updateWord() {
        var loadingDL = LoadingDialog(
            this,
            "檢查中..."
        )
        loadingDL.show()

        lifecycleScope.launch {
            val wordID = binding.activityAddWordWordIDInput.editText?.text.toString()
            val word = binding.activityAddWordWordInput.editText?.text.toString()
            val wordPronunciation = binding.activityAddWordWordPronunciationInput.editText?.text.toString()
            val translate = binding.activityAddWordTranslateInput.editText?.text.toString()
            val category = binding.activityAddWordCategoryInput.editText?.text.toString()

            //check word is in
            val checkIsIn = fbFS
                .collection("Words")
                .document(wordID)
                .get().await()
            log("wordID: $wordID")
            if (!checkIsIn.exists()) {
                withContext(Dispatchers.Main) {
                    loadingDL.dismiss()

                    Toast.makeText(
                        this@AddWordActivity,
                        "找不到這個單字ID",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                return@launch
            }

            //check word add user if correct
            val addUserID = checkIsIn.getString("addUser") ?: ""
            if (addUserID != userID) {
                withContext(Dispatchers.Main) {
                    loadingDL.dismiss()

                    Toast.makeText(
                        this@AddWordActivity,
                        "你不是這個單字的新增者",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            //update word
            //update loadingDialog Text
            withContext(Dispatchers.Main) {
                loadingDL.dismiss()
                loadingDL = LoadingDialog(
                    this@AddWordActivity,
                    "上傳中..."
                )
                loadingDL.show()
            }

            //write word to Firestore
            val updateItem = mutableMapOf<String, Any>()
            if (word != "") {
                updateItem["word"] = word
            }
            if (wordPronunciation != "") {
                updateItem["pronunciation"] = wordPronunciation
            }
            if (translate != "") {
                updateItem["tl"] = translate
            }
            if (category != "") {
                updateItem["category"]
            }
            if (updateItem.isNotEmpty()) {
                withContext(Dispatchers.Main) {
                    loadingDL.dismiss()
                    loadingDL = LoadingDialog(
                        this@AddWordActivity,
                        "上傳中..."
                    )
                    loadingDL.show()
                }

                fbFS
                    .collection("Words")
                    .document(wordID)
                    .update(updateItem).await()

                withContext(Dispatchers.Main) {
                    binding.activityAddWordWordIDInput.editText?.setText("")
                    binding.activityAddWordWordInput.editText?.setText("")
                    binding.activityAddWordWordPronunciationInput.editText?.setText("")
                    binding.activityAddWordTranslateInput.editText?.setText("")
                    binding.activityAddWordCategoryInput.editText?.setText("")

                    loadingDL.dismiss()

                    Toast.makeText(
                        this@AddWordActivity,
                        "單字更新成功",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                loadingDL.dismiss()

                Toast.makeText(
                    this@AddWordActivity,
                    "沒有需更新的項目",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    //create a new wordlist to cloud
    fun createWordlist() {
        val wordlistName = binding.activityAddWordWordlistNameInput.editText?.text.toString()

        //set WordlistID
        val timeStampSnapshot = System.currentTimeMillis().toString()
        val timeStamp = (timeStampSnapshot.indices step 2)
            .map { timeStampSnapshot[it] }
            .joinToString("")
        val uidBack5 = userID.takeLast(5)
        val wordlistID = "wl-$uidBack5-$timeStamp"

        lifecycleScope.launch {
            //write to Realtime Database
            fbCDB
                .child("menu-private")
                .child(userID)
                .child(wordlistID)
                .child("displayName")
                .setValue(wordlistName).await()

            //update UI
            withContext(Dispatchers.Main) {
                binding.activityAddWordWordlistNameInput.editText?.setText("")
                binding.activityAddWordTypeRadioBtnWordlist.isChecked = false
                binding.activityAddWordTypeRadioBtnWord.isChecked = true
                binding.activityAddWordWordlistIDInput.editText?.setText(wordlistID)

                Toast.makeText(
                    this@AddWordActivity,
                    "單字集新增成功",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun log(msg: String) {
        Log.d("CustomLog-AddWordActivity.kt", msg)
    }
}