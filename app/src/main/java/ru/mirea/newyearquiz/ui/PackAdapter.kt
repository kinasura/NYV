package ru.mirea.newyearquiz.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import ru.mirea.newyearquiz.R
import ru.mirea.newyearquiz.model.Pack

/**
 * Адаптер списка паков. Колбэки на клики передаёт Activity:
 *  - звёздочка -> избранное (UPDATE в Room);
 *  - чекбокс  -> «пак пройден»;
 *  - клик по карточке -> экран деталей.
 */
class PackAdapter(
    private val onFavoriteClick: (Pack) -> Unit,
    private val onCompletedClick: (Pack) -> Unit,
    private val onPackClick: (Pack) -> Unit
) : ListAdapter<Pack, PackAdapter.VH>(Diff) {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val ivCover: ImageView = view.findViewById(R.id.ivCover)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvDesc: TextView = view.findViewById(R.id.tvDescription)
        val tvDifficulty: TextView = view.findViewById(R.id.tvDifficulty)
        val btnFav: ImageButton = view.findViewById(R.id.btnFavorite)
        val cbCompleted: CheckBox = view.findViewById(R.id.cbCompleted)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pack, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val pack = getItem(position)
        val ctx = holder.itemView.context

        holder.tvTitle.text = pack.title
        holder.tvDesc.text = pack.description
        holder.tvDifficulty.text = pack.difficulty

        // Обложка пака через Coil; при отсутствии сети — новогодняя заглушка 🎁
        holder.ivCover.load(pack.coverUrl) {
            placeholder(R.drawable.ic_gift)
            error(R.drawable.ic_gift)
        }

        holder.btnFav.setImageResource(
            if (pack.isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_outline
        )
        holder.btnFav.contentDescription = ctx.getString(R.string.add_to_favorites)
        holder.btnFav.setOnClickListener { onFavoriteClick(pack) }

        holder.cbCompleted.setOnCheckedChangeListener(null)
        holder.cbCompleted.isChecked = pack.completed
        holder.cbCompleted.setOnCheckedChangeListener { _, _ -> onCompletedClick(pack) }

        holder.itemView.setOnClickListener { onPackClick(pack) }
    }

    private object Diff : DiffUtil.ItemCallback<Pack>() {
        override fun areItemsTheSame(oldItem: Pack, newItem: Pack) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Pack, newItem: Pack) = oldItem == newItem
    }
}
