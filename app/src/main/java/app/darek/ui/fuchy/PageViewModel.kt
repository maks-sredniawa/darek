package app.darek.ui.fuchy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.darek.MainApplication
import app.darek.data.AppPreferences
import app.darek.fuchy.Fuchy
import app.darek.fuchy.FuchyPage
import app.darek.fuchy.Listing
import app.darek.fuchy.PageFetch
import app.darek.fuchy.PageRow
import app.darek.fuchy.pageRows
import app.darek.listen.Command
import app.darek.listen.Persona
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface PageLoad {
    data object Loading : PageLoad

    data object NoInternet : PageLoad

    data object Failed : PageLoad

    data object NewerFormat : PageLoad

    data class Listed(
        val listings: List<Listing>,
    ) : PageLoad
}

/**
 * [own] is Darek's own fucha, shown whatever the network says (phase-3.md section 5). [waiting] are the
 * IDs whose update widens what the fucha may do, so automatic updates left them for the user.
 */
data class PageUiState(
    val load: PageLoad = PageLoad.Loading,
    val own: FuchaRow? = null,
    val rows: List<PageRow> = emptyList(),
    val autoUpdated: List<String> = emptyList(),
    val waiting: Set<String> = emptySet(),
    val persona: Persona = Persona.DAREK,
    val numberAsk: NumberAsk? = null,
)

private data class Fetched(
    val load: PageLoad = PageLoad.Loading,
    val autoUpdated: List<String> = emptyList(),
    val waiting: Set<String> = emptySet(),
)

/** *Strona z fuchami* (phase-F.md section 7): opening it is the first time a fresh install connects anywhere. */
class PageViewModel(
    private val page: FuchyPage,
    private val fuchy: Fuchy,
    private val preferences: AppPreferences,
) : ViewModel() {
    private val fetched = MutableStateFlow(Fetched())
    private val numberAsk = MutableStateFlow<NumberAsk?>(null)
    private val askToCall = Channel<Unit>(Channel.BUFFERED)

    /** A Number was saved, so `CALL_PHONE` is asked for if it is missing. */
    val asksToCall: Flow<Unit> = askToCall.receiveAsFlow()

    val state: StateFlow<PageUiState> =
        combine(
            fetched,
            fuchy.installed,
            preferences.showProfanity,
            preferences.persona,
            numberAsk,
        ) { fetched, installed, showProfanity, persona, numberAsk ->
            val listings = (fetched.load as? PageLoad.Listed)?.listings.orEmpty()
            PageUiState(
                fetched.load,
                installed.firstOrNull { it.fucha.bundled }?.let { FuchaRow(it, offBecause = null) },
                pageRows(listings, installed, showProfanity),
                fetched.autoUpdated,
                fetched.waiting,
                persona,
                numberAsk,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PageUiState())

    init {
        load()
    }

    fun retry() = load()

    fun askNumber(calling: Calling) {
        numberAsk.value = NumberAsk.of(calling)
    }

    fun typeNumber(
        command: Command,
        typed: String,
    ) {
        numberAsk.value = numberAsk.value?.typed(command, typed)
    }

    fun saveNumbers() {
        val ask = numberAsk.value ?: return
        val numbers = ask.numbers() ?: return run { numberAsk.value = ask.refused() }
        numberAsk.value = null
        viewModelScope.launch {
            numbers.forEach { (command, number) -> fuchy.setNumber(command, number) }
            if (numbers.any { it.second != null }) askToCall.send(Unit)
        }
    }

    fun dismissNumbers() {
        numberAsk.value = null
    }

    private fun load() {
        fetched.value = Fetched()
        viewModelScope.launch {
            fetched.value =
                when (val fetch = page.read()) {
                    PageFetch.NoInternet -> Fetched(PageLoad.NoInternet)
                    PageFetch.Failed -> Fetched(PageLoad.Failed)
                    PageFetch.NewerFormat -> Fetched(PageLoad.NewerFormat)
                    is PageFetch.Listed -> {
                        val listed = PageLoad.Listed(fetch.listings)
                        if (preferences.autoUpdate.first()) {
                            fetched.value = Fetched(listed)
                            val done = page.update(fetch.listings)
                            Fetched(listed, done.updated.map { it.name }, done.waiting.map { it.id }.toSet())
                        } else {
                            Fetched(listed)
                        }
                    }
                }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    val app = this[APPLICATION_KEY] as MainApplication
                    PageViewModel(app.container.page, app.container.fuchy, app.preferences)
                }
            }
    }
}
