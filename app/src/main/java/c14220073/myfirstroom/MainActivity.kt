package c14220073.myfirstroom

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import c14220073.myfirstroom.database.Note
import c14220073.myfirstroom.database.NoteRoomDatabase
import c14220073.myfirstroom.databinding.ActivityMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var DB: NoteRoomDatabase
    private lateinit var adapterN: adapterNote
    private var arNote: MutableList<Note> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        DB = NoteRoomDatabase.getDatabase(this)

        adapterN = adapterNote(mutableListOf())
        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapterN

        adapterN.setOnItemClickListener(object : adapterNote.OnItemClickCallback {
            override fun delData(note: Note) {
                CoroutineScope(Dispatchers.IO).launch {
                    DB.noteDao().delete(note)
                    val updatedList = DB.noteDao().selectAll()
                    Log.d("data ROOM", updatedList.toString())
                    withContext(Dispatchers.Main) {
                        arNote = updatedList
                        adapterN.isiData(arNote)
                    }
                }
            }
        })

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, TambahData::class.java))
        }

        binding.etSearch.doOnTextChanged { text, _, _, _ ->
            val filter = text?.toString().orEmpty().trim()
            val hasilFilter = if (filter.isEmpty()) {
                arNote
            } else {
                arNote.filter { item ->
                    item.judul.orEmpty().contains(filter, ignoreCase = true) ||
                            item.deskripsi.orEmpty().contains(filter, ignoreCase = true)
                }
            }
            adapterN.isiData(hasilFilter)
        }
    }

    override fun onStart() {
        super.onStart()
        CoroutineScope(Dispatchers.IO).launch {
            val loadedNotes = DB.noteDao().selectAll()
            Log.d("data ROOM", loadedNotes.toString())
            withContext(Dispatchers.Main) {
                arNote = loadedNotes
                adapterN.isiData(arNote)
            }
        }
    }
}