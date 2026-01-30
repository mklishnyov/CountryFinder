package com.example.countryfinder

import retrofit2.http.GET

interface CountriesService {
    companion object {
        const val COUNTRY_URL = "countries"
    }
    @GET(COUNTRY_URL)
    suspend fun getAllCountries(): CountriesServiceResponse
}