package at.aau.serg.controllers

import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.springframework.web.server.ResponseStatusException
import kotlin.test.Test
import kotlin.test.assertEquals
import org.mockito.Mockito.`when` as whenever // when is a reserved keyword in Kotlin

class LeaderboardControllerTests {

    private lateinit var mockedService: GameResultService
    private lateinit var controller: LeaderboardController

    @BeforeEach
    fun setup() {
        mockedService = mock<GameResultService>()
        controller = LeaderboardController(mockedService)
    }

    @Test
    fun test_getLeaderboard_correctScoreAndTimeSorting() {
        val slow = GameResult(1, "slow", 20, 30.0)
        val fast = GameResult(2, "fast", 20, 10.0) // Schneller bei gleichem Score

        `when`(mockedService.getGameResults()).thenReturn(listOf(slow, fast))

        val res = controller.getLeaderboard(null)

        assertEquals(fast, res[0]) // Fast muss Erster sein
        assertEquals(slow, res[1])
    }

    @Test
    fun test_getLeaderboard_invalidRank_throws400() {
        `when`(mockedService.getGameResults()).thenReturn(listOf(GameResult(1, "p", 10, 5.0)))

        assertThrows<ResponseStatusException> {
            controller.getLeaderboard(5) // Rank 5 bei nur 1 Spieler -> Fehler [cite: 47]
        }
    }
    @Test
    fun test_getLeaderboard_withRank_returnsCorrectSlice() {
        // Erstelle 10 Ergebnisse, damit wir genug für ±3 haben
        val results = (1..10).map { GameResult(it.toLong(), "P$it", 100 - it, 10.0) }
        whenever(mockedService.getGameResults()).thenReturn(results)

        // Wir fragen Platz 5 ab (Index 4). Erwartet: Platz 2 bis 8 (Indices 1 bis 7)
        val res = controller.getLeaderboard(5)

        assertEquals(7, res.size)
        assertEquals("P2", res.first().playerName)
        assertEquals("P8", res.last().playerName)
    }

    @Test
    fun test_getLeaderboard_invalidRank_throwsBadRequest() {
        whenever(mockedService.getGameResults()).thenReturn(listOf(GameResult(1, "P1", 10, 10.0)))

        // Testet, ob bei zu hohem Rank die Exception fliegt (Coverage für den Fehlerpfad)
        val exception = org.junit.jupiter.api.assertThrows<org.springframework.web.server.ResponseStatusException> {
            controller.getLeaderboard(99)
        }
        assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST, exception.statusCode)
    }
    @Test
    fun test_getLeaderboard_rankTooLow_throws400() {
        whenever(mockedService.getGameResults()).thenReturn(listOf(GameResult(1, "P1", 10, 10.0)))

        // Testet den Fall rank < 1
        assertThrows<ResponseStatusException> {
            controller.getLeaderboard(0)
        }
    }
}