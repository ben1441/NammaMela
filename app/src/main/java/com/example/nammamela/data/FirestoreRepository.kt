package com.example.nammamela.data

import com.example.nammamela.data.model.CastMember
import com.example.nammamela.data.model.Play
import com.example.nammamela.data.model.Seat
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FirestoreRepository {

    private const val DATABASE_ID = "ai-studio-f7fab96f-a8ba-4bd1-af80-2586ad66d0fa"

    private val db: FirebaseFirestore by lazy {
        Firebase.firestore(DATABASE_ID)
    }

    fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    // ── Play (real-time) ──────────────────────────────────────────────

    fun observePlay(): Flow<Play?> = callbackFlow {
        val today = getTodayDateString()
        val docRef = db.collection("plays").document(today)

        val listener = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(null)
                return@addSnapshotListener
            }
            if (snapshot != null && snapshot.exists()) {
                val play = Play(
                    title = snapshot.getString("title") ?: "",
                    venue = snapshot.getString("venue") ?: "",
                    duration = snapshot.getString("duration") ?: "",
                    posterUrl = snapshot.getString("posterUrl") ?: "",
                    date = snapshot.getString("date") ?: ""
                )
                trySend(play)
            } else {
                trySend(null)
            }
        }

        awaitClose { listener.remove() }
    }

    // ── Cast (real-time) ──────────────────────────────────────────────

    fun observeCast(): Flow<List<CastMember>> = callbackFlow {
        val today = getTodayDateString()
        val query = db.collection("cast").whereEqualTo("date", today)

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val cast = snapshot?.documents?.map { doc ->
                CastMember(
                    id = doc.id,
                    name = doc.getString("name") ?: "",
                    role = doc.getString("role") ?: "",
                    photoUrl = doc.getString("photoUrl") ?: "",
                    date = doc.getString("date") ?: ""
                )
            } ?: emptyList()
            trySend(cast)
        }

        awaitClose { listener.remove() }
    }

    // ── Seats (real-time) ─────────────────────────────────────────────

    fun observeSeats(): Flow<Map<String, Seat>> = callbackFlow {
        val query = db.collection("seats")

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyMap())
                return@addSnapshotListener
            }
            val seats = mutableMapOf<String, Seat>()
            snapshot?.documents?.forEach { doc ->
                seats[doc.id] = Seat(
                    id = doc.id,
                    row = doc.getString("row") ?: "",
                    number = (doc.getLong("number") ?: 0).toInt(),
                    status = doc.getString("status") ?: "AVAILABLE",
                    bookedBy = doc.getString("bookedBy") ?: "",
                    date = doc.getString("date") ?: ""
                )
            }
            trySend(seats)
        }

        awaitClose { listener.remove() }
    }

    // ── Book Seat (transaction) ───────────────────────────────────────

    sealed class BookingResult {
        data class Success(val seatId: String) : BookingResult()
        data class SeatUnavailable(val message: String) : BookingResult()
        data class Error(val message: String) : BookingResult()
    }

    suspend fun bookSeat(seatId: String, patronName: String): BookingResult {
        return try {
            val seatRef = db.collection("seats").document(seatId)

            db.runTransaction { transaction ->
                val snapshot = transaction.get(seatRef)
                if (!snapshot.exists()) {
                    throw Exception("Seat doesn't exist")
                }
                val status = snapshot.getString("status")
                if (status == "AVAILABLE") {
                    transaction.update(seatRef, mapOf(
                        "status" to "BOOKED",
                        "bookedBy" to patronName
                    ))
                } else {
                    throw Exception("Seat unavailable")
                }
            }.await()

            BookingResult.Success(seatId)
        } catch (e: Exception) {
            if (e.message?.contains("Seat unavailable") == true) {
                BookingResult.SeatUnavailable("This seat was just reserved. Please select another.")
            } else {
                BookingResult.Error(e.message ?: "Booking failed")
            }
        }
    }

    // ── Manager: Publish Show ─────────────────────────────────────────

    suspend fun publishShow(
        title: String,
        venue: String,
        duration: String,
        posterUrl: String,
        leadActor: Pair<String, String>,   // name, photoUrl
        comedian: Pair<String, String>,
        singer: Pair<String, String>
    ): Result<Unit> {
        return try {
            val today = getTodayDateString()

            // 1. Publish Play
            db.collection("plays").document(today).set(
                mapOf(
                    "title" to title,
                    "venue" to venue,
                    "duration" to duration,
                    "posterUrl" to posterUrl,
                    "date" to today
                )
            ).await()

            // 2. Publish Cast
            val baseCast = mapOf("date" to today)

            db.collection("cast").document("${today}_lead").set(
                baseCast + mapOf(
                    "role" to "LEAD_ACTOR",
                    "name" to leadActor.first,
                    "photoUrl" to leadActor.second.ifBlank {
                        "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?q=80&w=2574&auto=format&fit=crop"
                    }
                )
            ).await()

            db.collection("cast").document("${today}_com").set(
                baseCast + mapOf(
                    "role" to "COMEDIAN",
                    "name" to comedian.first,
                    "photoUrl" to comedian.second.ifBlank {
                        "https://images.unsplash.com/photo-1544256718-3baf237f3fac?q=80&w=2670&auto=format&fit=crop"
                    }
                )
            ).await()

            db.collection("cast").document("${today}_sing").set(
                baseCast + mapOf(
                    "role" to "SINGER",
                    "name" to singer.first,
                    "photoUrl" to singer.second.ifBlank {
                        "https://images.unsplash.com/photo-1493225457124-a1a2f295fa07?q=80&w=2670&auto=format&fit=crop"
                    }
                )
            ).await()

            // 3. Reset all 48 seats
            val rows = listOf("A", "B", "C", "D", "E", "F")
            val cols = 1..8

            val existingSeatsSnapshot = db.collection("seats").get().await()
            val existingSeatIds = existingSeatsSnapshot.documents.map { it.id }.toSet()

            val batch = db.batch()
            for (row in rows) {
                for (num in cols) {
                    val seatId = "$row$num"
                    val seatRef = db.collection("seats").document(seatId)
                    
                    if (existingSeatIds.contains(seatId)) {
                        // Update only status and bookedBy to satisfy Firestore rules
                        batch.update(seatRef, mapOf(
                            "status" to "AVAILABLE",
                            "bookedBy" to ""
                        ))
                    } else {
                        // Create full document for new seats
                        batch.set(seatRef, mapOf(
                            "row" to row,
                            "number" to num,
                            "status" to "AVAILABLE",
                            "bookedBy" to "",
                            "date" to today
                        ))
                    }
                }
            }
            batch.commit().await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
