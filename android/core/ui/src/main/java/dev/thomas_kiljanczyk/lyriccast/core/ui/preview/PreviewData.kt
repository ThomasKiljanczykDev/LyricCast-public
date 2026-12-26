package dev.thomas_kiljanczyk.lyriccast.core.ui.preview

import dev.thomas_kiljanczyk.lyriccast.common.helpers.UUIDv7
import dev.thomas_kiljanczyk.lyriccast.core.designsystem.color.BaseColors
import dev.thomas_kiljanczyk.lyriccast.core.model.Category
import dev.thomas_kiljanczyk.lyriccast.core.model.CategoryItem
import dev.thomas_kiljanczyk.lyriccast.core.model.SetlistItem
import dev.thomas_kiljanczyk.lyriccast.core.model.SongItem
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList

/**
 * Centralized preview data constants to avoid duplication across Compose preview functions
 */
object PreviewData {

    val hymnsCategory = CategoryItem(Category(name = "Hymns", color = BaseColors.NavajoWhite))
    val contemporaryCategory =
        CategoryItem(Category(name = "Contemporary", color = BaseColors.LightSteelBlue))
    val popCategory = CategoryItem(Category(name = "Pop", color = BaseColors.Tomato))
    val rockCategory = CategoryItem(Category(name = "Rock", color = BaseColors.RoyalBlue))
    val jazzCategory = CategoryItem(Category(name = "Jazz", color = BaseColors.SlateGray))

    val sampleCategories = listOf(
        hymnsCategory,
        contemporaryCategory,
        popCategory,
        rockCategory,
        jazzCategory
    ).toImmutableList()

    val sampleCategoriesWithNull = listOf(
        null,
        *sampleCategories.toTypedArray()
    ).toImmutableList()

    val amazingGrace = SongItem(
        id = UUIDv7.randomUUID(),
        title = "Amazing Grace",
        lyricsMap = persistentMapOf(
            "Verse 1" to """
                Amazing grace how sweet the sound
                That saved a wretch like me
                I once was lost but now am found
                Was blind but now I see
            """.trimIndent(),
            "Verse 2" to """
                'Twas grace that taught my heart to fear
                And grace my fears relieved
                How precious did that grace appear
                The hour I first believed
            """.trimIndent(),
            "Chorus" to """
                Amazing grace how sweet the sound
                That saved a wretch like me
            """.trimIndent()
        ),
        presentation = persistentListOf("Verse 1", "Chorus", "Verse 2", "Chorus"),
        category = hymnsCategory
    )

    val howGreatThouArt = SongItem(
        id = UUIDv7.randomUUID(),
        title = "How Great Thou Art",
        lyricsMap = persistentMapOf(
            "Verse 1" to """
                O Lord my God when I in awesome wonder
                Consider all the worlds thy hands have made
                I see the stars I hear the rolling thunder
                Thy power throughout the universe displayed
            """.trimIndent(),
            "Chorus" to """
                Then sings my soul my Savior God to thee
                How great thou art how great thou art
                Then sings my soul my Savior God to thee
                How great thou art how great thou art
            """.trimIndent(),
            "Verse 2" to """
                When through the woods and forest glades I wander
                And hear the birds sing sweetly in the trees
                When I look down from lofty mountain grandeur
                And hear the brook and feel the gentle breeze
            """.trimIndent()
        ),
        presentation = persistentListOf("Verse 1", "Chorus", "Verse 2", "Chorus"),
        category = hymnsCategory
    )

    val beStillMySoul = SongItem(
        id = UUIDv7.randomUUID(),
        title = "Be Still My Soul",
        lyricsMap = persistentMapOf(
            "Verse 1" to """
                Be still my soul the Lord is on thy side
                Bear patiently the cross of grief or pain
                Leave to thy God to order and provide
                In every change He faithful will remain
            """.trimIndent(),
            "Verse 2" to """
                Be still my soul thy God doth undertake
                To guide the future as He has the past
                Thy hope thy confidence let nothing shake
                All now mysterious shall be bright at last
            """.trimIndent(),
            "Chorus" to """
                Be still my soul when dearest friends depart
                And all is darkened in the vale of tears
                Then shalt thou better know His love His heart
                Who comes to soothe thy sorrow and thy fears
            """.trimIndent()
        ),
        presentation = persistentListOf("Verse 1", "Chorus", "Verse 2", "Chorus"),
        category = hymnsCategory
    )

    val sampleSong1 = SongItem(
        id = UUIDv7.randomUUID(),
        title = "Sample Song 1",
        lyricsMap = persistentMapOf(),
        presentation = persistentListOf(),
        category = null
    )

    val sampleSong2 = SongItem(
        id = UUIDv7.randomUUID(),
        title = "Sample Song 2",
        lyricsMap = persistentMapOf(),
        presentation = persistentListOf(),
        category = hymnsCategory
    )

    val sampleSong3 = SongItem(
        id = UUIDv7.randomUUID(),
        title = "Sample Song 3",
        lyricsMap = persistentMapOf(),
        presentation = persistentListOf(),
        category = null
    )

    val sampleSongs = listOf(
        amazingGrace,
        howGreatThouArt,
        beStillMySoul,
        sampleSong1,
        sampleSong2,
        sampleSong3
    ).toImmutableList()

    val sampleSetlists = listOf(
        SetlistItem(
            id = UUIDv7.randomUUID(),
            name = "Sunday Service",
            presentation = listOf(
                amazingGrace,
                howGreatThouArt,
                beStillMySoul,
                sampleSong1,
                sampleSong2
            ).toImmutableList()
        ),
        SetlistItem(
            id = UUIDv7.randomUUID(),
            name = "Youth Night",
            presentation = listOf(sampleSong1, sampleSong2, sampleSong3).toImmutableList()
        ),
        SetlistItem(
            id = UUIDv7.randomUUID(),
            name = "Empty Setlist",
            presentation = persistentListOf()
        )
    ).toImmutableList()

    val categoryColors = listOf(
        BaseColors.Maroon,
        BaseColors.Tomato,
        BaseColors.GoldenRod,
        BaseColors.OliveDrab
    )

    fun createSampleCategoriesForManager(count: Int): List<CategoryItem> = List(count) { index ->
        CategoryItem(
            name = "Category $index",
            color = categoryColors[index % categoryColors.size]
        )
    }

    val sampleSongsWithLyrics = listOf(
        amazingGrace,
        howGreatThouArt.copy(isSelected = true),
        beStillMySoul
    ).toImmutableList()

    // Demo data for the rendered README screenshots. Kept apart from the preview fixtures above:
    // those carry placeholder rows and uncategorised songs, which are fine in the IDE and wrong in
    // a README. Lyrics are Lorem ipsum so they read the same in every locale.
    val sampleLyrics: String =
        """
            Lorem ipsum
            dolor sit amet
            consectetur adipiscing elit
            sed do eiusmod tempor incididunt
            ut labore et dolore
        """.trimIndent()

    val goodStuffCategory = CategoryItem(Category(name = "GOOD STUFF", color = -12490271))
    val favoritesCategory = CategoryItem(Category(name = "FAVORITES", color = -2448096))
    val mehCategory = CategoryItem(Category(name = "MEH", color = -40121))

    val screenshotCategories = listOf(
        goodStuffCategory,
        favoritesCategory,
        mehCategory
    ).toImmutableList()

    val screenshotCategoriesWithNull = listOf(
        null,
        *screenshotCategories.toTypedArray()
    ).toImmutableList()

    private fun screenshotSong(title: String, category: CategoryItem?) = SongItem(
        id = UUIDv7.randomUUID(),
        title = title,
        lyricsMap = persistentMapOf("Verse 1" to sampleLyrics, "Chorus" to sampleLyrics),
        presentation = persistentListOf("Verse 1", "Chorus"),
        category = category
    )

    val aSong = screenshotSong("A Song", goodStuffCategory)
    val awesomeSong = screenshotSong("Awesome Song", favoritesCategory)
    val greatSong = screenshotSong("Great Song", favoritesCategory)
    val magnificentSong = screenshotSong("Magnificent Song", mehCategory)
    val theSong = screenshotSong("THE Song", goodStuffCategory)

    val screenshotSongs = listOf(
        aSong, awesomeSong, greatSong, magnificentSong, theSong
    ).toImmutableList()

    const val screenshotSetlistName: String = "A Setlist"
}
