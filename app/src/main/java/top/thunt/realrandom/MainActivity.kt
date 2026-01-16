package top.thunt.realrandom

import android.os.Bundle
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import top.thunt.realrandom.databinding.ActivityMainBinding
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import top.thunt.realrandom.ui.home.DiceViewModel
import uniffi.realrandom.pushEntrophy
import kotlin.math.sqrt

class HighPassFilter(
    private val alpha: Float = 0.8f
) {
    private val gravity = FloatArray(3)
    val linearAcceleration = FloatArray(3)

    fun process(input: FloatArray): FloatArray {
        for (i in 0..2) {
            gravity[i] = alpha * gravity[i] + (1 - alpha) * input[i]
            linearAcceleration[i] = input[i] - gravity[i]
        }
        return linearAcceleration
    }

    fun acceleration() : Float{
        var result = 0F
        for (i in 0..2){
            result += linearAcceleration[i] * linearAcceleration[i]
        }
        return sqrt(result)
    }
}

class MainActivity : AppCompatActivity() , SensorEventListener{

    private lateinit var binding: ActivityMainBinding

    private lateinit var sensorManager: SensorManager
    private var gravitySensor: Sensor? = null

    private val filter = HighPassFilter(alpha = 0.8f)
    private val diceViewModel: DiceViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        gravitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)


        if (gravitySensor == null) {
            Toast.makeText(this, "No gravity sensor supported", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Gravity sensor detected", Toast.LENGTH_SHORT).show()
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navView: BottomNavigationView = binding.navView

        val navController = findNavController(R.id.nav_host_fragment_activity_main)
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.navigation_home, R.id.navigation_dashboard, R.id.navigation_notifications
            )
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        navView.setupWithNavController(navController)
    }

    override fun onResume() {
        super.onResume()
        gravitySensor?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {

    }

    override fun onSensorChanged(event: SensorEvent?) {
        Log.d("GravitySensor", "Event")
        if (event?.sensor?.type == Sensor.TYPE_GRAVITY) {


            val linear = filter.process(event.values);
            val time = event.timestamp
            var acc = filter.acceleration()

            Log.d("GravitySensor", "a=$acc, t=$time")

            pushEntrophy(
                linear[0].toBits().toULong(),
                linear[1].toBits().toULong(),
                linear[2].toBits().toULong(),
                time.toULong()
            )

            if (acc > 0.005F){
                diceViewModel.roll()
            }
        }
    }


}