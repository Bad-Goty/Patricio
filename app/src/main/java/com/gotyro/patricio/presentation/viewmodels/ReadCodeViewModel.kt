package com.gotyro.patricio.presentation.viewmodels

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.datalogic.decode.BarcodeID
import com.datalogic.decode.BarcodeManager
import com.datalogic.decode.DecodeResult
import com.datalogic.decode.ReadListener
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReadCodeViewModel : ViewModel(), ReadListener { // <- ReadListener le dice al SO que es un SDK de Datalogic para escuchar al Scanner

    // Usamos StateFlow para manejar el código leído de forma reactiva
    private val _barcodeData = MutableStateFlow("Esperando escaneo...")
    val barcodeData = _barcodeData.asStateFlow()

    // Usamos SharedFlow para eventos de una sola vez (como navegar)
    private val _scanEvent = MutableSharedFlow<String>()
    val scanEvent = _scanEvent.asSharedFlow()

    private var manager: BarcodeManager? = null // <- Es el puente directo entre mi codigo y el Hardware(Scanner)

    init {
        conectScanner()
    }

    private fun conectScanner() {
        // Se pone dentro de un try catch por si pasa algun error la app no de crash y mejor notifique el error.
        try {
            manager = BarcodeManager() // <- Esta linea es para empezar a usar el scanner
            manager?.addReadListener(this) // <- Esta es la conexion. Le dices al scanner que cada vez que lea algo avise al MainActivity por el metodo onRead()
        } catch (e: Exception) {
            _barcodeData.value =
                "Error de Hardware: ${e.message}" // <- Esta linea es la encargada de los errores
        }
        /*
        Explicacion de como addReadListener(this) sabe que debe ejecutar la funcion onRead()

        El significado de this: Al escribir this dentro de tu MainActivity, le estás pasando al manager la actividad completa.
        Como tu clase dice class MainActivity : ..., ReadListener, el manager sabe que tú eres un "escuchador" válido.

        La suscripción: Con addReadListener(this), el hardware de Datalogic guarda en su memoria interna:
        "Cuando el usuario presione el gatillo y yo decodifique un código, debo avisarle al objeto MainActivity".

        El disparo: En el momento en que el láser captura el código, el manager busca en su lista de suscritos y busca
        específicamente una función que se llame onRead (que es la que la interfaz le obliga a tener) y la ejecuta enviándole los datos (DecodeResult).
        */
    }

    override fun onRead(result: DecodeResult) {
        result.let {

            if (it.barcodeID == BarcodeID.CODE128){
                val text = it.text.trim()
                _barcodeData.value = text

                viewModelScope.launch {
                    _scanEvent.emit(text)
                }
            } else {
                _barcodeData.value = "Error de lectura"
            }
        }
    }

    // Funciones para que la Activity las llame en onPause/onResume
    fun pausarEscaner() = manager?.removeReadListener(this)
    fun resumirEscaner() = manager?.addReadListener(this)


    // Acción estándar de Datalogic para control por software
    private val ACTION_SCANNER_INPUT = "com.datalogic.decode.action.START_DECODE"
    private val STOP_SCANNER_INPUT = "com.datalogic.decode.action.STOP_DECODE"

    fun dispararEscaneo(context: Context) {
        val intent = Intent(ACTION_SCANNER_INPUT)
        context.sendBroadcast(intent)
    }

    fun detenerEscaneo(context: Context) {
        val intent = Intent(STOP_SCANNER_INPUT)
        context.sendBroadcast(intent)
    }
}