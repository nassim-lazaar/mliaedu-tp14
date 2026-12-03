package ma.projet.soapclient

import android.os.Bundle
import android.view.View
import android.widget.RadioButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ma.projet.soapclient.adapter.CompteAdapter
import ma.projet.soapclient.beans.Compte
import ma.projet.soapclient.beans.TypeCompte
import ma.projet.soapclient.beans.parseSolde
import ma.projet.soapclient.ws.Service

class MainActivity : AppCompatActivity() {
    private val service = Service()
    private lateinit var adapter: CompteAdapter
    private var busy = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(24, bars.top + 16, 24, bars.bottom + 16)
            insets
        }
        adapter = CompteAdapter { if (!busy) confirmDelete(it) }
        findViewById<RecyclerView>(R.id.recyclerView).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
        findViewById<View>(R.id.fabAdd).setOnClickListener { showAddDialog() }
        findViewById<View>(R.id.btnRefresh).setOnClickListener { refresh() }
        refresh()
    }

    // Une seule opération à la fois évite les doubles créations et les réponses désordonnées.
    private fun execute(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        findViewById<View>(R.id.fabAdd).isEnabled = false
        findViewById<View>(R.id.btnRefresh).isEnabled = false
        status("Chargement…")
        lifecycleScope.launch {
            try { action() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { status("Erreur : ${e.message ?: "connexion impossible"}. Réessayez avec Actualiser.") }
            finally {
                busy = false
                findViewById<View>(R.id.fabAdd).isEnabled = true
                findViewById<View>(R.id.btnRefresh).isEnabled = true
            }
        }
    }
    private fun status(message: String) { findViewById<TextView>(R.id.status).text = message }
    private suspend fun load() {
        val comptes = withContext(Dispatchers.IO) { service.getComptes() }
        // Soumettre aussi la liste vide : sinon le dernier compte supprimé resterait affiché.
        adapter.submitList(comptes)
        status(if (comptes.isEmpty()) "Aucun compte. Ajoutez votre premier compte." else "${comptes.size} compte(s) • Données synchronisées")
    }
    private fun refresh() = execute { load() }
    private fun confirmDelete(compte: Compte) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Supprimer le compte n° ${compte.id} ?")
            .setMessage("Cette opération supprime le compte du serveur.")
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Supprimer") { _, _ -> execute {
                withContext(Dispatchers.IO) { service.deleteCompte(compte.id) }
                load()
            } }.show()
    }
    private fun showAddDialog() {
        val form = layoutInflater.inflate(R.layout.popup, null)
        val input = form.findViewById<TextInputEditText>(R.id.etSolde)
        val layout = form.findViewById<TextInputLayout>(R.id.tilSolde)
        val dialog = MaterialAlertDialogBuilder(this).setTitle("Nouveau compte")
            .setView(form).setNegativeButton("Annuler", null).setPositiveButton("Ajouter", null).create()
        dialog.setOnShowListener {
            // Remplacer le listener par défaut garde le formulaire ouvert en cas d'erreur.
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val solde = parseSolde(input.text.toString())
                if (solde == null) { layout.error = "Saisissez un montant positif ou nul"; return@setOnClickListener }
                val type = if (form.findViewById<RadioButton>(R.id.radioCourant).isChecked) TypeCompte.COURANT else TypeCompte.EPARGNE
                dialog.dismiss()
                execute { withContext(Dispatchers.IO) { service.createCompte(solde, type) }; load() }
            }
        }
        dialog.show()
    }
}
