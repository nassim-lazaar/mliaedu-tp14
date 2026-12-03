package ma.projet.soapclient
import ma.projet.soapclient.beans.parseSolde
import org.junit.Assert.*
import org.junit.Test
class SoldeTest {
 @Test fun accepteMontantsFrancais() { assertEquals(1250.50, parseSolde("1250,50")!!, 0.001); assertEquals(0.0, parseSolde("0")!!, 0.0) }
 @Test fun refuseMontantsInvalides() { listOf("", "abc", "-1", "NaN", "Infinity", "1e999").forEach { assertNull(parseSolde(it)) } }
}
