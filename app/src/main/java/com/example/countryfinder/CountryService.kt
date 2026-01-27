package com.example.countryfinder

import com.example.countryfinder.CountryServiceResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface CountryService {
    companion object {
        const val COUNTRY_URL = "countries/"
    }
    @GET(COUNTRY_URL+"{name}")
    suspend fun getCountry(@Path("name")countryName:String): CountryServiceResponse
}