package com.lifesbudget.domain
//Jaeden West
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

enum class Status { OVERDUE, DUE_SOON, GOOD }

data class ItemStatus(
    val item: MaintenanceItem,
    val status: Status,
    val fractionLeft: Double,
    val milesLeft: Int?,
    val daysLeft: Long?
)

//one vehicle plus its most urgent job (null if it has no jobs yet)
data class VehicleWithStatus(
    val vehicle: Vehicle,
    val mostUrgent: ItemStatus?
)

object MaintenanceStatus {

    //below this much left (20%), a job turns yellow
    private const val DUE_SOON_FRACTION = 0.2

    //the car's miles right now, estimated from its last real reading:
    //last reading + (miles per month / 30.4 days) x days since that reading
    fun estimatedMiles(vehicle: Vehicle, now: Long = System.currentTimeMillis()): Int {
        val daysSince = (now - vehicle.odometerDate) / (1000L * 60 * 60 * 24)
        return vehicle.odometer + (vehicle.milesPerMonth * daysSince / 30.4).toInt()
    }

    const val CHECK_IN_DAYS = 30

    fun daysSince(millis: Long, now: Long = System.currentTimeMillis()): Long {
        return (now - millis) / (1000L * 60 * 60 * 24)
    }

    //one time only: 30 days after the car was added, until the user answers
    fun needsCheckIn(vehicle: Vehicle, now: Long = System.currentTimeMillis()): Boolean {
        return !vehicle.checkInDone && daysSince(vehicle.addedDate, now) >= CHECK_IN_DAYS
    }

    //works out one job's status ("whichever comes first": miles or time)
    fun statusFor(
        item: MaintenanceItem,
        currentMiles: Int,
        today: LocalDate = LocalDate.now()
    ): ItemStatus {

        //next due at (last done + interval); left = that minus the car's miles now
        val milesLeft = item.intervalMiles?.let { interval ->
            item.lastDoneMiles + interval - currentMiles
        }
        val milesFraction = if (item.intervalMiles != null && milesLeft != null) {
            milesLeft.toDouble() / item.intervalMiles
        } else null

        //next due on (last done date + interval months); left = days from today to then
        val lastDoneDay = Instant.ofEpochMilli(item.lastDoneDate)
            .atZone(ZoneId.systemDefault()).toLocalDate()
        val dueDay = item.intervalMonths?.let { months -> lastDoneDay.plusMonths(months.toLong()) }
        val daysLeft = dueDay?.let { ChronoUnit.DAYS.between(today, it) }
        val timeFraction = if (dueDay != null && daysLeft != null) {
            val totalDays = ChronoUnit.DAYS.between(lastDoneDay, dueDay).coerceAtLeast(1)
            daysLeft.toDouble() / totalDays
        } else null

        //---- whichever comes first = the smaller fraction ----
        val fractionLeft = listOfNotNull(milesFraction, timeFraction).minOrNull() ?: 1.0

        val status = when {
            fractionLeft < 0 -> Status.OVERDUE
            fractionLeft <= DUE_SOON_FRACTION -> Status.DUE_SOON
            else -> Status.GOOD
        }

        return ItemStatus(item, status, fractionLeft, milesLeft, daysLeft)
    }

    fun message(status: ItemStatus): String {
        val miles = status.milesLeft
        val days = status.daysLeft

        if (status.status == Status.OVERDUE) {
            //say whichever one is overdue
            return when {
                miles != null && miles < 0 -> "Overdue by %,d mi".format(-miles)
                days != null && days < 0 -> "Overdue by ${timeText(-days)}"
                else -> "Overdue"
            }
        }

        val parts = mutableListOf<String>()
        if (miles != null) parts.add("%,d mi".format(miles))
        if (days != null) parts.add(timeText(days))
        return "About ${parts.joinToString(" or ")} left"
    }

    private fun timeText(days: Long): String = when {
        days >= 365 -> "${days / 365} yr"
        days >= 60 -> "${days / 30} months"
        days == 1L -> "1 day"
        else -> "$days days"
    }
}