package com.example.listadenomes

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel

class ListaNomesViewModel : ViewModel() {

    var nomeAtual by mutableStateOf("")
        private set

    private val _nomes = mutableStateListOf<String>()
    val nomes: List<String>
        get() = _nomes

    var selecionado by mutableIntStateOf(-1)
        private set

    fun mudarNome(valor: String) {
        nomeAtual = valor
    }

    fun escolherNome(posicao: Int) {
        if (posicao in _nomes.indices) {
            selecionado = posicao
            nomeAtual = _nomes[posicao]
        }
    }

    fun cancelar() {
        nomeAtual = ""
        selecionado = -1
    }

    fun adicionar(): Boolean {
        val nome = nomeAtual.trim()

        if (nome.isEmpty() || selecionado >= 0) {
            return false
        }

        _nomes.add(nome)
        cancelar()
        return true
    }

    fun editar(): Boolean {
        val nome = nomeAtual.trim()

        if (selecionado !in _nomes.indices || nome.isEmpty()) {
            return false
        }

        _nomes[selecionado] = nome
        cancelar()
        return true
    }

    fun remover(): Boolean {
        if (selecionado !in _nomes.indices) {
            return false
        }

        _nomes.removeAt(selecionado)
        cancelar()
        return true
    }
}

class MainActivity : ComponentActivity() {

    private val modelo: ListaNomesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFBB86FC),
                    background = Color(0xFF121212),
                    surface = Color(0xFF1E1E1E),
                    onPrimary = Color.Black,
                    onBackground = Color.White,
                    onSurface = Color.White
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    GerenciadorDeNomes(modelo)
                }
            }
        }
    }
}

@Composable
fun GerenciadorDeNomes(modelo: ListaNomesViewModel) {

    val contexto = LocalContext.current
    val foco = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = "Lista de Nomes",
            fontSize = 28.sp,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = modelo.nomeAtual,
            onValueChange = modelo::mudarNome,
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Nome")
            },
            placeholder = {
                Text("Digite um nome")
            },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Button(
                modifier = Modifier.weight(1f),
                onClick = {

                    when {
                        modelo.nomeAtual.trim().isEmpty() -> {
                            Toast.makeText(
                                contexto,
                                "Digite um nome válido.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        modelo.selecionado >= 0 -> {
                            Toast.makeText(
                                contexto,
                                "Cancele a seleção para adicionar.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        modelo.adicionar() -> {
                            foco.clearFocus()
                            Toast.makeText(
                                contexto,
                                "Nome adicionado!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            ) {
                Text("Adicionar")
            }

            Button(
                modifier = Modifier.weight(1f),
                onClick = {

                    if (modelo.editar()) {
                        foco.clearFocus()

                        Toast.makeText(
                            contexto,
                            "Nome atualizado!",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            contexto,
                            "Selecione um nome para editar.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            ) {
                Text("Editar")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Button(
                modifier = Modifier.weight(1f),
                onClick = {

                    if (modelo.remover()) {
                        foco.clearFocus()

                        Toast.makeText(
                            contexto,
                            "Nome excluído!",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            contexto,
                            "Selecione um nome para excluir.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            ) {
                Text("Excluir")
            }

            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    modelo.cancelar()
                    foco.clearFocus()
                }
            ) {
                Text("Cancelar")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Nomes cadastrados",
            fontSize = 20.sp,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            itemsIndexed(modelo.nomes) { posicao, nome ->

                val selecionado = posicao == modelo.selecionado

                Text(
                    text = nome,
                    fontSize = 18.sp,
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (selecionado) {
                                Color(0xFF444444)
                            } else {
                                Color(0xFF242424)
                            }
                        )
                        .clickable {
                            modelo.escolherNome(posicao)
                        }
                        .padding(18.dp)
                )
            }
        }
    }
}
