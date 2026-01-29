package com.example.countryfinder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CountryApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun CountryApp(){
    val services = remember {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://countries-api-abhishek.vercel.app/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        retrofit.create(CountryService::class.java)
    }

    var countryDataResponse by remember { mutableStateOf<Data?>(null) }
    var errorDataResponse by remember { mutableStateOf<String?>(null) }

    var searchQuery by remember {mutableStateOf("")}
    val coroutineScope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Поиск стран", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {

            OutlinedTextField(value = searchQuery, onValueChange = { newValue ->
                searchQuery = newValue
            }, label = { Text("Введите название страны") },
                singleLine = true)

            Button(onClick = {
                if (searchQuery.isNotBlank()) {
                    isLoading = true
                    countryDataResponse = null
                    errorDataResponse = null
                    keyboardController?.hide()

                    coroutineScope.launch {
                        try {
                            val response = services.getCountry(searchQuery)
                            countryDataResponse = response.data
                        }catch (e:Exception){
                            errorDataResponse = "Страна не найдена. Проверьте правильность написания."
                        }finally {
                            isLoading = false
                        }
                    }
                } else {
                    errorDataResponse = "Пожалуйста, введите название страны."
                }
            }) { Text("Показать") }

            Spacer(modifier = Modifier.size(16.dp))

            if (isLoading) {
                CircularProgressIndicator()
            } else if (countryDataResponse != null) {
                CountryScreen(countryData = countryDataResponse!!)
            }else if(errorDataResponse!=null){
                Text("Error: $errorDataResponse")
            }
        }
    }
}