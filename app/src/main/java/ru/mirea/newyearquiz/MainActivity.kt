package ru.mirea.newyearquiz

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.snackbar.Snackbar
import ru.mirea.newyearquiz.data.local.AppDatabase
import ru.mirea.newyearquiz.data.remote.Network
import ru.mirea.newyearquiz.data.repository.PackRepository
import ru.mirea.newyearquiz.model.Pack
import ru.mirea.newyearquiz.ui.PackAdapter
import ru.mirea.newyearquiz.ui.PackDetailActivity
import kotlinx.coroutines.launch

/**
 * Главный экран «Новогодней викторины».
 *
 * Работа с корутинами через lifecycleScope (как в лекции):
 *  - подписка на Flow из Room;
 *  - первичная загрузка refresh();
 *  - pull-to-refresh.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var adapter: PackAdapter
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var emptyView: TextView

    // Repository создаём лениво: Room/Network не трогаем до первого обращения
    private val repository by lazy {
        PackRepository(Network.api, AppDatabase.get(this).packDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // --- ФИО студента в шапке (требование ПР №5) ---
        findViewById<TextView>(R.id.tvFio).text =
            getString(R.string.fio_template, "Иванов Иван Иванович", "ИКБО-01-24")

        swipeRefresh = findViewById(R.id.swipeRefresh)
        emptyView = findViewById(R.id.tvEmpty)

        adapter = PackAdapter(
            onFavoriteClick = { pack ->
                // Пользовательское действие -> UPDATE в Room -> Flow сам обновит UI
                lifecycleScope.launch {
                    repository.toggleFavorite(pack.id, pack.isFavorite)
                }
            },
            onCompletedClick = { pack ->
                lifecycleScope.launch {
                    repository.toggleCompleted(pack.id, pack.completed)
                }
            },
            onPackClick = { pack -> openPack(pack) }
        )

        findViewById<RecyclerView>(R.id.recyclerPacks).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }

        // Подписка на Room: данные приходят мгновенно, даже без сети
        lifecycleScope.launch {
            repository.observePacks().collect { packs ->
                adapter.submitList(packs)
                emptyView.visibility = if (packs.isEmpty()) View.VISIBLE else View.GONE
            }
        }

        // Первичная загрузка из сети (внутри refresh() уже есть Dispatchers.IO)
        lifecycleScope.launch {
            val result = repository.refresh()
            if (result.isFailure) {
                Toast.makeText(
                    this@MainActivity,
                    R.string.network_error_cached,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Pull-to-refresh
        swipeRefresh.setOnRefreshListener {
            lifecycleScope.launch {
                val result = repository.refresh()
                if (result.isFailure) {
                    Snackbar.make(
                        swipeRefresh,
                        R.string.network_error_cached,
                        Snackbar.LENGTH_LONG
                    ).show()
                }
                swipeRefresh.isRefreshing = false
            }
        }

        // Экран «нет соединения» при пустой базе — повтор по клику
        emptyView.setOnClickListener { manualRefresh() }
    }

    private fun manualRefresh() {
        lifecycleScope.launch {
            swipeRefresh.isRefreshing = true
            val result = repository.refresh()
            swipeRefresh.isRefreshing = false
            if (result.isSuccess) {
                Toast.makeText(this@MainActivity, R.string.refresh_ok, Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(
                    this@MainActivity,
                    R.string.network_error_cached,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun openPack(pack: Pack) {
        val intent = Intent(this, PackDetailActivity::class.java).apply {
            putExtra(PackDetailActivity.EXTRA_PACK_ID, pack.id)
        }
        startActivity(intent)
    }
}
