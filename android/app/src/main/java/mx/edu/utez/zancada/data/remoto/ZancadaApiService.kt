package mx.edu.utez.zancada.data.remoto

import retrofit2.Response
import retrofit2.http.*

interface ZancadaApiService {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<UsuarioDto>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<UsuarioDto>

    @PUT("api/usuarios/{id}")
    suspend fun actualizarPerfil(
        @Path("id") usuarioId: Long,
        @Body request: UpdateProfileRequest
    ): Response<UsuarioDto>

    @POST("api/recorridos")
    suspend fun guardarRecorrido(@Body recorrido: RecorridoDto): Response<RecorridoDto>

    @GET("api/recorridos/usuario/{usuarioId}")
    suspend fun obtenerRecorridos(@Path("usuarioId") usuarioId: Long): Response<List<RecorridoDto>>

    @PATCH("api/recorridos/{id}/favorito")
    suspend fun cambiarFavorito(
        @Path("id") recorridoId: Long,
        @Query("valor") valor: Boolean
    ): Response<RecorridoDto>

    @GET("api/misiones")
    suspend fun obtenerMisiones(): Response<List<MisionDto>>
}