package com.example.data.repository

import com.example.data.model.AudioTrack
import com.example.data.model.CaptionCue
import com.example.data.model.Industry
import com.example.data.model.Movie
import com.example.data.model.MovieGenre
import com.example.data.model.SubtitleTrack

object MovieRepository {

  private val sampleCaptionsEnglish = listOf(
    CaptionCue(0L, 4000L, "[Theme Music Playing]"),
    CaptionCue(4500L, 9000L, "Deep space exploration: System coordinates locked."),
    CaptionCue(9500L, 14000L, "Commander, all warp drives are functioning at 100% capacity."),
    CaptionCue(14500L, 19000L, "Preparing for synchronization across long-distance hyperlanes."),
    CaptionCue(19500L, 25000L, "Hold on tight, the singularity horizon is approaching!")
  )

  private val sampleCaptionsUrdu = listOf(
    CaptionCue(0L, 4000L, "[تھیم میوزک چل رہا ہے]"),
    CaptionCue(4500L, 9000L, "خلا کی گہرائیوں میں مشن شروع ہو چکا ہے۔"),
    CaptionCue(9500L, 14000L, "تمام سسٹمز پوری صلاحیت کے ساتھ کام کر رہے ہیں۔"),
    CaptionCue(14500L, 19000L, "طویل فاصلے سے رابطے کی ہم آہنگی مکمل۔"),
    CaptionCue(19500L, 25000L, "تیار ہو جائیں، ہم منزل کے قریب پہنچ رہے ہیں!")
  )

  private val sampleCaptionsHindi = listOf(
    CaptionCue(0L, 4000L, "[थीम संगीत बज रहा है]"),
    CaptionCue(4500L, 9000L, "गहरे अंतरिक्ष में मिशन शुरू हो चुका है।"),
    CaptionCue(9500L, 14000L, "सभी सिस्टम पूरी क्षमता से काम कर रहे हैं।"),
    CaptionCue(14500L, 19000L, "लंबी दूरी से वॉच सिंक तैयार है।"),
    CaptionCue(19500L, 25000L, "संभल जाइए, हम नई दुनिया में प्रवेश कर रहे हैं!")
  )

  val allMovies: List<Movie> = listOf(
    Movie(
      id = "mov_01",
      title = "Interstellar Horizon",
      originalTitle = "Interstellar Horizon",
      industry = Industry.HOLLYWOOD,
      genres = listOf(MovieGenre.SCI_FI, MovieGenre.ADVENTURE, MovieGenre.DRAMA),
      year = 2024,
      durationMinutes = 169,
      rating = 8.9f,
      ageRating = "PG-13",
      synopsis = "A team of daring explorers travel through a newly discovered wormhole in deep space to find a hospitable sanctuary for humanity.",
      posterUrl = "https://images.unsplash.com/photo-1506703719100-a0f3a48c0f86?w=600&auto=format&fit=crop&q=80",
      backdropUrl = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=1200&auto=format&fit=crop&q=80",
      videoStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
      audioTracks = listOf(
        AudioTrack("a1", "English (Dolby Atmos 5.1)", "en", true),
        AudioTrack("a2", "Hindi Dubbed (5.1)", "hi"),
        AudioTrack("a3", "Urdu Dubbed (Studio Clean)", "ur"),
        AudioTrack("a4", "Spanish Dubbed (Latino)", "es")
      ),
      subtitleTracks = listOf(
        SubtitleTrack("s1", "English [CC]", "en"),
        SubtitleTrack("s2", "Urdu (اردو)", "ur"),
        SubtitleTrack("s3", "Hindi (हिन्दी)", "hi"),
        SubtitleTrack("s4", "Spanish (Español)", "es")
      ),
      captionCues = mapOf("en" to sampleCaptionsEnglish, "ur" to sampleCaptionsUrdu, "hi" to sampleCaptionsHindi),
      cast = listOf("Matthew McConaughey", "Anne Hathaway", "Jessica Chastain"),
      director = "Christopher Nolan",
      isFeatured = true,
      isTrending = true,
      isDubbedHindiUrdu = true
    ),
    Movie(
      id = "mov_02",
      title = "Jawan: The Last Stand",
      originalTitle = "जवान / Jawan",
      industry = Industry.BOLLYWOOD,
      genres = listOf(MovieGenre.ACTION, MovieGenre.THRILLER, MovieGenre.DRAMA),
      year = 2024,
      durationMinutes = 171,
      rating = 8.7f,
      ageRating = "U/A 16+",
      synopsis = "A high-octane emotional journey of an enigmatic soldier driven by a personal vendetta to right the wrongs in society while keeping a promise made years ago.",
      posterUrl = "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=600&auto=format&fit=crop&q=80",
      backdropUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1200&auto=format&fit=crop&q=80",
      videoStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4",
      audioTracks = listOf(
        AudioTrack("a1", "Hindi (Original Dolby 5.1)", "hi", true),
        AudioTrack("a2", "Urdu Dubbed (Original Voices)", "ur"),
        AudioTrack("a3", "English Dubbed", "en")
      ),
      subtitleTracks = listOf(
        SubtitleTrack("s1", "English [CC]", "en"),
        SubtitleTrack("s2", "Urdu (اردو)", "ur"),
        SubtitleTrack("s3", "Hindi (हिन्दी)", "hi")
      ),
      captionCues = mapOf("en" to sampleCaptionsEnglish, "ur" to sampleCaptionsUrdu, "hi" to sampleCaptionsHindi),
      cast = listOf("Shah Rukh Khan", "Nayanthara", "Vijay Sethupathi", "Deepika Padukone"),
      director = "Atlee Kumar",
      isFeatured = true,
      isTrending = true,
      isNewRelease = true,
      isDubbedHindiUrdu = true
    ),
    Movie(
      id = "mov_03",
      title = "Shadows in the Woods",
      originalTitle = "Shadows in the Woods",
      industry = Industry.HOLLYWOOD,
      genres = listOf(MovieGenre.HORROR, MovieGenre.THRILLER),
      year = 2023,
      durationMinutes = 104,
      rating = 7.8f,
      ageRating = "R",
      synopsis = "Deep in the Blackwood forest, an ancient entity awakens as a group of friends unknowingly trespass upon consecrated ground during a blood moon.",
      posterUrl = "https://images.unsplash.com/photo-1509248961158-e54f6934749c?w=600&auto=format&fit=crop&q=80",
      backdropUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1200&auto=format&fit=crop&q=80",
      videoStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
      audioTracks = listOf(
        AudioTrack("a1", "English (Original)", "en", true),
        AudioTrack("a2", "Hindi Dubbed", "hi"),
        AudioTrack("a3", "Urdu Dubbed", "ur")
      ),
      subtitleTracks = listOf(
        SubtitleTrack("s1", "English [CC]", "en"),
        SubtitleTrack("s2", "Urdu", "ur"),
        SubtitleTrack("s3", "Hindi", "hi")
      ),
      captionCues = mapOf("en" to sampleCaptionsEnglish),
      cast = listOf("Mia Goth", "Patrick Wilson", "Vera Farmiga"),
      director = "James Wan",
      isTrending = true,
      isDubbedHindiUrdu = true
    ),
    Movie(
      id = "mov_04",
      title = "Hera Pheri 3: Ultimate Chaos",
      originalTitle = "फिर हेरा फेरी 3",
      industry = Industry.BOLLYWOOD,
      genres = listOf(MovieGenre.COMEDY, MovieGenre.DRAMA),
      year = 2024,
      durationMinutes = 142,
      rating = 8.5f,
      ageRating = "U",
      synopsis = "Raju, Shyam, and Baburao return in an even wilder comedic ride involving antique coins, mistaken identities, and double-dealing underworld dons.",
      posterUrl = "https://images.unsplash.com/photo-1514306191717-452ec28c7814?w=600&auto=format&fit=crop&q=80",
      backdropUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=1200&auto=format&fit=crop&q=80",
      videoStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
      audioTracks = listOf(
        AudioTrack("a1", "Hindi (Original 5.1)", "hi", true),
        AudioTrack("a2", "Urdu Clear Dub", "ur"),
        AudioTrack("a3", "English Dubbed", "en")
      ),
      subtitleTracks = listOf(
        SubtitleTrack("s1", "English [CC]", "en"),
        SubtitleTrack("s2", "Urdu", "ur"),
        SubtitleTrack("s3", "Hindi", "hi")
      ),
      captionCues = mapOf("en" to sampleCaptionsEnglish),
      cast = listOf("Akshay Kumar", "Suniel Shetty", "Paresh Rawal"),
      director = "Priyadarshan",
      isTrending = true,
      isNewRelease = true,
      isDubbedHindiUrdu = true
    ),
    Movie(
      id = "mov_05",
      title = "Cyber City 2099",
      originalTitle = "Cyber City 2099",
      industry = Industry.HOLLYWOOD,
      genres = listOf(MovieGenre.SCI_FI, MovieGenre.ACTION),
      year = 2024,
      durationMinutes = 128,
      rating = 8.4f,
      ageRating = "PG-13",
      synopsis = "In a neon-drenched metropolis ruled by neural networks, a renegade hacker and a cybernetic detective uncover a conspiracy that threatens human free will.",
      posterUrl = "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=600&auto=format&fit=crop&q=80",
      backdropUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=1200&auto=format&fit=crop&q=80",
      videoStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
      audioTracks = listOf(
        AudioTrack("a1", "English (Original)", "en", true),
        AudioTrack("a2", "Hindi Dubbed", "hi"),
        AudioTrack("a3", "Spanish Dubbed", "es")
      ),
      subtitleTracks = listOf(
        SubtitleTrack("s1", "English [CC]", "en"),
        SubtitleTrack("s2", "Urdu", "ur"),
        SubtitleTrack("s3", "Hindi", "hi")
      ),
      captionCues = mapOf("en" to sampleCaptionsEnglish),
      cast = listOf("Keanu Reeves", "Ana de Armas", "Hiroyuki Sanada"),
      director = "Denis Villeneuve",
      isTrending = true,
      isDubbedHindiUrdu = true
    ),
    Movie(
      id = "mov_06",
      title = "The Legend of the Forest Fox",
      originalTitle = "The Legend of the Forest Fox",
      industry = Industry.ANIMATION,
      genres = listOf(MovieGenre.ANIMATION, MovieGenre.ADVENTURE, MovieGenre.COMEDY),
      year = 2023,
      durationMinutes = 98,
      rating = 8.6f,
      ageRating = "G",
      synopsis = "A spirited young fox with enchanted blue fire embarks across magical mountains to unite the creature clans against the encroaching shadow frost.",
      posterUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=600&auto=format&fit=crop&q=80",
      backdropUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1200&auto=format&fit=crop&q=80",
      videoStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
      audioTracks = listOf(
        AudioTrack("a1", "English (Original)", "en", true),
        AudioTrack("a2", "Hindi Dubbed (Kids Favorite)", "hi"),
        AudioTrack("a3", "Urdu Dubbed", "ur")
      ),
      subtitleTracks = listOf(
        SubtitleTrack("s1", "English [CC]", "en"),
        SubtitleTrack("s2", "Urdu", "ur"),
        SubtitleTrack("s3", "Hindi", "hi")
      ),
      captionCues = mapOf("en" to sampleCaptionsEnglish),
      cast = listOf("Tom Holland", "Zendaya", "Awkwafina"),
      director = "Hayao Miyazaki Inspired",
      isTrending = false,
      isDubbedHindiUrdu = true
    ),
    Movie(
      id = "mov_07",
      title = "Stree 2: Sarkata Ka Aatank",
      originalTitle = "स्त्री 2",
      industry = Industry.BOLLYWOOD,
      genres = listOf(MovieGenre.HORROR, MovieGenre.COMEDY),
      year = 2024,
      durationMinutes = 147,
      rating = 8.3f,
      ageRating = "U/A 13+",
      synopsis = "The town of Chanderi faces a terrifying new headless nemesis. Vicky, Bittu, Jana, and the mystery girl team up once again with unexpected spectral allies.",
      posterUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=600&auto=format&fit=crop&q=80",
      backdropUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1200&auto=format&fit=crop&q=80",
      videoStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
      audioTracks = listOf(
        AudioTrack("a1", "Hindi (Original)", "hi", true),
        AudioTrack("a2", "Urdu Dubbed", "ur"),
        AudioTrack("a3", "English Subbed", "en")
      ),
      subtitleTracks = listOf(
        SubtitleTrack("s1", "English [CC]", "en"),
        SubtitleTrack("s2", "Urdu", "ur"),
        SubtitleTrack("s3", "Hindi", "hi")
      ),
      captionCues = mapOf("en" to sampleCaptionsEnglish),
      cast = listOf("Rajkummar Rao", "Shraddha Kapoor", "Pankaj Tripathi"),
      director = "Amar Kaushik",
      isTrending = true,
      isNewRelease = true,
      isDubbedHindiUrdu = true
    ),
    Movie(
      id = "mov_08",
      title = "Dune: Prophecy & Power",
      originalTitle = "Dune: Prophecy & Power",
      industry = Industry.HOLLYWOOD,
      genres = listOf(MovieGenre.SCI_FI, MovieGenre.ADVENTURE, MovieGenre.ACTION),
      year = 2024,
      durationMinutes = 166,
      rating = 8.8f,
      ageRating = "PG-13",
      synopsis = "Paul Atreides unites with Chani and the Fremen while seeking vengeance against the conspirators who destroyed his noble family.",
      posterUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=600&auto=format&fit=crop&q=80",
      backdropUrl = "https://images.unsplash.com/photo-1506703719100-a0f3a48c0f86?w=1200&auto=format&fit=crop&q=80",
      videoStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
      audioTracks = listOf(
        AudioTrack("a1", "English (Dolby Atmos)", "en", true),
        AudioTrack("a2", "Hindi Dubbed", "hi"),
        AudioTrack("a3", "Urdu Dubbed", "ur"),
        AudioTrack("a4", "Spanish Dubbed", "es")
      ),
      subtitleTracks = listOf(
        SubtitleTrack("s1", "English [CC]", "en"),
        SubtitleTrack("s2", "Urdu (اردو)", "ur"),
        SubtitleTrack("s3", "Hindi (हिन्दी)", "hi")
      ),
      captionCues = mapOf("en" to sampleCaptionsEnglish),
      cast = listOf("Timothée Chalamet", "Zendaya", "Rebecca Ferguson"),
      director = "Denis Villeneuve",
      isFeatured = true,
      isTrending = true,
      isDubbedHindiUrdu = true
    ),
    Movie(
      id = "mov_09",
      title = "Chhota Bheem & The Alien Galaxy",
      originalTitle = "छोटा भीम / Chhota Bheem",
      industry = Industry.ANIMATION,
      genres = listOf(MovieGenre.ANIMATION, MovieGenre.COMEDY, MovieGenre.SCI_FI),
      year = 2024,
      durationMinutes = 95,
      rating = 8.0f,
      ageRating = "G",
      synopsis = "Bheem and his friends from Dholakpur find an extraterrestrial star-ship and set out into the cosmos to rescue captured galactic friends.",
      posterUrl = "https://images.unsplash.com/photo-1579783902614-a3fb3927b675?w=600&auto=format&fit=crop&q=80",
      backdropUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=1200&auto=format&fit=crop&q=80",
      videoStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
      audioTracks = listOf(
        AudioTrack("a1", "Hindi (Original)", "hi", true),
        AudioTrack("a2", "Urdu Dubbed", "ur"),
        AudioTrack("a3", "English Dubbed", "en")
      ),
      subtitleTracks = listOf(
        SubtitleTrack("s1", "English [CC]", "en"),
        SubtitleTrack("s2", "Urdu", "ur"),
        SubtitleTrack("s3", "Hindi", "hi")
      ),
      captionCues = mapOf("en" to sampleCaptionsEnglish),
      cast = listOf("Parignya Pandya", "Rupa Bhimani", "Jigna Bhardwaj"),
      director = "Rajiv Chilaka",
      isTrending = false,
      isNewRelease = true,
      isDubbedHindiUrdu = true
    ),
    Movie(
      id = "mov_10",
      title = "The Conjuring: Demonic Bells",
      originalTitle = "The Conjuring: Demonic Bells",
      industry = Industry.HOLLYWOOD,
      genres = listOf(MovieGenre.HORROR, MovieGenre.THRILLER),
      year = 2024,
      durationMinutes = 115,
      rating = 8.1f,
      ageRating = "R",
      synopsis = "Paranormal investigators Ed and Lorraine Warren confront their most sinister case yet in an isolated monastery high in the European Alps.",
      posterUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=600&auto=format&fit=crop&q=80",
      backdropUrl = "https://images.unsplash.com/photo-1509248961158-e54f6934749c?w=1200&auto=format&fit=crop&q=80",
      videoStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
      audioTracks = listOf(
        AudioTrack("a1", "English (Original)", "en", true),
        AudioTrack("a2", "Hindi Dubbed", "hi"),
        AudioTrack("a3", "Urdu Dubbed", "ur")
      ),
      subtitleTracks = listOf(
        SubtitleTrack("s1", "English [CC]", "en"),
        SubtitleTrack("s2", "Urdu", "ur"),
        SubtitleTrack("s3", "Hindi", "hi")
      ),
      captionCues = mapOf("en" to sampleCaptionsEnglish),
      cast = listOf("Patrick Wilson", "Vera Farmiga", "Taissa Farmiga"),
      director = "Michael Chaves",
      isTrending = true,
      isDubbedHindiUrdu = true
    )
  )

  fun getMovieById(id: String): Movie? = allMovies.find { it.id == id }

  fun filterMovies(
    query: String,
    selectedIndustry: Industry?,
    selectedGenre: MovieGenre?,
    hindiUrduOnly: Boolean,
    minRating: Float = 0f
  ): List<Movie> {
    return allMovies.filter { movie ->
      val matchesQuery = query.isBlank() ||
        movie.title.contains(query, ignoreCase = true) ||
        (movie.originalTitle?.contains(query, ignoreCase = true) == true) ||
        movie.cast.any { it.contains(query, ignoreCase = true) } ||
        movie.genres.any { it.title.contains(query, ignoreCase = true) }

      val matchesIndustry = selectedIndustry == null || movie.industry == selectedIndustry
      val matchesGenre = selectedGenre == null || movie.genres.contains(selectedGenre)
      val matchesDub = !hindiUrduOnly || movie.isDubbedHindiUrdu
      val matchesRating = movie.rating >= minRating

      matchesQuery && matchesIndustry && matchesGenre && matchesDub && matchesRating
    }
  }
}
