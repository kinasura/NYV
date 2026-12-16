package ru.mirea.newyearquiz.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import coil.load
import ru.mirea.newyearquiz.R
import ru.mirea.newyearquiz.data.local.AppDatabase
import ru.mirea.newyearquiz.data.remote.Network
import ru.mirea.newyearquiz.data.repository.PackRepository
import ru.mirea.newyearquiz.model.Pack
import kotlinx.coroutines.launch

/**
 * Экран пака: обложка, описание, сложность + «вопросы» (сгенерированы из данных кэша,
 * чтобы не требовать второго эндпоинта). Данные берутся из Room (офлайн работает).
 */
class PackDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PACK_ID = "extra_pack_id"
    }

    private val repository by lazy {
        PackRepository(Network.api, AppDatabase.get(this).packDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pack_detail)

        val packId = intent.getIntExtra(EXTRA_PACK_ID, -1)

        val ivCover = findViewById<ImageView>(R.id.ivCoverBig)
        val tvTitle = findViewById<TextView>(R.id.tvPackTitle)
        val tvDesc = findViewById<TextView>(R.id.tvPackDescription)
        val tvDifficulty = findViewById<TextView>(R.id.tvPackDifficulty)
        val tvQuestions = findViewById<TextView>(R.id.tvQuestions)
        val btnFav = findViewById<ImageButton>(R.id.btnFavoriteDetail)
        val btnBack = findViewById<Button>(R.id.btnBack)

        btnBack.setOnClickListener { finish() }

        // Подписка на Flow из Room — экран живёт на кэше, сеть не обязательна
        lifecycleScope.launch {
            repository.observePack(packId).collect { pack ->
                if (pack == null) {
                    Toast.makeText(
                        this@PackDetailActivity,
                        R.string.pack_not_found,
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                    return@collect
                }
                bind(pack, ivCover, tvTitle, tvDesc, tvDifficulty, tvQuestions, btnFav)
            }
        }
    }

    private fun bind(
        pack: Pack,
        ivCover: ImageView,
        tvTitle: TextView,
        tvDesc: TextView,
        tvDifficulty: TextView,
        tvQuestions: TextView,
        btnFav: ImageButton
    ) {
        ivCover.load(pack.coverUrl) {
            placeholder(R.drawable.ic_gift)
            error(R.drawable.ic_gift)
        }
        tvTitle.text = pack.title
        tvDesc.text = pack.description
        tvDifficulty.text = getString(R.string.difficulty_label, pack.difficulty)

        // Учебные «вопросы» формируются из названия и описания пака
        tvQuestions.text = buildString {
            appendLine(getString(R.string.question_1, pack.title))
            appendLine(getString(R.string.question_2, pack.difficulty.lowercase()))
            append(getString(R.string.question_3, pack.title))
        }

        btnFav.setImageResource(
            if (pack.isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_outline
        )
        btnFav.visibility = View.VISIBLE
        btnFav.setOnClickListener {
            lifecycleScope.launch {
                repository.toggleFavorite(pack.id, pack.isFavorite)
            }
        }
    }
}
