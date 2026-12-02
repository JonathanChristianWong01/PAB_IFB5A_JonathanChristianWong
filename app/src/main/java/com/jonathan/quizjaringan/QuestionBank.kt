package com.jonathan.quizjaringan

// 250.000 skenario alamat per level × empat level. Soal dibuat saat dibutuhkan,
// bukan disimpan sebagai satu juta baris. Seluruh perhitungan IPv4 memakai Long.
internal const val SCENARIOS_PER_LEVEL = 250_000
internal data class Level(val title: String, val subtitle: String)
internal val levels = listOf(
    Level("Easy", "Dasar jaringan dan network address"),
    Level("Medium", "Protokol dan broadcast address"),
    Level("High", "Routing, keamanan dan host pertama"),
    Level("Extreme", "Analisis jaringan dan host terakhir")
)

private fun ipv4(value: Long): String = (3 downTo 0).joinToString(".") { shift -> ((value shr (shift * 8)) and 255).toString() }

private fun makeSubnetQuestion(level: Int, scenario: Int): Question {
    require(level in levels.indices && scenario in 0 until SCENARIOS_PER_LEVEL)
    // 10.0.0.0 sampai 10.3.208.143; kombinasi alamat ini unik per skenario.
    val ip = 0x0A000000L + scenario
    val prefix = 24 + scenario % 5 // /24 s.d. /28: selalu ada host yang dapat dipakai.
    val mask = (0xFFFFFFFFL shl (32 - prefix)) and 0xFFFFFFFFL
    val network = ip and mask
    val broadcast = network or (0xFFFFFFFFL xor mask)
    val first = network + 1
    val last = broadcast - 1
    val answers = listOf(network, broadcast, first, last)
    val names = listOf("network address", "broadcast address", "host pertama", "host terakhir")
    val shift = scenario % 4
    val indices = (0..3).toList().let { it.drop(shift) + it.take(shift) }
    val questionText = "Pada jaringan ${ipv4(ip)}/$prefix, berapakah ${names[level]}?"
    val choices = indices.map { ipv4(answers[it]) }
    val explanation = indices.map { choice ->
        val verdict = if (choice == level) "Benar." else "Salah untuk pertanyaan ini."
        "$verdict ${ipv4(answers[choice])} adalah ${names[choice]}. " +
                "Subnet mask: ${ipv4(mask)}; network: ${ipv4(network)}; broadcast: ${ipv4(broadcast)}. " +
                "Rentang host yang dapat digunakan: ${ipv4(first)}–${ipv4(last)}. " +
                "Jawaban yang diminta (${names[level]}) adalah ${ipv4(answers[level])}."
    }
    return Question(questionText, choices, indices.indexOf(level), explanation)
}

private data class Concept(val name: String, val meaning: String)
private val concepts = listOf(
    Concept("LAN", "jaringan yang mencakup area terbatas seperti rumah atau sekolah"),
    Concept("WAN", "jaringan yang mencakup wilayah geografis luas dan menghubungkan beberapa jaringan lokal"),
    Concept("MAN", "jaringan yang mencakup wilayah metropolitan atau satu kota"),
    Concept("PAN", "jaringan pribadi berjangkauan pendek di sekitar satu pengguna"),
    Concept("Router", "perangkat yang meneruskan paket antarjaringan berdasarkan alamat IP"),
    Concept("Switch", "perangkat yang meneruskan frame dalam LAN berdasarkan alamat MAC"),
    Concept("Hub", "perangkat yang menyalin sinyal masuk ke semua port lainnya"),
    Concept("Repeater", "perangkat yang memperkuat atau meregenerasi sinyal untuk memperpanjang jangkauan"),
    Concept("Access point", "perangkat yang menyediakan akses nirkabel ke jaringan"),
    Concept("Modem", "perangkat yang melakukan modulasi dan demodulasi untuk komunikasi melalui media tertentu"),
    Concept("DNS", "sistem yang menerjemahkan nama domain menjadi alamat IP dan data terkait"),
    Concept("DHCP", "protokol yang memberikan konfigurasi IP kepada klien secara otomatis"),
    Concept("HTTP", "protokol untuk pertukaran konten web tanpa perlindungan TLS bawaan"),
    Concept("HTTPS", "protokol HTTP yang dilindungi dengan TLS"),
    Concept("FTP", "protokol yang digunakan untuk transfer file antara klien dan server"),
    Concept("SFTP", "protokol transfer file yang berjalan melalui SSH"),
    Concept("SSH", "protokol untuk akses jarak jauh yang terenkripsi"),
    Concept("Telnet", "protokol akses terminal jarak jauh yang tidak mengenkripsi sesi secara bawaan"),
    Concept("SMTP", "protokol yang digunakan untuk mengirim dan meneruskan email"),
    Concept("IMAP", "protokol untuk mengakses dan menyinkronkan email yang tersimpan pada server"),
    Concept("POP3", "protokol untuk mengambil email dari server ke klien"),
    Concept("TCP", "protokol transport berorientasi koneksi yang menyediakan pengiriman andal dan berurutan"),
    Concept("UDP", "protokol transport tanpa koneksi yang tidak menjamin pengiriman atau urutan datagram"),
    Concept("IP", "protokol yang menyediakan pengalamatan dan pengiriman paket antarjaringan"),
    Concept("ICMP", "protokol untuk pesan kontrol dan pelaporan kesalahan dalam jaringan IP"),
    Concept("ARP", "protokol yang menemukan alamat MAC dari alamat IPv4 pada jaringan lokal"),
    Concept("NAT", "mekanisme yang menerjemahkan alamat IP ketika paket melewati perangkat jaringan"),
    Concept("Firewall", "sistem yang memfilter lalu lintas jaringan berdasarkan aturan keamanan"),
    Concept("VPN", "teknologi yang membuat koneksi jaringan privat melalui jaringan lain dengan terowongan"),
    Concept("VLAN", "pemisahan logis jaringan pada infrastruktur switch"),
    Concept("Subnet mask", "penanda yang memisahkan bagian jaringan dan host pada alamat IPv4"),
    Concept("Default gateway", "alamat perangkat yang menjadi jalur keluar menuju jaringan lain"),
    Concept("Alamat MAC", "alamat perangkat jaringan pada lapisan data link"),
    Concept("Alamat IPv4", "alamat jaringan 32 bit yang umumnya ditulis dalam empat oktet"),
    Concept("Alamat IPv6", "alamat jaringan 128 bit yang umumnya ditulis dalam notasi heksadesimal"),
    Concept("SSID", "nama yang mengidentifikasi jaringan Wi-Fi"),
    Concept("WPA3", "standar keamanan Wi-Fi yang menyediakan mekanisme autentikasi dan enkripsi modern"),
    Concept("Bandwidth", "kapasitas maksimum teoritis suatu jalur untuk mentransfer data per satuan waktu"),
    Concept("Latency", "waktu tunda yang diperlukan data untuk melakukan perjalanan melalui jaringan"),
    Concept("Throughput", "laju data aktual yang berhasil ditransfer melalui jaringan"),
    Concept("Packet loss", "kondisi ketika sebagian paket tidak tiba di tujuan"),
    Concept("Topologi star", "susunan jaringan dengan perangkat terhubung ke satu perangkat pusat"),
    Concept("Topologi bus", "susunan jaringan yang menggunakan satu media utama bersama"),
    Concept("Topologi ring", "susunan jaringan dengan perangkat terhubung membentuk lingkaran"),
    Concept("Topologi mesh", "susunan jaringan dengan banyak koneksi antarperangkat untuk menyediakan jalur alternatif"),
    Concept("Ping", "utilitas yang umumnya menggunakan ICMP Echo untuk menguji keterjangkauan host"),
    Concept("Traceroute", "utilitas untuk menelusuri jalur hop yang dilewati paket menuju tujuan"),
    Concept("Port jaringan", "nomor logis yang membantu membedakan layanan atau aplikasi pada protokol transport"),
    Concept("TLS", "protokol keamanan yang menyediakan komunikasi terenkripsi dan perlindungan integritas"),
    Concept("Proxy", "perantara yang menerima dan meneruskan permintaan antara klien dan tujuan"),
)

// Materi dibagi untuk memberi variasi setiap kelas; level adalah pengelompokan, bukan hasil uji kesulitan.
private val conceptsByLevel = listOf(
    listOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 41, 42, 43, 44),
    listOf(10, 11, 12, 13, 14, 15, 18, 19, 20, 33, 34, 35),
    listOf(16, 17, 21, 22, 23, 24, 25, 26, 30, 31, 32, 45),
    listOf(27, 28, 29, 36, 37, 38, 39, 40, 46, 47, 48, 49)
)

// Nilai negatif mengidentifikasi soal konsep; non-negatif adalah skenario subnet.
internal fun sessionIds(level: Int): List<Int> {
    val conceptIds = conceptsByLevel[level].shuffled().take(5).map { -(it + 1) }
    val subnetIds = mutableSetOf<Int>()
    while (subnetIds.size < 5) subnetIds.add(kotlin.random.Random.nextInt(SCENARIOS_PER_LEVEL))
    return (conceptIds + subnetIds).shuffled()
}

internal fun makeQuestion(level: Int, id: Int): Question {
    if (id >= 0) return makeSubnetQuestion(level, id)
    val index = -id - 1
    require(index in concepts.indices)
    val target = concepts[index]
    val others = (1..3).map { (index + it) % concepts.size }
    val optionIds = (listOf(index) + others).let {
        val shift = (index + level) % 4
        it.drop(shift) + it.take(shift)
    }
    val useDefinition = (index + level) % 2 == 0
    val text = if (useDefinition) "Apa pengertian atau fungsi ${target.name}?" else "Istilah apa yang sesuai dengan deskripsi berikut: ${target.meaning}?"
    val choices = optionIds.map { n -> if (useDefinition) concepts[n].meaning.replaceFirstChar { it.uppercase() } else concepts[n].name }
    val explanations = optionIds.map { n ->
        val c = concepts[n]
        val status = if (n == index) "Benar." else "Belum tepat untuk soal ini."
        "$status ${c.name} adalah ${c.meaning}. Jawaban yang sesuai adalah ${target.name}."
    }
    return Question(text, choices, optionIds.indexOf(index), explanations)
}
