package ma.projet.soapclient.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import ma.projet.soapclient.R
import ma.projet.soapclient.beans.Compte
import java.text.SimpleDateFormat
import java.util.Locale

class CompteAdapter(private val onDelete: (Compte) -> Unit) :
    ListAdapter<Compte, CompteAdapter.Holder>(object : DiffUtil.ItemCallback<Compte>() {
        override fun areItemsTheSame(a: Compte, b: Compte) = a.id == b.id
        override fun areContentsTheSame(a: Compte, b: Compte) = a == b
    }) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(LayoutInflater.from(parent.context).inflate(R.layout.item, parent, false))
    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(getItem(position))
    inner class Holder(view: View) : RecyclerView.ViewHolder(view) {
        fun bind(compte: Compte) = with(itemView) {
            findViewById<TextView>(R.id.textId).text = "Compte n° ${compte.id}"
            findViewById<TextView>(R.id.textSolde).text = String.format(Locale.FRANCE, "%,.2f DH", compte.solde)
            findViewById<Chip>(R.id.textType).text = compte.type.name
            findViewById<TextView>(R.id.textDate).text = "Créé le " + SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(compte.dateCreation)
            findViewById<MaterialButton>(R.id.btnDelete).setOnClickListener { onDelete(compte) }
        }
    }
}
