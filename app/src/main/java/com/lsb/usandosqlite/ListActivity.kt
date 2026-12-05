package com.lsb.usandosqlite

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.SimpleCursorAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.lsb.usandosqlite.adapter.ElementoListaAdapter
import com.lsb.usandosqlite.database.DatabaseHandler
import com.lsb.usandosqlite.databinding.ActivityListBinding
import kotlinx.coroutines.launch

class ListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityListBinding
    private lateinit var banco: DatabaseHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListBinding.inflate(layoutInflater)

        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = DatabaseHandler(this)

        binding.btIncluir.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        binding.searchView.setOnQueryTextListener(object : android.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                lifecycleScope.launch {
                    val registros = banco.search(newText ?: "")
                    val adapter = ElementoListaAdapter(this@ListActivity, registros)
                    binding.lvCadastro.adapter = adapter
                }
                return true
            }
        })
    }

    override fun onStart() {
        super.onStart()
        montarListaInicial()
    }

    private fun montarListaInicial() {

        lifecycleScope.launch {
            val registros = banco.listar()
            val adapter = ElementoListaAdapter(this@ListActivity, registros)
            binding.lvCadastro.adapter = adapter
        }


    }
}