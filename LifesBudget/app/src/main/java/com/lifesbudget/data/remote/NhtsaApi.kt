package com.lifesbudget.data.remote
//Jaeden West
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

//this web address calls on the NHTSA free vehicle api
//retrofit reads annotations and will write the networking code


interface NhtsaApi {

    @GET("vehicles/GetModelsForMakeYear/make/{make}/modelyear/{year}/vehicletype/{type}")
    suspend fun getModelsForMakeYearAndType(
        @Path("make") make: String,
        @Path("year") year: Int,
        @Path("type") vehicleType: String,
        @Query("format") format: String = "json"
    ): NhtsaResponse

    companion object {
        const val BASE_URL = "https://vpic.nhtsa.dot.gov/api/"
    }
}