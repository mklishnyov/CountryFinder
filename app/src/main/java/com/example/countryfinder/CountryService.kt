package com.example.countryfinder

import retrofit2.http.GET
import retrofit2.http.Path

interface CountryService {
    @GET(COUNTRY_URL+"{name}")
    suspend fun getCountry(@Path("name")countryName:String):CountryServiceResponse
}