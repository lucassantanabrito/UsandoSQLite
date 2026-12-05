package com.lsb.usandosqlite.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.lsb.usandosqlite.entity.Cadastro
import kotlinx.coroutines.tasks.await

class DatabaseHandler(context: Context) {

    private val banco = Firebase.firestore

    suspend fun inserir( cadastro: Cadastro) {

        val registro = hashMapOf(
            "nome" to cadastro.nome,
            "telefone" to cadastro.telefone
        )

        banco.collection("cadastro")
            .document(cadastro.id.toString())
            .set(registro)
            .await()

    }

    suspend fun alterar( cadastro: Cadastro ) {
        val registro = hashMapOf(
            "nome" to cadastro.nome,
            "telefone" to cadastro.telefone
        )

        banco.collection("cadastro")
            .document(cadastro.id.toString())
            .set(registro)
            .await()
    }

    suspend fun excluir( id: Int ) {
        banco.collection("cadastro")
            .document(id.toString())
            .delete()
            .await()
    }

    suspend fun pesquisar( id: Int ): Cadastro? {
        val document = banco.collection("cadastro")
            .document(id.toString())
            .get()
            .await()

        if (document.exists()) {
            return Cadastro(
                document.id.toInt(),
                document.data?.get("nome").toString(),
                document.data?.get("telefone").toString()
            )
        } else {
            return null
        }
    }


    suspend fun listar(): MutableList<Cadastro> {
        val documents = banco.collection("cadastro")
            .get()
            .await()

        val registros = mutableListOf<Cadastro>()

        for (document in documents) {
            val cadastro = Cadastro(
                document.id.toInt(),
                document.data?.get("nome").toString(),
                document.data?.get("telefone").toString()
            )
            registros.add(cadastro)
        }

        return registros
    }

    suspend fun search(nomeQuery: String): MutableList<Cadastro> {
        val documents = banco.collection("cadastro")
            .get()
            .await()

        val registros = mutableListOf<Cadastro>()

        for (document in documents) {
            val nome = document.data?.get("nome")?.toString() ?: ""
            if (nome.contains(nomeQuery, ignoreCase = true)) {
                val cadastro = Cadastro(
                    document.id.toInt(),
                    nome,
                    document.data?.get("telefone")?.toString() ?: ""
                )
                registros.add(cadastro)
            }
        }

        return registros
    }
}