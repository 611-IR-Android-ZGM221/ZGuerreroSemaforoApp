package com.zaid221.semaforoapp

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zaid221.semaforoapp.ui.theme.SemaforoAppTheme
import java.io.IOException
import java.util.UUID

class MainActivity : ComponentActivity() {
    private val myUUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private var btSocket: BluetoothSocket? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SemaforoAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SemaforoScreen(
                        onConnect = {connectBT("LEDSITO")},
                        onSend = {dato -> sendData(dato)}
                    )
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun connectBT(deviceName:String): Boolean {
        val btManager = getSystemService(BluetoothManager::class.java)
        val btAdapter: BluetoothAdapter? = btManager?.adapter
        if (btAdapter == null){
            Toast.makeText(this, "Bluetooth no disponible", Toast.LENGTH_SHORT).show()
            return false
        }
        val device = btAdapter.bondedDevices.firstOrNull { it.name == deviceName}
        if(device == null){
            Toast.makeText(this, "Dispositivo '$deviceName' no encontrado. Vincúlalo primero.", Toast.LENGTH_LONG).show()
            return false
        }
        return try {
            btSocket = device.createRfcommSocketToServiceRecord(myUUID)
            btSocket?.connect()
            Toast.makeText(this, "Conectado a $deviceName", Toast.LENGTH_SHORT).show()
            true
        } catch (e: IOException) {
            Toast.makeText(this, "Error al conectar: ${e.message}", Toast.LENGTH_LONG).show()
            false
        }
    }

    private fun sendData(value:String){
        btSocket?.outputStream?.write(value.toByteArray())
    }

    override fun onDestroy() {
        super.onDestroy()
        btSocket?.close()
        btSocket = null
    }
}

@Composable
fun SemaforoScreen(
    onConnect: () -> Boolean,
    onSend: (String) -> Unit
){
    var isConnected by remember {
        mutableStateOf(false)
    }
    var gEnabled by remember {
        mutableStateOf(false)
    }
    var yEnabled by remember {
        mutableStateOf(false)
    }
    var rEnabled by remember {
        mutableStateOf(false)
    }
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ){
        Text(
            text = "Control de LEDs"
        )
        Text(
            text = if(isConnected) "Conectado" else "Desconectado",
            color = if(isConnected) Color(0xFF4CAF50) else Color.Red
        )
        if(!isConnected){
            Button(
                onClick = {
                    val connection = onConnect()
                    if(connection){
                        isConnected = true
                    }
                },
                modifier = Modifier.padding(top = 10.dp)
            ) {
                Text(text = "Conectar al HC-05")
            }
        }else{
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(if(gEnabled) Color.Green else Color.Gray)
            ){}
            Row(modifier = Modifier.padding(top = 10.dp)) {
                Button(onClick = {
                    onSend("1")
                    gEnabled = true
                },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text(text = "G ON")
                }
                Button(onClick = {
                    onSend("2")
                    gEnabled = false
                }, modifier = Modifier.padding(start = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text(text = "G OFF")
                }
            }

            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(if(yEnabled) Color.Yellow else Color.Gray)
            ){}
            Row(modifier = Modifier.padding(top = 10.dp)) {
                Button(onClick = {
                    onSend("3")
                    yEnabled = true
                },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text(text = "Y ON")
                }
                Button(onClick = {
                    onSend("4")
                    yEnabled = false
                }, modifier = Modifier.padding(start = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text(text = "Y OFF")
                }
            }

            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(if(rEnabled) Color.Red else Color.Gray)
            ){}
            Row(modifier = Modifier.padding(top = 10.dp)) {
                Button(onClick = {
                    onSend("5")
                    rEnabled = true
                },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text(text = "R ON")
                }
                Button(onClick = {
                    onSend("6")
                    rEnabled = false
                }, modifier = Modifier.padding(start = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text(text = "R OFF")
                }
            }
            Button(onClick = {
                onSend("0")
                gEnabled = false
                yEnabled = false
                rEnabled = false
            }, modifier = Modifier.padding(start = 10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text(text = "APAGAR TODO")
            }
        }
    }
}