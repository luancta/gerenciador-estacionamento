package com.luancta.gerenciador.estacionamento.web.advice

import com.luancta.gerenciador.estacionamento.domain.exception.GarageClosedException
import com.luancta.gerenciador.estacionamento.domain.exception.ResourceNotFoundException
import com.luancta.gerenciador.estacionamento.domain.exception.SectorClosedException
import com.luancta.gerenciador.estacionamento.domain.exception.SpotAlreadyOccupiedException
import com.luancta.gerenciador.estacionamento.domain.exception.SpotOccupationConflictException
import com.luancta.gerenciador.estacionamento.web.dto.response.ApiErrorResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.OffsetDateTime
@RestControllerAdvice
class ApiExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ApiErrorResponse> {
        val message = ex.bindingResult.fieldErrors.firstOrNull()?.defaultMessage ?: "Invalid request body"
        return build(HttpStatus.BAD_REQUEST, message)
    }
    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(ex: IllegalArgumentException): ResponseEntity<ApiErrorResponse> {
        return build(HttpStatus.BAD_REQUEST, ex.message ?: "Invalid request")
    }
    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleNotFound(ex: ResourceNotFoundException): ResponseEntity<ApiErrorResponse> {
        return build(HttpStatus.NOT_FOUND, ex.message ?: "Resource not found")
    }
    @ExceptionHandler(
        GarageClosedException::class,
        SectorClosedException::class,
        SpotAlreadyOccupiedException::class,
        SpotOccupationConflictException::class,
    )
    fun handleConflict(ex: RuntimeException): ResponseEntity<ApiErrorResponse> {
        return build(HttpStatus.CONFLICT, ex.message ?: "Conflict")
    }
    private fun build(status: HttpStatus, message: String): ResponseEntity<ApiErrorResponse> {
        return ResponseEntity
            .status(status)
            .body(ApiErrorResponse(status.value(), message, OffsetDateTime.now()))
    }
}
