package com.muratozturk.tlsdemomapapp.common.networking

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import retrofit2.Response
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

suspend inline fun <reified T : Any> safeCall(
    crossinline execute: suspend () -> Response<T>
): Result<T, DataError.Remote> {
    val response = try {
        execute()
    } catch (e: SocketTimeoutException) {
        return Result.Error(DataError.Remote.REQUEST_TIMEOUT)
    } catch (e: UnknownHostException) {
        return Result.Error(DataError.Remote.NO_INTERNET)
    } catch (e: ConnectException) {
        return Result.Error(DataError.Remote.NO_INTERNET)
    } catch (e: SSLException) {
        // Often networking / cert issue on client side
        return Result.Error(DataError.Remote.NO_INTERNET)
    } catch (e: InterruptedIOException) {
        // Canceled or timed out IO
        return Result.Error(DataError.Remote.REQUEST_TIMEOUT)
    } catch (e: Exception) {
        currentCoroutineContext().ensureActive()
        return Result.Error(DataError.Remote.UNKNOWN)
    }

    return responseToResultRetrofit(response)
}

suspend inline fun <reified T : Any> responseToResultRetrofit(
    response: Response<T>
): Result<T, DataError.Remote> {
    if (response.isSuccessful) {
        // Body can be null for 204/205 or some 201s depending on server.
        val body = response.body()
        @Suppress("UNCHECKED_CAST")
        return when {
            body != null -> Result.Success(body)
            T::class == Unit::class -> Result.Success(Unit as T)      // allow Unit payloads
            else -> Result.Error(DataError.Remote.SERIALIZATION)      // expected a body but got null
        }
    }

    // Non-2xx -> map common cases
    return when (val code = response.code()) {
        408 -> Result.Error(DataError.Remote.REQUEST_TIMEOUT)
        429 -> Result.Error(DataError.Remote.TOO_MANY_REQUESTS)
        in 500..599 -> Result.Error(DataError.Remote.SERVER)
        else -> {
            // You can inspect response.errorBody() here if you want,
            // but keep enum surface same as your Ktor version:
            // val raw = response.errorBody()?.string().orEmpty()
            Result.Error(DataError.Remote.UNKNOWN)
        }
    }
}
