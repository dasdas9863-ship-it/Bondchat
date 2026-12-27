package com.example.core

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import org.webrtc.AudioSource
import org.webrtc.AudioTrack
import org.webrtc.DataChannel
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.MediaStream
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.RtpReceiver
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import org.webrtc.audio.JavaAudioDeviceModule
import kotlin.coroutines.resume

/**
 * Native Android WebRTC audio-only peer connection manager + AudioFocus + AudioManager routing
 * + software AEC fallback for emulators/devices lacking hardware acoustic echo cancelers.
 */
class WebRtcAudioCallManager(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private companion object {
        const val TAG = "WebRtcAudioCallMgr"
        @Volatile
        var factoryInitialized = false
    }

    private var audioDeviceModule: JavaAudioDeviceModule? = null
    private var peerConnectionFactory: PeerConnectionFactory? = null
    private var peerConnection: PeerConnection? = null
    private var audioSource: AudioSource? = null
    private var localAudioTrack: AudioTrack? = null
    private var audioFocusRequest: AudioFocusRequest? = null

    private var ringJob: Job? = null
    private var toneGenerator: ToneGenerator? = null

    private val audioManager: AudioManager? =
        context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    fun startRingingTone(incoming: Boolean) {
        stopRingingTone()
        ringJob = scope.launch(Dispatchers.Default) {
            val tg = runCatching { ToneGenerator(AudioManager.STREAM_RING, 60) }.getOrNull()
                ?: runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 55) }.getOrNull()
            toneGenerator = tg
            while (isActive) {
                runCatching {
                    tg?.startTone(ToneGenerator.TONE_SUP_RINGTONE, if (incoming) 900 else 650)
                }
                delay(2400L)
            }
        }
    }

    fun stopRingingTone() {
        ringJob?.cancel()
        ringJob = null
        runCatching { toneGenerator?.stopTone() }
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }

    fun initPeerConnection(
        onLocalIceCandidate: (IceCandidate) -> Unit,
        onConnected: () -> Unit,
        onDisconnected: () -> Unit
    ): Boolean {
        val hwSuccess = initPeerConnectionInternal(
            useHardwareAec = true,
            onLocalIceCandidate = onLocalIceCandidate,
            onConnected = onConnected,
            onDisconnected = onDisconnected
        )
        if (hwSuccess) return true
        Log.w(TAG, "Hardware AEC init failed, retrying with software AEC fallback")
        return initPeerConnectionInternal(
            useHardwareAec = false,
            onLocalIceCandidate = onLocalIceCandidate,
            onConnected = onConnected,
            onDisconnected = onDisconnected
        )
    }

    private fun initPeerConnectionInternal(
        useHardwareAec: Boolean,
        onLocalIceCandidate: (IceCandidate) -> Unit,
        onConnected: () -> Unit,
        onDisconnected: () -> Unit
    ): Boolean {
        return try {
            releaseWebRtcOnly()

            val appContext = context.applicationContext
            if (!factoryInitialized) {
                val initOptions = PeerConnectionFactory.InitializationOptions.builder(appContext)
                    .setEnableInternalTracer(false)
                    .createInitializationOptions()
                PeerConnectionFactory.initialize(initOptions)
                factoryInitialized = true
            }

            val adm = JavaAudioDeviceModule.builder(appContext)
                .setUseHardwareAcousticEchoCanceler(useHardwareAec)
                .setUseHardwareNoiseSuppressor(useHardwareAec)
                .createAudioDeviceModule()
            audioDeviceModule = adm

            val factory = PeerConnectionFactory.builder()
                .setOptions(PeerConnectionFactory.Options())
                .setAudioDeviceModule(adm)
                .createPeerConnectionFactory()
            peerConnectionFactory = factory

            val iceServers = listOf(
                PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer(),
                PeerConnection.IceServer.builder("stun:stun1.l.google.com:19302").createIceServer(),
                PeerConnection.IceServer.builder("stun:stun2.l.google.com:19302").createIceServer()
            )
            val rtcConfig = PeerConnection.RTCConfiguration(iceServers).apply {
                sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
                continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY
            }

            val pc = factory.createPeerConnection(
                rtcConfig,
                object : PeerConnection.Observer {
                    override fun onSignalingChange(state: PeerConnection.SignalingState?) {}
                    override fun onIceConnectionChange(state: PeerConnection.IceConnectionState?) {
                        Log.d(TAG, "ICE connection state: $state")
                        when (state) {
                            PeerConnection.IceConnectionState.CONNECTED,
                            PeerConnection.IceConnectionState.COMPLETED -> onConnected()
                            PeerConnection.IceConnectionState.FAILED,
                            PeerConnection.IceConnectionState.CLOSED -> onDisconnected()
                            else -> {}
                        }
                    }

                    override fun onIceConnectionReceivingChange(receiving: Boolean) {}
                    override fun onIceGatheringChange(state: PeerConnection.IceGatheringState?) {}
                    override fun onIceCandidate(candidate: IceCandidate?) {
                        if (candidate != null) {
                            onLocalIceCandidate(candidate)
                        }
                    }

                    override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) {}
                    override fun onAddStream(stream: MediaStream?) {
                        stream?.audioTracks?.forEach { remoteTrack ->
                            runCatching { remoteTrack.setEnabled(true) }
                        }
                    }

                    override fun onRemoveStream(stream: MediaStream?) {}
                    override fun onDataChannel(channel: DataChannel?) {}
                    override fun onRenegotiationNeeded() {}
                    override fun onAddTrack(receiver: RtpReceiver?, streams: Array<out MediaStream>?) {
                        (receiver?.track() as? AudioTrack)?.let { remoteAudio ->
                            runCatching { remoteAudio.setEnabled(true) }
                        }
                    }
                }
            ) ?: return false

            val audioConstraints = MediaConstraints().apply {
                mandatory.add(MediaConstraints.KeyValuePair("googEchoCancellation", "true"))
                mandatory.add(MediaConstraints.KeyValuePair("googNoiseSuppression", "true"))
                mandatory.add(MediaConstraints.KeyValuePair("googAutoGainControl", "true"))
            }
            val source = factory.createAudioSource(audioConstraints)
            val track = factory.createAudioTrack("bondchat_audio_track", source)
            track.setEnabled(true)
            pc.addTrack(track, listOf("bondchat_stream"))

            audioSource = source
            localAudioTrack = track
            peerConnection = pc

            requestCallAudioFocus()
            configureAudioMode(speakerOn = false)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize WebRTC PeerConnection (hwAec=$useHardwareAec)", e)
            releaseWebRtcOnly()
            false
        }
    }

    private fun requestCallAudioFocus() {
        val am = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setAcceptsDelayedFocusGain(false)
                    .build()
                audioFocusRequest = req
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    null,
                    AudioManager.STREAM_VOICE_CALL,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
                )
            }
        }
    }

    suspend fun createOfferSdp(): String? {
        val pc = peerConnection ?: return null
        val constraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", "false"))
        }
        val offer = suspendCancellableCoroutine<SessionDescription?> { cont ->
            pc.createOffer(object : SimpleSdpObserver() {
                override fun onCreateSuccess(sdp: SessionDescription?) {
                    if (cont.isActive) cont.resume(sdp)
                }

                override fun onCreateFailure(error: String?) {
                    Log.w(TAG, "createOffer failed: $error")
                    if (cont.isActive) cont.resume(null)
                }
            }, constraints)
        } ?: return null

        val localSet = setLocalSdp(pc, offer)
        return if (localSet) offer.description else null
    }

    suspend fun setRemoteOfferAndCreateAnswer(offerSdp: String): String? {
        val pc = peerConnection ?: return null
        val remoteSet = setRemoteSdp(pc, SessionDescription(SessionDescription.Type.OFFER, offerSdp))
        if (!remoteSet) return null

        val constraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", "false"))
        }
        val answer = suspendCancellableCoroutine<SessionDescription?> { cont ->
            pc.createAnswer(object : SimpleSdpObserver() {
                override fun onCreateSuccess(sdp: SessionDescription?) {
                    if (cont.isActive) cont.resume(sdp)
                }

                override fun onCreateFailure(error: String?) {
                    Log.w(TAG, "createAnswer failed: $error")
                    if (cont.isActive) cont.resume(null)
                }
            }, constraints)
        } ?: return null

        val localSet = setLocalSdp(pc, answer)
        return if (localSet) answer.description else null
    }

    suspend fun setRemoteAnswer(answerSdp: String): Boolean {
        val pc = peerConnection ?: return false
        return setRemoteSdp(pc, SessionDescription(SessionDescription.Type.ANSWER, answerSdp))
    }

    fun addRemoteIceCandidate(sdpMid: String, sdpMLineIndex: Int, candidate: String) {
        runCatching {
            peerConnection?.addIceCandidate(IceCandidate(sdpMid, sdpMLineIndex, candidate))
        }.onFailure {
            Log.w(TAG, "addIceCandidate ignored: ${it.message}")
        }
    }

    fun setMuted(muted: Boolean) {
        runCatching { localAudioTrack?.setEnabled(!muted) }
        runCatching { audioManager?.isMicrophoneMute = muted }
    }

    fun setSpeakerOn(speakerOn: Boolean) {
        configureAudioMode(speakerOn = speakerOn)
    }

    private fun configureAudioMode(speakerOn: Boolean) {
        val am = audioManager ?: return
        runCatching {
            am.mode = AudioManager.MODE_IN_COMMUNICATION
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val targetType = if (speakerOn) {
                    AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
                } else {
                    AudioDeviceInfo.TYPE_BUILTIN_EARPIECE
                }
                val devices = am.availableCommunicationDevices
                val preferred = devices.firstOrNull { it.type == targetType }
                    ?: devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
                if (preferred != null) {
                    am.setCommunicationDevice(preferred)
                } else {
                    @Suppress("DEPRECATION")
                    am.isSpeakerphoneOn = speakerOn
                }
            } else {
                @Suppress("DEPRECATION")
                am.isSpeakerphoneOn = speakerOn
            }
        }
    }

    fun release() {
        stopRingingTone()
        releaseWebRtcOnly()
        runCatching {
            audioManager?.let { am ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
                    audioFocusRequest = null
                } else {
                    @Suppress("DEPRECATION")
                    am.abandonAudioFocus(null)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    am.clearCommunicationDevice()
                } else {
                    @Suppress("DEPRECATION")
                    am.isSpeakerphoneOn = false
                }
                am.isMicrophoneMute = false
                am.mode = AudioManager.MODE_NORMAL
            }
        }
    }

    private fun releaseWebRtcOnly() {
        runCatching { localAudioTrack?.dispose() }
        localAudioTrack = null
        runCatching { audioSource?.dispose() }
        audioSource = null
        runCatching { peerConnection?.close() }
        runCatching { peerConnection?.dispose() }
        peerConnection = null
        runCatching { peerConnectionFactory?.dispose() }
        peerConnectionFactory = null
        runCatching { audioDeviceModule?.release() }
        audioDeviceModule = null
    }

    private suspend fun setLocalSdp(pc: PeerConnection, sdp: SessionDescription): Boolean =
        suspendCancellableCoroutine { cont ->
            pc.setLocalDescription(object : SimpleSdpObserver() {
                override fun onSetSuccess() {
                    if (cont.isActive) cont.resume(true)
                }

                override fun onSetFailure(error: String?) {
                    Log.w(TAG, "setLocalDescription failed: $error")
                    if (cont.isActive) cont.resume(false)
                }
            }, sdp)
        }

    private suspend fun setRemoteSdp(pc: PeerConnection, sdp: SessionDescription): Boolean =
        suspendCancellableCoroutine { cont ->
            pc.setRemoteDescription(object : SimpleSdpObserver() {
                override fun onSetSuccess() {
                    if (cont.isActive) cont.resume(true)
                }

                override fun onSetFailure(error: String?) {
                    Log.w(TAG, "setRemoteDescription failed: $error")
                    if (cont.isActive) cont.resume(false)
                }
            }, sdp)
        }

    private open class SimpleSdpObserver : SdpObserver {
        override fun onCreateSuccess(sdp: SessionDescription?) {}
        override fun onSetSuccess() {}
        override fun onCreateFailure(error: String?) {}
        override fun onSetFailure(error: String?) {}
    }
}
