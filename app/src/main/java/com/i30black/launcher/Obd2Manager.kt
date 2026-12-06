package com.i30black.launcher

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import kotlin.concurrent.thread

class Obd2Manager(
    private val context: Context,
    private val onStatus: (connected: Boolean, message: String) -> Unit,
    private val onData: (jsonPayload: String) -> Unit,
    private val onDtcResult: (codesJson: String, message: String) -> Unit
) {
    companion object {
        private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }

    @Volatile
    private var running = false
    private var socket: BluetoothSocket? = null
    private var input: InputStream? = null
    private var output: OutputStream? = null

    fun isConnected(): Boolean = running && socket?.isConnected == true

    @SuppressLint("MissingPermission")
    fun connect() {
        if (running) {
            onStatus(true, "OBD2 já conectado")
            return
        }
        onStatus(false, "Procurando scanner OBD2 pareado...")
        thread {
            try {
                val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
                val adapter: BluetoothAdapter? = bm?.adapter ?: @Suppress("DEPRECATION") BluetoothAdapter.getDefaultAdapter()
                if (adapter == null || !adapter.isEnabled) {
                    onStatus(false, "Bluetooth desligado")
                    return@thread
                }

                val bonded = adapter.bondedDevices ?: emptySet()
                val target: BluetoothDevice? = bonded.firstOrNull { dev ->
                    val n = (dev.name ?: "").uppercase()
                    n.contains("OBD") || n.contains("ELM") || n.contains("VLINK") || n.contains("CAR") || n.contains("KONNWEI")
                }

                if (target == null) {
                    onStatus(false, "Nenhum OBD2 pareado (pareie o ELM327 no Bluetooth)")
                    return@thread
                }

                onStatus(false, "Conectando em ${target.name}...")
                val sock = target.createRfcommSocketToServiceRecord(SPP_UUID)
                try { adapter.cancelDiscovery() } catch (_: Exception) {}
                sock.connect()

                socket = sock
                input = sock.inputStream
                output = sock.outputStream
                running = true

                // Inicialização padrão ELM327
                sendCmd("ATZ")
                Thread.sleep(350)
                sendCmd("ATE0")
                sendCmd("ATL0")
                sendCmd("ATS0")
                sendCmd("ATH0")
                sendCmd("ATSP0")

                onStatus(true, "Conectado: ${target.name}")
                pollLoop()
            } catch (e: Exception) {
                disconnectInternal("Falha OBD2: ${e.message ?: "sem resposta"}")
            }
        }
    }

    fun disconnect() {
        disconnectInternal("Desconectado")
    }

    private fun disconnectInternal(msg: String) {
        running = false
        try { input?.close() } catch (_: Exception) {}
        try { output?.close() } catch (_: Exception) {}
        try { socket?.close() } catch (_: Exception) {}
        input = null
        output = null
        socket = null
        onStatus(false, msg)
    }

    @Synchronized
    private fun sendCmd(cmd: String): String {
        val out = output ?: return ""
        val inp = input ?: return ""
        return try {
            out.write((cmd + "\r").toByteArray(Charsets.US_ASCII))
            out.flush()
            val sb = StringBuilder()
            val deadline = System.currentTimeMillis() + 1200L
            while (System.currentTimeMillis() < deadline) {
                if (inp.available() > 0) {
                    val b = inp.read()
                    if (b < 0) break
                    val c = b.toChar()
                    if (c == '>') break
                    sb.append(c)
                } else {
                    Thread.sleep(15)
                }
            }
            sb.toString().replace("\r", "").replace("\n", "").replace(" ", "").trim()
        } catch (_: Exception) {
            ""
        }
    }

    private fun pollLoop() {
        var slowTick = 0
        var coolant = -999
        var fuel = -1
        var ambient = -999
        var voltage = -1.0

        while (running) {
            try {
                val rpmRaw = sendCmd("010C")
                val rpm = parseTwoBytePid(rpmRaw, "410C")?.let { it / 4 } ?: -1

                val spdRaw = sendCmd("010D")
                val spd = parseOneBytePid(spdRaw, "410D") ?: -1

                if (slowTick % 4 == 0) {
                    parseOneBytePid(sendCmd("0105"), "4105")?.let { coolant = it - 40 }
                    parseOneBytePid(sendCmd("012F"), "412F")?.let { fuel = (it * 100) / 255 }
                    parseOneBytePid(sendCmd("0146"), "4146")?.let { ambient = it - 40 }
                    val vRaw = sendCmd("ATRV").replace("V", "", ignoreCase = true)
                    vRaw.toDoubleOrNull()?.let { voltage = it }
                }
                slowTick++

                val obj = JSONObject().apply {
                    put("rpm", rpm)
                    put("speed", spd)
                    put("coolant", coolant)
                    put("fuel", fuel)
                    put("ambient", ambient)
                    put("voltage", voltage)
                }
                onData(obj.toString())
                Thread.sleep(220)
            } catch (_: Exception) {
                disconnectInternal("Conexão OBD2 perdida")
                break
            }
        }
    }

    fun readDtcs() {
        if (!isConnected()) {
            onDtcResult("[]", "Sem OBD2 conectado")
            return
        }
        thread {
            val raw = sendCmd("03")
            val codes = JSONArray()
            val idx = raw.indexOf("43")
            if (idx >= 0) {
                val hex = raw.substring(idx + 2)
                var i = 0
                while (i + 3 < hex.length) {
                    val chunk = hex.substring(i, i + 4)
                    if (chunk != "0000") {
                        decodeDtc(chunk)?.let { codes.put(it) }
                    }
                    i += 4
                }
            }
            val msg = if (codes.length() == 0) "Nenhuma falha encontrada" else "${codes.length()} falha(s) encontrada(s)"
            onDtcResult(codes.toString(), msg)
        }
    }

    fun clearDtcs() {
        if (!isConnected()) {
            onDtcResult("[]", "Sem OBD2 conectado")
            return
        }
        thread {
            sendCmd("04")
            onDtcResult("[]", "Falhas apagadas da ECU")
        }
    }

    private fun parseOneBytePid(raw: String, header: String): Int? {
        val idx = raw.indexOf(header)
        if (idx < 0 || raw.length < idx + header.length + 2) return null
        return raw.substring(idx + header.length, idx + header.length + 2).toIntOrNull(16)
    }

    private fun parseTwoBytePid(raw: String, header: String): Int? {
        val idx = raw.indexOf(header)
        if (idx < 0 || raw.length < idx + header.length + 4) return null
        val a = raw.substring(idx + header.length, idx + header.length + 2).toIntOrNull(16) ?: return null
        val b = raw.substring(idx + header.length + 2, idx + header.length + 4).toIntOrNull(16) ?: return null
        return a * 256 + b
    }

    private fun decodeDtc(hex4: String): String? {
        val first = hex4[0].digitToIntOrNull(16) ?: return null
        val prefix = when ((first shr 2) and 0x03) {
            0 -> 'P'
            1 -> 'C'
            2 -> 'B'
            else -> 'U'
        }
        val secondDigit = first and 0x03
        return "$prefix$secondDigit${hex4.substring(1)}"
    }
}
