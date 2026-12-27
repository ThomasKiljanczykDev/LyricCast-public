
package dev.thomas_kiljanczyk.lyriccast.feature.song.impl.ui.song_editor

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.thomas_kiljanczyk.lyriccast.common.logging.Logger
import dev.thomas_kiljanczyk.lyriccast.core.domain.use_case.shared.GetCategoriesWithNullOptionUseCase
import dev.thomas_kiljanczyk.lyriccast.core.domain.use_case.song_editor.GetSongTitlesUseCase
import dev.thomas_kiljanczyk.lyriccast.core.domain.use_case.song_editor.ValidateSongTitleUseCase
import dev.thomas_kiljanczyk.lyriccast.core.model.CategoryItem
import dev.thomas_kiljanczyk.lyriccast.core.model.Song
import dev.thomas_kiljanczyk.lyriccast.core.model.enums.NameValidationState
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.domain.LoadSongUseCase
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.domain.SaveSongUseCase
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.model.LoadSongResult
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.model.SaveSongResult
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlin.uuid.Uuid
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

data class LyricsSection(
    val name: String, val content: String = ""
)

interface SongEditorState {
    val categories: ImmutableList<CategoryItem?>
    val songTitle: String
    val songCategory: CategoryItem?
    val lyricsSectionName: String
    val lyricsSectionContent: String
    val lyricsSections: List<String>
    val currentSectionIndex: Int
    val titleValidationState: NameValidationState
    val sectionNameValidationState: NameValidationState
    val canSave: Boolean
}

class MutableSongEditorState : SongEditorState {
    override var categories by mutableStateOf<ImmutableList<CategoryItem?>>(persistentListOf(null))
    override var songTitle by mutableStateOf("")
    override var songCategory by mutableStateOf<CategoryItem?>(null)
    override var lyricsSectionName by mutableStateOf("")
    override var lyricsSectionContent by mutableStateOf("")
    override var lyricsSections by mutableStateOf<List<String>>(listOf())
    override var currentSectionIndex by mutableIntStateOf(0)
    override var titleValidationState by mutableStateOf(NameValidationState.VALID)
    override var sectionNameValidationState by mutableStateOf(NameValidationState.VALID)

    override val canSave by derivedStateOf {
        titleValidationState == NameValidationState.VALID &&
            sectionNameValidationState == NameValidationState.VALID &&
            songTitle.isNotBlank() &&
            lyricsSections.all { it.isNotBlank() }
    }
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class SongEditorViewModel(
    getCategoriesWithNullOptionUseCase: GetCategoriesWithNullOptionUseCase,
    getSongTitlesUseCase: GetSongTitlesUseCase,
    private val validateSongTitleUseCase: ValidateSongTitleUseCase,
    private val saveSongUseCase: SaveSongUseCase,
    private val loadSongUseCase: LoadSongUseCase
) : ViewModel() {

    private companion object {
        val logger = Logger("SongEditorModel")
    }

    private var songId: Uuid? = null

    private var editedSong: Song? = null

    private var songTitles: Set<String> = setOf()

    val state: SongEditorState
        field = MutableSongEditorState()

    private val sections: MutableList<LyricsSection> = mutableListOf()

    init {
        getSongTitlesUseCase()
            .onEach { titles -> songTitles = titles }
            .launchIn(viewModelScope)

        getCategoriesWithNullOptionUseCase()
            .onEach { categoryItems -> state.categories = categoryItems }
            .launchIn(viewModelScope)
    }

    fun setSongTitle(newSongTitle: String) {
        val validationState = validateSongTitle(newSongTitle)

        state.apply {
            songTitle = newSongTitle
            titleValidationState = validationState
        }
    }

    fun setCategory(categoryItem: CategoryItem?) {
        state.songCategory = categoryItem
    }

    fun selectSection(index: Int) {
        if (index !in sections.indices) return

        val section = sections[index]
        val validationState = validateSectionName(section.name)

        state.apply {
            currentSectionIndex = index
            lyricsSectionName = section.name
            lyricsSectionContent = section.content
            lyricsSections = sections.map { it.name }
            sectionNameValidationState = validationState
        }
    }

    fun moveSectionLeft() {
        val currentIndex = state.currentSectionIndex

        if (currentIndex <= 0 || sections.isEmpty()) return

        val section = sections.removeAt(currentIndex)
        sections.add(currentIndex - 1, section)

        state.apply {
            currentSectionIndex = currentIndex - 1
            lyricsSections = sections.map { it.name }
        }
    }

    fun moveSectionRight() {
        val currentIndex = state.currentSectionIndex

        if (currentIndex >= sections.size - 1 || sections.isEmpty()) return

        val section = sections.removeAt(currentIndex)
        sections.add(currentIndex + 1, section)

        state.apply {
            currentSectionIndex = currentIndex + 1
            lyricsSections = sections.map { it.name }
        }
    }

    fun deleteCurrentSection() {
        if (sections.size <= 1) return

        val currentIndex = state.currentSectionIndex
        if (currentIndex !in sections.indices) return

        sections.removeAt(currentIndex)

        val newIndex = currentIndex.coerceAtMost(sections.size - 1).coerceAtLeast(0)
        if (sections.isNotEmpty()) {
            selectSection(newIndex)
        }

        state.lyricsSections = sections.map { it.name }
    }

    fun addNewSection(name: String) {
        val newSection = LyricsSection(
            name = name, content = ""
        )
        sections.add(newSection)

        val newIndex = sections.size - 1

        state.apply {
            lyricsSections = sections.map { it.name }
            lyricsSectionName = newSection.name
            lyricsSectionContent = newSection.content
            currentSectionIndex = newIndex
        }
    }

    fun validateSongTitle(songTitle: String): NameValidationState {
        return validateSongTitleUseCase(
            songTitle = songTitle,
            existingTitles = songTitles,
            currentTitle = editedSong?.title
        )
    }

    suspend fun loadSong(songId: Uuid) {
        when (val result = loadSongUseCase(songId)) {
            is LoadSongResult.Success -> {
                val song = result.song
                editedSong = song
                this.songId = song.id

                sections.clear()
                sections.addAll(result.sections)

                val categoryItem = song.category?.let { CategoryItem(it) }

                state.apply {
                    songCategory = categoryItem
                    songTitle = song.title
                }

                if (sections.isNotEmpty()) {
                    selectSection(0)
                }
            }

            is LoadSongResult.Error -> {
                logger.error("Failed to load song: ${result.message}")
            }
        }
    }

    suspend fun saveSong(): SaveSongResult {
        return saveSongUseCase(
            songId = songId,
            title = state.songTitle,
            sections = sections,
            category = state.songCategory,
            existingTitles = songTitles,
            currentTitle = editedSong?.title
        )
    }

    fun updateSectionName(index: Int, newSectionName: String) {
        if (index !in sections.indices) return

        val validationState = validateSectionName(newSectionName)
        val section = sections[index]

        if (section.name == newSectionName) {
            state.sectionNameValidationState = validationState
            return
        }

        val existingSectionWithSameName = sections.find { it.name == newSectionName }

        if (validationState == NameValidationState.VALID) {
            sections[index] = section.copy(
                name = newSectionName,
                content = existingSectionWithSameName?.content ?: section.content
            )
        }

        state.apply {
            lyricsSectionName = newSectionName
            sectionNameValidationState = validationState
            if (validationState == NameValidationState.VALID) {
                lyricsSections = sections.map { it.name }
            }
            if (existingSectionWithSameName != null) {
                lyricsSectionContent = existingSectionWithSameName.content
            }
        }
    }

    private fun validateSectionName(sectionName: String): NameValidationState {
        if (sectionName.isBlank()) {
            return NameValidationState.EMPTY
        }
        return NameValidationState.VALID
    }

    fun setSectionText(sectionText: String) {
        val currentIndex = state.currentSectionIndex

        if (currentIndex !in sections.indices) return

        sections[currentIndex] = sections[currentIndex].copy(content = sectionText)
        state.lyricsSectionContent = sectionText
    }
}
