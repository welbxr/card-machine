package io.github.welbxr.cardmachine

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import io.github.welbxr.cardmachine.ui.App

/**
 * A Máquina inteira numa Activity. O Cartão é lido pelo modo leitor do NFC, só pelo UID (#2):
 * enquanto a tela está aberta, nenhum outro app recebe o chip.
 */
class MainActivity : ComponentActivity(), NfcAdapter.ReaderCallback {
    private val model: AppModel by viewModels()
    private var nfc: NfcAdapter? = null
    private var simulator: BroadcastReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        nfc = NfcAdapter.getDefaultAdapter(this)
        setContent { App(model) }
        if (BuildConfig.DEBUG) registerSimulator()
    }

    override fun onResume() {
        super.onResume()
        val adapter = nfc
        model.nfc = when {
            adapter == null -> NfcStatus.MISSING
            !adapter.isEnabled -> NfcStatus.OFF
            else -> NfcStatus.ON
        }
        adapter?.enableReaderMode(
            this, this,
            NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_B or NfcAdapter.FLAG_READER_NFC_F or
                NfcAdapter.FLAG_READER_NFC_V or NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK or NfcAdapter.FLAG_READER_NO_PLATFORM_SOUNDS,
            null,
        )
    }

    override fun onPause() {
        super.onPause()
        nfc?.disableReaderMode(this)
    }

    override fun onTagDiscovered(tag: Tag) {
        val id = tag.id ?: ByteArray(0)
        runOnUiThread { model.onTag(id) }
    }

    /** Só na versão de desenvolvimento: `adb shell am broadcast -a <pacote>.SIMULATE_CARD --es uid 04A1B2C3D4E5F6`. */
    private fun registerSimulator() {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                val hex = intent.getStringExtra("uid") ?: return
                val bytes = hex.chunked(2).mapNotNull { it.toIntOrNull(16)?.toByte() }.toByteArray()
                model.onTag(bytes)
            }
        }
        val filter = IntentFilter("$packageName.SIMULATE_CARD")
        if (android.os.Build.VERSION.SDK_INT >= 33) registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        else registerReceiver(receiver, filter)
        simulator = receiver
    }

    override fun onDestroy() {
        simulator?.let(::unregisterReceiver)
        super.onDestroy()
    }
}
