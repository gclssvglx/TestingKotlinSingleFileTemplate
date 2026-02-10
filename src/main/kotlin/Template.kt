import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.format.DateTimeParseException

fun userHasAlreadyOptedIn(
    remoteTimestampString: String?,
    deviceTimestampString: String?
): Boolean {
    if (remoteTimestampString.isNullOrBlank() || deviceTimestampString.isNullOrBlank()) {
        return false
    }

    return try {
        val remoteInstant = Instant.parse(remoteTimestampString)
        val deviceInstant = Instant.parse(deviceTimestampString)

        deviceInstant.isAfter(remoteInstant)
    } catch (_: DateTimeParseException) {
        // either timestamp is malformed
        false
    }
}

class IsAlreadyOptedInTest {
    @Test
    fun testUserOptedInAfterRemoteChange() {
        val remoteTimestampString = "2026-01-01T00:00:00.0Z"
        val deviceTimestampString = "2026-01-02T00:00:00.0Z" // 1 day later

        assertTrue(userHasAlreadyOptedIn(remoteTimestampString, deviceTimestampString))
    }

    @Test
    fun testUserOptedInBeforeRemoteChange() {
        val remoteTimestampString = "2026-01-02T00:00:00.0Z" // 1 day later
        val deviceTimestampString = "2026-01-01T00:00:00.0Z"

        assertFalse(userHasAlreadyOptedIn(remoteTimestampString, deviceTimestampString))
    }

    @Test
    fun testUserOptedAtSameTimeAsRemoteChange() {
        val timestampString = "2026-01-01T00:00:00.0Z"

        assertFalse(userHasAlreadyOptedIn(timestampString, timestampString))
    }

    @Test
    fun testNullOrBlankInputs() {
        val validTimestampString = "2026-01-01T00:00:00.0Z"

        assertFalse(userHasAlreadyOptedIn(validTimestampString, ""))
        assertFalse(userHasAlreadyOptedIn("", validTimestampString))
        assertFalse(userHasAlreadyOptedIn(validTimestampString, null))
        assertFalse(userHasAlreadyOptedIn(null, validTimestampString))
    }

    @Test
    fun testMalformedStrings() {
        val validTimestampString = "2026-01-01T00:00:00.0Z"
        val malformedTimestampString = "2026-01-01T00:00:00.0" // No Zone

        assertFalse(userHasAlreadyOptedIn(malformedTimestampString, validTimestampString))
        assertFalse(userHasAlreadyOptedIn(validTimestampString, malformedTimestampString))
    }
}
