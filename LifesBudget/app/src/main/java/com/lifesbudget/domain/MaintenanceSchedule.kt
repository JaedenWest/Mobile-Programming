package com.lifesbudget.domain
//Jaeden West
//this is going to be the standard maintenance jobs and how often each is usually done
//I'm going to do it based on body types to get the most accurate general information
//but I'll allow the user to change it for their own vehicle
data class MaintenanceDefault(
    val name: String,
    val intervalMiles: Int?,
    val intervalMonths: Int?
)

object MaintenanceSchedule {
    const val TIRE_FRONT_LEFT = "Tire (front left)"
    const val TIRE_FRONT_RIGHT = "Tire (front right)"
    const val TIRE_REAR_LEFT = "Tire (rear left)"
    const val TIRE_REAR_RIGHT = "Tire (rear right)"
    const val TIRE_FRONT = "Tire (front)"
    const val TIRE_REAR = "Tire (rear)"

    //sedans, coupes and SUVs
    private val carJobs = listOf(
        MaintenanceDefault("Oil change", 5000, 6),
        MaintenanceDefault("Tire rotation", 6000, 6),
        MaintenanceDefault(TIRE_FRONT_LEFT, 50000, 72),
        MaintenanceDefault(TIRE_FRONT_RIGHT, 50000, 72),
        MaintenanceDefault(TIRE_REAR_LEFT, 50000, 72),
        MaintenanceDefault(TIRE_REAR_RIGHT, 50000, 72),
        MaintenanceDefault("Brake pads", 40000, null),
        MaintenanceDefault("Battery", null, 48),
        MaintenanceDefault("Engine air filter", 15000, 12),
        MaintenanceDefault("Cabin air filter", 15000, 12),
        MaintenanceDefault("Wiper blades", null, 12)
    )

    //trucks and vans: heavier, brakes wear faster
    private val truckJobs = listOf(
        MaintenanceDefault("Oil change", 5000, 6),
        MaintenanceDefault("Tire rotation", 6000, 6),
        MaintenanceDefault(TIRE_FRONT_LEFT, 50000, 72),
        MaintenanceDefault(TIRE_FRONT_RIGHT, 50000, 72),
        MaintenanceDefault(TIRE_REAR_LEFT, 50000, 72),
        MaintenanceDefault(TIRE_REAR_RIGHT, 50000, 72),
        MaintenanceDefault("Brake pads", 30000, null),
        MaintenanceDefault("Battery", null, 48),
        MaintenanceDefault("Engine air filter", 15000, 12),
        MaintenanceDefault("Cabin air filter", 15000, 12),
        MaintenanceDefault("Wiper blades", null, 12)
    )

    //motorcycles: chain instead of a driveshaft, tires wear much faster
    private val motorcycleJobs = listOf(
        MaintenanceDefault("Oil change", 3000, 12),
        MaintenanceDefault("Chain clean and lube", 500, null),
        MaintenanceDefault(TIRE_FRONT, 10000, 60),
        MaintenanceDefault(TIRE_REAR, 10000, 60),
        MaintenanceDefault("Brake pads", 15000, null),
        MaintenanceDefault("Battery", null, 36),
        MaintenanceDefault("Engine air filter", 12000, 12)
    )

    //the default jobs for one body type
    fun defaultsFor(bodyType: BodyType): List<MaintenanceDefault> {
        return when (bodyType) {
            BodyType.SEDAN, BodyType.COUPE, BodyType.SUV -> carJobs
            BodyType.TRUCK, BodyType.VAN -> truckJobs
            BodyType.MotorCycle -> motorcycleJobs
        }
    }

    //just the job names, for the job dropdown
    fun jobNamesFor(bodyType: BodyType): List<String> {
        return defaultsFor(bodyType).map { it.name }
    }

    //finds one job's defaults by name, so picking a job can prefill its intervals
    fun findDefault(bodyType: BodyType, name: String): MaintenanceDefault? {
        return defaultsFor(bodyType).find { it.name == name }
    }

    //choices for the "every X miles" dropdown:
    //every 500 up to 10,000, every 1,000 up to 20,000, every 5,000 up to 150,000
    val mileOptions: List<Int> =
        (500..10000 step 500).toList() +
                (11000..20000 step 1000).toList() +
                (25000..150000 step 5000).toList()

    //choices for the "every X months" dropdown
    val monthOptions: List<Int> = (1..12).toList() + listOf(18, 24, 36, 48, 60, 72)


    fun isTire(name: String): Boolean = name.startsWith("Tire (")

    fun tireLabel(name: String): String =
        name.removePrefix("Tire (").removeSuffix(")").replaceFirstChar { it.uppercase() }
}

