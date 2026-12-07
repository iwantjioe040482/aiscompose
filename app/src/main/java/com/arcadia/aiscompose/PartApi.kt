package com.arcadia.aiscompose

import com.arcadia.aiscompose.Model.GroupItem
import com.arcadia.aiscompose.Model.HomePart
import com.arcadia.aiscompose.Model.Location
import com.arcadia.aiscompose.Model.VehiclePart
import com.arcadia.aiscompose.Model.InventoryItem
import com.arcadia.aiscompose.Model.InventoryRequest
import retrofit2.http.*
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Body
import retrofit2.http.Header

interface PartApi {
    @GET("part")
    suspend fun getVehiclePartList(@Header("Authorization") token: String): List<VehiclePart>

    @POST("part")
    suspend fun submitVehcilePart(@Header("Authorization") token: String,@Body data: VehiclePart)

    @PUT("part/{id}")
    suspend fun updateVehcilePart(@Header("Authorization") token: String,@Path("id") id: Int,@Body data: VehiclePart): Response<ResponseBody>

    @GET("groupitem")
    suspend fun getGroupItem(@Header("Authorization") token: String): List<GroupItem>

    @POST("groupitem")
    suspend fun submitGroupItem(@Header("Authorization") token: String,@Body data: GroupItem)

    @PUT("groupitem/{id}")
    suspend fun updateGroupItem(@Header("Authorization") token: String,@Path("id") id: Int,@Body data: GroupItem): Response<ResponseBody>

    @GET("parthome")
    suspend fun getHomePartList(@Header("Authorization") token: String): List<HomePart>

    @POST("parthome")
    suspend fun submitHomePart(@Header("Authorization") token: String,@Body data: HomePart)

    @PUT("parthome/{id}")
    suspend fun updateHomePart(@Header("Authorization") token: String,@Path("id") id: Int,@Body data: HomePart): Response<ResponseBody>

    @GET("location")
    suspend fun getLocationList(@Header("Authorization") token: String): List<Location>

    @POST("location")
    suspend fun submitLocation(@Header("Authorization") token: String,@Body data: Location)

    @PUT("location/{id}")
    suspend fun updateLocation(@Header("Authorization") token: String,@Path("id") id: Int,@Body data: Location): Response<ResponseBody>

    @GET("sparepart")
    suspend fun getInventory(): Response<List<InventoryItem>>

    @POST("inventory")
    suspend fun addInventory(
        @Body data: InventoryRequest
    ): Response<Any>

}