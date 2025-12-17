data class SolicitudCrearPaseo(
    val walker_id: Int,
    val pet_id: Int,
    val scheduled_at: String,
    val duration_minutes: Int,
    val user_address_id: Int,
    val notes: String?
)