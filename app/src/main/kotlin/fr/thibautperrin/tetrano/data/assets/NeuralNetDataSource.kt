package fr.thibautperrin.tetrano.data.assets

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import fr.thibautperrin.tetrano.R
import fr.thibautperrin.tetrano.engine.nn.QubicNet
import javax.inject.Inject
import javax.inject.Singleton

/** The bundled networks (see tools/nn/README.md for how they are trained and exported). */
interface NeuralNets {
    /**
     * The level-101 network, also used by the live analysis. Loaded on first use (off the main
     * thread: callers are on the default dispatcher), like [reviewNet].
     */
    val net: QubicNet

    /**
     * The game review's network: plays no better than [net] at the same budget, but judges a
     * position much better on its own (docs/NN_IMPROVEMENT_PLAN.md, "Avancement").
     */
    val reviewNet: QubicNet get() = net
}

/** Reads `res/raw/tetrano_nn.bin` (v2, gen 29) and `res/raw/tetrano_nn_review.bin` (v3, gen 250) once each. */
@Singleton
class NeuralNetDataSource @Inject constructor(@ApplicationContext private val context: Context) : NeuralNets {
    override val net: QubicNet by lazy { load(R.raw.tetrano_nn) }

    override val reviewNet: QubicNet by lazy { load(R.raw.tetrano_nn_review) }

    private fun load(id: Int): QubicNet = context.resources.openRawResource(id).use { QubicNet.load(it) }
}
