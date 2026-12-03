package ma.projet.soapclient.ws

import ma.projet.soapclient.BuildConfig
import ma.projet.soapclient.beans.Compte
import ma.projet.soapclient.beans.TypeCompte
import org.ksoap2.SoapEnvelope
import org.ksoap2.SoapFault
import org.ksoap2.serialization.*
import org.ksoap2.transport.HttpTransportSE
import java.text.SimpleDateFormat
import java.util.Locale

/** Client bloquant : les appels sont exécutés sur Dispatchers.IO par l'activité. */
class Service(private val endpoint: String = BuildConfig.SOAP_URL) {
    private val namespace = "http://ws.soapAcount/"

    private fun call(method: String, vararg params: Pair<String, Any>): SoapSerializationEnvelope {
        val request = SoapObject(namespace, method)
        params.forEach { (name, value) -> request.addProperty(name, value) }
        val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
            dotNet = false
            // Double n'est pas pris en charge sans ce marshaller dans ksoap2.
            MarshalFloat().register(this)
            setOutputSoapObject(request)
        }
        HttpTransportSE(endpoint, 15000).call("", envelope)
        (envelope.bodyIn as? SoapFault)?.let { throw it }
        return envelope
    }

    fun getComptes(): List<Compte> {
        val body = call("getComptes").bodyIn as? SoapObject
            ?: error("Réponse SOAP inattendue")
        return (0 until body.propertyCount).map { index ->
            val item = body.getProperty(index) as? SoapObject
                ?: error("Compte SOAP invalide")
            // Une donnée invalide reste une erreur : ne pas inventer un solde ou une date.
            val date = item.getPropertySafelyAsString("dateCreation").take(10)
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { isLenient = false }
            Compte(
                item.getPropertySafelyAsString("id").toLong(),
                item.getPropertySafelyAsString("solde").toDouble().also { require(it.isFinite()) },
                requireNotNull(format.parse(date)),
                TypeCompte.valueOf(item.getPropertySafelyAsString("type"))
            )
        }
    }

    fun createCompte(solde: Double, type: TypeCompte) {
        require(solde.isFinite() && solde >= 0)
        val response = call("createCompte", "solde" to solde, "type" to type.name).response
        // Le service peut retourner le compte créé ou un booléen.
        check(response != null && response.toString() != "false") { "Création refusée" }
    }

    fun deleteCompte(id: Long) {
        val result = call("deleteCompte", "id" to id).response.toString()
        check(result == "true" || result == "1") { "Suppression refusée" }
    }
}
