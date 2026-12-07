package com.example.data.remote

import com.squareup.moshi.FromJson
import com.squareup.moshi.JsonClass
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.Moshi
import com.squareup.moshi.ToJson
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

data class SajdaValue(val isSajda: Boolean)

class SajdaValueAdapter {
    @FromJson
    fun fromJson(reader: JsonReader): SajdaValue {
        return when (reader.peek()) {
            JsonReader.Token.BOOLEAN -> SajdaValue(reader.nextBoolean())
            JsonReader.Token.BEGIN_OBJECT -> {
                reader.skipValue()
                SajdaValue(true)
            }
            else -> {
                reader.skipValue()
                SajdaValue(false)
            }
        }
    }

    @ToJson
    fun toJson(writer: JsonWriter, value: SajdaValue?) {
        writer.value(value?.isSajda ?: false)
    }
}

@JsonClass(generateAdapter = true)
data class SurahEditionsResponse(
    val code: Int,
    val status: String,
    val data: List<SurahEditionDto>
)

@JsonClass(generateAdapter = true)
data class SurahSingleResponse(
    val code: Int,
    val status: String,
    val data: SurahEditionDto
)

@JsonClass(generateAdapter = true)
data class SurahEditionDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val ayahs: List<AyahDto>,
    val edition: EditionInfoDto
)

@JsonClass(generateAdapter = true)
data class EditionInfoDto(
    val identifier: String,
    val language: String? = null,
    val name: String? = null
)

@JsonClass(generateAdapter = true)
data class AyahDto(
    val number: Int,
    val text: String,
    val audio: String? = null,
    val numberInSurah: Int,
    val juz: Int = 1,
    val manzil: Int = 1,
    val page: Int = 1,
    val ruku: Int = 1,
    val hizbQuarter: Int = 1,
    val sajda: SajdaValue = SajdaValue(false)
)

@JsonClass(generateAdapter = true)
data class FullQuranResponse(
    val code: Int,
    val status: String,
    val data: FullQuranDataDto
)

@JsonClass(generateAdapter = true)
data class FullQuranDataDto(
    val surahs: List<FullSurahDto>
)

@JsonClass(generateAdapter = true)
data class FullSurahDto(
    val number: Int,
    val ayahs: List<AyahDto>
)

@JsonClass(generateAdapter = true)
data class SearchQuranResponse(
    val code: Int,
    val status: String,
    val data: SearchDataDto?
)

@JsonClass(generateAdapter = true)
data class SearchDataDto(
    val count: Int = 0,
    val matches: List<SearchMatchDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SearchMatchDto(
    val number: Int,
    val text: String,
    val surah: SearchSurahDto,
    val numberInSurah: Int
)

@JsonClass(generateAdapter = true)
data class SearchSurahDto(
    val number: Int,
    val name: String,
    val englishName: String
)

interface AlQuranApiService {

    @GET("surah/{surahNumber}/editions/{editions}")
    suspend fun getSurahEditions(
        @Path("surahNumber") surahNumber: Int,
        @Path("editions") editions: String
    ): SurahEditionsResponse

    @GET("surah/{surahNumber}/{edition}")
    suspend fun getSurahSingleEdition(
        @Path("surahNumber") surahNumber: Int,
        @Path("edition") edition: String
    ): SurahSingleResponse

    @GET("quran/{edition}")
    suspend fun getFullQuranEdition(
        @Path("edition") edition: String
    ): FullQuranResponse

    @GET("search/{keyword}/all/{edition}")
    suspend fun searchQuran(
        @Path("keyword") keyword: String,
        @Path("edition") edition: String
    ): SearchQuranResponse

    companion object {
        private const val BASE_URL = "https://api.alquran.cloud/v1/"

        fun create(): AlQuranApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            val client = OkHttpClient.Builder()
                .connectTimeout(25, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build()

            val moshi = Moshi.Builder()
                .add(SajdaValueAdapter())
                .addLast(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(AlQuranApiService::class.java)
        }
    }
}
