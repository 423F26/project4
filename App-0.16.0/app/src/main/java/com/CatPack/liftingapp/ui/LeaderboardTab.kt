package com.example.liftingapp.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.liftingapp.LeaderboardState
import com.example.liftingapp.LiftViewModel
import com.example.liftingapp.R
import com.example.liftingapp.data.EXERCISES
import com.example.liftingapp.data.GeneralBoard
import com.example.liftingapp.data.JoinCode
import com.example.liftingapp.data.PackRef
import com.example.liftingapp.data.LeaderboardRow
import com.example.liftingapp.data.RankBy
import com.example.liftingapp.data.Scope
import com.example.liftingapp.databinding.ItemLeaderboardBinding
import com.example.liftingapp.databinding.TabLeaderboardBinding
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import androidx.appcompat.R as AppCompatR
import com.google.android.material.R as MaterialR

/**
 * Ranks by *estimated* max (so any rep range counts), with a toggle for pound-for-pound.
 *  - On a team: the team's roster.
 *  - General use: everyone using the app on their own who chose to appear (Account & settings → Privacy),
 *    the top GeneralBoard.LIMIT for the exercise.
 * The search field filters the list by name (ranks stay as on the full board). Tapping a row opens
 * that person's profile (ui/AthleteProfile.kt: picture, weight, followers, max lifts; coaches and
 * staff can remove a fake lift there). Tapping your own follower count shows who follows you.
 */
class LeaderboardTab(private val owner: LifecycleOwner, private val binding: TabLeaderboardBinding, private val viewModel: LiftViewModel) {

    private val adapter = LeaderboardAdapter(
        owner,
        onFollow = { targetUid, name, follow -> viewModel.setFollowing(targetUid, name, follow) },
        onOpenProfile = { row ->
            showAthleteProfile(binding.root.context, owner, row, viewModel) { message ->
                Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
            }
        }
    )

    private var latest = LeaderboardState(EXERCISES.first(), RankBy.ESTIMATED_MAX, emptyList())

    /** Your Packs, for the chips under the follower count. */
    private var packList: List<PackRef> = emptyList()
    private val selectedPack: PackRef? get() = packList.firstOrNull { it.id == viewModel.currentPackId }

    init {
        val context = binding.root.context
        val scope = viewModel.scope

        binding.boardTitle.text = when (scope) {
            is Scope.Team -> "${scope.name} leaderboard"
            Scope.General -> "General leaderboard"
        }
        binding.boardSubtitle.text = when (scope) {
            is Scope.Team -> "Everyone on ${scope.name}"
            Scope.General -> "Everyone using the app on their own"
        }

        binding.boardExerciseField.text = viewModel.currentLeaderboardExercise
        binding.boardExerciseField.setOnClickListener {
            showExercisePicker(
                context = context,
                // Strength leaderboard: runs and rides have no estimated max, so cardio isn't offered.
                catalog = viewModel.currentCatalog.filterNot(viewModel::isCardio),
                custom = viewModel.customExercises,
                current = viewModel.currentLeaderboardExercise,
                onAdd = null,   // you can only rank exercises someone has logged
                onPick = { exercise ->
                    viewModel.setLeaderboardExercise(exercise)
                    binding.boardExerciseField.text = exercise
                }
            )
        }

        binding.rankToggle.check(
            if (viewModel.currentRankBy == RankBy.POUND_FOR_POUND) R.id.rankPoundForPound else R.id.rankEstimatedMax
        )
        binding.rankToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                viewModel.setRankBy(if (checkedId == R.id.rankPoundForPound) RankBy.POUND_FOR_POUND else RankBy.ESTIMATED_MAX)
            }
        }

        binding.leaderboardList.adapter = adapter
        binding.boardSearchInput.doAfterTextChanged { showRows() }
        viewModel.leaderboard.observe(owner) { state ->
            latest = state
            showRows()
            showTitles()
        }
        viewModel.packs.observe(owner) { list ->
            packList = list
            if (viewModel.currentPackId != null && list.none { it.id == viewModel.currentPackId }) viewModel.selectPack(null)
            renderPackChips()
        }
        binding.packInfo.setOnClickListener { selectedPack?.let { openPackDetails(it) } }
        viewModel.following.observe(owner) { adapter.submitFollowing(it) }
        viewModel.followerCount.observe(owner) { count ->
            binding.followerCountText.text = when (count) {
                0 -> "No followers yet"
                1 -> "1 follower"
                else -> "$count followers"
            }
        }
        binding.followerCountText.setOnClickListener { showFollowers(viewModel.uid, "Your followers") }
        viewModel.profile.observe(owner) { profile ->
            binding.hiddenNotice.isVisible = scope == Scope.General && !profile.showOnGeneral
        }
    }

    private fun showTitles() {
        val scope = viewModel.scope
        val pack = selectedPack
        binding.boardTitle.text = when {
            pack != null -> "${pack.name} Pack"
            scope is Scope.Team -> "${scope.name} leaderboard"
            else -> "General leaderboard"
        }
        binding.boardSubtitle.text = when {
            pack != null -> "Ranked by everyone's General use lifts"
            scope is Scope.Team -> "Everyone on ${scope.name}"
            latest.rows.size >= GeneralBoard.LIMIT -> "Top ${GeneralBoard.LIMIT} of everyone using the app on their own"
            else -> "Everyone using the app on their own"
        }
    }

    // --- Packs ---

    /** The usual board, each Pack, then "+ Pack". */
    private fun renderPackChips() {
        val context = binding.root.context
        val group = binding.packChips
        group.setOnCheckedStateChangeListener(null)
        group.removeAllViews()
        fun chip(label: String, tag: String?, checkable: Boolean = true) = Chip(context).apply {
            text = label
            isCheckable = checkable
            isCheckedIconVisible = false
            this.tag = tag
            id = View.generateViewId()
        }
        val scope = viewModel.scope
        val home = chip(if (scope is Scope.Team) scope.name else "Everyone", null)
        group.addView(home)
        var checked = home.id
        packList.forEach { pack ->
            val c = chip(pack.name, pack.id)
            group.addView(c)
            if (pack.id == viewModel.currentPackId) checked = c.id
        }
        group.addView(chip("+ Pack", "add", checkable = false).apply { setOnClickListener { addPack() } })
        group.check(checked)
        group.setOnCheckedStateChangeListener { g, ids ->
            val tag = ids.firstOrNull()?.let { g.findViewById<Chip>(it)?.tag as? String }
            viewModel.selectPack(tag)
            showPackInfo()
            showTitles()
        }
        showPackInfo()
        showTitles()
    }

    /** "Code K7QX-M4RT · 4 members · details" under the chips while a Pack is picked. */
    private fun showPackInfo() {
        val pack = selectedPack
        binding.packInfo.isVisible = pack != null
        if (pack == null) return
        binding.packInfo.text = "Pack details"
        owner.lifecycleScope.launch {
            val details = viewModel.packDetails(pack.id) ?: return@launch
            val members = viewModel.packMembers(pack.id) ?: return@launch
            if (viewModel.currentPackId != pack.id) return@launch
            val count = if (members.size == 1) "1 member" else "${members.size} members"
            binding.packInfo.text = "Code ${JoinCode.display(details.code)} · $count · details"
        }
    }

    private fun openPackDetails(ref: PackRef) {
        val context = binding.root.context
        owner.lifecycleScope.launch {
            val pack = viewModel.packDetails(ref.id) ?: return@launch
            val members = viewModel.packMembers(ref.id) ?: return@launch
            showPackDetailsDialog(
                context, pack, members, viewModel.uid,
                onRemove = { member -> viewModel.removePackMember(pack.id, member.uid); say("Removed ${member.name} from ${pack.name}.") },
                onLeave = { viewModel.leavePack(pack.id); say("You left ${pack.name}.") },
                onDelete = { viewModel.deletePack(pack); say("Deleted ${pack.name}.") }
            )
        }
    }

    private fun addPack() {
        val context = binding.root.context
        showAddPackDialog(
            context,
            onMake = {
                showPackTextDialog(context, "Make a Pack", "Pack name", "Make", code = false) { name, done ->
                    owner.lifecycleScope.launch {
                        val pack = viewModel.createPack(name)
                        if (pack == null) done("Couldn't make the Pack. Try again.") else {
                            done(null)
                            viewModel.selectPack(pack.id)
                            showNewPackDialog(context, pack)
                        }
                    }
                }
            },
            onJoin = {
                showPackTextDialog(context, "Join a Pack", "Pack code", "Join", code = true) { code, done ->
                    owner.lifecycleScope.launch {
                        val pack = viewModel.joinPack(code)
                        if (pack == null) done("Couldn't join with that code.") else {
                            done(null)
                            viewModel.selectPack(pack.id)
                            say("You joined ${pack.name}.")
                        }
                    }
                }
            }
        )
    }

    private fun say(message: String) = Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()

    /** The board filtered by the search field; each row keeps its rank on the full board. */
    private fun showRows() {
        val query = binding.boardSearchInput.text?.toString()?.trim().orEmpty()
        val ranked = latest.rows.mapIndexed { index, row -> index + 1 to row }
        val shown = if (query.isEmpty()) ranked else ranked.filter { (_, row) -> row.name.contains(query, ignoreCase = true) }
        adapter.submit(latest.rankBy, shown)
        val scope = viewModel.scope
        val pack = selectedPack
        binding.emptyText.text = when {
            pack != null && latest.rows.isNotEmpty() -> "No one in ${pack.name} matches \"$query\"."
            pack != null -> "No one in ${pack.name} has logged ${latest.exercise} in General use yet. (Members who hide from the General leaderboard don't show here.)"
            latest.rows.isNotEmpty() -> when (scope) {
                is Scope.Team -> "No one on ${scope.name} matches \"$query\"."
                Scope.General -> "No one matching \"$query\" is on the General leaderboard for ${latest.exercise}."
            }
            scope is Scope.Team -> "No ${latest.exercise} sets logged on ${scope.name} yet."
            else -> "No one on the General leaderboard has logged ${latest.exercise} yet."
        }
        binding.emptyText.visibility = if (shown.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showFollowers(targetUid: String, title: String) {
        val context = binding.root.context
        owner.lifecycleScope.launch {
            val followers = viewModel.followersOf(targetUid) ?: return@launch
            showFollowersDialog(context, title, followers.map { it.name })
        }
    }
}

private fun showFollowersDialog(context: Context, title: String, names: List<String>) {
    val builder = MaterialAlertDialogBuilder(context)
        .setTitle(title)
        .setPositiveButton("Close", null)
    if (names.isEmpty()) builder.setMessage("No followers yet.")
    else builder.setItems(names.toTypedArray(), null)
    builder.show()
}

private class LeaderboardAdapter(
    private val owner: LifecycleOwner,
    private val onFollow: (targetUid: String, name: String, follow: Boolean) -> Unit,
    private val onOpenProfile: (LeaderboardRow) -> Unit
) : RecyclerView.Adapter<LeaderboardAdapter.Holder>() {

    /** Accounts the signed-in person follows. */
    private var following: Set<String> = emptySet()

    @SuppressLint("NotifyDataSetChanged")
    fun submitFollowing(set: Set<String>) {
        following = set
        notifyDataSetChanged()
    }

    class Holder(val binding: ItemLeaderboardBinding) : RecyclerView.ViewHolder(binding.root)

    /** Rank-badge fill and text colors: gold for 1st, tinted for 2nd-3rd, subtle for the rest. */
    private class BadgeColors(val first: Pair<Int, Int>, val podium: Pair<Int, Int>, val rest: Pair<Int, Int>)
    private var badges: BadgeColors? = null

    private var rankBy = RankBy.ESTIMATED_MAX
    /** (rank on the full board, row), already filtered by the search field. */
    private var rows: List<Pair<Int, LeaderboardRow>> = emptyList()

    @SuppressLint("NotifyDataSetChanged")   // ranking mode or search can change every row, so redraw all
    fun submit(newRankBy: RankBy, newRows: List<Pair<Int, LeaderboardRow>>) {
        rankBy = newRankBy
        rows = newRows
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        if (badges == null) {
            badges = BadgeColors(
                first = parent.themeColor(AppCompatR.attr.colorPrimary) to parent.themeColor(MaterialR.attr.colorOnPrimary),
                podium = parent.themeColor(MaterialR.attr.colorSecondaryContainer) to
                    parent.themeColor(MaterialR.attr.colorOnSecondaryContainer),
                rest = parent.themeColor(R.attr.cardStroke) to parent.themeColor(MaterialR.attr.colorOnSurfaceVariant)
            )
        }
        return Holder(ItemLeaderboardBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount() = rows.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val (rank, row) = rows[position]
        val b = holder.binding
        b.rank.text = "$rank"
        badges?.let { colors ->
            val (fill, ink) = when (rank) {
                1 -> colors.first
                2, 3 -> colors.podium
                else -> colors.rest
            }
            b.rank.backgroundTintList = ColorStateList.valueOf(fill)
            b.rank.setTextColor(ink)
        }
        b.avatar.showAvatar(owner, row.photoUid, row.name)
        b.name.text = if (row.positionGroup.isBlank()) row.name else "${row.name} (${row.positionGroup})"
        b.youBadge.isVisible = row.isMine
        val hasBodyWeight = row.bodyWeightLb > 0f
        b.detail.text = "Best set ${setText(row.best.weight, row.best.reps)}" +
            if (hasBodyWeight) " · BW ${row.bodyWeightLb.lb()} lb" else " · No body weight yet"
        b.value.text = when (rankBy) {
            RankBy.ESTIMATED_MAX -> row.best.maxText()
            RankBy.POUND_FOR_POUND -> if (hasBodyWeight && row.poundForPound > 0f) row.poundForPound.timesBodyWeight() else "—"
        }

        // Tap anyone to see their profile (picture, weight, followers, max lifts).
        val account = row.accountUid
        b.root.setOnClickListener { onOpenProfile(row) }

        // Follow anyone with an account except yourself.
        val target = account?.takeIf { !row.isMine }
        b.followButton.isVisible = target != null
        if (target != null) {
            val isFollowing = target in following
            b.followButton.text = if (isFollowing) "Following" else "Follow"
            b.followButton.contentDescription = if (isFollowing) "Unfollow ${row.name}" else "Follow ${row.name}"
            b.followButton.setOnClickListener { onFollow(target, row.name, !isFollowing) }
        } else {
            b.followButton.setOnClickListener(null)
        }
    }
}
