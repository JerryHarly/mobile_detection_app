package com.example.citrus.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.citrus.data.model.HistoryDao
import com.example.citrus.data.model.HistoryEntity
import com.example.citrus.data.model.DiseaseEntity
import com.example.citrus.data.model.UserDao
import com.example.citrus.data.model.UserEntity
import com.example.citrus.data.model.ArticleDao
import com.example.citrus.data.Article
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [HistoryEntity::class, UserEntity::class, Article::class, DiseaseEntity::class], version = 8, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao
    abstract fun userDao(): UserDao
    abstract fun articleDao(): ArticleDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "citrus_database"
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            val database = getDatabase(context)
                            seedDiseases(database.historyDao())
                        }
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun seedDiseases(historyDao: HistoryDao) {
            val diseases = listOf(
                DiseaseEntity(
                    id = "Citrus Canker",
                    cause = "Infeksi bakteri Xanthomonas citri. Bakteri ini masuk melalui luka pada pohon atau melalui stomata daun.",
                    treatment = "Semprot dengan bakterisida tembaga, hindari pemangkasan saat pohon basah, dan gunakan bibit yang bebas penyakit."
                ),
                DiseaseEntity(
                    id = "Citrus Greening",
                    cause = "Disebabkan oleh bakteri Candidatus Liberibacter asiaticus yang disebarkan oleh kutu loncat jeruk (psyllid).",
                    treatment = "Kendalikan populasi kutu loncat dengan insektisida, cabut pohon yang sudah terinfeksi parah agar tidak menular, dan berikan nutrisi ekstra."
                ),
                DiseaseEntity(
                    id = "Citrus Mealybugs",
                    cause = "Hama kutu putih yang menghisap cairan tanaman dan mengeluarkan embun madu yang memicu jamur jelaga.",
                    treatment = "Gunakan sabun insektisida atau minyak neem, lepaskan predator alami seperti kepik, dan bersihkan bagian yang terinfeksi dengan air bertekanan."
                ),
                DiseaseEntity(
                    id = "Die Back",
                    cause = "Kematian ranting dari ujung ke bawah, sering disebabkan oleh kombinasi stres lingkungan, jamur, atau kekurangan nutrisi.",
                    treatment = "Pangkas bagian yang mati hingga jaringan sehat, berikan pemupukan berimbang, dan pastikan sistem drainase tanah baik."
                ),
                DiseaseEntity(
                    id = "Healthy",
                    cause = "Tanaman dalam kondisi sehat dan mendapatkan perawatan yang optimal.",
                    treatment = "Pertahankan rutinitas penyiraman, pemupukan, dan pemantauan rutin untuk pencegahan dini."
                )
            )
            diseases.forEach { historyDao.insertDisease(it) }
        }
    }
}
