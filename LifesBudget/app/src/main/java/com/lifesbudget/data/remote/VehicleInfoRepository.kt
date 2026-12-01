package com.lifesbudget.data.remote
//Jaeden West
import android.util.Log
import com.lifesbudget.domain.BodyType
import com.lifesbudget.domain.CatalogModel
import com.lifesbudget.domain.VehicleCatalog
import javax.inject.Inject

//viewmodels will ask this class for models

class VehicleInfoRepository @Inject constructor(
    private val nhtsaApi: NhtsaApi
) {
    //vehicle types and the body type,
    //nhtsa can't specifically tell sedan from coupe like we want
    //so it will get the best guess and the user can manually change it
    private val nhtsaTypes = listOf(
        "car" to BodyType.SEDAN,
        "truck" to BodyType.TRUCK,
        "mpv" to BodyType.SUV,
        "motorcycle" to BodyType.MotorCycle
    )


    suspend fun getModels(make: String, year: Int): Result<List<CatalogModel>> {
        return try {
            val models = mutableListOf<CatalogModel>()
            //one call per vehicle type
            for ((nhtsaType, bodyType) in nhtsaTypes) {
                val response = nhtsaApi.getModelsForMakeYearAndType(make, year, nhtsaType)
                response.results
                    .filter { it.makeName.equals(make, ignoreCase = true) }
                    .forEach { models.add(toCatalogModel(make, it.modelName.trim(), bodyType)) }
            }

            val cleaned = models
                .distinctBy { it.name } // no duplicates
                .filterNot { VehicleCatalog.isElectric(it.name) } //gas vehicles
                .sortedBy { it.name }

            Log.d("VehiclesInfoRepository", "NHTSA found ${cleaned.size} models for $year $make")
            Result.success(cleaned)
        } catch (e: Exception) {
            Log.e("VehicleInfoRepository", "NHTSA call failed", e)
            Result.failure(e)
        }
    }

    private fun toCatalogModel(
        make: String,
        nhtsaName: String,
        nhtsaGuess: BodyType
    ): CatalogModel {
        //this looks for the model in my handmade list for some generic specifics for body type
        val known = VehicleCatalog.modelsFor(make)
            .find { it.name.equals(nhtsaName, ignoreCase = true) }

        return if (known != null) {
            known
        } else {
            CatalogModel(nhtsaName, nhtsaGuess)
        }
    }
}