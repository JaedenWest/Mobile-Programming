package com.lifesbudget.data.remote
//Jaeden West
import com.google.gson.annotations.SerializedName

//gson will fill classes
//nhtsa will send something like  { "Count": 2, "Results": [ { "Make_Name": "TOYOTA", "Model_Name": "Camry" }
//serializedname says which json goes where so our code can use normal kotlin naming

data class NhtsaResponse(
    @SerializedName("Count") val count: Int,
    @SerializedName("Results") val results: List<NhtsaModel>
)

data class NhtsaModel(
    @SerializedName("Make_Name") val makeName: String,
    @SerializedName("Model_Name") val modelName: String
)
