package com.example.countryfinder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
        retrofit.create(CountriesService::class.java)
    }

    var countriesDataResponse by remember { mutableStateOf<List<Data>?>(null) }
    var errorDataResponse by remember { mutableStateOf<String?>(null) }

    var searchQuery by remember {mutableStateOf("")}
    val coroutineScope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()
    var lastFoundIndex by remember { mutableIntStateOf(-1) }

    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val response = services.getAllCountries()
            countriesDataResponse = response.data
        } catch (e: Exception) {
            errorDataResponse = e.message
        } finally {
            isLoading = false
        }
    }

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
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {

            Spacer(modifier = Modifier.size(8.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Введите название страны") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            searchQuery = ""
                            lastFoundIndex = -1
                        }) {
                            Icon(Icons.Default.Clear, contentDescription = "Очистить")
                        }
                    }
                }
            )

            Button(onClick = {
                if (searchQuery.isNotBlank()) {
                    errorDataResponse = null
                    keyboardController?.hide()

                    val targetIndex = countriesDataResponse?.indexOfFirst { it.name.equals(searchQuery, ignoreCase = true) } ?: -1

                    if (targetIndex != -1) {
                        lastFoundIndex = targetIndex
                        coroutineScope.launch {
                            listState.animateScrollToItem(lastFoundIndex, scrollOffset = -100)
                        }
                    } else {
                        errorDataResponse = "Страна не найдена"
                    }
                }
            }) { Text("Показать") }

            Spacer(modifier = Modifier.size(8.dp))

            if (isLoading) {
                CircularProgressIndicator()
            } else if (countriesDataResponse != null) {
                CountriesScreen(
                    countriesData = countriesDataResponse!!,
                    listState = listState,
                    lastFoundIndex = lastFoundIndex
                )
            }else if(errorDataResponse!=null){
                Text("Error: $errorDataResponse")
            }
        }
    }
}