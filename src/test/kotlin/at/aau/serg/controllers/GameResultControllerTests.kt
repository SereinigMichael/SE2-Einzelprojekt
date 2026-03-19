package at.aau.serg.controllers

import at.aau.serg.models.GameResult
import at.aau.serg.services.GameResultService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import kotlin.test.assertEquals

class GameResultControllerTests {

    private lateinit var mockedService: GameResultService
    private lateinit var controller: GameResultController

    @BeforeEach
    fun setup() {
        // Wir erstellen einen Mock des Services, um nur den Controller zu testen
        mockedService = mock(GameResultService::class.java)
        controller = GameResultController(mockedService)
    }

    @Test
    fun test_getGameResult_returnsCorrectResult() {
        val expectedResult = GameResult(1, "Player1", 100, 10.5)
        `when`(mockedService.getGameResult(1)).thenReturn(expectedResult)

        val actualResult = controller.getGameResult(1)

        assertEquals(expectedResult, actualResult)
        verify(mockedService).getGameResult(1)
    }

    @Test
    fun test_getAllGameResults_returnsList() {
        val results = listOf(GameResult(1, "P1", 10, 5.0))
        `when`(mockedService.getGameResults()).thenReturn(results)

        val actualResults = controller.getAllGameResults()

        assertEquals(results, actualResults)
        verify(mockedService).getGameResults()
    }

    @Test
    fun test_addGameResult_callsService() {
        val newResult = GameResult(0, "NewPlayer", 50, 20.0)

        controller.addGameResult(newResult)

        // Prüft, ob der Service wirklich mit dem Objekt aufgerufen wurde
        verify(mockedService).addGameResult(newResult)
    }

    @Test
    fun test_deleteGameResult_callsService() {
        controller.deleteGameResult(1)

        // Prüft, ob der Löschbefehl an den Service weitergegeben wurde
        verify(mockedService).deleteGameResult(1)
    }
}