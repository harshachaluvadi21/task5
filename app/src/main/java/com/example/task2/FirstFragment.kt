package com.example.task2

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.*
import androidx.compose.ui.platform.ComposeView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.task2.ui.RoboFace
import com.example.task2.ui.RoboViewModel

/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class FirstFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                val viewModel: RoboViewModel = viewModel()
                val state by viewModel.state.collectAsState()
                val inputs by viewModel.inputs.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { padding ->
                    Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                        RoboFace(emotion = state.emotion)

                        // Control Panel for Simulation
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp)
                                .fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            shape = MaterialTheme.shapes.medium,
                            tonalElevation = 8.dp
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "State: ${state.name}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                // Debug info
                                Text(
                                    text = "Face detected: ${inputs.faceDetected}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Sound level: ${String.format("%.2f", inputs.soundLevel)}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Shake detected: ${inputs.shakeDetected}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Proximity Near: ${inputs.proximityNear}",
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Button(
                                        onClick = { viewModel.onFaceDetected(!inputs.faceDetected) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(if (inputs.faceDetected) "Lost Face" else "Detect Face")
                                    }
                                    Button(
                                        onClick = { 
                                            viewModel.onSoundLevelChanged(if (inputs.soundLevel > 0f) 0f else 0.8f) 
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Loud Sound")
                                    }
                                    Button(
                                        onClick = { viewModel.onShakeDetected() },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Shake")
                                    }
                                    Button(
                                        onClick = { viewModel.onProximityChanged(!inputs.proximityNear) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(if (inputs.proximityNear) "Prox Away" else "Prox Near")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}