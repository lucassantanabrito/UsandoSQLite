package com.lsb.usandosqlite

import android.content.ContentValues
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.MainThread
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.lsb.usandosqlite.database.DatabaseHandler
import com.lsb.usandosqlite.databinding.ActivityMainBinding
import com.lsb.usandosqlite.entity.Cadastro
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var banco: DatabaseHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)

        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = DatabaseHandler(this)

        if (intent.getIntExtra( "id", 0 ) != 0) {
            binding.etCod.setText(intent.getIntExtra("id", 0).toString())
            binding.etNome.setText(intent.getStringExtra("nome"))
            binding.etTelefone.setText(intent.getStringExtra("telefone"))
        } else {
            binding.btExcluir.visibility = View.GONE
            binding.btPesquisar.visibility = View.GONE
        }


        binding.btAlterar.setOnClickListener {
            btAlterarOnClick()
        }
        binding.btExcluir.setOnClickListener {
            btExcluirOnClick()
        }
        binding.btPesquisar.setOnClickListener {
            btPesquisarOnClick()
        }


    }


    fun btAlterarOnClick() {
        if (binding.etCod.text.toString().isEmpty()) {
            val cadastro = Cadastro(
                0,
                binding.etNome.text.toString(),
                binding.etTelefone.text.toString()
            )
            lifecycleScope.launch {
                banco.inserir(cadastro)
            }


        } else {
            val cadastro = Cadastro(
                binding.etCod.text.toString().toInt(),
                binding.etNome.text.toString(),
                binding.etTelefone.text.toString()
            )

            lifecycleScope.launch {
                banco.alterar(cadastro)
            }


        }

        Toast.makeText( this, "Sucesso", Toast.LENGTH_SHORT ).show()
        finish()

    }

    fun btExcluirOnClick() {
        lifecycleScope.launch {
            banco.excluir(binding.etCod.text.toString().toInt())
        }

        Toast.makeText( this, "Sucesso", Toast.LENGTH_SHORT ).show()
        finish()
    }

    fun btPesquisarOnClick() {
        val dialog = criarDialog()
        dialog.show()
    }

    private fun criarDialog(): AlertDialog.Builder {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Digite o códigio para pesquisa")
        val etCodPesquisa = EditText(this)
        builder.setView(etCodPesquisa)
        builder.setMessage("Deseja pesquisar?")
        builder.setCancelable(false)
        builder.setNegativeButton("Fechar", null)
        builder.setPositiveButton("Pesquisar") { dialog, which ->
            pesquisar(etCodPesquisa)
        }

        return builder
    }

    private fun pesquisar(etCodPesquisa: EditText) {

        lifecycleScope.launch {
           val cadastro = banco.pesquisar(etCodPesquisa.text.toString().toInt())

            if( cadastro != null ) {
                binding.etCod.setText(etCodPesquisa.text.toString())
                binding.etNome.setText( cadastro.nome )
                binding.etTelefone.setText( cadastro.telefone )
            } else {
                Toast.makeText(this@MainActivity, "Registro não encontrado", Toast.LENGTH_SHORT ).show()
            }
        }
    }
}