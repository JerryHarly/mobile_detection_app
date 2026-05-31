package com.example.citrus.data.model

data class DiseaseInfo(
    val cause: String,
    val treatment: String
)

object DiseaseData {
    private val diseases = mapOf(
        "Black Spot" to DiseaseInfo(
            cause = "Disebabkan oleh jamur Phyllosticta citricarpa. Sering muncul di daerah dengan curah hujan tinggi dan suhu hangat.",
            treatment = "Gunakan fungisida berbahan dasar tembaga, lakukan pemangkasan rutin untuk sirkulasi udara, dan bersihkan sisa daun yang gugur."
        ),
        "Canker" to DiseaseInfo(
            cause = "Infeksi bakteri Xanthomonas citri. Bakteri ini masuk melalui luka pada pohon atau melalui stomata daun.",
            treatment = "Semprot dengan bakterisida tembaga, hindari pemangkasan saat pohon basah, dan gunakan bibit yang bebas penyakit."
        ),
        "Greening" to DiseaseInfo(
            cause = "Disebabkan oleh bakteri Candidatus Liberibacter asiaticus yang disebarkan oleh kutu loncat jeruk (psyllid).",
            treatment = "Kendalikan populasi kutu loncat dengan insektisida, cabut pohon yang sudah terinfeksi parah agar tidak menular, dan berikan nutrisi ekstra."
        ),
        "Healthy" to DiseaseInfo(
            cause = "Tanaman dalam kondisi prima dengan nutrisi dan perawatan yang cukup.",
            treatment = "Lanjutkan pemupukan rutin, penyiraman yang tepat, dan pemantauan berkala terhadap hama."
        )
    )

    fun getInfo(label: String): DiseaseInfo {
        return diseases[label] ?: DiseaseInfo(
            cause = "Penyebab belum diketahui secara spesifik untuk varietas ini.",
            treatment = "Lakukan konsultasi dengan ahli botani atau gunakan pestisida umum sesuai dosis."
        )
    }
}
