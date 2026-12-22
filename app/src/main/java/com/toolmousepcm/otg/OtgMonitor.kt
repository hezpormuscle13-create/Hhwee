package com.toolmousepcm.otg

import android.content.Context
import android.hardware.input.InputManager
import android.view.InputDevice

class OtgMonitor(private val context: Context) {
    private val im = context.getSystemService(Context.INPUT_SERVICE) as InputManager

    fun attachedMice(): List<InputDevice> =
        im.inputDeviceIds
            .mapNotNull { im.getInputDevice(it) }
            .filter { (it.sources and InputDevice.SOURCE_MOUSE) == InputDevice.SOURCE_MOUSE }

    fun hasOtgMouse(): Boolean = attachedMice().isNotEmpty()

    fun register(onChange: (Boolean) -> Unit) {
        im.registerInputDeviceListener(object : InputManager.InputDeviceListener {
            override fun onInputDeviceAdded(deviceId: Int) = onChange(hasOtgMouse())
            override fun onInputDeviceRemoved(deviceId: Int) = onChange(hasOtgMouse())
            override fun onInputDeviceChanged(deviceId: Int) = onChange(hasOtgMouse())
        }, null)
    }
}
