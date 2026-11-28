package com.lsb.usandosqlite

import android.content.ContentValues
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.lsb.usandosqlite.database.DatabaseHandler
import com.lsb.usandosqlite.databinding.ActivityMainBinding
import com.lsb.usandosqlite.entity.Cadastro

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

        banco = DatabaseHandler.getInstance(this)

        binding.etCod.setText(intent.getIntExtra("id",0).toString())
        binding.etNome.setText(intent.getStringExtra("nome"))
        binding.etTelefone.setText(intent.getStringExtra("telefone"))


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

    fun btIncluirOnClick() {
        val cadastro = Cadastro(
            0,
            binding.etNome.text.toString(),
            binding.etTelefone.text.toString()
        )

        banco.inserir(cadastro)

        Toast.makeText(this, "Sucesso", Toast.LENGTH_SHORT).show()
    }

    fun btAlterarOnClick() {
        val cadastro = Cadastro(
            binding.etCod.text.toString().toInt(),
            binding.etNome.text.toString(),
            binding.etTelefone.text.toString()
        )

        banco.alterar(  cadastro )

        Toast.makeText( this, "Sucesso", Toast.LENGTH_SHORT ).show()
        finish()

    }

    fun btExcluirOnClick() {
        banco.excluir(binding.etCod.text.toString().toInt())

        Toast.makeText( this, "Sucesso", Toast.LENGTH_SHORT ).show()
    }

    fun btPesquisarOnClick() {

        val cadastro = banco.pesquisar(binding.etCod.text.toString().toInt())

        if( cadastro != null ) {
            binding.etNome.setText( cadastro.nome )
            binding.etTelefone.setText( cadastro.telefone )
        } else {
            Toast.makeText( this, "Registro não encontrado", Toast.LENGTH_SHORT ).show()
        }

    }

    fun btListarOnClick() {
        /*val registros = banco.listar()

        val saida = StringBuilder()

        registros.forEach { cadastro ->
            saida.append(cadastro.nome)
            saida.append(" - ")
            saida.append(cadastro.telefone)
            saida.append("\n")
        }

        Toast.makeText(
            this,
            saida.toString(),
            Toast.LENGTH_SHORT
        ).show()*/

        val intent = Intent(this, ListActivity::class.java)
        startActivity(intent)

    }
}