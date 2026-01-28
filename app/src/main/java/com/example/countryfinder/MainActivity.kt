package com.example.countryfinder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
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

@Composable
fun CountryApp(){
    val retrofit = Retrofit.Builder()
        .baseUrl("https://countries-api-abhishek.vercel.app/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val services = retrofit.create(CountryService::class.java)

    var countryDataResponse by remember { mutableStateOf<Data?>(null) }
    var errorDataResponse by remember { mutableStateOf<String?>(null) }

    var searchQuery by remember {mutableStateOf("")}
    val coroutineScope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {

        OutlinedTextField(value = searchQuery, onValueChange = { newValue ->
            searchQuery = newValue
        }, label = { Text("Введите название страны") })

        Button(onClick = {
            coroutineScope.launch(Dispatchers.IO) {
                try {
                    val response = services.getCountry(searchQuery)
                    countryDataResponse = response.data
                }catch (e:Exception){
                    errorDataResponse = e.localizedMessage
                }
            }
        }) { Text("Показать") }

        Spacer(modifier = Modifier.size(16.dp))

        if (countryDataResponse != null) {
            Text(text = countryDataResponse!!.name)

            Text("${countryDataResponse?.name}")
            Spacer(modifier = Modifier.size(16.dp))
            Text("${countryDataResponse?.capital}")

            Image(
                painter = rememberAsyncImagePainter(
                    ImageRequest.Builder(LocalContext.current)
                        .data(countryDataResponse?.flag)
                        .decoderFactory(SvgDecoder.Factory())
                        .build()
                ),
                contentDescription = "Флаг страны",
                modifier = Modifier.fillMaxWidth()
            )
        } else if (errorDataResponse != null) {
            Text(text = "Ошибка: $errorDataResponse", color = Color.Red)
        }
    }
}