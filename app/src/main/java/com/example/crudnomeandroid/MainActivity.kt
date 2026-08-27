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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.lifecycle.ViewModel

// --- VIEWMODEL: Gerencia as regras de negócio e estado ---
class NomesViewModel : ViewModel() {
    var textoDigitado by mutableStateOf("")
        private set

    val listaDeNomes = mutableStateListOf<String>()

    var indiceSelecionado by mutableIntStateOf(-1)
        private set

    fun atualizarTexto(novoTexto: String) {
        textoDigitado = novoTexto
    }

    fun selecionarNome(index: Int) {
        indiceSelecionado = index
        textoDigitado = listaDeNomes[index]
    }

    fun limparSelecao() {
        indiceSelecionado = -1
        textoDigitado = ""
    }

    fun adicionarNome(): Boolean {
        val nome = textoDigitado.trim()
        if (nome.isNotEmpty() && indiceSelecionado == -1) {
            listaDeNomes.add(nome)
            limparSelecao()
            return true
        }
        return false
    }

    fun editarNome(): Boolean {
        val nome = textoDigitado.trim()
        if (indiceSelecionado != -1 && nome.isNotEmpty()) {
            listaDeNomes[indiceSelecionado] = nome
            limparSelecao()
            return true
        }
        return false
    }

    fun excluirNome(): Boolean {
        if (indiceSelecionado != -1) {
            listaDeNomes.removeAt(indiceSelecionado)
            limparSelecao()
            return true
        }
        return false
    }
}

// --- ACTIVITY PRINCIPAL ---
class MainActivity : ComponentActivity() {
    private val viewModel: NomesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFBB86FC),
                    background = Color(0xFF121212),
                    surface = Color(0xFF121212),
                    onPrimary = Color.Black,
                    onBackground = Color.White,
                    onSurface = Color.White
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TelaDeGerenciamentoDeNomes(viewModel)
                }
            }
        }
    }
}

// --- INTERFACE DE USUÁRIO (COMPOSE) ---
@Composable
fun TelaDeGerenciamentoDeNomes(viewModel: NomesViewModel) {
    val contexto = LocalContext.current
    val gerenciadorDeFoco = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = viewModel.textoDigitado,
            onValueChange = { viewModel.atualizarTexto(it) },
            label = { Text("Digite um nome...") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    if (viewModel.textoDigitado.trim().isEmpty()) {
                        Toast.makeText(contexto, "Digite um nome válido.", Toast.LENGTH_SHORT).show()
                    } else if (viewModel.indiceSelecionado != -1) {
                        Toast.makeText(contexto, "Cancele a seleção para adicionar.", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.adicionarNome()
                        gerenciadorDeFoco.clearFocus()
                    }
                }
            ) {
                Text("Add")
            }

            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    if (viewModel.editarNome()) {
                        gerenciadorDeFoco.clearFocus()
                        Toast.makeText(contexto, "Nome atualizado!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(contexto, "Selecione um nome na lista.", Toast.LENGTH_SHORT).show()
                    }
                }
            ) {
                Text("Editar")
            }

            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    if (viewModel.excluirNome()) {
                        gerenciadorDeFoco.clearFocus()
                        Toast.makeText(contexto, "Nome excluído!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(contexto, "Selecione um nome na lista.", Toast.LENGTH_SHORT).show()
                    }
                }
            ) {
                Text("Excluir")
            }

            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    viewModel.limparSelecao()
                    gerenciadorDeFoco.clearFocus()
                }
            ) {
                Text("Cancelar")
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 16.dp)
        ) {
            itemsIndexed(viewModel.listaDeNomes) { indice, nomeCadastrado ->
                val corDeFundo = if (indice == viewModel.indiceSelecionado) Color.DarkGray else Color.Transparent

                Text(
                    text = nomeCadastrado,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(corDeFundo)
                        .clickable { viewModel.selecionarNome(indice) }
                        .padding(16.dp),
                    color = Color.White
                )
            }
        }
    }
}
