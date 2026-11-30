package com.lifesbudget.domain
//Jaeden West
import java.time.Year

//if app can not connect to wifi use this as base options

data class CatalogModel(
    val name: String,
    val bodyType: BodyType
)

/**
 * The app's built-in vehicle info.
 *  - makes: the Make dropdown only offers these, so users pick brands the app supports
 *  - years: the Year dropdown
 *  - modelsByMake: a BACKUP list of models, used when NHTSA can't be reached (no internet)
 *  - electricWords: words that mark an electric model, so we can hide them
 * The real model list for a make and year comes from NHTSA (data/remote).
 */
object VehicleCatalog {

    private val modelsByMake: Map<String, List<CatalogModel>> = mapOf(
        "BMW" to listOf(
            CatalogModel("3 Series", BodyType.SEDAN),
            CatalogModel("5 Series", BodyType.SEDAN),
            CatalogModel("M4", BodyType.COUPE),
            CatalogModel("X3", BodyType.SUV),
            CatalogModel("X5", BodyType.SUV)
        ),
        "Chevrolet" to listOf(
            CatalogModel("Camaro", BodyType.COUPE),
            CatalogModel("Colorado", BodyType.TRUCK),
            CatalogModel("Corvette", BodyType.COUPE),
            CatalogModel("Equinox", BodyType.SUV),
            CatalogModel("Malibu", BodyType.SEDAN),
            CatalogModel("Silverado 1500", BodyType.TRUCK),
            CatalogModel("Tahoe", BodyType.SUV)
        ),
        "Dodge" to listOf(
            CatalogModel("Challenger", BodyType.COUPE),
            CatalogModel("Charger", BodyType.SEDAN),
            CatalogModel("Durango", BodyType.SUV)
        ),
        "Ford" to listOf(
            CatalogModel("Bronco", BodyType.SUV),
            CatalogModel("Escape", BodyType.SUV),
            CatalogModel("Explorer", BodyType.SUV),
            CatalogModel("F-150", BodyType.TRUCK),
            CatalogModel("Mustang", BodyType.COUPE),
            CatalogModel("Ranger", BodyType.TRUCK),
            CatalogModel("Transit", BodyType.VAN)
        ),
        "GMC" to listOf(
            CatalogModel("Acadia", BodyType.SUV),
            CatalogModel("Canyon", BodyType.TRUCK),
            CatalogModel("Sierra 1500", BodyType.TRUCK),
            CatalogModel("Yukon", BodyType.SUV)
        ),
        "Harley-Davidson" to listOf(
            CatalogModel("Fat Boy", BodyType.MotorCycle),
            CatalogModel("Sportster S", BodyType.MotorCycle),
            CatalogModel("Street Glide", BodyType.MotorCycle)
        ),
        "Honda" to listOf(
            CatalogModel("Accord", BodyType.SEDAN),
            CatalogModel("Civic", BodyType.SEDAN),
            CatalogModel("CR-V", BodyType.SUV),
            CatalogModel("Odyssey", BodyType.VAN),
            CatalogModel("Pilot", BodyType.SUV),
            CatalogModel("Ridgeline", BodyType.TRUCK)
        ),
        "Hyundai" to listOf(
            CatalogModel("Elantra", BodyType.SEDAN),
            CatalogModel("Santa Fe", BodyType.SUV),
            CatalogModel("Sonata", BodyType.SEDAN),
            CatalogModel("Tucson", BodyType.SUV)
        ),
        "Jeep" to listOf(
            CatalogModel("Cherokee", BodyType.SUV),
            CatalogModel("Gladiator", BodyType.TRUCK),
            CatalogModel("Grand Cherokee", BodyType.SUV),
            CatalogModel("Wrangler", BodyType.SUV)
        ),
        "Kawasaki" to listOf(
            CatalogModel("Ninja 400", BodyType.MotorCycle),
            CatalogModel("Z650", BodyType.MotorCycle)
        ),
        "Kia" to listOf(
            CatalogModel("Carnival", BodyType.VAN),
            CatalogModel("Forte", BodyType.SEDAN),
            CatalogModel("Sorento", BodyType.SUV),
            CatalogModel("Telluride", BodyType.SUV)
        ),
        "Nissan" to listOf(
            CatalogModel("Altima", BodyType.SEDAN),
            CatalogModel("Frontier", BodyType.TRUCK),
            CatalogModel("Rogue", BodyType.SUV),
            CatalogModel("Sentra", BodyType.SEDAN),
            CatalogModel("Z", BodyType.COUPE)
        ),
        "Ram" to listOf(
            CatalogModel("1500", BodyType.TRUCK),
            CatalogModel("2500", BodyType.TRUCK),
            CatalogModel("ProMaster", BodyType.VAN)
        ),
        "Subaru" to listOf(
            CatalogModel("BRZ", BodyType.COUPE),
            CatalogModel("Crosstrek", BodyType.SUV),
            CatalogModel("Forester", BodyType.SUV),
            CatalogModel("Outback", BodyType.SUV),
            CatalogModel("WRX", BodyType.SEDAN)
        ),
        "Toyota" to listOf(
            CatalogModel("4Runner", BodyType.SUV),
            CatalogModel("Camry", BodyType.SEDAN),
            CatalogModel("Corolla", BodyType.SEDAN),
            CatalogModel("Highlander", BodyType.SUV),
            CatalogModel("RAV4", BodyType.SUV),
            CatalogModel("Sienna", BodyType.VAN),
            CatalogModel("Tacoma", BodyType.TRUCK),
            CatalogModel("Tundra", BodyType.TRUCK)
        ),
        "Yamaha" to listOf(
            CatalogModel("MT-07", BodyType.MotorCycle),
            CatalogModel("YZF-R3", BodyType.MotorCycle)
        )
    )

    // every make, A to Z, for the Make dropdown
    val makes: List<String> = modelsByMake.keys.sorted()

    // newest first: next year's models down to 1990, as text for the Year dropdown
    val years: List<String> = (Year.now().value + 1 downTo 1990).map { it.toString() }

    // the models for one make (empty list if no make is picked yet)
    fun modelsFor(make: String): List<CatalogModel> = modelsByMake[make].orEmpty()

    // electric models don't have oil changes, spark plugs, etc., so we hide them.
    // NHTSA has no "gas only" filter, so we check the model name for these words.
    private val electricWords = listOf(
        "EV", "Electric", "Lightning", "Mach-E", "bZ4X", "Bolt", "Leaf",
        "Ariya", "Ioniq", "Prologue", "i4", "iX", "LiveWire"
    )

    // "F-150 Lightning" -> words ["F-150", "Lightning"] -> "Lightning" is electric -> true
    // comparing whole words means "EV" hides "Silverado EV" but not "Envoy"
    fun isElectric(modelName: String): Boolean {
        val words = modelName.split(" ")
        return words.any { word ->
            electricWords.any { it.equals(word, ignoreCase = true) }
        }
    }
}
