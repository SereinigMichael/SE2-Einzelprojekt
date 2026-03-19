package at.aau.serg.controllers

import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/leaderboard")
class LeaderboardController(
    private val gameResultService: GameResultService
) {

    @GetMapping
    fun getLeaderboard(@RequestParam(required = false) rank: Int?): List<GameResult> {
        val sortedList = gameResultService.getGameResults()
            .sortedWith(compareByDescending<GameResult> { it.score }.thenBy { it.timeInSeconds })

        if (rank == null) return sortedList

        if (rank < 1 || rank > sortedList.size) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Ungültiger Rank")
        }

        val index = rank - 1
        val start = (index - 3).coerceAtLeast(0)
        val end = (index + 3).coerceAtMost(sortedList.size - 1)

        return sortedList.slice(start..end)
    }
}