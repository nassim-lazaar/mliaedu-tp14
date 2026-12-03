package ma.projet.soapclient.beans

import java.util.Date

data class Compte(val id: Long, val solde: Double, val dateCreation: Date, val type: TypeCompte)
enum class TypeCompte { COURANT, EPARGNE }

// La virgule est acceptée pour la saisie française, sans transformer une erreur en zéro.
fun parseSolde(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()
    ?.takeIf { it.isFinite() && it >= 0.0 }
